package com.example

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.CloudUpload
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LibraryBooks
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.outlined.AdminPanelSettings
import androidx.compose.material.icons.outlined.CloudUpload
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.LibraryBooks
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.data.ResourceEntity
import com.example.ui.MsomajiViewModel
import com.example.ui.screens.AccountScreen
import com.example.ui.screens.AdminDashboardScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.LibraryScreen
import com.example.ui.screens.PdfPreviewScreen
import com.example.ui.screens.UploadScreen
import com.example.ui.theme.MsomajiBlue
import com.example.ui.theme.MsomajiTheme

object MsomajiRoutes {
    const val HOME = "home"
    const val LIBRARY = "library"
    const val UPLOAD = "upload"
    const val ADMIN = "admin"
    const val ACCOUNT = "account"
    const val PREVIEW = "preview/{resourceId}"

    fun preview(resourceId: Long) = "preview/$resourceId"
}

private data class NavDestinationItem(
    val route: String,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MsomajiTheme {
                MsomajiApp()
            }
        }
    }
}

@Composable
fun MsomajiApp(
    viewModel: MsomajiViewModel = viewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val navController = rememberNavController()
    val snackbarHostState = remember { SnackbarHostState() }
    val context = LocalContext.current

    var pendingDownloadResource by remember { mutableStateOf<ResourceEntity?>(null) }

    val savePdfLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/pdf")
    ) { destUri ->
        val res = pendingDownloadResource
        pendingDownloadResource = null
        if (res != null && destUri != null) {
            viewModel.recordDownloadAndExport(res, destUri)
        }
    }

    val triggerDownload: (ResourceEntity) -> Unit = { res ->
        pendingDownloadResource = res
        savePdfLauncher.launch(res.fileName)
    }

    val triggerOpenExternal: (ResourceEntity) -> Unit = { res ->
        viewModel.recordDownloadAndExport(res, null)
        val shareUri = viewModel.repository.pdfManager.getShareUri(res.filePath)
        if (shareUri != null) {
            val intent = Intent(Intent.ACTION_VIEW).apply {
                setDataAndType(shareUri, "application/pdf")
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            val chooser = Intent.createChooser(intent, "Open ${res.title}")
            runCatching { context.startActivity(chooser) }
        }
    }

    LaunchedEffect(state.bannerMessage, state.errorMessage) {
        val msg = state.errorMessage ?: state.bannerMessage
        if (msg != null) {
            snackbarHostState.showSnackbar(msg)
            viewModel.clearMessages()
        }
    }

    val navItems = remember {
        listOf(
            NavDestinationItem(MsomajiRoutes.HOME, "Home", Icons.Filled.Home, Icons.Outlined.Home),
            NavDestinationItem(MsomajiRoutes.LIBRARY, "Library", Icons.Filled.LibraryBooks, Icons.Outlined.LibraryBooks),
            NavDestinationItem(MsomajiRoutes.UPLOAD, "Upload", Icons.Filled.CloudUpload, Icons.Outlined.CloudUpload),
            NavDestinationItem(MsomajiRoutes.ADMIN, "Admin", Icons.Filled.AdminPanelSettings, Icons.Outlined.AdminPanelSettings),
            NavDestinationItem(MsomajiRoutes.ACCOUNT, "Account", Icons.Filled.Person, Icons.Outlined.Person)
        )
    }

    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route
    val showNavigationChrome = currentRoute != MsomajiRoutes.PREVIEW

    val navigateTab: (String) -> Unit = { route ->
        navController.navigate(route) {
            popUpTo(MsomajiRoutes.HOME) { saveState = true }
            launchSingleTop = true
            restoreState = true
        }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useRail = maxWidth >= 600.dp

        Scaffold(
            contentWindowInsets = WindowInsets.safeDrawing,
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            bottomBar = {
                if (showNavigationChrome && !useRail) {
                    NavigationBar(containerColor = MaterialTheme.colorScheme.surface) {
                        navItems.forEach { item ->
                            val selected = currentRoute == item.route
                            NavigationBarItem(
                                selected = selected,
                                onClick = { navigateTab(item.route) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                        contentDescription = item.label
                                    )
                                },
                                label = { Text(item.label, maxLines = 1) },
                                modifier = Modifier.testTag("nav_${item.route}")
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            if (!state.isReady) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = MsomajiBlue)
                }
            } else {
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                ) {
                    if (showNavigationChrome && useRail) {
                        NavigationRail(containerColor = MaterialTheme.colorScheme.surface) {
                            navItems.forEach { item ->
                                val selected = currentRoute == item.route
                                NavigationRailItem(
                                    selected = selected,
                                    onClick = { navigateTab(item.route) },
                                    icon = {
                                        Icon(
                                            imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                            contentDescription = item.label
                                        )
                                    },
                                    label = { Text(item.label) },
                                    modifier = Modifier.testTag("rail_${item.route}")
                                )
                            }
                        }
                    }

                    NavHost(
                        navController = navController,
                        startDestination = MsomajiRoutes.HOME,
                        modifier = Modifier.weight(1f)
                    ) {
                        composable(MsomajiRoutes.HOME) {
                            HomeScreen(
                                state = state,
                                onOpenSearch = { navigateTab(MsomajiRoutes.LIBRARY) },
                                onSelectLevel = { level ->
                                    viewModel.selectLevel(level)
                                    navigateTab(MsomajiRoutes.LIBRARY)
                                },
                                onSelectType = { type ->
                                    viewModel.selectType(type)
                                    navigateTab(MsomajiRoutes.LIBRARY)
                                },
                                onOpenUpload = { navigateTab(MsomajiRoutes.UPLOAD) },
                                onPreviewResource = { res ->
                                    navController.navigate(MsomajiRoutes.preview(res.id))
                                },
                                onDownloadResource = triggerDownload,
                                onViewAllResources = {
                                    viewModel.clearFilters()
                                    navigateTab(MsomajiRoutes.LIBRARY)
                                }
                            )
                        }

                        composable(MsomajiRoutes.LIBRARY) {
                            LibraryScreen(
                                state = state,
                                onQueryChange = viewModel::setSearchQuery,
                                onSelectLevel = viewModel::selectLevel,
                                onSelectType = viewModel::selectType,
                                onSelectSubject = viewModel::selectSubject,
                                onSelectClassGrade = viewModel::selectClassGrade,
                                onSelectSort = viewModel::selectSort,
                                onClearFilters = viewModel::clearFilters,
                                onPreviewResource = { res ->
                                    navController.navigate(MsomajiRoutes.preview(res.id))
                                },
                                onDownloadResource = triggerDownload
                            )
                        }

                        composable(MsomajiRoutes.UPLOAD) {
                            UploadScreen(
                                state = state,
                                onOpenAccount = { navigateTab(MsomajiRoutes.ACCOUNT) },
                                onSubmitUpload = { uri, title, desc, type, level, subject, cls ->
                                    viewModel.uploadResource(uri, title, desc, type, level, subject, cls) { newId ->
                                        navController.navigate(MsomajiRoutes.preview(newId))
                                    }
                                }
                            )
                        }

                        composable(MsomajiRoutes.ADMIN) {
                            AdminDashboardScreen(
                                state = state,
                                onOpenAccount = { navigateTab(MsomajiRoutes.ACCOUNT) },
                                onOpenUpload = { navigateTab(MsomajiRoutes.UPLOAD) },
                                onPreviewResource = { res ->
                                    navController.navigate(MsomajiRoutes.preview(res.id))
                                },
                                onUpdateResource = viewModel::updateResource,
                                onDeleteResource = viewModel::deleteResource,
                                onToggleUserActive = viewModel::toggleUserActive,
                                onChangeUserRole = viewModel::changeUserRole,
                                onDeleteUser = viewModel::deleteUser,
                                onAddCategory = viewModel::addCategory,
                                onUpdateCategory = viewModel::updateCategory,
                                onDeleteCategory = viewModel::deleteCategory
                            )
                        }

                        composable(MsomajiRoutes.ACCOUNT) {
                            AccountScreen(
                                state = state,
                                onLogin = viewModel::login,
                                onRegister = viewModel::register,
                                onLogout = viewModel::logout,
                                onOpenAdminDashboard = { navigateTab(MsomajiRoutes.ADMIN) },
                                onTestPhpServer = viewModel::saveAndTestPhpServer
                            )
                        }

                        composable(
                            route = MsomajiRoutes.PREVIEW,
                            arguments = listOf(navArgument("resourceId") { type = NavType.LongType })
                        ) { entry ->
                            val resourceId = entry.arguments?.getLong("resourceId") ?: -1L
                            val resource = state.allResources.find { it.id == resourceId }
                            PdfPreviewScreen(
                                resource = resource,
                                renderPage = { path, pageIdx -> viewModel.renderPdfPage(path, pageIdx) },
                                onBack = { navController.popBackStack() },
                                onDownloadClick = triggerDownload,
                                onOpenExternalClick = triggerOpenExternal
                            )
                        }
                    }
                }
            }
        }
    }
}
