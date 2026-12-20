package com.example.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Handshake
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.PieChart
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.rounded.Handshake
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.PieChart
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.data.auth.AuthUser
import com.example.ui.home.HomeScreen
import com.example.ui.i18n.AppStrings
import com.example.ui.i18n.LocalAppStrings
import com.example.ui.loans.LoansScreen
import com.example.ui.loans.PersonLedgerScreen
import com.example.ui.settings.ManageCategoriesScreen
import com.example.ui.settings.SettingsScreen
import com.example.ui.stats.StatsScreen
import com.example.ui.theme.TakaFlowTheme

const val ROUTE_HOME = "home"
const val ROUTE_STATS = "stats"
const val ROUTE_LOANS = "loans"
const val ROUTE_SETTINGS = "settings"
const val ROUTE_LOAN_DETAIL = "loan_detail/{personId}"
const val ROUTE_MANAGE_CATEGORIES = "manage_categories"

private data class BottomNavDestination(
    val route: String,
    val labelSelector: (AppStrings) -> String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
)

private val TOP_DESTINATIONS = listOf(
    BottomNavDestination(ROUTE_HOME, { it.navHome }, Icons.Rounded.Home, Icons.Outlined.Home),
    BottomNavDestination(ROUTE_STATS, { it.navStats }, Icons.Rounded.PieChart, Icons.Outlined.PieChart),
    BottomNavDestination(ROUTE_LOANS, { it.navLoans }, Icons.Rounded.Handshake, Icons.Outlined.Handshake),
    BottomNavDestination(ROUTE_SETTINGS, { it.navSettings }, Icons.Rounded.Settings, Icons.Outlined.Settings)
)

@Composable
fun TakaFlowApp(
    viewModel: MainViewModel,
    authUser: AuthUser,
    isBiometricAvailable: Boolean,
    onSignOut: () -> Unit,
    onDeleteAccount: suspend (password: String) -> Result<Unit>,
    onPinConfiguredInSession: () -> Unit
) {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route

    val preferences by viewModel.preferences.collectAsStateWithLifecycle()
    val categories by viewModel.allCategories.collectAsStateWithLifecycle()
    val homeUiState by viewModel.homeUiState.collectAsStateWithLifecycle()
    val statsUiState by viewModel.statsUiState.collectAsStateWithLifecycle()
    val loansUiState by viewModel.loansUiState.collectAsStateWithLifecycle()
    val isCloudSynced by viewModel.isCloudSynced.collectAsStateWithLifecycle()
    val isSyncing by viewModel.isSyncing.collectAsStateWithLifecycle()

    val isTopLevel = currentRoute in setOf(ROUTE_HOME, ROUTE_STATS, ROUTE_LOANS, ROUTE_SETTINGS)
    val semantic = TakaFlowTheme.colors
    val strings = LocalAppStrings.current

    val navigateToTopLevel: (String) -> Unit = { route ->
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useNavRail = maxWidth >= 840.dp

        val navHostContent: @Composable (Modifier) -> Unit = { hostModifier ->
            NavHost(
                navController = navController,
                startDestination = ROUTE_HOME,
                modifier = hostModifier
            ) {
                composable(ROUTE_HOME) {
                    HomeScreen(
                        uiState = homeUiState,
                        categories = categories,
                        currencySymbol = preferences.currencySymbol,
                        onPrevMonth = { viewModel.changeHomeMonth(-1) },
                        onNextMonth = { viewModel.changeHomeMonth(1) },
                        onJumpCurrentMonth = viewModel::jumpHomeToCurrentMonth,
                        onSelectTab = viewModel::selectHomeTab,
                        onToggleSearch = viewModel::toggleHomeSearch,
                        onSearchQueryChanged = viewModel::updateHomeSearchQuery,
                        onSaveTransaction = viewModel::saveTransaction,
                        onDeleteTransaction = viewModel::deleteTransaction,
                        onCreateCategory = { cat, onId -> viewModel.saveCategory(cat, onId) }
                    )
                }

                composable(ROUTE_STATS) {
                    StatsScreen(
                        uiState = statsUiState,
                        currencySymbol = preferences.currencySymbol,
                        onSelectTimeframe = viewModel::selectStatsTimeframe,
                        onNavigatePeriod = viewModel::navigateStatsPeriod,
                        onSetCustomRange = viewModel::setStatsCustomRange,
                        onSelectTab = viewModel::selectStatsTab
                    )
                }

                composable(ROUTE_LOANS) {
                    LoansScreen(
                        uiState = loansUiState,
                        currencySymbol = preferences.currencySymbol,
                        onSelectFilter = viewModel::selectLoanFilter,
                        onPersonClick = { personId ->
                            navController.navigate("loan_detail/$personId")
                        },
                        onAddLoanEntry = viewModel::addLoanEntry
                    )
                }

                composable(
                    route = ROUTE_LOAN_DETAIL,
                    arguments = listOf(navArgument("personId") { type = NavType.LongType })
                ) { entry ->
                    val personId = entry.arguments?.getLong("personId") ?: 0L
                    val detailFlow = remember(personId) {
                        viewModel.observePersonLedgerDetail(personId)
                    }
                    val detailState by detailFlow.collectAsStateWithLifecycle(
                        initialValue = PersonLedgerDetailState()
                    )
                    PersonLedgerScreen(
                        detailState = detailState,
                        allPersons = loansUiState.allPersons,
                        currencySymbol = preferences.currencySymbol,
                        onBack = { navController.popBackStack() },
                        onAddEntry = viewModel::addLoanEntry,
                        onRecordRepayment = viewModel::recordRepayment,
                        onMarkSettled = viewModel::markPersonSettled,
                        onDeleteEntry = viewModel::deleteLoanEntry,
                        onDeletePerson = viewModel::deleteLoanPerson
                    )
                }

                composable(ROUTE_SETTINGS) {
                    SettingsScreen(
                        preferences = preferences,
                        authUser = authUser,
                        isCloudSynced = isCloudSynced,
                        isSyncing = isSyncing,
                        isBiometricAvailable = isBiometricAvailable,
                        onSyncNow = viewModel::syncNowManual,
                        onSignOut = onSignOut,
                        onDeleteAccount = onDeleteAccount,
                        onOpenManageCategories = {
                            navController.navigate(ROUTE_MANAGE_CATEGORIES)
                        },
                        onSelectThemeMode = viewModel::setThemeMode,
                        onSelectPresetId = viewModel::setSelectedPresetId,
                        onSelectCustomFlatHex = viewModel::setCustomFlatColorHex,
                        onSelectCurrency = viewModel::setCurrencySymbol,
                        onSelectLanguage = viewModel::setLanguage,
                        onVerifyPin = viewModel::verifyPin,
                        onSavePin = { pin ->
                            viewModel.setPin(pin)
                            onPinConfiguredInSession()
                        },
                        onClearPin = viewModel::clearPin,
                        onSetBiometricEnabled = viewModel::setBiometricEnabled,
                        onRequestSnapshot = { viewModel.getDatabaseSnapshot() },
                        onConfirmRestore = { snapshot, currency, isReplace ->
                            viewModel.restoreBackupSnapshot(snapshot, currency, isReplace)
                        }
                    )
                }

                composable(ROUTE_MANAGE_CATEGORIES) {
                    ManageCategoriesScreen(
                        categories = categories,
                        onBack = { navController.popBackStack() },
                        onSaveCategory = { viewModel.saveCategory(it) },
                        onDeleteCategory = viewModel::deleteCategory
                    )
                }
            }
        }

        if (useNavRail) {
            Row(modifier = Modifier.fillMaxSize()) {
                if (isTopLevel) {
                    NavigationRail(
                        containerColor = semantic.cardSurface,
                        modifier = Modifier.fillMaxHeight()
                    ) {
                        TOP_DESTINATIONS.forEach { dest ->
                            val selected = currentRoute == dest.route
                            val destLabel = dest.labelSelector(strings)
                            NavigationRailItem(
                                selected = selected,
                                onClick = { navigateToTopLevel(dest.route) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                        contentDescription = destLabel
                                    )
                                },
                                label = {
                                    Text(
                                        text = destLabel,
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium
                                    )
                                },
                                colors = NavigationRailItemDefaults.colors(
                                    selectedIconColor = MaterialTheme.colorScheme.primary,
                                    selectedTextColor = MaterialTheme.colorScheme.primary,
                                    indicatorColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.16f),
                                    unselectedIconColor = semantic.mutedText,
                                    unselectedTextColor = semantic.mutedText
                                ),
                                modifier = Modifier.testTag("nav_${dest.route}")
                            )
                        }
                    }
                    VerticalDivider(color = semantic.cardBorder)
                }
                Scaffold(
                    containerColor = MaterialTheme.colorScheme.background,
                    contentWindowInsets = WindowInsets.safeDrawing
                ) { innerPadding ->
                    navHostContent(
                        Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                    )
                }
            }
        } else {
            Scaffold(
                containerColor = MaterialTheme.colorScheme.background,
                bottomBar = {
                    if (isTopLevel) {
                        Box {
                            NavigationBar(
                                containerColor = semantic.cardSurface,
                                tonalElevation = 0.dp
                            ) {
                                TOP_DESTINATIONS.forEach { dest ->
                                    val selected = currentRoute == dest.route
                                    val destLabel = dest.labelSelector(strings)
                                    NavigationBarItem(
                                        selected = selected,
                                        onClick = { navigateToTopLevel(dest.route) },
                                        icon = {
                                            Icon(
                                                imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                                contentDescription = destLabel
                                            )
                                        },
                                        label = {
                                            Text(
                                                text = destLabel,
                                                style = MaterialTheme.typography.labelSmall,
                                                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium
                                            )
                                        },
                                        colors = NavigationBarItemDefaults.colors(
                                            selectedIconColor = MaterialTheme.colorScheme.primary,
                                            selectedTextColor = MaterialTheme.colorScheme.primary,
                                            indicatorColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.16f),
                                            unselectedIconColor = semantic.mutedText,
                                            unselectedTextColor = semantic.mutedText
                                        ),
                                        modifier = Modifier.testTag("nav_${dest.route}")
                                    )
                                }
                            }
                            HorizontalDivider(color = semantic.cardBorder)
                        }
                    }
                }
            ) { innerPadding ->
                navHostContent(
                    Modifier
                        .fillMaxSize()
                        .then(
                            if (isTopLevel) {
                                Modifier
                                    .padding(bottom = innerPadding.calculateBottomPadding())
                                    .statusBarsPadding()
                            } else {
                                Modifier
                            }
                        )
                )
            }
        }
    }
}
