package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AddCircleOutline
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.PersonOutline
import androidx.compose.material.icons.rounded.AddCircle
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Menu
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Recycling
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.MainTab
import com.example.ui.SapuViewModel
import com.example.ui.components.EditProfileDialog
import com.example.ui.components.SapuDrawerContent
import com.example.ui.screens.ComplaintFormScreen
import com.example.ui.screens.HistoryScreen
import com.example.ui.screens.HomeDashboardScreen
import com.example.ui.screens.LoginSlideScreen
import com.example.ui.screens.ReportDetailScreen
import com.example.ui.screens.SettingsAccountScreen
import com.example.ui.theme.EmeraldDeep
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.MintHighlight
import com.example.ui.theme.SapuNagekeoTheme
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val app = application as SapuApplication
        val factory = SapuViewModel.Factory(
            preferences = app.container.preferences,
            repository = app.container.reportRepository
        )
        setContent {
            SapuNagekeoTheme {
                val viewModel: SapuViewModel = viewModel(factory = factory)
                SapuAppRoot(viewModel = viewModel)
            }
        }
    }
}

private data class NavTabItem(
    val tab: MainTab,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
)

private val navItems = listOf(
    NavTabItem(MainTab.HOME, "Beranda", Icons.Rounded.Home, Icons.Outlined.Home),
    NavTabItem(MainTab.REPORT, "Lapor", Icons.Rounded.AddCircle, Icons.Outlined.AddCircleOutline),
    NavTabItem(MainTab.HISTORY, "Riwayat", Icons.Rounded.History, Icons.Outlined.History),
    NavTabItem(MainTab.SETTINGS, "Akun", Icons.Rounded.Person, Icons.Outlined.PersonOutline)
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SapuAppRoot(viewModel: SapuViewModel) {
    val profile by viewModel.userProfile.collectAsStateWithLifecycle()
    val reports by viewModel.reports.collectAsStateWithLifecycle()
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val scope = rememberCoroutineScope()

    LaunchedEffect(uiState.toastMessage) {
        val msg = uiState.toastMessage
        if (!msg.isNullOrBlank()) {
            snackbarHostState.showSnackbar(msg)
            viewModel.clearToast()
        }
    }

    // Full-screen sliding login or slide gallery preview (with smooth wind-blown leaves!)
    if (!profile.isLoggedIn || uiState.showSlideGalleryFromHome) {
        if (uiState.showSlideGalleryFromHome) {
            BackHandler { viewModel.openSlidePreview(false) }
        }
        LoginSlideScreen(
            existingProfile = profile,
            isPreviewOnly = uiState.showSlideGalleryFromHome,
            onClosePreview = { viewModel.openSlidePreview(false) },
            onSlidePreferenceChanged = { autoMode, idx ->
                viewModel.updateSlidePreference(autoMode, idx)
            },
            onLoginSubmit = { fullName, phone, kelurahan, addressDetail, nikOptional, tier ->
                viewModel.loginAsCitizen(fullName, phone, kelurahan, addressDetail, nikOptional, tier)
            }
        )
        return
    }

    // Close drawer first on system back
    if (drawerState.isOpen) {
        BackHandler { scope.launch { drawerState.close() } }
    } else if (uiState.currentTab != MainTab.HOME && uiState.selectedReportDetail == null) {
        BackHandler { viewModel.selectTab(MainTab.HOME) }
    }

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            SapuDrawerContent(
                profile = profile,
                currentTab = uiState.currentTab,
                reportCount = reports.size,
                onSelectTab = { tab ->
                    scope.launch { drawerState.close() }
                    viewModel.selectTab(tab)
                },
                onOpenEditProfile = {
                    scope.launch { drawerState.close() }
                    viewModel.openEditProfile(true)
                },
                onOpenSlideGallery = {
                    scope.launch { drawerState.close() }
                    viewModel.openSlidePreview(true)
                },
                onLogout = {
                    scope.launch { drawerState.close() }
                    viewModel.logout()
                }
            )
        }
    ) {
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val isWideScreen = maxWidth >= 700.dp

            Scaffold(
                modifier = Modifier.fillMaxSize(),
                contentWindowInsets = WindowInsets.safeDrawing,
                containerColor = MaterialTheme.colorScheme.background,
                snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
                topBar = {
                    if (uiState.selectedReportDetail == null && uiState.currentTab != MainTab.HOME) {
                        val title = when (uiState.currentTab) {
                            MainTab.REPORT -> "Buat Pengaduan"
                            MainTab.HISTORY -> "Riwayat Pengaduan"
                            MainTab.SETTINGS -> "Profil & Pengaturan"
                            MainTab.HOME -> "LaporBersih Nagekeo"
                        }
                        CenterAlignedTopAppBar(
                            navigationIcon = {
                                IconButton(
                                    onClick = { scope.launch { drawerState.open() } },
                                    modifier = Modifier.testTag("topbar_open_drawer_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Menu,
                                        contentDescription = "Buka panel samping",
                                        tint = Color.White
                                    )
                                }
                            },
                            title = {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Box(
                                        modifier = Modifier
                                            .size(26.dp)
                                            .clip(CircleShape)
                                            .background(MintHighlight),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Recycling,
                                            contentDescription = null,
                                            tint = EmeraldDeep,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = title,
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            },
                            actions = {
                                IconButton(
                                    onClick = { viewModel.openEditProfile(true) },
                                    modifier = Modifier.testTag("topbar_edit_profile_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Edit,
                                        contentDescription = "Edit profil pengadu",
                                        tint = Color.White
                                    )
                                }
                            },
                            colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                                containerColor = EmeraldPrimary,
                                titleContentColor = Color.White
                            )
                        )
                    }
                },
                bottomBar = {
                    if (!isWideScreen && uiState.selectedReportDetail == null) {
                        NavigationBar(
                            containerColor = MaterialTheme.colorScheme.surface,
                            tonalElevation = 6.dp
                        ) {
                            navItems.forEach { item ->
                                val selected = uiState.currentTab == item.tab
                                NavigationBarItem(
                                    selected = selected,
                                    onClick = { viewModel.selectTab(item.tab) },
                                    icon = {
                                        Icon(
                                            imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                            contentDescription = item.label
                                        )
                                    },
                                    label = {
                                        Text(
                                            text = item.label,
                                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                        )
                                    },
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = EmeraldPrimary,
                                        selectedTextColor = EmeraldPrimary,
                                        indicatorColor = MaterialTheme.colorScheme.primaryContainer
                                    ),
                                    modifier = Modifier.testTag("nav_${item.tab.name.lowercase()}")
                                )
                            }
                        }
                    }
                }
            ) { innerPadding ->
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                ) {
                    if (isWideScreen && uiState.selectedReportDetail == null) {
                        NavigationRail(containerColor = MaterialTheme.colorScheme.surface) {
                            navItems.forEach { item ->
                                val selected = uiState.currentTab == item.tab
                                NavigationRailItem(
                                    selected = selected,
                                    onClick = { viewModel.selectTab(item.tab) },
                                    icon = {
                                        Icon(
                                            imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                            contentDescription = item.label
                                        )
                                    },
                                    label = { Text(item.label) }
                                )
                            }
                        }
                    }

                    Box(modifier = Modifier.weight(1f).fillMaxSize()) {
                        val detail = uiState.selectedReportDetail
                        if (detail != null) {
                            val liveDetail = reports.firstOrNull { it.localId == detail.localId } ?: detail
                            ReportDetailScreen(
                                report = liveDetail,
                                onBack = { viewModel.closeReportDetail() },
                                onRetry = { viewModel.retryReport(liveDetail) },
                                onDelete = { viewModel.deleteReport(liveDetail.localId) }
                            )
                        } else {
                            AnimatedContent(
                                targetState = uiState.currentTab,
                                transitionSpec = { fadeIn() togetherWith fadeOut() },
                                label = "tab_content"
                            ) { tab ->
                                when (tab) {
                                    MainTab.HOME -> HomeDashboardScreen(
                                        profile = profile,
                                        reports = reports,
                                        onSwitchTier = { viewModel.switchTier(it) },
                                        onCreateReportClick = { viewModel.selectTab(MainTab.REPORT) },
                                        onOpenHistoryClick = { viewModel.selectTab(MainTab.HISTORY) },
                                        onOpenReportDetail = { viewModel.openReportDetail(it) },
                                        onOpenSlideGallery = { viewModel.openSlidePreview(true) },
                                        onOpenDrawer = { scope.launch { drawerState.open() } },
                                        onEditProfile = { viewModel.openEditProfile(true) }
                                    )
                                    MainTab.REPORT -> ComplaintFormScreen(
                                        profile = profile,
                                        formState = uiState.formState,
                                        onJenisChanged = { viewModel.updateJenisSampah(it) },
                                        onKelurahanChanged = { viewModel.updateKelurahan(it) },
                                        onAlamatChanged = { viewModel.updateAlamatDetail(it) },
                                        onDeskripsiChanged = { viewModel.updateDeskripsi(it) },
                                        onCoordinatesUpdated = { lat, lng, hint ->
                                            viewModel.updateCoordinates(lat, lng, hint)
                                        },
                                        onFetchingLocationChanged = { viewModel.setFetchingLocation(it) },
                                        onPhotoSelected = { viewModel.attachPhotoFromUri(it) },
                                        onRemovePhoto = { viewModel.removePhoto() },
                                        onSubmitClick = { viewModel.submitComplaint() },
                                        onShowMessage = { msg -> viewModel.showNotice(msg) }
                                    )
                                    MainTab.HISTORY -> HistoryScreen(
                                        reports = reports,
                                        filterTier = uiState.historyFilterTier,
                                        onFilterChanged = { viewModel.setHistoryFilter(it) },
                                        onSelectReport = { viewModel.openReportDetail(it) },
                                        onRetryReport = { viewModel.retryReport(it) }
                                    )
                                    MainTab.SETTINGS -> SettingsAccountScreen(
                                        profile = profile,
                                        onSaveProfile = { name, phone, kel, alamat, nik, tier ->
                                            viewModel.saveProfileDetails(name, phone, kel, alamat, nik, tier)
                                        },
                                        onToggleAutoSlide = { auto ->
                                            viewModel.updateSlidePreference(auto, profile.lastSlideIndex)
                                        },
                                        onOpenSlideGallery = { viewModel.openSlidePreview(true) },
                                        onLogout = { viewModel.logout() }
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // Global editable profile dialog accessible from Drawer, Home, or Top Bar
    if (uiState.showEditProfileDialog) {
        EditProfileDialog(
            profile = profile,
            onDismiss = { viewModel.openEditProfile(false) },
            onSave = { name, phone, kel, alamat, nik, tier ->
                viewModel.saveProfileDetails(name, phone, kel, alamat, nik, tier)
            }
        )
    }
}
