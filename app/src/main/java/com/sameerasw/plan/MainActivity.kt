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
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.scale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import androidx.core.animation.doOnEnd
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.core.view.WindowCompat
import com.sameerasw.plan.ui.components.EssentialsFloatingToolbar
import com.sameerasw.plan.ui.components.ToolbarItem
import com.sameerasw.plan.ui.modifiers.BlurDirection
import com.sameerasw.plan.ui.modifiers.progressiveBlur
import com.sameerasw.plan.ui.theme.PlanTheme
import com.sameerasw.plan.utils.HapticUtil

@OptIn(ExperimentalMaterial3ExpressiveApi::class, ExperimentalMaterial3Api::class)
class MainActivity : AppCompatActivity() {
    private var isAppReady = true // For now, app is ready instantly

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
                var currentPage by remember { mutableIntStateOf(0) }
                val backProgress = remember { Animatable(0f) }

                val tabs = listOf(
                    Triple(R.string.tab_tasks, R.drawable.rounded_tasks_24, 0),
                    Triple(R.string.tab_calendar, R.drawable.rounded_calendar_24, 1),
                    Triple(R.string.tab_notes, R.drawable.rounded_notes_24, 2),
                    Triple(R.string.tab_settings, R.drawable.rounded_settings_24, 3)
                )

                val exitAlwaysScrollBehavior =
                    FloatingToolbarDefaults.exitAlwaysScrollBehavior(exitDirection = FloatingToolbarExitDirection.Bottom)

                Box(modifier = Modifier.fillMaxSize()) {
                    Scaffold(
                        contentWindowInsets = WindowInsets(0, 0, 0, 0),
                        containerColor = MaterialTheme.colorScheme.surfaceContainer,
                    ) { innerPadding ->
                        val statusBarHeightPx = with(LocalDensity.current) {
                            WindowInsets.statusBars.asPaddingValues().calculateTopPadding().toPx()
                        }
                        val bottomToolbarPadding = 130.dp

                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .progressiveBlur(
                                    blurRadius = 40f,
                                    height = statusBarHeightPx * 1.5f,
                                    direction = BlurDirection.TOP
                                )
                        ) {
                            EssentialsFloatingToolbar(
                                modifier = Modifier
                                    .align(Alignment.BottomCenter)
                                    .zIndex(1f),
                                selectedIndex = currentPage,
                                items = tabs.map { (labelRes, iconRes, index) ->
                                    ToolbarItem(
                                        iconRes = iconRes,
                                        labelRes = labelRes,
                                        onClick = {
                                            HapticUtil.performUIHaptic(view)
                                            currentPage = index
                                        }
                                    )
                                },
                                scrollBehavior = exitAlwaysScrollBehavior,
                                floatingActionButton = {
                                    FloatingActionButton(
                                        onClick = {
                                            HapticUtil.performVirtualKeyHaptic(view)
                                            // Handle FAB click
                                        },
                                        containerColor = MaterialTheme.colorScheme.primaryContainer,
                                        contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                                        shape = MaterialTheme.shapes.large,
                                        elevation = FloatingActionButtonDefaults.elevation(0.dp, 0.dp, 0.dp, 0.dp)
                                    ) {
                                        Icon(
                                            painter = painterResource(id = R.drawable.rounded_add_24),
                                            contentDescription = stringResource(R.string.action_add_task)
                                        )
                                    }
                                }
                            )

                            AnimatedContent(
                                targetState = currentPage,
                                transitionSpec = {
                                    val animationSpec = tween<Float>(durationMillis = 400)
                                    val slideOffset = 150
                                    (fadeIn(animationSpec = animationSpec) + slideInVertically(
                                        animationSpec = tween(durationMillis = 400),
                                        initialOffsetY = { slideOffset }
                                    )).togetherWith(
                                        fadeOut(animationSpec = animationSpec) + slideOutVertically(
                                            animationSpec = tween(durationMillis = 400),
                                            targetOffsetY = { slideOffset }
                                        )
                                    )
                                },
                                modifier = Modifier
                                    .scale(1f - (backProgress.value * 0.05f))
                                    .alpha(1f - (backProgress.value * 0.3f))
                                    .progressiveBlur(
                                        blurRadius = 40f,
                                        height = with(LocalDensity.current) { bottomToolbarPadding.toPx() },
                                        direction = BlurDirection.BOTTOM
                                    ),
                                label = "Tab Transition"
                            ) { targetPage ->
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .padding(top = WindowInsets.statusBars.asPaddingValues().calculateTopPadding())
                                        .padding(bottom = bottomToolbarPadding)
                                        .padding(horizontal = 16.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = "Content for ${stringResource(tabs[targetPage].first)}",
                                        style = MaterialTheme.typography.headlineMedium
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}