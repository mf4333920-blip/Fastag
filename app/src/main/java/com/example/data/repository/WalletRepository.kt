package com.example.data.repository

import com.example.data.local.AppPreferences
import com.example.data.local.ContactEntity
import com.example.data.local.FamAppDatabase
import com.example.data.local.PinRecordEntity
import com.example.data.local.PreferencesManager
import com.example.data.local.TransactionEntity
import com.example.data.local.TxStatus
import com.example.data.local.TxType
import com.example.data.local.UserProfileEntity
import com.example.data.local.WalletDao
import com.example.security.PinSecurityManager
import com.example.util.Formatters
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext
import java.util.UUID

sealed interface PinVerifyOutcome {
    data object Success : PinVerifyOutcome
    data class WrongPin(val attemptsRemaining: Int) : PinVerifyOutcome
    data class LockedOut(val remainingSeconds: Long) : PinVerifyOutcome
    data object NotConfigured : PinVerifyOutcome
}

class WalletRepository(
    private val dao: WalletDao,
    private val prefs: PreferencesManager
) {
    val profileFlow: Flow<UserProfileEntity?> = dao.observeProfile()
    val transactionsFlow: Flow<List<TransactionEntity>> = dao.observeTransactions()
    val pinRecordFlow: Flow<PinRecordEntity?> = dao.observePinRecord()
    val contactsFlow: Flow<List<ContactEntity>> = dao.observeContacts()
    val preferencesFlow: Flow<AppPreferences> = prefs.preferencesFlow

    suspend fun ensureSeeded() = withContext(Dispatchers.IO) {
        if (dao.getProfileOnce() == null) {
            FamAppDatabase.seedInitialData(dao)
        }
    }

    suspend fun saveProfileEdits(
        fullName: String,
        email: String,
        phone: String,
        walletHandle: String,
        monthlyLimitPaise: Long
    ): Result<UserProfileEntity> = withContext(Dispatchers.IO) {
        runCatching {
            val current = dao.getProfileOnce() ?: error("Profile unavailable")
            val cleanName = fullName.trim()
            val cleanEmail = email.trim()
            val cleanPhone = phone.trim()
            val cleanHandle = walletHandle.trim().lowercase()
            require(cleanName.length >= 2) { "Enter a valid full name." }
            require(cleanEmail.contains("@") && cleanEmail.contains(".")) { "Enter a valid email address." }
            require(cleanHandle.contains("@") && !cleanHandle.contains(" ")) { "Handle must look like name@fam." }
            require(monthlyLimitPaise >= 1_000_00L) { "Monthly limit must be at least ₹1,000." }

            val updated = current.copy(
                fullName = cleanName,
                email = cleanEmail,
                phone = cleanPhone,
                walletHandle = cleanHandle,
                monthlyLimitPaise = monthlyLimitPaise
            )
            dao.updateProfile(updated)
            updated
        }
    }

    suspend fun updateDisplayName(newName: String): Result<UserProfileEntity> =
        withContext(Dispatchers.IO) {
            runCatching {
                val current = dao.getProfileOnce() ?: error("Profile unavailable")
                val cleanName = newName.trim()
                require(cleanName.length >= 2) { "Enter at least 2 characters." }
                require(cleanName.length <= 32) { "Name must be 32 characters or fewer." }
                val updated = current.copy(fullName = cleanName)
                dao.updateProfile(updated)
                updated
            }
        }

    suspend fun signInOrCreateLocalProfile(
        fullName: String,
        email: String
    ): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching {
            val cleanName = fullName.trim()
            val cleanEmail = email.trim()
            require(cleanName.length >= 2) { "Please enter your name." }
            require(cleanEmail.contains("@")) { "Please enter a valid email." }

            val existing = dao.getProfileOnce()
            if (existing != null) {
                dao.updateProfile(existing.copy(fullName = cleanName, email = cleanEmail))
            } else {
                val baseHandle = cleanName.lowercase().replace(Regex("[^a-z0-9]"), "").take(12).ifBlank { "user" }
                dao.upsertProfile(
                    UserProfileEntity(
                        id = 1,
                        fullName = cleanName,
                        email = cleanEmail,
                        phone = "+91 88585 40668",
                        walletHandle = "$baseHandle@fam",
                        balancePaise = 12_450_00L
                    )
                )
            }
            prefs.setLoggedIn(true)
        }
    }

    suspend fun resumeExistingSession() = prefs.setLoggedIn(true)
    suspend fun logout() = prefs.setLoggedIn(false)
    suspend fun setHideBalance(hidden: Boolean) = prefs.setHideBalance(hidden)
    suspend fun setAppLockEnabled(enabled: Boolean) = prefs.setAppLockEnabled(enabled)
    suspend fun setAlertsEnabled(enabled: Boolean) = prefs.setAlertsEnabled(enabled)
    suspend fun setHapticsEnabled(enabled: Boolean) = prefs.setHapticsEnabled(enabled)
    suspend fun setBiometricEnabled(enabled: Boolean) = prefs.setBiometricEnabled(enabled)

    suspend fun addSimulatedMoney(amountPaise: Long, note: String): Result<TransactionEntity> =
        withContext(Dispatchers.IO) {
            runCatching {
                require(amountPaise > 0L) { "Amount must be greater than zero." }
                require(amountPaise <= 10_000_000_00L) { "Maximum single test top-up is ₹1,00,00,000." }
                val tx = TransactionEntity(
                    id = "tx_${UUID.randomUUID()}",
                    title = "Wallet Top-Up",
                    counterpartyName = "Test Funding Source",
                    counterpartyHandle = "funding@fam",
                    amountPaise = amountPaise,
                    type = TxType.ADDED.name,
                    category = "Others",
                    status = TxStatus.COMPLETED.name,
                    note = note.trim().ifBlank { "Added simulated funds" },
                    referenceId = Formatters.generateReferenceId(),
                    timestampMs = System.currentTimeMillis(),
                    isSimulated = true,
                    sourceFormat = "BANK_SIM"
                )
                dao.executeBalanceMutation(amountPaise, tx)
                tx
            }
        }

    suspend fun setSimulatedBalance(newBalancePaise: Long): Result<Unit> =
        withContext(Dispatchers.IO) {
            runCatching {
                require(newBalancePaise >= 0L) { "Balance cannot be negative." }
                require(newBalancePaise <= 100_000_000_00L) { "Balance limit exceeded." }
                val tx = TransactionEntity(
                    id = "tx_${UUID.randomUUID()}",
                    title = "Test Balance Adjusted",
                    counterpartyName = "Wallet Adjustment",
                    counterpartyHandle = "test@fam",
                    amountPaise = newBalancePaise,
                    type = TxType.ADDED.name,
                    category = "Others",
                    status = TxStatus.COMPLETED.name,
                    note = "Simulated wallet balance updated",
                    referenceId = Formatters.generateReferenceId(),
                    timestampMs = System.currentTimeMillis(),
                    isSimulated = true,
                    sourceFormat = "BANK_SIM"
                )
                dao.executeDirectBalanceSet(newBalancePaise, tx)
            }
        }

    suspend fun transferKeeper(amountPaise: Long, isDeposit: Boolean): Result<TransactionEntity> =
        withContext(Dispatchers.IO) {
            runCatching {
                require(amountPaise > 0L) { "Enter a valid amount." }
                val tx = TransactionEntity(
                    id = "tx_${UUID.randomUUID()}",
                    title = if (isDeposit) "Keeper Deposit" else "Keeper Withdraw",
                    counterpartyName = "Keeper Savings Jar",
                    counterpartyHandle = "keeper@fam",
                    amountPaise = amountPaise,
                    type = if (isDeposit) TxType.KEEPER_SAVE.name else TxType.KEEPER_WITHDRAW.name,
                    category = "Others",
                    status = TxStatus.COMPLETED.name,
                    note = if (isDeposit) "Saved to emergency jar (simulated)" else "Withdrawn from Keeper jar (simulated)",
                    referenceId = Formatters.generateReferenceId(),
                    timestampMs = System.currentTimeMillis(),
                    isSimulated = true,
                    sourceFormat = "KEEPER_SIM"
                )
                dao.executeKeeperTransfer(amountPaise, isDeposit, tx)
                tx
            }
        }

    suspend fun toggleAutosave(enabled: Boolean) = withContext(Dispatchers.IO) {
        dao.updateAutosave(enabled)
    }

    suspend fun updateWeeklyBudget(budgetPaise: Long) = withContext(Dispatchers.IO) {
        dao.updateWeeklyBudget(budgetPaise.coerceAtLeast(100_00L))
    }

    suspend fun claimReward(rewardId: String, coinBonus: Int): Result<Unit> =
        withContext(Dispatchers.IO) {
            runCatching {
                val profile = dao.getProfileOnce() ?: error("Profile unavailable")
                val claimed = profile.claimedRewardIds.split(",").filter { it.isNotBlank() }.toMutableSet()
                if (claimed.add(rewardId)) {
                    dao.updateRewards(profile.rewardsCoins + coinBonus, claimed.joinToString(","))
                }
            }
        }

    suspend fun executeSimulatedPayment(
        receiverName: String,
        receiverHandle: String,
        amountPaise: Long,
        txType: TxType,
        note: String,
        sourceFormat: String,
        category: String = inferCategory(receiverName, txType)
    ): Result<TransactionEntity> = withContext(Dispatchers.IO) {
        runCatching {
            require(amountPaise > 0L) { "Enter a valid amount." }
            val profile = dao.getProfileOnce() ?: error("Profile unavailable")
            require(profile.balancePaise >= amountPaise) {
                "Insufficient wallet balance (${Formatters.formatInr(profile.balancePaise)} available)."
            }
            val title = when (txType) {
                TxType.QR_PAY, TxType.BILL -> receiverName
                else -> receiverName
            }
            val finalNote = if (sourceFormat == "PLAY_CODE_SIM" && Formatters.extractRedeemCode(note) == null) {
                val randomCode = Formatters.generateRandomTestRedeemCode()
                val base = note.trim().ifBlank { "Simulated recharge voucher" }
                "Code: $randomCode • $base"
            } else {
                note.trim().ifBlank { "Simulated test transfer" }
            }
            val tx = TransactionEntity(
                id = "tx_${UUID.randomUUID()}",
                title = title,
                counterpartyName = receiverName.trim(),
                counterpartyHandle = receiverHandle.trim().lowercase(),
                amountPaise = amountPaise,
                type = txType.name,
                category = category,
                status = TxStatus.COMPLETED.name,
                note = finalNote,
                referenceId = Formatters.generateReferenceId(),
                timestampMs = System.currentTimeMillis(),
                isSimulated = true,
                sourceFormat = sourceFormat
            )
            dao.executeBalanceMutation(-amountPaise, tx)
            // Award test coins per simulated payment
            dao.updateRewards(profile.rewardsCoins + 10, profile.claimedRewardIds)
            tx
        }
    }

    private fun inferCategory(name: String, txType: TxType): String {
        val lower = name.lowercase()
        return when {
            lower.contains("coffee") || lower.contains("food") || lower.contains("cafe") ||
                lower.contains("pizza") || lower.contains("roaster") -> "Food"
            lower.contains("mart") || lower.contains("amazon") || lower.contains("gift") ||
                lower.contains("store") || lower.contains("play") -> "Shopping"
            txType == TxType.SENT -> "People"
            else -> "Others"
        }
    }

    suspend fun createOrUpdatePin(pin: String): Result<Int> = withContext(Dispatchers.IO) {
        runCatching {
            val hashed = PinSecurityManager.createPinHash(pin)
            dao.upsertPinRecord(
                PinRecordEntity(
                    id = 1,
                    saltBase64 = hashed.saltBase64,
                    protectedHashBase64 = hashed.protectedHashBase64,
                    pinLength = hashed.pinLength,
                    keyWrapped = hashed.keyWrapped,
                    failedAttempts = 0,
                    lockoutUntilMs = 0L,
                    updatedAtMs = System.currentTimeMillis()
                )
            )
            hashed.pinLength
        }
    }

    suspend fun verifyPin(candidatePin: String): PinVerifyOutcome = withContext(Dispatchers.IO) {
        val record = dao.getPinRecordOnce() ?: return@withContext PinVerifyOutcome.NotConfigured
        val now = System.currentTimeMillis()
        if (record.lockoutUntilMs > now) {
            val secLeft = ((record.lockoutUntilMs - now) + 999L) / 1000L
            return@withContext PinVerifyOutcome.LockedOut(secLeft)
        }

        val isMatch = PinSecurityManager.verifyPin(
            candidatePin = candidatePin,
            saltBase64 = record.saltBase64,
            protectedHashBase64 = record.protectedHashBase64,
            keyWrapped = record.keyWrapped
        )
        if (isMatch) {
            dao.updatePinLockState(0, 0L)
            PinVerifyOutcome.Success
        } else {
            val newAttempts = record.failedAttempts + 1
            if (newAttempts >= PinSecurityManager.MAX_FAILED_ATTEMPTS) {
                val until = now + PinSecurityManager.LOCKOUT_DURATION_MS
                dao.updatePinLockState(newAttempts, until)
                PinVerifyOutcome.LockedOut(PinSecurityManager.LOCKOUT_DURATION_MS / 1000L)
            } else {
                dao.updatePinLockState(newAttempts, 0L)
                PinVerifyOutcome.WrongPin(PinSecurityManager.MAX_FAILED_ATTEMPTS - newAttempts)
            }
        }
    }

    suspend fun clearPinAndDisableLock() = withContext(Dispatchers.IO) {
        dao.deletePinRecord()
        prefs.setAppLockEnabled(false)
    }

    suspend fun clearHistory() = withContext(Dispatchers.IO) {
        dao.clearAllTransactions()
    }
}
