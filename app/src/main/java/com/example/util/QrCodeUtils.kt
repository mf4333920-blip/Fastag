package com.example.util

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Color
import android.graphics.ImageDecoder
import android.net.Uri
import android.os.Build
import com.google.zxing.BarcodeFormat
import com.google.zxing.BinaryBitmap
import com.google.zxing.DecodeHintType
import com.google.zxing.EncodeHintType
import com.google.zxing.MultiFormatReader
import com.google.zxing.PlanarYUVLuminanceSource
import com.google.zxing.RGBLuminanceSource
import com.google.zxing.common.HybridBinarizer
import com.google.zxing.qrcode.QRCodeWriter
import java.net.URLDecoder
import java.net.URLEncoder
import java.nio.charset.StandardCharsets

data class ParsedQrReceiver(
    val name: String,
    val handle: String,
    val presetAmountPaise: Long? = null,
    val note: String = "",
    val sourceFormat: String = "FAMAPP", // FAMAPP or UPI_SIM
    val rawPayload: String
)

sealed interface QrParseResult {
    data class Valid(val receiver: ParsedQrReceiver) : QrParseResult
    data class Invalid(val reason: String, val raw: String) : QrParseResult
}

object QrCodeUtils {
    private val handleRegex = Regex("^[a-zA-Z0-9._-]{2,40}@[a-zA-Z0-9.-]{2,20}$")

    private val readerHints = mapOf(
        DecodeHintType.POSSIBLE_FORMATS to listOf(BarcodeFormat.QR_CODE),
        DecodeHintType.TRY_HARDER to true
    )

    fun buildFamAppUri(name: String, handle: String, amountPaise: Long? = null, note: String = ""): String {
        val encName = URLEncoder.encode(name.trim(), StandardCharsets.UTF_8.name())
        val encHandle = URLEncoder.encode(handle.trim(), StandardCharsets.UTF_8.name())
        val sb = StringBuilder("famapp://pay?handle=$encHandle&name=$encName")
        if (amountPaise != null && amountPaise > 0L) {
            sb.append("&amount=${Formatters.formatRupeesPlain(amountPaise)}")
        }
        if (note.isNotBlank()) {
            sb.append("&note=${URLEncoder.encode(note.trim(), StandardCharsets.UTF_8.name())}")
        }
        return sb.toString()
    }

    fun parsePayload(raw: String): QrParseResult {
        val trimmed = raw.trim()
        if (trimmed.isEmpty()) {
            return QrParseResult.Invalid("Empty QR payload detected.", raw)
        }

        val lower = trimmed.lowercase()
        return when {
            lower.startsWith("famapp://pay") -> parseUriPayload(trimmed, "FAMAPP")
            lower.startsWith("upi://pay") -> parseUriPayload(trimmed, "UPI_SIM")
            handleRegex.matches(trimmed) -> {
                val localPart = trimmed.substringBefore("@").replace(".", " ").replace("_", " ")
                    .split(" ")
                    .filter { it.isNotBlank() }
                    .joinToString(" ") { part -> part.replaceFirstChar { it.uppercase() } }
                QrParseResult.Valid(
                    ParsedQrReceiver(
                        name = localPart.ifBlank { trimmed },
                        handle = trimmed.lowercase(),
                        sourceFormat = "FAMAPP",
                        rawPayload = trimmed
                    )
                )
            }
            else -> QrParseResult.Invalid(
                "Unrecognized QR format. Please scan a valid FamApp handle or payment QR code.",
                trimmed
            )
        }
    }

    private fun parseUriPayload(uriString: String, sourceFormat: String): QrParseResult {
        val query = uriString.substringAfter("?", "")
        if (query.isEmpty()) {
            return QrParseResult.Invalid("QR code is missing payment details.", uriString)
        }
        val params = query.split("&").mapNotNull { pair ->
            val idx = pair.indexOf("=")
            if (idx <= 0) null
            else {
                val key = pair.substring(0, idx).lowercase()
                val value = try {
                    URLDecoder.decode(pair.substring(idx + 1), StandardCharsets.UTF_8.name())
                } catch (_: Exception) {
                    pair.substring(idx + 1)
                }
                key to value
            }
        }.toMap()

        val handle = params["handle"] ?: params["pa"] ?: ""
        if (handle.isBlank() || !handleRegex.matches(handle.trim())) {
            return QrParseResult.Invalid("QR code does not contain a valid receiver handle.", uriString)
        }

        val name = (params["name"] ?: params["pn"])?.trim().orEmpty().ifBlank {
            handle.substringBefore("@").replace(".", " ").replaceFirstChar { it.uppercase() }
        }
        val amountStr = params["amount"] ?: params["am"]
        val amountPaise = amountStr?.let { Formatters.parseRupeesToPaise(it) }
        val note = (params["note"] ?: params["tn"])?.trim().orEmpty()

        return QrParseResult.Valid(
            ParsedQrReceiver(
                name = name,
                handle = handle.trim().lowercase(),
                presetAmountPaise = amountPaise,
                note = note,
                sourceFormat = sourceFormat,
                rawPayload = uriString
            )
        )
    }

    fun decodeFromYuv(
        data: ByteArray,
        width: Int,
        height: Int
    ): String? {
        return try {
            val source = PlanarYUVLuminanceSource(
                data,
                width,
                height,
                0,
                0,
                width,
                height,
                false
            )
            val bitmap = BinaryBitmap(HybridBinarizer(source))
            MultiFormatReader().apply { setHints(readerHints) }.decodeWithState(bitmap).text
        } catch (_: Exception) {
            null
        }
    }

    fun decodeFromUri(context: Context, uri: Uri): Result<String> {
        return runCatching {
            val rawBitmap = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                val source = ImageDecoder.createSource(context.contentResolver, uri)
                ImageDecoder.decodeBitmap(source) { decoder, info, _ ->
                    decoder.allocator = ImageDecoder.ALLOCATOR_SOFTWARE
                    val maxDim = 1280
                    if (info.size.width > maxDim || info.size.height > maxDim) {
                        val scale = maxDim.toFloat() / maxOf(info.size.width, info.size.height)
                        decoder.setTargetSize(
                            (info.size.width * scale).toInt().coerceAtLeast(1),
                            (info.size.height * scale).toInt().coerceAtLeast(1)
                        )
                    }
                }
            } else {
                @Suppress("DEPRECATION")
                context.contentResolver.openInputStream(uri)?.use { stream ->
                    BitmapFactory.decodeStream(stream)
                } ?: error("Unable to read image")
            }

            val softBitmap = if (rawBitmap.config == Bitmap.Config.ARGB_8888) {
                rawBitmap
            } else {
                rawBitmap.copy(Bitmap.Config.ARGB_8888, false)
            }

            val w = softBitmap.width
            val h = softBitmap.height
            val pixels = IntArray(w * h)
            softBitmap.getPixels(pixels, 0, w, 0, 0, w, h)
            val source = RGBLuminanceSource(w, h, pixels)
            val binaryBitmap = BinaryBitmap(HybridBinarizer(source))
            MultiFormatReader().apply { setHints(readerHints) }.decodeWithState(binaryBitmap).text
        }
    }

    fun generateQrBitmap(content: String, sizePx: Int = 512): Bitmap? {
        return try {
            val hints = mapOf(
                EncodeHintType.MARGIN to 1,
                EncodeHintType.CHARACTER_SET to "UTF-8"
            )
            val matrix = QRCodeWriter().encode(content, BarcodeFormat.QR_CODE, sizePx, sizePx, hints)
            val bmp = Bitmap.createBitmap(sizePx, sizePx, Bitmap.Config.ARGB_8888)
            for (x in 0 until sizePx) {
                for (y in 0 until sizePx) {
                    bmp.setPixel(x, y, if (matrix.get(x, y)) Color.BLACK else Color.WHITE)
                }
            }
            bmp
        } catch (_: Exception) {
            null
        }
    }

    val testMerchantCodes: List<ParsedQrReceiver> = listOf(
        ParsedQrReceiver(
            name = "Blue Bottle Roasters",
            handle = "roasters@fam",
            presetAmountPaise = 340_00L,
            note = "Cortado & pastry",
            sourceFormat = "FAMAPP",
            rawPayload = "famapp://pay?handle=roasters%40fam&name=Blue+Bottle+Roasters&amount=340"
        ),
        ParsedQrReceiver(
            name = "Urban Fresh Mart",
            handle = "urbanfresh@fam",
            presetAmountPaise = 785_00L,
            note = "Groceries",
            sourceFormat = "FAMAPP",
            rawPayload = "famapp://pay?handle=urbanfresh%40fam&name=Urban+Fresh+Mart&amount=785"
        ),
        ParsedQrReceiver(
            name = "Pulse Fitness Studio",
            handle = "pulsefit@oktest",
            presetAmountPaise = 1_200_00L,
            note = "Day pass test QR",
            sourceFormat = "UPI_SIM",
            rawPayload = "upi://pay?pa=pulsefit@oktest&pn=Pulse%20Fitness%20Studio&am=1200"
        )
    )
}
