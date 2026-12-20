package com.example

import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.fragment.app.FragmentActivity
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.Crossfade
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.local.ContactEntity
import com.example.data.local.FamAppDatabase
import com.example.data.local.PreferencesManager
import com.example.data.local.TxType
import com.example.data.repository.WalletRepository
import com.example.ui.components.AddMoneySheet
import com.example.ui.components.EditNameSheet
import com.example.ui.components.FamAppBottomNavBar
import com.example.ui.components.MainTab
import com.example.ui.components.MyQrSheet
import com.example.ui.components.QuickBillsSheet
import com.example.ui.components.SendMoneySheet
import com.example.ui.components.TransactionDetailSheet
import com.example.ui.screens.AccountsScreen
import com.example.ui.screens.CheckBalanceSheet
import com.example.ui.screens.HistoryScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.KeeperScreen
import com.example.ui.screens.PayContactsScreen
import com.example.ui.screens.PaymentResultScreen
import com.example.ui.screens.PinScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.QrScannerScreen
import com.example.ui.screens.RechargeCodeScreen
import com.example.ui.screens.RewardsScreen
import com.example.ui.screens.SendAmountScreen
import com.example.ui.screens.SpendsScreen
import com.example.ui.screens.SplashScreen
import com.example.ui.screens.WelcomeScreen
import com.example.ui.theme.CharcoalSurface
import com.example.ui.theme.EmberOrange
import com.example.ui.theme.FamAppTheme
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.PureWhite
import com.example.util.Formatters
import com.example.viewmodel.PinMode
import com.example.viewmodel.WalletViewModel
import kotlinx.coroutines.launch

private sealed interface AppRoute {
    data object Splash : AppRoute
    data object Welcome : AppRoute
    data object Main : AppRoute
    data object QrScanner : AppRoute
    data class PayContacts(val startInSearchMode: Boolean = false) : AppRoute
    data class SendAmount(val receiver: ContactEntity) : AppRoute
    data object RechargeCode : AppRoute
    data object History : AppRoute
    data object Profile : AppRoute
    data class Pin(val mode: PinMode, val returnTo: AppRoute = Main) : AppRoute
}

class MainActivity : FragmentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val db = FamAppDatabase.getInstance(applicationContext)
        val prefs = PreferencesManager(applicationContext)
        val repository = WalletRepository(db.walletDao(), prefs)

        setContent {
            FamAppTheme {
                val vm: WalletViewModel = viewModel(factory = WalletViewModel.Factory(repository))
                FamAppRoot(viewModel = vm)
            }
        }
    }
}

@Composable
private fun FamAppRoot(viewModel: WalletViewModel) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val pinFeedback by viewModel.pinFeedback.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val clipboard = LocalClipboardManager.current
    val scope = rememberCoroutineScope()

    var route by remember { mutableStateOf<AppRoute>(AppRoute.Splash) }
    var activeTab by remember { mutableStateOf(MainTab.HOME) }

    var showCheckBalanceSheet by remember { mutableStateOf(false) }
    var showAddMoneySheet by remember { mutableStateOf(false) }
    var showSendMoneySheet by remember { mutableStateOf(false) }
    var initialSendContact by remember { mutableStateOf<ContactEntity?>(null) }
    var showMyQrSheet by remember { mutableStateOf(false) }
    var showBillsSheet by remember { mutableStateOf(false) }
    var showEditNameSheet by remember { mutableStateOf(false) }

    LaunchedEffect(uiState.errorMessage, uiState.infoMessage) {
        val msg = uiState.errorMessage ?: uiState.infoMessage
        if (msg != null) {
            snackbarHostState.showSnackbar(msg)
            viewModel.clearMessages()
        }
    }

    fun startPinFlowForPayment() {
        val targetMode = if (uiState.hasPinConfigured) PinMode.VERIFY_FOR_PAYMENT else PinMode.CREATE
        route = AppRoute.Pin(mode = targetMode, returnTo = AppRoute.Main)
    }

    fun copyHandle() {
        uiState.profile?.walletHandle?.let { handle ->
            clipboard.setText(AnnotatedString(handle))
            scope.launch { snackbarHostState.showSnackbar("Copied $handle") }
        }
    }

    Scaffold(
        containerColor = ObsidianBg,
        snackbarHost = {
            SnackbarHost(hostState = snackbarHostState) { data ->
                Snackbar(
                    snackbarData = data,
                    containerColor = CharcoalSurface,
                    contentColor = PureWhite,
                    actionColor = EmberOrange,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.padding(12.dp)
                )
            }
        }
    ) { _ ->
        Crossfade(targetState = route, label = "root_route") { current ->
            when (current) {
                AppRoute.Splash -> {
                    SplashScreen(
                        onFinished = {
                            route = when {
                                !uiState.preferences.isLoggedIn -> AppRoute.Welcome
                                uiState.preferences.appLockEnabled && uiState.hasPinConfigured && !uiState.isUnlockedThisSession ->
                                    AppRoute.Pin(PinMode.VERIFY_FOR_UNLOCK, AppRoute.Main)
                                else -> {
                                    activeTab = MainTab.HOME
                                    AppRoute.Main
                                }
                            }
                        }
                    )
                }

                AppRoute.Welcome -> {
                    WelcomeScreen(
                        existingProfile = uiState.profile,
                        onContinueExisting = {
                            viewModel.continueExistingProfile()
                            route = if (uiState.preferences.appLockEnabled && uiState.hasPinConfigured) {
                                AppRoute.Pin(PinMode.VERIFY_FOR_UNLOCK, AppRoute.Main)
                            } else {
                                activeTab = MainTab.HOME
                                AppRoute.Main
                            }
                        },
                        onSignInNew = { name, email, onError ->
                            viewModel.signInLocal(name, email) { ok, err ->
                                if (ok) {
                                    activeTab = MainTab.HOME
                                    route = AppRoute.Main
                                } else {
                                    onError(err ?: "Unable to open wallet.")
                                }
                            }
                        }
                    )
                }

                AppRoute.QrScanner -> {
                    QrScannerScreen(
                        availableBalancePaise = uiState.profile?.balancePaise ?: 0L,
                        onBack = { route = AppRoute.Main },
                        onProceedToPin = { pendingPayment ->
                            viewModel.stagePendingPayment(pendingPayment)
                            startPinFlowForPayment()
                        }
                    )
                }

                is AppRoute.PayContacts -> {
                    PayContactsScreen(
                        uiState = uiState,
                        startInSearchMode = current.startInSearchMode,
                        onBack = { route = AppRoute.Main },
                        onHistoryClick = { route = AppRoute.History },
                        onProfileClick = { route = AppRoute.Profile },
                        onEditNameClick = { showEditNameSheet = true },
                        onSelectContact = { contact ->
                            route = AppRoute.SendAmount(contact)
                        }
                    )
                }

                is AppRoute.SendAmount -> {
                    SendAmountScreen(
                        receiver = current.receiver,
                        availableBalancePaise = uiState.profile?.balancePaise ?: 0L,
                        onBack = { route = AppRoute.PayContacts() },
                        onProceedToPin = { pendingPayment ->
                            viewModel.stagePendingPayment(pendingPayment)
                            startPinFlowForPayment()
                        }
                    )
                }

                AppRoute.RechargeCode -> {
                    RechargeCodeScreen(
                        availableBalancePaise = uiState.profile?.balancePaise ?: 0L,
                        pastCodeTransactions = uiState.transactions.filter {
                            it.sourceFormat == "PLAY_CODE_SIM" ||
                                it.counterpartyHandle.contains("play", ignoreCase = true)
                        },
                        onBack = { route = AppRoute.Main },
                        onCodeCopied = { code ->
                            scope.launch { snackbarHostState.showSnackbar("Copied test code $code") }
                        },
                        onProceedToPin = { pendingPayment ->
                            viewModel.stagePendingPayment(pendingPayment)
                            startPinFlowForPayment()
                        }
                    )
                }

                AppRoute.History -> {
                    HistoryScreen(
                        uiState = uiState,
                        onSearchChange = { viewModel.updateSearchQuery(it) },
                        onFilterChange = { viewModel.setHistoryFilter(it) },
                        onTransactionClick = { viewModel.selectTransaction(it) },
                        onBack = { route = AppRoute.Main }
                    )
                }

                AppRoute.Profile -> {
                    ProfileScreen(
                        uiState = uiState,
                        onCopyHandle = ::copyHandle,
                        onSaveProfile = { name, email, phone, handle, limitPaise, cb ->
                            viewModel.updateProfile(name, email, phone, handle, limitPaise, cb)
                        },
                        onSetupOrChangePin = {
                            val mode = if (uiState.hasPinConfigured) PinMode.CHANGE_PIN else PinMode.CREATE
                            route = AppRoute.Pin(mode, AppRoute.Profile)
                        },
                        onRemovePin = { viewModel.removePin() },
                        onToggleAppLock = { viewModel.setAppLockEnabled(it) },
                        onToggleBiometric = { viewModel.setBiometricEnabled(it) },
                        onToggleHideBalance = { viewModel.toggleBalanceVisibility() },
                        onToggleAlerts = { viewModel.setAlertsEnabled(it) },
                        onToggleHaptics = { viewModel.setHapticsEnabled(it) },
                        onClearHistory = { viewModel.clearTestHistory() },
                        onLogout = {
                            viewModel.logout()
                            route = AppRoute.Welcome
                        },
                        onBack = { route = AppRoute.Main }
                    )
                }

                is AppRoute.Pin -> {
                    PinScreen(
                        mode = current.mode,
                        configuredPinLength = uiState.configuredPinLength,
                        pendingPayment = uiState.pendingPayment,
                        hapticsEnabled = uiState.preferences.hapticsEnabled,
                        biometricEnabled = uiState.preferences.biometricEnabled,
                        isProcessing = uiState.isProcessingPayment,
                        externalFeedback = pinFeedback,
                        onClearFeedback = { viewModel.clearPinFeedback() },
                        onSavePin = { pin, done ->
                            viewModel.savePin(pin) { ok, err ->
                                done(ok, err)
                                if (ok) {
                                    if (uiState.pendingPayment != null && current.mode == PinMode.CREATE) {
                                        viewModel.completePendingPayment(
                                            onSuccess = { route = AppRoute.Main },
                                            onError = { route = AppRoute.Main }
                                        )
                                    } else {
                                        route = current.returnTo
                                    }
                                }
                            }
                        },
                        onVerifyPin = { candidate, onOutcome ->
                            viewModel.verifyPin(candidate, onOutcome)
                        },
                        onSwitchToChangePin = {
                            route = AppRoute.Pin(PinMode.CHANGE_PIN, current.returnTo)
                        },
                        onPaymentAuthorized = {
                            viewModel.completePendingPayment(
                                onSuccess = {
                                    activeTab = MainTab.HOME
                                    route = AppRoute.Main
                                },
                                onError = { route = AppRoute.Main }
                            )
                        },
                        onUnlockAuthorized = {
                            viewModel.markUnlocked()
                            route = AppRoute.Main
                        },
                        onBack = {
                            if (current.mode == PinMode.VERIFY_FOR_PAYMENT) {
                                viewModel.clearPendingPayment()
                            }
                            route = current.returnTo
                        }
                    )
                }

                AppRoute.Main -> {
                    Scaffold(
                        containerColor = ObsidianBg,
                        bottomBar = {
                            FamAppBottomNavBar(
                                selectedTab = activeTab,
                                onSelectTab = { activeTab = it }
                            )
                        }
                    ) { innerPadding ->
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(ObsidianBg)
                                .padding(bottom = innerPadding.calculateBottomPadding())
                        ) {
                            when (activeTab) {
                                MainTab.ACCOUNTS -> {
                                    AccountsScreen(
                                        uiState = uiState,
                                        onToggleVisibility = { viewModel.toggleBalanceVisibility() },
                                        onAddMoneyClick = { showCheckBalanceSheet = true },
                                        onCopyHandle = ::copyHandle,
                                        onEditProfileClick = { route = AppRoute.Profile },
                                        onMonthlyRewindClick = { activeTab = MainTab.SPENDS },
                                        onViewHistoryClick = { route = AppRoute.History },
                                        onManageContactsClick = { route = AppRoute.PayContacts() },
                                        onManagePinClick = {
                                            val mode = if (uiState.hasPinConfigured) PinMode.CHANGE_PIN else PinMode.CREATE
                                            route = AppRoute.Pin(mode, AppRoute.Main)
                                        },
                                        onToggleAlerts = { viewModel.setAlertsEnabled(it) }
                                    )
                                }

                                MainTab.SPENDS -> {
                                    SpendsScreen(
                                        uiState = uiState,
                                        onToggleVisibility = { viewModel.toggleBalanceVisibility() },
                                        onUpdateWeeklyBudget = { viewModel.updateWeeklyBudget(it) },
                                        onSeeAllHistory = { route = AppRoute.History },
                                        onTransactionClick = { viewModel.selectTransaction(it) }
                                    )
                                }

                                MainTab.HOME -> {
                                    HomeScreen(
                                        uiState = uiState,
                                        onProfileClick = { route = AppRoute.Profile },
                                        onPaySearchClick = { route = AppRoute.PayContacts(startInSearchMode = true) },
                                        onSendIconClick = { route = AppRoute.PayContacts(startInSearchMode = false) },
                                        onScanQrClick = { route = AppRoute.QrScanner },
                                        onYourQrClick = { showMyQrSheet = true },
                                        onCheckBalanceClick = { showCheckBalanceSheet = true },
                                        onHistoryClick = { route = AppRoute.History },
                                        onBillsClick = { showBillsSheet = true },
                                        onStudioClick = { route = AppRoute.Profile },
                                        onGiftCardClick = { route = AppRoute.RechargeCode },
                                        onOpenKeeperClick = { activeTab = MainTab.KEEPER },
                                        onCopyHandleClick = ::copyHandle,
                                        onEditNameClick = { showEditNameSheet = true },
                                        onOpenRewardsClick = { activeTab = MainTab.REWARDS }
                                    )
                                }

                                MainTab.REWARDS -> {
                                    RewardsScreen(
                                        uiState = uiState,
                                        onClaimReward = { id, coins -> viewModel.claimReward(id, coins) },
                                        onScanQrClick = { route = AppRoute.QrScanner },
                                        onOpenRechargeCode = { route = AppRoute.RechargeCode }
                                    )
                                }

                                MainTab.KEEPER -> {
                                    KeeperScreen(
                                        uiState = uiState,
                                        onProfileClick = { route = AppRoute.Profile },
                                        onHistoryClick = { route = AppRoute.History },
                                        onSaveToKeeper = { viewModel.saveToKeeper(it) },
                                        onWithdrawFromKeeper = { viewModel.withdrawFromKeeper(it) },
                                        onToggleAutosave = { viewModel.toggleAutosave() }
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // Check Balance Bottom Sheet (matching Screenshot_20261219-212947_055bf99e.png)
    if (showCheckBalanceSheet && uiState.profile != null) {
        CheckBalanceSheet(
            balancePaise = uiState.profile!!.balancePaise,
            onDismiss = { showCheckBalanceSheet = false },
            onAddAmount = { paise ->
                viewModel.addSimulatedMoney(paise, "Added via Check Balance") { ok ->
                    if (ok) showCheckBalanceSheet = false
                }
            },
            onEditBalance = { paise ->
                viewModel.setSimulatedBalance(paise) { ok ->
                    if (ok) showCheckBalanceSheet = false
                }
            },
            onLinkSourceClick = {
                showCheckBalanceSheet = false
                viewModel.showInfo("Real bank & UPI linking is disabled in this local test wallet.")
            }
        )
    }

    if (showAddMoneySheet) {
        AddMoneySheet(
            isProcessing = uiState.isProcessingPayment,
            onDismiss = { showAddMoneySheet = false },
            onConfirmAdd = { amountPaise, note ->
                viewModel.addSimulatedMoney(amountPaise, note) { ok ->
                    if (ok) showAddMoneySheet = false
                }
            }
        )
    }

    if (showSendMoneySheet) {
        SendMoneySheet(
            contacts = uiState.contacts,
            availableBalancePaise = uiState.profile?.balancePaise ?: 0L,
            initialReceiver = initialSendContact,
            onDismiss = { showSendMoneySheet = false; initialSendContact = null },
            onProceed = { payment ->
                showSendMoneySheet = false
                initialSendContact = null
                viewModel.stagePendingPayment(payment)
                startPinFlowForPayment()
            }
        )
    }

    if (showMyQrSheet && uiState.profile != null) {
        MyQrSheet(
            fullName = uiState.profile!!.fullName,
            walletHandle = uiState.profile!!.walletHandle,
            onDismiss = { showMyQrSheet = false },
            onCopied = {
                scope.launch { snackbarHostState.showSnackbar("Wallet handle copied") }
            }
        )
    }

    if (showBillsSheet) {
        QuickBillsSheet(
            onDismiss = { showBillsSheet = false },
            onSelectBill = { payment ->
                showBillsSheet = false
                viewModel.stagePendingPayment(payment)
                startPinFlowForPayment()
            }
        )
    }

    if (showEditNameSheet && uiState.profile != null) {
        EditNameSheet(
            currentName = uiState.profile!!.fullName,
            onDismiss = { showEditNameSheet = false },
            onSave = { newName, done ->
                viewModel.updateDisplayName(newName, done)
            }
        )
    }

    uiState.selectedTransaction?.let { tx ->
        TransactionDetailSheet(
            transaction = tx,
            onDismiss = { viewModel.selectTransaction(null) }
        )
    }

    AnimatedVisibility(
        visible = uiState.completedTransaction != null,
        enter = fadeIn() + slideInVertically(initialOffsetY = { it / 6 }),
        exit = fadeOut() + slideOutVertically(targetOffsetY = { it / 6 })
    ) {
        uiState.completedTransaction?.let { tx ->
            PaymentResultScreen(
                transaction = tx,
                availableBalancePaise = uiState.profile?.balancePaise ?: 0L,
                onDismiss = { viewModel.clearCompletedTransaction() },
                onPayAgain = {
                    viewModel.clearCompletedTransaction()
                    route = AppRoute.SendAmount(
                        ContactEntity(
                            handle = tx.counterpartyHandle,
                            name = tx.counterpartyName,
                            subtitle = "Recent payee",
                            initials = Formatters.initialsFor(tx.counterpartyName),
                            isMerchant = tx.type == TxType.QR_PAY.name
                        )
                    )
                },
                onExploreRewards = {
                    viewModel.clearCompletedTransaction()
                    activeTab = MainTab.REWARDS
                    route = AppRoute.Main
                },
                onExploreTips = {
                    viewModel.clearCompletedTransaction()
                    activeTab = MainTab.SPENDS
                    route = AppRoute.Main
                }
            )
        }
    }
}
