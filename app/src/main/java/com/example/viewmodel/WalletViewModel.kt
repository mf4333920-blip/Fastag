package com.example.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.local.AppPreferences
import com.example.data.local.ContactEntity
import com.example.data.local.PinRecordEntity
import com.example.data.local.TransactionEntity
import com.example.data.local.TxType
import com.example.data.local.UserProfileEntity
import com.example.data.repository.PinVerifyOutcome
import com.example.data.repository.WalletRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class HistoryFilter(val label: String) {
    ALL("All"),
    SENT("Sent"),
    RECEIVED("Received"),
    ADDED("Added"),
    QR_PAY("QR Pay"),
    BILL("Bills")
}

data class PendingPayment(
    val receiverName: String,
    val receiverHandle: String,
    val amountPaise: Long,
    val txType: TxType,
    val note: String,
    val sourceFormat: String
)

enum class PinMode {
    CREATE,
    VERIFY_FOR_PAYMENT,
    VERIFY_FOR_UNLOCK,
    CHANGE_PIN
}

data class CategorySpendSummary(
    val category: String,
    val amountPaise: Long,
    val emoji: String
)

data class WalletUiState(
    val profile: UserProfileEntity? = null,
    val transactions: List<TransactionEntity> = emptyList(),
    val contacts: List<ContactEntity> = emptyList(),
    val pinRecord: PinRecordEntity? = null,
    val preferences: AppPreferences = AppPreferences(),
    val searchQuery: String = "",
    val activeFilter: HistoryFilter = HistoryFilter.ALL,
    val pendingPayment: PendingPayment? = null,
    val completedTransaction: TransactionEntity? = null,
    val selectedTransaction: TransactionEntity? = null,
    val isLoading: Boolean = true,
    val isProcessingPayment: Boolean = false,
    val errorMessage: String? = null,
    val infoMessage: String? = null,
    val isUnlockedThisSession: Boolean = false,
    val pendingPaySound: Boolean = false
) {
    val hasPinConfigured: Boolean get() = pinRecord != null
    val configuredPinLength: Int get() = pinRecord?.pinLength ?: 4

    val outflowTransactions: List<TransactionEntity>
        get() = transactions.filter {
            it.type == TxType.SENT.name || it.type == TxType.QR_PAY.name || it.type == TxType.BILL.name
        }

    val totalSpendsPaise: Long
        get() = outflowTransactions.sumOf { it.amountPaise }

    val weeklyBudgetLeftPaise: Long
        get() {
            val budget = profile?.weeklyBudgetPaise ?: 5_000_00L
            return (budget - totalSpendsPaise).coerceAtLeast(0L)
        }

    val topCategories: List<CategorySpendSummary>
        get() {
            val totals = mutableMapOf(
                "People" to 0L,
                "Food" to 0L,
                "Others" to 0L,
                "Shopping" to 0L
            )
            outflowTransactions.forEach { tx ->
                val key = if (totals.containsKey(tx.category)) tx.category else "Others"
                totals[key] = (totals[key] ?: 0L) + tx.amountPaise
            }
            val emojiMap = mapOf(
                "People" to "🤝",
                "Food" to "🍕",
                "Others" to "💵",
                "Shopping" to "🛍️"
            )
            return totals.entries
                .sortedByDescending { it.value }
                .map { CategorySpendSummary(it.key, it.value, emojiMap[it.key] ?: "💳") }
        }

    val filteredTransactions: List<TransactionEntity>
        get() = transactions.filter { tx ->
            val matchesFilter = when (activeFilter) {
                HistoryFilter.ALL -> true
                HistoryFilter.SENT -> tx.type == TxType.SENT.name
                HistoryFilter.RECEIVED -> tx.type == TxType.RECEIVED.name
                HistoryFilter.ADDED -> tx.type == TxType.ADDED.name
                HistoryFilter.QR_PAY -> tx.type == TxType.QR_PAY.name
                HistoryFilter.BILL -> tx.type == TxType.BILL.name
            }
            val q = searchQuery.trim().lowercase()
            val matchesQuery = q.isEmpty() ||
                tx.title.lowercase().contains(q) ||
                tx.counterpartyName.lowercase().contains(q) ||
                tx.counterpartyHandle.lowercase().contains(q) ||
                tx.note.lowercase().contains(q) ||
                tx.referenceId.lowercase().contains(q)
            matchesFilter && matchesQuery
        }

    val filteredInflowPaise: Long
        get() = filteredTransactions
            .filter { it.type == TxType.RECEIVED.name || it.type == TxType.ADDED.name || it.type == TxType.KEEPER_WITHDRAW.name }
            .sumOf { it.amountPaise }

    val filteredOutflowPaise: Long
        get() = filteredTransactions
            .filter {
                it.type == TxType.SENT.name || it.type == TxType.QR_PAY.name ||
                    it.type == TxType.BILL.name || it.type == TxType.KEEPER_SAVE.name
            }
            .sumOf { it.amountPaise }

    val claimedRewardIdSet: Set<String>
        get() = profile?.claimedRewardIds?.split(",")?.filter { it.isNotBlank() }?.toSet() ?: emptySet()
}

private data class LocalEphemeralState(
    val searchQuery: String = "",
    val activeFilter: HistoryFilter = HistoryFilter.ALL,
    val pendingPayment: PendingPayment? = null,
    val completedTransaction: TransactionEntity? = null,
    val selectedTransaction: TransactionEntity? = null,
    val isProcessingPayment: Boolean = false,
    val errorMessage: String? = null,
    val infoMessage: String? = null,
    val isUnlockedThisSession: Boolean = false,
    val pendingPaySound: Boolean = false
)

class WalletViewModel(
    private val repository: WalletRepository
) : ViewModel() {

    private val ephemeral = MutableStateFlow(LocalEphemeralState())

    val uiState: StateFlow<WalletUiState> = combine(
        repository.profileFlow,
        repository.transactionsFlow,
        repository.contactsFlow,
        repository.pinRecordFlow,
        repository.preferencesFlow,
        ephemeral
    ) { values ->
        @Suppress("UNCHECKED_CAST")
        val profile = values[0] as UserProfileEntity?
        @Suppress("UNCHECKED_CAST")
        val transactions = values[1] as List<TransactionEntity>
        @Suppress("UNCHECKED_CAST")
        val contacts = values[2] as List<ContactEntity>
        val pinRecord = values[3] as PinRecordEntity?
        val prefs = values[4] as AppPreferences
        val eph = values[5] as LocalEphemeralState

        WalletUiState(
            profile = profile,
            transactions = transactions,
            contacts = contacts,
            pinRecord = pinRecord,
            preferences = prefs,
            searchQuery = eph.searchQuery,
            activeFilter = eph.activeFilter,
            pendingPayment = eph.pendingPayment,
            completedTransaction = eph.completedTransaction,
            selectedTransaction = eph.selectedTransaction,
            isLoading = profile == null,
            isProcessingPayment = eph.isProcessingPayment,
            errorMessage = eph.errorMessage,
            infoMessage = eph.infoMessage,
            isUnlockedThisSession = eph.isUnlockedThisSession,
            pendingPaySound = eph.pendingPaySound
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = WalletUiState()
    )

    private val _pinFeedback = MutableStateFlow<String?>(null)
    val pinFeedback: StateFlow<String?> = _pinFeedback.asStateFlow()

    init {
        viewModelScope.launch { repository.ensureSeeded() }
    }

    fun updateSearchQuery(query: String) = ephemeral.update { it.copy(searchQuery = query) }
    fun setHistoryFilter(filter: HistoryFilter) = ephemeral.update { it.copy(activeFilter = filter) }
    fun selectTransaction(tx: TransactionEntity?) = ephemeral.update { it.copy(selectedTransaction = tx) }
    fun openTransactionResult(tx: TransactionEntity) = ephemeral.update { it.copy(completedTransaction = tx) }
    fun clearMessages() = ephemeral.update { it.copy(errorMessage = null, infoMessage = null) }
    fun clearCompletedTransaction() = ephemeral.update { it.copy(completedTransaction = null) }
    fun consumePaySound() = ephemeral.update { it.copy(pendingPaySound = false) }
    fun stagePendingPayment(payment: PendingPayment) = ephemeral.update { it.copy(pendingPayment = payment, errorMessage = null) }
    fun clearPendingPayment() = ephemeral.update { it.copy(pendingPayment = null) }
    fun showInfo(msg: String) = ephemeral.update { it.copy(infoMessage = msg) }
    fun markUnlocked() = ephemeral.update { it.copy(isUnlockedThisSession = true) }

    fun toggleBalanceVisibility() {
        val next = !uiState.value.preferences.hideBalance
        viewModelScope.launch { repository.setHideBalance(next) }
    }

    fun setAlertsEnabled(enabled: Boolean) = viewModelScope.launch { repository.setAlertsEnabled(enabled) }
    fun setHapticsEnabled(enabled: Boolean) = viewModelScope.launch { repository.setHapticsEnabled(enabled) }
    fun setBiometricEnabled(enabled: Boolean) = viewModelScope.launch {
        repository.setBiometricEnabled(enabled)
        ephemeral.update {
            it.copy(infoMessage = if (enabled) "In-display fingerprint enabled" else "Fingerprint disabled")
        }
    }

    fun setAppLockEnabled(enabled: Boolean) {
        viewModelScope.launch {
            repository.setAppLockEnabled(enabled)
            ephemeral.update {
                it.copy(
                    infoMessage = if (enabled) "In-display fingerprint app lock enabled" else "App lock disabled"
                )
            }
        }
    }

    fun addSimulatedMoney(amountPaise: Long, note: String, onDone: (Boolean) -> Unit = {}) {
        viewModelScope.launch {
            ephemeral.update { it.copy(isProcessingPayment = true, errorMessage = null) }
            repository.addSimulatedMoney(amountPaise, note)
                .onSuccess { tx ->
                    ephemeral.update { it.copy(isProcessingPayment = false, completedTransaction = tx) }
                    onDone(true)
                }
                .onFailure { err ->
                    ephemeral.update { it.copy(isProcessingPayment = false, errorMessage = err.message ?: "Unable to add funds.") }
                    onDone(false)
                }
        }
    }

    fun setSimulatedBalance(newBalancePaise: Long, onDone: (Boolean) -> Unit = {}) {
        viewModelScope.launch {
            repository.setSimulatedBalance(newBalancePaise)
                .onSuccess {
                    ephemeral.update { it.copy(infoMessage = "Test wallet balance updated") }
                    onDone(true)
                }
                .onFailure { err ->
                    ephemeral.update { it.copy(errorMessage = err.message ?: "Invalid balance amount.") }
                    onDone(false)
                }
        }
    }

    fun saveToKeeper(amountPaise: Long, onDone: (Boolean) -> Unit = {}) {
        viewModelScope.launch {
            repository.transferKeeper(amountPaise, isDeposit = true)
                .onSuccess { tx ->
                    ephemeral.update { it.copy(completedTransaction = tx) }
                    onDone(true)
                }
                .onFailure { err ->
                    ephemeral.update { it.copy(errorMessage = err.message ?: "Insufficient wallet balance.") }
                    onDone(false)
                }
        }
    }

    fun withdrawFromKeeper(amountPaise: Long, onDone: (Boolean) -> Unit = {}) {
        viewModelScope.launch {
            repository.transferKeeper(amountPaise, isDeposit = false)
                .onSuccess { tx ->
                    ephemeral.update { it.copy(completedTransaction = tx) }
                    onDone(true)
                }
                .onFailure { err ->
                    ephemeral.update { it.copy(errorMessage = err.message ?: "Insufficient Keeper balance.") }
                    onDone(false)
                }
        }
    }

    fun toggleAutosave() {
        val next = !(uiState.value.profile?.autosaveEnabled ?: false)
        viewModelScope.launch {
            repository.toggleAutosave(next)
            ephemeral.update {
                it.copy(infoMessage = if (next) "Autosave turned active" else "Autosave paused")
            }
        }
    }

    fun updateWeeklyBudget(budgetPaise: Long) {
        viewModelScope.launch {
            repository.updateWeeklyBudget(budgetPaise)
            ephemeral.update { it.copy(infoMessage = "Weekly budget updated") }
        }
    }

    fun claimReward(rewardId: String, bonusCoins: Int) {
        viewModelScope.launch {
            repository.claimReward(rewardId, bonusCoins)
                .onSuccess { ephemeral.update { it.copy(infoMessage = "Claimed +$bonusCoins test coins!") } }
        }
    }

    fun completePendingPayment(onSuccess: () -> Unit, onError: (String) -> Unit) {
        val pending = ephemeral.value.pendingPayment ?: run {
            onError("No payment selected.")
            return
        }
        viewModelScope.launch {
            ephemeral.update { it.copy(isProcessingPayment = true, errorMessage = null) }
            repository.executeSimulatedPayment(
                receiverName = pending.receiverName,
                receiverHandle = pending.receiverHandle,
                amountPaise = pending.amountPaise,
                txType = pending.txType,
                note = pending.note,
                sourceFormat = pending.sourceFormat
            ).onSuccess { tx ->
                ephemeral.update {
                    it.copy(
                        isProcessingPayment = false,
                        pendingPayment = null,
                        completedTransaction = tx,
                        pendingPaySound = true
                    )
                }
                onSuccess()
            }.onFailure { err ->
                val msg = err.message ?: "Payment failed."
                ephemeral.update { it.copy(isProcessingPayment = false, errorMessage = msg) }
                onError(msg)
            }
        }
    }

    fun savePin(pin: String, onComplete: (Boolean, String?) -> Unit) {
        viewModelScope.launch {
            repository.createOrUpdatePin(pin)
                .onSuccess { length ->
                    ephemeral.update {
                        it.copy(infoMessage = "$length-digit Payment PIN saved securely", isUnlockedThisSession = true)
                    }
                    _pinFeedback.value = null
                    onComplete(true, null)
                }
                .onFailure { err ->
                    val msg = err.message ?: "Could not save PIN."
                    _pinFeedback.value = msg
                    onComplete(false, msg)
                }
        }
    }

    fun verifyPin(candidate: String, onResult: (PinVerifyOutcome) -> Unit) {
        viewModelScope.launch {
            val outcome = repository.verifyPin(candidate)
            when (outcome) {
                PinVerifyOutcome.Success -> _pinFeedback.value = null
                is PinVerifyOutcome.WrongPin ->
                    _pinFeedback.value = "Incorrect PIN. ${outcome.attemptsRemaining} attempts remaining."
                is PinVerifyOutcome.LockedOut ->
                    _pinFeedback.value = "Too many attempts. Try again in ${outcome.remainingSeconds}s."
                PinVerifyOutcome.NotConfigured ->
                    _pinFeedback.value = "No PIN configured yet."
            }
            onResult(outcome)
        }
    }

    fun clearPinFeedback() { _pinFeedback.value = null }
    fun removePin() = viewModelScope.launch {
        repository.clearPinAndDisableLock()
        ephemeral.update { it.copy(infoMessage = "Payment PIN removed") }
    }

    fun updateProfile(
        fullName: String,
        email: String,
        phone: String,
        walletHandle: String,
        monthlyLimitPaise: Long,
        onResult: (Boolean, String?) -> Unit
    ) {
        viewModelScope.launch {
            repository.saveProfileEdits(fullName, email, phone, walletHandle, monthlyLimitPaise)
                .onSuccess {
                    ephemeral.update { it.copy(infoMessage = "Profile updated") }
                    onResult(true, null)
                }
                .onFailure { err -> onResult(false, err.message ?: "Failed to update profile") }
        }
    }

    fun updateDisplayName(
        newName: String,
        onResult: (Boolean, String?) -> Unit = { _, _ -> }
    ) {
        viewModelScope.launch {
            repository.updateDisplayName(newName)
                .onSuccess {
                    ephemeral.update { it.copy(infoMessage = "Name updated to ${newName.trim()}") }
                    onResult(true, null)
                }
                .onFailure { err -> onResult(false, err.message ?: "Could not update name") }
        }
    }

    fun signInLocal(fullName: String, email: String, onResult: (Boolean, String?) -> Unit) {
        viewModelScope.launch {
            repository.signInOrCreateLocalProfile(fullName, email)
                .onSuccess {
                    ephemeral.update { it.copy(isUnlockedThisSession = true, infoMessage = "Welcome to FamApp") }
                    onResult(true, null)
                }
                .onFailure { err -> onResult(false, err.message ?: "Could not sign in") }
        }
    }

    fun continueExistingProfile() = viewModelScope.launch {
        repository.resumeExistingSession()
        ephemeral.update { it.copy(isUnlockedThisSession = true) }
    }

    fun logout() = viewModelScope.launch {
        repository.logout()
        ephemeral.update { it.copy(isUnlockedThisSession = false, pendingPayment = null) }
    }

    fun clearTestHistory() = viewModelScope.launch {
        repository.clearHistory()
        ephemeral.update { it.copy(infoMessage = "Transaction history cleared") }
    }

    class Factory(private val repository: WalletRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return WalletViewModel(repository) as T
        }
    }
}
