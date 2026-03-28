package com.sameerasw.plan.ui.components

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.IntrinsicMeasurable
import androidx.compose.ui.layout.IntrinsicMeasureScope
import androidx.compose.ui.layout.LayoutModifier
import androidx.compose.ui.layout.Measurable
import androidx.compose.ui.layout.MeasureScope
import androidx.compose.ui.layout.layout
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInParent
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Constraints
import androidx.compose.foundation.combinedClickable
import androidx.compose.ui.unit.dp
import com.sameerasw.plan.R
import com.sameerasw.plan.data.local.TaskListEntity
import com.sameerasw.plan.utils.HapticUtil

@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun DynamicCarouselToolbar(
    modifier: Modifier = Modifier,
    lists: List<TaskListEntity>,
    selectedIndex: Int, // 0 for "All/Schedule", 1..lists.size for lists
    onSelectAllTasks: () -> Unit,
    onSelectList: (Int) -> Unit, // Page index
    onOpenAllLists: () -> Unit,
    onLongPressList: (TaskListEntity) -> Unit,
    floatingActionButton: @Composable () -> Unit
) {
    val view = LocalView.current
    val totalCarouselItems = lists.size + 2 // All (Schedule) + User Lists + More Menu
    val scrollState = rememberScrollState()
    
    HorizontalFloatingToolbar(
        modifier = modifier
            .windowInsetsPadding(WindowInsets.navigationBars)
            .padding(start = 16.dp, end = 16.dp, bottom = 0.dp),
        expanded = true,
        floatingActionButton = floatingActionButton,
        colors = FloatingToolbarDefaults.vibrantFloatingToolbarColors(
            toolbarContentColor = MaterialTheme.colorScheme.onPrimary,
            toolbarContainerColor = MaterialTheme.colorScheme.primary,
        ),
        content = {
            Row(
                modifier = Modifier
                    .widthIn(max = 360.dp)
                    .height(48.dp)
                    .clip(CircleShape)
                    .horizontalScroll(scrollState),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Start
            ) {
                // Plan Tasks / Schedule
                ToolbarTabItem(
                    isSelected = selectedIndex == 0,
                    iconRes = R.drawable.rounded_calendar_view_day_24,
                    label = "Plan",
                    onClick = onSelectAllTasks,
                    view = view
                )

                // Dynamic User Lists
                lists.forEachIndexed { i, list ->
                    val currentContext = view.context
                    val iconResId = remember(list.iconResName) {
                        val resId = try {
                            currentContext.resources.getIdentifier(
                                list.iconResName, "drawable", currentContext.packageName
                            )
                        } catch (e: Exception) { 0 }
                        if (resId != 0) resId else R.drawable.rounded_notes_24
                    }
                    ToolbarTabItem(
                        isSelected = selectedIndex == (i + 1),
                        iconRes = iconResId,
                        label = list.title,
                        onClick = { onSelectList(i + 1) },
                        onLongClick = { onLongPressList(list) },
                        view = view
                    )
                }

                // More Menu / All Lists
                ToolbarTabItem(
                    isSelected = false, 
                    iconRes = R.drawable.rounded_apps_24,
                    label = "Lists",
                    onClick = onOpenAllLists,
                    view = view
                )
            }
        }
    )
}



@OptIn(androidx.compose.foundation.ExperimentalFoundationApi::class)
@Composable
fun ToolbarTabItem(
    isSelected: Boolean,
    iconRes: Int,
    label: String,
    onClick: () -> Unit,
    onLongClick: (() -> Unit)? = null,
    view: android.view.View,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = CircleShape,
        color = if (isSelected) MaterialTheme.colorScheme.onPrimary else Color.Transparent,
        contentColor = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onPrimary,
        modifier = modifier.padding(vertical = 4.dp, horizontal = 4.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
            modifier = Modifier
                .combinedClickable(
                    onClick = {
                        HapticUtil.performVirtualKeyHaptic(view)
                        onClick()
                    },
                    onLongClick = onLongClick?.let {
                        {
                            HapticUtil.performVirtualKeyHaptic(view)
                            it()
                        }
                    }
                )
                .padding(horizontal = if (isSelected) 16.dp else 12.dp, vertical = 8.dp)
                .animateContentSize(
                    animationSpec = spring(
                        dampingRatio = Spring.DampingRatioLowBouncy,
                        stiffness = Spring.StiffnessMedium
                    )
                )
        ) {
            Icon(
                painter = painterResource(id = iconRes),
                contentDescription = label,
                modifier = Modifier.size(24.dp),
                tint = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onPrimary
            )
            
            AnimatedVisibility(
                visible = isSelected,
                enter = fadeIn(animationSpec = tween(200)) + expandHorizontally(animationSpec = tween(200)),
                exit = fadeOut(animationSpec = tween(150)) + shrinkHorizontally(animationSpec = tween(150))
            ) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelLarge,
                    modifier = Modifier.padding(start = 8.dp),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}
