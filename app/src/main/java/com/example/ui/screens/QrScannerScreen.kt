package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.Camera
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.FlashOff
import androidx.compose.material.icons.rounded.FlashOn
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.QrCode2
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.R
import com.example.data.local.TxType
import com.example.ui.components.SimulatedBanner
import com.example.ui.components.TestModePill
import com.example.ui.components.famTextFieldColors
import com.example.ui.theme.AmberGlow
import com.example.ui.theme.CardBorder
import com.example.ui.theme.CharcoalSurface
import com.example.ui.theme.ElevatedCard
import com.example.ui.theme.EmberOrange
import com.example.ui.theme.GraphiteCard
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SilverSecondary
import com.example.ui.theme.SoftEmberTint
import com.example.ui.theme.StatusError
import com.example.ui.theme.StatusErrorTint
import com.example.ui.theme.StatusSuccess
import com.example.util.Formatters
import com.example.util.ParsedQrReceiver
import com.example.util.QrCodeUtils
import com.example.util.QrParseResult
import com.example.viewmodel.PendingPayment
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.concurrent.Executors
import java.util.concurrent.atomic.AtomicBoolean

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QrScannerScreen(
    availableBalancePaise: Long,
    onBack: () -> Unit,
    onProceedToPin: (PendingPayment) -> Unit,
    onReceiverScanned: ((ParsedQrReceiver) -> Unit)? = null
) {
    BackHandler(onBack = onBack)

    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val scope = rememberCoroutineScope()

    var hasCameraPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.CAMERA
            ) == PackageManager.PERMISSION_GRANTED
        )
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasCameraPermission = granted
    }

    var cameraRef by remember { mutableStateOf<Camera?>(null) }
    var torchEnabled by remember { mutableStateOf(false) }
    var isDecodingImage by remember { mutableStateOf(false) }
    var scanError by remember { mutableStateOf<String?>(null) }
    var parsedReceiver by remember { mutableStateOf<ParsedQrReceiver?>(null) }
    var showTestCodesSheet by remember { mutableStateOf(false) }
    var showManualEntrySheet by remember { mutableStateOf(false) }
    val scanLocked = remember { AtomicBoolean(false) }

    fun handleRawPayload(raw: String) {
        when (val result = QrCodeUtils.parsePayload(raw)) {
            is QrParseResult.Valid -> {
                scanError = null
                if (onReceiverScanned != null) {
                    onReceiverScanned(result.receiver)
                } else {
                    parsedReceiver = result.receiver
                }
            }
            is QrParseResult.Invalid -> {
                scanError = result.reason
                scanLocked.set(false)
            }
        }
    }

    // Zero-permission Android Photo Picker
    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            isDecodingImage = true
            scanError = null
            scope.launch {
                val decoded = withContext(Dispatchers.IO) {
                    QrCodeUtils.decodeFromUri(context, uri)
                }
                isDecodingImage = false
                decoded.onSuccess { raw ->
                    scanLocked.set(true)
                    handleRawPayload(raw)
                }.onFailure {
                    scanError = "No valid QR code found in the selected image. Try a clearer crop."
                    scanLocked.set(false)
                }
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBg)
    ) {
        // Camera preview or dark permission fallback
        if (hasCameraPermission) {
            val analyzerExecutor = remember { Executors.newSingleThreadExecutor() }
            DisposableEffect(Unit) {
                onDispose {
                    analyzerExecutor.shutdown()
                }
            }

            AndroidView(
                modifier = Modifier.fillMaxSize(),
                factory = { ctx ->
                    val previewView = PreviewView(ctx).apply {
                        scaleType = PreviewView.ScaleType.FILL_CENTER
                    }
                    val cameraProviderFuture = ProcessCameraProvider.getInstance(ctx)
                    cameraProviderFuture.addListener({
                        try {
                            val cameraProvider = cameraProviderFuture.get()
                            val preview = Preview.Builder().build().also {
                                it.surfaceProvider = previewView.surfaceProvider
                            }
                            val analysis = ImageAnalysis.Builder()
                                .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
                                .build()
                                .also { imageAnalysis ->
                                    imageAnalysis.setAnalyzer(analyzerExecutor) { proxy ->
                                        try {
                                            if (!scanLocked.get() && parsedReceiver == null) {
                                                val plane = proxy.planes.firstOrNull()
                                                if (plane != null) {
                                                    val buffer = plane.buffer
                                                    val bytes = ByteArray(buffer.remaining())
                                                    buffer.get(bytes)
                                                    val text = QrCodeUtils.decodeFromYuv(
                                                        bytes,
                                                        proxy.width,
                                                        proxy.height
                                                    )
                                                    if (!text.isNullOrBlank() && scanLocked.compareAndSet(false, true)) {
                                                        previewView.post {
                                                            handleRawPayload(text)
                                                        }
                                                    }
                                                }
                                            }
                                        } finally {
                                            proxy.close()
                                        }
                                    }
                                }

                            cameraProvider.unbindAll()
                            cameraRef = cameraProvider.bindToLifecycle(
                                lifecycleOwner,
                                CameraSelector.DEFAULT_BACK_CAMERA,
                                preview,
                                analysis
                            )
                        } catch (_: Exception) {
                            scanError = "Camera preview unavailable on this device. Use gallery or test QR codes."
                        }
                    }, ContextCompat.getMainExecutor(ctx))
                    previewView
                }
            )

            // Dark scrim with transparent rounded viewfinder cutout + animated orange reticle
            ScannerOverlayReticle()
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 32.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .size(76.dp)
                        .clip(CircleShape)
                        .background(SoftEmberTint),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.CameraAlt,
                        contentDescription = null,
                        tint = EmberOrange,
                        modifier = Modifier.size(36.dp)
                    )
                }
                Spacer(Modifier.height(18.dp))
                Text(
                    text = stringResource(R.string.camera_permission_title),
                    style = MaterialTheme.typography.headlineMedium,
                    color = PureWhite,
                    textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    text = stringResource(R.string.camera_permission_body),
                    style = MaterialTheme.typography.bodyMedium,
                    color = SilverSecondary,
                    textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(22.dp))
                Button(
                    onClick = { permissionLauncher.launch(Manifest.permission.CAMERA) },
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = EmberOrange),
                    modifier = Modifier.fillMaxWidth().height(52.dp).testTag("grant_camera_button")
                ) {
                    Text("Allow Camera Access", style = MaterialTheme.typography.labelLarge)
                }
                Spacer(Modifier.height(12.dp))
                OutlinedButton(
                    onClick = {
                        photoPickerLauncher.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                        )
                    },
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, CardBorder),
                    modifier = Modifier.fillMaxWidth().height(52.dp)
                ) {
                    Icon(Icons.Rounded.PhotoLibrary, null, tint = EmberOrange, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Pick QR from Gallery", color = PureWhite)
                }
            }
        }

        // Top Bar overlay
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .windowInsetsPadding(WindowInsets.statusBars)
                .padding(horizontal = 16.dp, vertical = 12.dp)
                .align(Alignment.TopCenter),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                shape = CircleShape,
                color = Color(0xAA181818),
                border = BorderStroke(1.dp, Color(0x33FFFFFF)),
                modifier = Modifier.size(48.dp)
            ) {
                IconButton(onClick = onBack, modifier = Modifier.testTag("qr_back_button")) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = stringResource(R.string.cd_navigate_back),
                        tint = PureWhite
                    )
                }
            }

            TestModePill("SCAN TEST QR")

            Surface(
                shape = CircleShape,
                color = if (torchEnabled) EmberOrange else Color(0xAA181818),
                border = BorderStroke(1.dp, Color(0x33FFFFFF)),
                modifier = Modifier.size(48.dp)
            ) {
                IconButton(
                    onClick = {
                        val next = !torchEnabled
                        val cam = cameraRef
                        if (cam != null && cam.cameraInfo.hasFlashUnit()) {
                            cam.cameraControl.enableTorch(next)
                            torchEnabled = next
                        }
                    },
                    enabled = hasCameraPermission && cameraRef?.cameraInfo?.hasFlashUnit() == true,
                    modifier = Modifier.testTag("qr_torch_button")
                ) {
                    Icon(
                        imageVector = if (torchEnabled) Icons.Rounded.FlashOn else Icons.Rounded.FlashOff,
                        contentDescription = stringResource(R.string.cd_toggle_torch),
                        tint = PureWhite
                    )
                }
            }
        }

        // Bottom control panel
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.BottomCenter)
                .windowInsetsPadding(WindowInsets.navigationBars)
                .padding(horizontal = 20.dp, vertical = 20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            if (isDecodingImage) {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = CharcoalSurface,
                    border = BorderStroke(1.dp, CardBorder)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        CircularProgressIndicator(
                            color = EmberOrange,
                            strokeWidth = 2.dp,
                            modifier = Modifier.size(18.dp)
                        )
                        Text("Scanning selected image...", style = MaterialTheme.typography.bodySmall, color = PureWhite)
                    }
                }
            }

            if (scanError != null) {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = StatusErrorTint,
                    border = BorderStroke(1.dp, StatusError.copy(alpha = 0.5f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(Icons.Rounded.ErrorOutline, null, tint = StatusError, modifier = Modifier.size(20.dp))
                        Text(scanError!!, style = MaterialTheme.typography.bodySmall, color = PureWhite, modifier = Modifier.weight(1f))
                    }
                }
            }

            Surface(
                shape = RoundedCornerShape(22.dp),
                color = Color(0xE6141414),
                border = BorderStroke(1.dp, CardBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(10.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    ScannerActionChip(
                        label = "Gallery",
                        icon = Icons.Rounded.PhotoLibrary,
                        onClick = {
                            photoPickerLauncher.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        },
                        testTag = "qr_gallery_button",
                        modifier = Modifier.weight(1f)
                    )
                    ScannerActionChip(
                        label = "Enter ID",
                        icon = Icons.Rounded.QrCode2,
                        onClick = { showManualEntrySheet = true },
                        testTag = "qr_manual_button",
                        modifier = Modifier.weight(1f)
                    )
                    ScannerActionChip(
                        label = "Test Codes",
                        icon = Icons.Rounded.Storefront,
                        onClick = { showTestCodesSheet = true },
                        testTag = "qr_test_codes_button",
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }

    // Receiver Confirmation Sheet before proceeding to PIN
    parsedReceiver?.let { receiver ->
        ReceiverConfirmSheet(
            receiver = receiver,
            availableBalancePaise = availableBalancePaise,
            onDismiss = {
                parsedReceiver = null
                scanLocked.set(false)
            },
            onProceed = { payment ->
                parsedReceiver = null
                onProceedToPin(payment)
            }
        )
    }

    // Test merchant QR picker for environments without physical cameras
    if (showTestCodesSheet) {
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ModalBottomSheet(
            onDismissRequest = { showTestCodesSheet = false },
            sheetState = sheetState,
            containerColor = CharcoalSurface,
            contentColor = PureWhite
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text("Test Merchant QR Codes", style = MaterialTheme.typography.titleLarge, color = PureWhite)
                SimulatedBanner("Select a test merchant payload to verify QR parsing and receiver preview.")
                QrCodeUtils.testMerchantCodes.forEach { merchant ->
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = GraphiteCard,
                        border = BorderStroke(1.dp, CardBorder),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(18.dp))
                            .clickable {
                                showTestCodesSheet = false
                                scanLocked.set(true)
                                handleRawPayload(merchant.rawPayload)
                            }
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(CircleShape)
                                    .background(SoftEmberTint),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    Formatters.initialsFor(merchant.name),
                                    style = MaterialTheme.typography.labelLarge,
                                    color = EmberOrange
                                )
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(merchant.name, style = MaterialTheme.typography.titleSmall, color = PureWhite)
                                Text(
                                    merchant.handle,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = SilverSecondary
                                )
                            }
                            if (merchant.presetAmountPaise != null) {
                                Text(
                                    Formatters.formatInr(merchant.presetAmountPaise, showDecimals = false),
                                    style = MaterialTheme.typography.titleSmall,
                                    color = EmberOrange
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    // Manual handle / raw QR validation sheet
    if (showManualEntrySheet) {
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        var rawInput by remember { mutableStateOf("") }
        var manualErr by remember { mutableStateOf<String?>(null) }

        ModalBottomSheet(
            onDismissRequest = { showManualEntrySheet = false },
            sheetState = sheetState,
            containerColor = CharcoalSurface,
            contentColor = PureWhite
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Text("Validate Wallet Handle or QR", style = MaterialTheme.typography.titleLarge, color = PureWhite)
                OutlinedTextField(
                    value = rawInput,
                    onValueChange = { rawInput = it; manualErr = null },
                    label = { Text("Handle or famapp:// / upi:// payload") },
                    singleLine = true,
                    colors = famTextFieldColors(),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth().testTag("manual_qr_input")
                )
                if (manualErr != null) {
                    Text(manualErr!!, style = MaterialTheme.typography.bodySmall, color = StatusError)
                }
                Button(
                    onClick = {
                        when (val res = QrCodeUtils.parsePayload(rawInput)) {
                            is QrParseResult.Valid -> {
                                showManualEntrySheet = false
                                scanLocked.set(true)
                                if (onReceiverScanned != null) {
                                    onReceiverScanned(res.receiver)
                                } else {
                                    parsedReceiver = res.receiver
                                }
                            }
                            is QrParseResult.Invalid -> {
                                manualErr = res.reason
                            }
                        }
                    },
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = EmberOrange),
                    modifier = Modifier.fillMaxWidth().height(52.dp).testTag("validate_manual_qr_button")
                ) {
                    Text("Verify Receiver", style = MaterialTheme.typography.labelLarge)
                }
            }
        }
    }
}

@Composable
private fun ScannerOverlayReticle() {
    val infiniteTransition = rememberInfiniteTransition(label = "scan_line")
    val lineProgress by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2000, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "scan_line_y"
    )

    Canvas(
        modifier = Modifier
            .fillMaxSize()
            .graphicsLayer { alpha = 0.99f }
    ) {
        drawRect(color = Color(0x99000000))

        val boxSize = minOf(size.width, size.height) * 0.66f
        val left = (size.width - boxSize) / 2f
        val top = (size.height - boxSize) / 2.25f

        drawRoundRect(
            color = Color.Transparent,
            topLeft = Offset(left, top),
            size = Size(boxSize, boxSize),
            cornerRadius = CornerRadius(24.dp.toPx(), 24.dp.toPx()),
            blendMode = BlendMode.Clear
        )

        val cornerLen = 34.dp.toPx()
        val stroke = 4.dp.toPx()
        val color = EmberOrange

        // Top-left bracket
        drawLine(color, Offset(left, top + cornerLen), Offset(left, top), stroke, StrokeCap.Round)
        drawLine(color, Offset(left, top), Offset(left + cornerLen, top), stroke, StrokeCap.Round)
        // Top-right bracket
        drawLine(color, Offset(left + boxSize - cornerLen, top), Offset(left + boxSize, top), stroke, StrokeCap.Round)
        drawLine(color, Offset(left + boxSize, top), Offset(left + boxSize, top + cornerLen), stroke, StrokeCap.Round)
        // Bottom-left bracket
        drawLine(color, Offset(left, top + boxSize - cornerLen), Offset(left, top + boxSize), stroke, StrokeCap.Round)
        drawLine(color, Offset(left, top + boxSize), Offset(left + cornerLen, top + boxSize), stroke, StrokeCap.Round)
        // Bottom-right bracket
        drawLine(color, Offset(left + boxSize - cornerLen, top + boxSize), Offset(left + boxSize, top + boxSize), stroke, StrokeCap.Round)
        drawLine(color, Offset(left + boxSize, top + boxSize - cornerLen), Offset(left + boxSize, top + boxSize), stroke, StrokeCap.Round)

        // Sweeping ember beam
        val beamY = top + 16.dp.toPx() + (boxSize - 32.dp.toPx()) * lineProgress
        drawLine(
            brush = Brush.horizontalGradient(
                colors = listOf(Color.Transparent, EmberOrange, AmberGlow, EmberOrange, Color.Transparent),
                startX = left,
                endX = left + boxSize
            ),
            start = Offset(left + 12.dp.toPx(), beamY),
            end = Offset(left + boxSize - 12.dp.toPx(), beamY),
            strokeWidth = 3.dp.toPx(),
            cap = StrokeCap.Round
        )
    }
}

@Composable
private fun ScannerActionChip(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    onClick: () -> Unit,
    testTag: String,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = ElevatedCard,
        modifier = modifier
            .height(50.dp)
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .testTag(testTag)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(icon, contentDescription = label, tint = EmberOrange, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(6.dp))
            Text(label, style = MaterialTheme.typography.labelMedium, color = PureWhite, maxLines = 1)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ReceiverConfirmSheet(
    receiver: ParsedQrReceiver,
    availableBalancePaise: Long,
    onDismiss: () -> Unit,
    onProceed: (PendingPayment) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var amountText by remember(receiver) {
        mutableStateOf(
            receiver.presetAmountPaise?.let { Formatters.formatRupeesPlain(it) } ?: ""
        )
    }
    var note by remember(receiver) { mutableStateOf(receiver.note) }
    var error by remember { mutableStateOf<String?>(null) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = CharcoalSurface,
        contentColor = PureWhite
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text("Verify Receiver Details", style = MaterialTheme.typography.titleLarge, color = PureWhite)

            Surface(
                shape = RoundedCornerShape(20.dp),
                color = GraphiteCard,
                border = BorderStroke(1.dp, CardBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(52.dp)
                            .clip(CircleShape)
                            .background(SoftEmberTint),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            Formatters.initialsFor(receiver.name),
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = EmberOrange
                        )
                    }
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(receiver.name, style = MaterialTheme.typography.titleMedium, color = PureWhite)
                            Icon(
                                Icons.Rounded.Verified,
                                contentDescription = "Valid format",
                                tint = StatusSuccess,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                        Text(
                            receiver.handle,
                            style = MaterialTheme.typography.labelMedium.copy(fontFamily = JetBrainsMonoFamily),
                            color = SilverSecondary
                        )
                        Text(
                            if (receiver.sourceFormat == "UPI_SIM") "UPI QR Format • Simulated"
                            else "FamApp QR Format • Simulated",
                            style = MaterialTheme.typography.labelSmall,
                            color = EmberOrange
                        )
                    }
                }
            }

            SimulatedBanner(
                if (receiver.sourceFormat == "UPI_SIM") {
                    "Real UPI is not connected. Proceeding records a simulated test payment only."
                } else {
                    "Test transaction only — no real money will leave your account."
                }
            )

            OutlinedTextField(
                value = amountText,
                onValueChange = { amountText = it.filter { c -> c.isDigit() || c == '.' }; error = null },
                label = { Text("Amount • Available ${Formatters.formatInr(availableBalancePaise)}") },
                prefix = { Text("₹ ", color = EmberOrange, fontWeight = FontWeight.Bold) },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                colors = famTextFieldColors(),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth().testTag("receiver_amount_input")
            )

            Row(
                modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf("100", "250", "500", "1000").forEach { preset ->
                    FilterChip(
                        selected = amountText == preset,
                        onClick = { amountText = preset; error = null },
                        label = { Text("₹$preset") },
                        colors = FilterChipDefaults.filterChipColors(
                            containerColor = GraphiteCard,
                            labelColor = SilverSecondary,
                            selectedContainerColor = SoftEmberTint,
                            selectedLabelColor = EmberOrange
                        ),
                        border = FilterChipDefaults.filterChipBorder(
                            enabled = true,
                            selected = amountText == preset,
                            borderColor = CardBorder,
                            selectedBorderColor = EmberOrange
                        )
                    )
                }
            }

            OutlinedTextField(
                value = note,
                onValueChange = { note = it },
                label = { Text("Note (optional)") },
                singleLine = true,
                colors = famTextFieldColors(),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            )

            if (error != null) {
                Text(error!!, style = MaterialTheme.typography.bodySmall, color = StatusError)
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedButton(
                    onClick = onDismiss,
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, CardBorder),
                    modifier = Modifier.weight(0.7f).height(54.dp)
                ) {
                    Text("Cancel", color = SilverSecondary)
                }
                Button(
                    onClick = {
                        val paise = Formatters.parseRupeesToPaise(amountText)
                        when {
                            paise == null -> error = "Enter a valid amount."
                            paise > availableBalancePaise -> error = "Insufficient balance."
                            else -> onProceed(
                                PendingPayment(
                                    receiverName = receiver.name,
                                    receiverHandle = receiver.handle,
                                    amountPaise = paise,
                                    txType = TxType.QR_PAY,
                                    note = note.trim(),
                                    sourceFormat = receiver.sourceFormat
                                )
                            )
                        }
                    },
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = EmberOrange),
                    modifier = Modifier.weight(1.3f).height(54.dp).testTag("receiver_proceed_button")
                ) {
                    Text("Proceed to Pay", style = MaterialTheme.typography.labelLarge, color = PureWhite)
                }
            }
        }
    }
}
