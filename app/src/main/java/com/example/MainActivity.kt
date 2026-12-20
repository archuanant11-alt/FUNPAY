package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.data.local.TransactionEntity
import com.example.ui.components.DemoModeBanner
import com.example.ui.components.FunPayBottomBar
import com.example.ui.components.SimulatedReceiptDialog
import com.example.ui.screens.HistoryScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.OffersScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.ScanQrScreen
import com.example.ui.screens.SendMoneyScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.SplashScreen
import com.example.ui.screens.WalletScreen
import com.example.ui.theme.FunPayTheme
import com.example.ui.viewmodel.FunPayViewModel
import com.example.util.AppStrings
import com.example.util.FunPayQrPayload

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.Transparent.toArgb()),
            navigationBarStyle = SystemBarStyle.dark(Color.Transparent.toArgb())
        )
        setContent {
            val viewModel: FunPayViewModel = viewModel(
                factory = FunPayViewModel.Factory(application)
            )
            FunPayApp(viewModel)
        }
    }
}

@Composable
private fun FunPayApp(viewModel: FunPayViewModel) {
    val wallet by viewModel.wallet.collectAsStateWithLifecycle()
    val transactions by viewModel.transactions.collectAsStateWithLifecycle()
    val txCount by viewModel.transactionCount.collectAsStateWithLifecycle()
    val profile by viewModel.profile.collectAsStateWithLifecycle()
    val settings by viewModel.settings.collectAsStateWithLifecycle()
    val offers by viewModel.offers.collectAsStateWithLifecycle()
    val claimedOfferCount by viewModel.claimedOfferCount.collectAsStateWithLifecycle()
    val isBalanceVisible by viewModel.isBalanceVisible.collectAsStateWithLifecycle()
    val sendDraft by viewModel.sendDraft.collectAsStateWithLifecycle()
    val isReady by viewModel.isReady.collectAsStateWithLifecycle()

    val strings = remember(settings.languageCode) { AppStrings.forCode(settings.languageCode) }
    val navController = rememberNavController()
    val snackbarHostState = remember { SnackbarHostState() }
    var selectedTx by remember { mutableStateOf<TransactionEntity?>(null) }

    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route ?: "splash"

    val showChrome = currentRoute in setOf("home", "history", "scan", "offers", "profile")
    val showBanner = currentRoute != "splash"

    LaunchedEffect(Unit) {
        viewModel.snackbarEvents.collect { msg ->
            snackbarHostState.showSnackbar(msg)
        }
    }

    FunPayTheme(darkTheme = settings.darkMode) {
        Scaffold(
            modifier = Modifier.fillMaxSize(),
            snackbarHost = { SnackbarHost(snackbarHostState) },
            topBar = {
                if (showBanner) {
                    DemoModeBanner(text = strings.demoBanner)
                }
            },
            bottomBar = {
                if (showChrome) {
                    FunPayBottomBar(
                        currentRoute = currentRoute,
                        strings = strings,
                        onSelectTab = { target ->
                            if (currentRoute != target) {
                                navController.navigate(target) {
                                    popUpTo("home") { saveState = true }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            }
                        }
                    )
                }
            }
        ) { innerPadding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                NavHost(
                    navController = navController,
                    startDestination = "splash",
                    enterTransition = { fadeIn() },
                    exitTransition = { fadeOut() },
                    modifier = Modifier.fillMaxSize()
                ) {
                    composable("splash") {
                        SplashScreen(
                            isReady = isReady,
                            onFinished = {
                                navController.navigate("home") {
                                    popUpTo("splash") { inclusive = true }
                                }
                            }
                        )
                    }

                    composable("home") {
                        HomeScreen(
                            wallet = wallet,
                            profile = profile,
                            transactions = transactions,
                            isBalanceVisible = isBalanceVisible,
                            strings = strings,
                            onToggleBalance = viewModel::toggleBalanceVisibility,
                            onOpenWallet = { navController.navigate("wallet") },
                            onOpenSend = { navController.navigate("send") },
                            onOpenQr = {
                                navController.navigate("scan") {
                                    popUpTo("home") { saveState = true }
                                    launchSingleTop = true
                                }
                            },
                            onOpenHistory = {
                                navController.navigate("history") {
                                    popUpTo("home") { saveState = true }
                                    launchSingleTop = true
                                }
                            },
                            onOpenOffers = {
                                navController.navigate("offers") {
                                    popUpTo("home") { saveState = true }
                                    launchSingleTop = true
                                }
                            },
                            onOpenProfile = {
                                navController.navigate("profile") {
                                    popUpTo("home") { saveState = true }
                                    launchSingleTop = true
                                }
                            },
                            onOpenSettings = { navController.navigate("settings") },
                            onQuickAddCredits = { amount -> viewModel.addDemoCredits(amount, "Quick demo top-up") },
                            onResetBalance = viewModel::resetWalletBalance,
                            onSelectTransaction = { selectedTx = it }
                        )
                    }

                    composable("history") {
                        HistoryScreen(
                            transactions = transactions,
                            strings = strings,
                            onSelectTransaction = { selectedTx = it },
                            onClearHistory = viewModel::clearHistory
                        )
                    }

                    composable("scan") {
                        ScanQrScreen(
                            profile = profile,
                            soundEnabled = settings.soundEffectsEnabled,
                            onPayDecodedQr = { payload ->
                                viewModel.prefillSendDraft(payload)
                                navController.navigate("send")
                            },
                            onShowToast = viewModel::emitMessage
                        )
                    }

                    composable("offers") {
                        OffersScreen(
                            offers = offers,
                            strings = strings,
                            onClaimOffer = viewModel::claimOffer
                        )
                    }

                    composable("profile") {
                        ProfileScreen(
                            profile = profile,
                            wallet = wallet,
                            txCount = txCount,
                            claimedOffers = claimedOfferCount,
                            strings = strings,
                            onUpdateProfile = viewModel::updateProfile,
                            onOpenWallet = { navController.navigate("wallet") },
                            onOpenQr = {
                                navController.navigate("scan") {
                                    popUpTo("home") { saveState = true }
                                    launchSingleTop = true
                                }
                            },
                            onOpenSettings = { navController.navigate("settings") }
                        )
                    }

                    composable("wallet") {
                        WalletScreen(
                            wallet = wallet,
                            transactions = transactions,
                            onBack = { navController.popBackStack() },
                            onAddCredits = viewModel::addDemoCredits,
                            onSimulateReceive = viewModel::simulateReceive,
                            onResetBalance = viewModel::resetWalletBalance,
                            onSelectTransaction = { selectedTx = it }
                        )
                    }

                    composable("send") {
                        SendMoneyScreen(
                            wallet = wallet,
                            initialDraft = sendDraft,
                            strings = strings,
                            onConsumeDraft = viewModel::clearSendDraft,
                            onExecuteSend = viewModel::sendDemoMoney,
                            onBack = { navController.popBackStack() }
                        )
                    }

                    composable("settings") {
                        SettingsScreen(
                            settings = settings,
                            strings = strings,
                            onBack = { navController.popBackStack() },
                            onToggleDarkMode = viewModel::updateDarkMode,
                            onSelectLanguage = viewModel::updateLanguage,
                            onToggleSound = viewModel::updateSoundEffects,
                            onToggleNotifications = viewModel::updateNotifications,
                            onResetAllDemoData = viewModel::resetAllDemoData
                        )
                    }
                }
            }
        }

        selectedTx?.let { tx ->
            SimulatedReceiptDialog(
                tx = tx,
                disclaimerText = strings.txDisclaimer,
                onDismiss = { selectedTx = null },
                onRepeatSend = {
                    selectedTx = null
                    viewModel.prefillSendDraft(
                        FunPayQrPayload(
                            name = tx.counterpartyName,
                            handle = tx.counterpartyHandle,
                            amountCents = tx.amountCents,
                            note = tx.message
                        )
                    )
                    navController.navigate("send")
                }
            )
        }
    }
}
