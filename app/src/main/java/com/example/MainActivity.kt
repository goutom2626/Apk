package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Assessment
import androidx.compose.material.icons.outlined.Dashboard
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.People
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Assessment
import androidx.compose.material.icons.rounded.Dashboard
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.People
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.TransactionType
import com.example.ui.AppTab
import com.example.ui.LedgerViewModel
import com.example.ui.components.AddTransactionSheet
import com.example.ui.screens.DashboardScreen
import com.example.ui.screens.HistoryScreen
import com.example.ui.screens.PeopleScreen
import com.example.ui.screens.PersonDetailScreen
import com.example.ui.screens.ReportsBackupScreen
import com.example.ui.theme.HaolatTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            HaolatTheme {
                HaolatApp()
            }
        }
    }
}

private data class NavTabMeta(
    val tab: AppTab,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
)

private val appNavTabs = listOf(
    NavTabMeta(AppTab.DASHBOARD, Icons.Rounded.Dashboard, Icons.Outlined.Dashboard),
    NavTabMeta(AppTab.PEOPLE, Icons.Rounded.People, Icons.Outlined.People),
    NavTabMeta(AppTab.HISTORY, Icons.Rounded.History, Icons.Outlined.History),
    NavTabMeta(AppTab.REPORTS, Icons.Rounded.Assessment, Icons.Outlined.Assessment)
)

@Composable
fun HaolatApp(
    viewModel: LedgerViewModel = viewModel()
) {
    val context = LocalContext.current
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    val restoreLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            viewModel.prepareRestoreFromUri(context, uri)
        }
    }

    LaunchedEffect(Unit) {
        viewModel.messages.collect { message ->
            snackbarHostState.showSnackbar(message)
        }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useRail = maxWidth >= 600.dp
        val selectedPerson = uiState.selectedPerson

        Row(modifier = Modifier.fillMaxSize()) {
            if (useRail) {
                NavigationRail(
                    containerColor = MaterialTheme.colorScheme.surface,
                    modifier = Modifier
                        .fillMaxHeight()
                        .windowInsetsPadding(WindowInsets.safeDrawing)
                ) {
                    appNavTabs.forEach { meta ->
                        val isSelected = selectedPerson == null && uiState.currentTab == meta.tab
                        NavigationRailItem(
                            selected = isSelected,
                            onClick = { viewModel.selectTab(meta.tab) },
                            icon = {
                                Icon(
                                    imageVector = if (isSelected) meta.selectedIcon else meta.unselectedIcon,
                                    contentDescription = meta.tab.labelBn
                                )
                            },
                            label = { Text(meta.tab.labelBn) },
                            colors = NavigationRailItemDefaults.colors(
                                indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                                selectedIconColor = MaterialTheme.colorScheme.onPrimaryContainer,
                                selectedTextColor = MaterialTheme.colorScheme.primary
                            ),
                            modifier = Modifier.testTag("nav_${meta.tab.name.lowercase()}")
                        )
                    }
                }
            }

            Scaffold(
                modifier = Modifier.weight(1f),
                containerColor = MaterialTheme.colorScheme.background,
                snackbarHost = { SnackbarHost(snackbarHostState) },
                contentWindowInsets = WindowInsets.safeDrawing,
                floatingActionButton = {
                    val showFab = selectedPerson == null && uiState.currentTab != AppTab.REPORTS
                    if (showFab) {
                        ExtendedFloatingActionButton(
                            onClick = { viewModel.openAddEntry(TransactionType.GIVEN) },
                            icon = {
                                Icon(
                                    Icons.Rounded.Add,
                                    contentDescription = stringResource(R.string.cd_add_transaction)
                                )
                            },
                            text = { Text(stringResource(R.string.action_add_entry)) },
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary,
                            modifier = Modifier.testTag("fab_add_transaction")
                        )
                    }
                },
                bottomBar = {
                    if (!useRail && selectedPerson == null) {
                        NavigationBar(
                            containerColor = MaterialTheme.colorScheme.surface,
                            tonalElevation = 2.dp,
                            windowInsets = WindowInsets.navigationBars
                        ) {
                            appNavTabs.forEach { meta ->
                                val isSelected = uiState.currentTab == meta.tab
                                NavigationBarItem(
                                    selected = isSelected,
                                    onClick = { viewModel.selectTab(meta.tab) },
                                    icon = {
                                        Icon(
                                            imageVector = if (isSelected) meta.selectedIcon else meta.unselectedIcon,
                                            contentDescription = meta.tab.labelBn
                                        )
                                    },
                                    label = { Text(meta.tab.labelBn, maxLines = 1) },
                                    colors = NavigationBarItemDefaults.colors(
                                        indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                                        selectedIconColor = MaterialTheme.colorScheme.onPrimaryContainer,
                                        selectedTextColor = MaterialTheme.colorScheme.primary
                                    ),
                                    modifier = Modifier.testTag("nav_${meta.tab.name.lowercase()}")
                                )
                            }
                        }
                    }
                }
            ) { innerPadding ->
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding),
                    contentAlignment = Alignment.TopCenter
                ) {
                    val contentModifier = Modifier
                        .fillMaxSize()
                        .widthIn(max = 720.dp)

                    if (uiState.isLoading) {
                        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                        }
                    } else if (selectedPerson != null) {
                        PersonDetailScreen(
                            person = selectedPerson,
                            transactions = uiState.selectedPersonTransactions,
                            onBack = viewModel::closePersonDetail,
                            onAddTransaction = { type -> viewModel.openAddEntry(type, selectedPerson) },
                            onEditTransaction = viewModel::openEditTransaction,
                            onUpdatePerson = { name, phone, note ->
                                viewModel.updatePersonDetails(selectedPerson.id, name, phone, note)
                            },
                            onDeletePerson = { viewModel.deletePerson(selectedPerson.id) },
                            modifier = contentModifier
                        )
                    } else {
                        AnimatedContent(
                            targetState = uiState.currentTab,
                            transitionSpec = { fadeIn() togetherWith fadeOut() },
                            label = "tab_content"
                        ) { tab ->
                            when (tab) {
                                AppTab.DASHBOARD -> DashboardScreen(
                                    uiState = uiState,
                                    onQuickAdd = { type -> viewModel.openAddEntry(type) },
                                    onReceiveFromPerson = { person ->
                                        viewModel.openAddEntry(TransactionType.RETURNED, person)
                                    },
                                    onOpenPerson = viewModel::openPersonDetail,
                                    onEditTransaction = viewModel::openEditTransaction,
                                    onSeeAllPeople = { viewModel.selectTab(AppTab.PEOPLE) },
                                    onSeeAllHistory = { viewModel.selectTab(AppTab.HISTORY) },
                                    onOpenReports = { viewModel.selectTab(AppTab.REPORTS) },
                                    modifier = contentModifier
                                )
                                AppTab.PEOPLE -> PeopleScreen(
                                    uiState = uiState,
                                    onSearchChange = viewModel::updatePeopleSearch,
                                    onFilterChange = viewModel::updatePeopleFilter,
                                    onPersonClick = viewModel::openPersonDetail,
                                    onReceiveClick = { person ->
                                        viewModel.openAddEntry(TransactionType.RETURNED, person)
                                    },
                                    onAddFirstClick = { viewModel.openAddEntry(TransactionType.GIVEN) },
                                    modifier = contentModifier
                                )
                                AppTab.HISTORY -> HistoryScreen(
                                    uiState = uiState,
                                    onSearchChange = viewModel::updateHistorySearch,
                                    onFilterChange = viewModel::updateHistoryFilter,
                                    onEditTransaction = viewModel::openEditTransaction,
                                    onAddFirstClick = { viewModel.openAddEntry(TransactionType.GIVEN) },
                                    modifier = contentModifier
                                )
                                AppTab.REPORTS -> ReportsBackupScreen(
                                    uiState = uiState,
                                    onExportPdf = { viewModel.exportPdf(context) },
                                    onExportCsv = { viewModel.exportCsv(context) },
                                    onExportBackup = { viewModel.exportJsonBackup(context) },
                                    onRestoreBackupClick = {
                                        restoreLauncher.launch(arrayOf("application/json", "*/*"))
                                    },
                                    onOpenPerson = viewModel::openPersonDetail,
                                    modifier = contentModifier
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    // Add / Edit Entry Bottom Sheet
    uiState.entryFormRequest?.let { request ->
        AddTransactionSheet(
            request = request,
            existingPeople = uiState.allPeople,
            onDismiss = viewModel::dismissEntryForm,
            onSave = viewModel::saveTransaction,
            onDelete = viewModel::deleteTransaction
        )
    }

    // Restore Backup Confirmation Dialog
    if (uiState.pendingRestoreRaw != null) {
        AlertDialog(
            onDismissRequest = viewModel::cancelRestore,
            title = { Text("ব্যাকআপ রিস্টোর করবেন?") },
            text = {
                Text("আপনি কি বর্তমান হিসাবের সাথে নতুন ডেটা যোগ করতে চান, নাকি আগের সব হিসাব মুছে শুধু ব্যাকআপটি বসাতে চান?")
            },
            confirmButton = {
                Button(onClick = { viewModel.confirmRestore(replaceExisting = false) }) {
                    Text("একত্রে যোগ করুন")
                }
            },
            dismissButton = {
                Row {
                    OutlinedButton(onClick = { viewModel.confirmRestore(replaceExisting = true) }) {
                        Text("সম্পূর্ণ প্রতিস্থাপন")
                    }
                    TextButton(onClick = viewModel::cancelRestore) {
                        Text(stringResource(R.string.action_cancel))
                    }
                }
            }
        )
    }
}
