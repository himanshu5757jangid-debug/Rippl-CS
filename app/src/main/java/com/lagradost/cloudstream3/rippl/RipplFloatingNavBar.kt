package com.lagradost.cloudstream3.rippl

import androidx.annotation.IdRes
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.lagradost.cloudstream3.R
import kotlinx.coroutines.flow.StateFlow

private data class RipplNavItem(
    @IdRes val destId: Int,
    val label: String,
    val icon: ImageVector
)

private fun normalizeDestToTab(@IdRes destId: Int): Int = when (destId) {
    R.id.navigation_downloads,
    R.id.navigation_download_child,
    R.id.navigation_download_queue -> R.id.navigation_downloads

    R.id.navigation_settings,
    R.id.navigation_subtitles,
    R.id.navigation_chrome_subtitles,
    R.id.navigation_settings_player,
    R.id.navigation_settings_updates,
    R.id.navigation_settings_ui,
    R.id.navigation_settings_account,
    R.id.navigation_settings_providers,
    R.id.navigation_settings_general,
    R.id.navigation_settings_extensions,
    R.id.navigation_settings_plugins,
    R.id.navigation_test_providers -> R.id.navigation_settings

    else -> destId
}

@Composable
fun RipplFloatingNavOverlay(
    visibleFlow: StateFlow<Boolean>,
    currentDestIdFlow: StateFlow<Int>,
    onNavigate: (Int) -> Unit
) {
    val visible by visibleFlow.collectAsState()
    val currentDestId by currentDestIdFlow.collectAsState()
    val activeTabId = normalizeDestToTab(currentDestId)

    val navItems = remember {
        listOf(
            RipplNavItem(R.id.navigation_home, "Home", RipplIcons.Home),
            RipplNavItem(R.id.navigation_search, "Explore", RipplIcons.Search),
            RipplNavItem(R.id.navigation_library, "Library", RipplIcons.Library),
            RipplNavItem(R.id.navigation_downloads, "Downloads", RipplIcons.Download),
            RipplNavItem(R.id.navigation_settings, "Settings", RipplIcons.Settings)
        )
    }

    val barShape = RoundedCornerShape(32.dp)

    Box(modifier = Modifier.fillMaxSize()) {
        AnimatedVisibility(
            visible = visible,
            enter = slideInVertically(initialOffsetY = { it }) + fadeIn(tween(180)),
            exit = slideOutVertically(targetOffsetY = { it }) + fadeOut(tween(150)),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 14.dp, vertical = 10.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(66.dp)
                    .clip(barShape)
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                Color(0xBA25273B),
                                Color(0xB011121D),
                                Color(0xC8080910)
                            )
                        )
                    )
                    .border(
                        width = 1.dp,
                        brush = Brush.verticalGradient(
                            colors = listOf(
                                Color.White.copy(alpha = 0.34f),
                                Color.White.copy(alpha = 0.10f),
                                RipplPrimary.copy(alpha = 0.32f)
                            )
                        ),
                        shape = barShape
                    )
                    .drawWithContent {
                        drawContent()
                        // Frosted glass top specular highlight
                        drawLine(
                            brush = Brush.horizontalGradient(
                                listOf(
                                    Color.Transparent,
                                    Color.White.copy(alpha = 0.30f),
                                    Color.Transparent
                                )
                            ),
                            start = Offset(size.width * 0.12f, 1.dp.toPx()),
                            end = Offset(size.width * 0.88f, 1.dp.toPx()),
                            strokeWidth = 1.dp.toPx()
                        )
                    }
                    .padding(horizontal = 8.dp),
                horizontalArrangement = Arrangement.SpaceAround,
                verticalAlignment = Alignment.CenterVertically
            ) {
                navItems.forEach { item ->
                    val isSelected = activeTabId == item.destId
                    val tint by animateColorAsState(
                        targetValue = if (isSelected) Color.White else RipplTextSecondary,
                        animationSpec = tween(180),
                        label = "nav_tint"
                    )
                    val iconTint by animateColorAsState(
                        targetValue = if (isSelected) RipplPrimaryBright else RipplTextSecondary,
                        animationSpec = tween(180),
                        label = "nav_icon_tint"
                    )
                    val iconScale by animateFloatAsState(
                        targetValue = if (isSelected) 1.13f else 1.0f,
                        animationSpec = spring(
                            dampingRatio = 0.58f,
                            stiffness = Spring.StiffnessMediumLow
                        ),
                        label = "nav_scale"
                    )

                    val pillShape = RoundedCornerShape(24.dp)

                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .then(
                                if (isSelected) {
                                    Modifier.ripplGlassAccent(shape = pillShape, borderWidth = 0.9.dp)
                                } else {
                                    Modifier.clip(pillShape)
                                }
                            )
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null
                            ) {
                                onNavigate(item.destId)
                            }
                            .padding(vertical = 7.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = item.icon,
                            contentDescription = item.label,
                            tint = iconTint,
                            modifier = Modifier
                                .size(20.dp)
                                .graphicsLayer {
                                    scaleX = iconScale
                                    scaleY = iconScale
                                }
                        )
                        Spacer(modifier = Modifier.height(3.dp))
                        Text(
                            text = item.label,
                            color = tint,
                            fontSize = 10.sp,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}
