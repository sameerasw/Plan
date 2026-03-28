package com.sameerasw.plan

import android.animation.ObjectAnimator
import android.os.Build
import android.os.Bundle
import android.view.animation.AnticipateInterpolator
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import androidx.core.animation.doOnEnd
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.core.view.WindowCompat
import com.sameerasw.plan.data.local.PlanDatabase
import com.sameerasw.plan.data.repository.TaskRepository
import com.sameerasw.plan.ui.components.DynamicCarouselToolbar
import com.sameerasw.plan.ui.modifiers.BlurDirection
import com.sameerasw.plan.ui.modifiers.progressiveBlur
import com.sameerasw.plan.ui.screens.PlanScreen
import com.sameerasw.plan.ui.screens.PlanSettingsScreen
import com.sameerasw.plan.ui.theme.PlanTheme
import com.sameerasw.plan.utils.HapticUtil
import kotlinx.coroutines.launch
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import com.sameerasw.plan.ui.screens.TaskListScreen

@OptIn(ExperimentalMaterial3ExpressiveApi::class, ExperimentalMaterial3Api::class)
class MainActivity : AppCompatActivity() {
    private var isAppReady = true

    override fun onCreate(savedInstanceState: Bundle?) {
        val splashScreen = installSplashScreen()
        WindowCompat.setDecorFitsSystemWindows(window, false)
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            window.isNavigationBarContrastEnforced = false
        }

        splashScreen.setKeepOnScreenCondition { !isAppReady }

        splashScreen.setOnExitAnimationListener { splashScreenViewProvider ->
            val splashScreenView = splashScreenViewProvider.view
            val splashIcon = try { splashScreenViewProvider.iconView } catch (e: Exception) { null }

            val fadeOut = ObjectAnimator.ofFloat(splashScreenView, "alpha", 1f, 0f).apply {
                interpolator = AnticipateInterpolator()
                duration = 750
            }
            fadeOut.doOnEnd {
                splashScreenViewProvider.remove()
                enableEdgeToEdge()
            }

            if (splashIcon != null) {
                val scaleUpX = ObjectAnimator.ofFloat(splashIcon, "scaleX", 1f, 0.5f).apply {
                    interpolator = AnticipateInterpolator()
                    duration = 750
                }
                val scaleUpY = ObjectAnimator.ofFloat(splashIcon, "scaleY", 1f, 0.5f).apply {
                    interpolator = AnticipateInterpolator()
                    duration = 750
                }
                val rotate = ObjectAnimator.ofFloat(splashIcon, "rotation", 0f, -90f).apply {
                    interpolator = AnticipateInterpolator()
                    duration = 750
                }
                scaleUpX.start()
                scaleUpY.start()
                rotate.start()
            }
            fadeOut.start()
        }

        HapticUtil.initialize(this)

        setContent {
            PlanTheme {
                val view = LocalView.current
                val context = LocalContext.current
                val db = remember { PlanDatabase.getDatabase(context) }
                val taskRepository = remember { TaskRepository(db.taskDao(), db.taskListDao()) }
                val lists by taskRepository.allLists.collectAsState(initial = emptyList())

                val scope = rememberCoroutineScope()
                val pagerState = rememberPagerState(initialPage = 0, pageCount = { 1 + lists.size })
                var showPlanSettings by remember { mutableStateOf(false) }
                var showAddTaskSheet by remember { mutableStateOf(false) }
                var showAllListsSheet by remember { mutableStateOf(false) }
                
                val planViewModel: com.sameerasw.plan.ui.viewmodels.PlanViewModel = viewModel()

                Box(modifier = Modifier.fillMaxSize()) {
                    Scaffold(
                        contentWindowInsets = WindowInsets(0, 0, 0, 0),
                        containerColor = MaterialTheme.colorScheme.surfaceContainer,
                    ) { innerPadding ->
                        val density = LocalDensity.current
                        val statusBarHeightPx = with(density) {
                            WindowInsets.statusBars.asPaddingValues().calculateTopPadding().toPx()
                        }
                        val bottomToolbarPadding = 130.dp
                        val bottomBlurHeightPx = with(density) { bottomToolbarPadding.toPx() }

                        Box(modifier = Modifier.fillMaxSize()) {
                            HorizontalPager(
                                state = pagerState,
                                modifier = Modifier
                                    .fillMaxSize()
                                    .progressiveBlur(
                                        blurRadius = 40f,
                                        height = bottomBlurHeightPx,
                                        direction = BlurDirection.BOTTOM
                                    ),
                                userScrollEnabled = true,
                                beyondViewportPageCount = 1
                            ) { page ->
                                when (page) {
                                    0 -> PlanScreen(
                                        onSettingsClick = { showPlanSettings = true }
                                    )
                                    else -> {
                                        val list = lists.getOrNull(page - 1)
                                        if (list != null) {
                                            TaskListScreen(
                                                list = list,
                                                taskRepository = taskRepository,
                                                planViewModel = planViewModel
                                            )
                                        }
                                    }
                                }
                            }

                            // Dynamic Carousel replacing the static toolbar
                            DynamicCarouselToolbar(
                                modifier = Modifier
                                    .align(Alignment.BottomCenter)
                                    .zIndex(10f),
                                lists = lists,
                                selectedIndex = pagerState.currentPage,
                                    onSelectAllTasks = {
                                        scope.launch { pagerState.animateScrollToPage(0) }
                                    },
                                    onSelectList = { pageIndex ->
                                        scope.launch { pagerState.animateScrollToPage(pageIndex) }
                                    },
                                    onOpenAllLists = {
                                        HapticUtil.performUIHaptic(view)
                                        showAllListsSheet = true
                                    },
                                    onLongPressList = { list ->
                                        // TODO: Show context menu for list (Edit/Delete)
                                    },
                                floatingActionButton = {
                                    FloatingActionButton(
                                        onClick = {
                                            HapticUtil.performVirtualKeyHaptic(view)
                                            showAddTaskSheet = true
                                        },
                                        containerColor = MaterialTheme.colorScheme.primaryContainer,
                                        contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                                        shape = MaterialTheme.shapes.large,
                                        elevation = FloatingActionButtonDefaults.elevation(0.dp, 0.dp, 0.dp, 0.dp)
                                    ) {
                                        Icon(
                                            painter = painterResource(id = R.drawable.rounded_add_24),
                                            contentDescription = "Add"
                                        )
                                    }
                                }
                            )
                        }
                    }

                    // New Task Bottom Sheet
                    if (showAddTaskSheet) {
                        val currentListId = if (pagerState.currentPage > 0) {
                            lists.getOrNull(pagerState.currentPage - 1)?.id
                        } else null

                        com.sameerasw.plan.ui.components.sheets.QuickAddTaskBottomSheet(
                            onDismissRequest = { showAddTaskSheet = false },
                            onTaskCreated = { planViewModel.createTask(it) },
                            initialListId = currentListId,
                            allLists = lists
                        )
                    }

                    // All Lists Bottom Sheet
                    if (showAllListsSheet) {
                        com.sameerasw.plan.ui.components.sheets.AllListsBottomSheet(
                            lists = lists,
                            onDismissRequest = { showAllListsSheet = false },
                            onCreateList = { title ->
                                planViewModel.createList(title)
                            },
                            onDeleteList = { id ->
                                planViewModel.deleteList(id)
                            }
                        )
                    }

                    // Task Detail / Edit Bottom Sheet
                    val selectedTask by planViewModel.selectedTask.collectAsState()
                    selectedTask?.let { task ->
                        com.sameerasw.plan.ui.components.sheets.TaskDetailBottomSheet(
                            task = task,
                            allLists = lists,
                            onDismissRequest = { planViewModel.selectTask(null) },
                            onUpdateTask = { planViewModel.updateTask(it) },
                            onDeleteTask = { planViewModel.deleteTask(it) }
                        )
                    }

                    // Overlay Settings Screen
                    AnimatedVisibility(
                        visible = showPlanSettings,
                        enter = slideInVertically(initialOffsetY = { it }) + fadeIn(),
                        exit = slideOutVertically(targetOffsetY = { it }) + fadeOut()
                    ) {
                        PlanSettingsScreen(
                            onBack = { showPlanSettings = false }
                        )
                    }
                }
            }
        }
    }
}