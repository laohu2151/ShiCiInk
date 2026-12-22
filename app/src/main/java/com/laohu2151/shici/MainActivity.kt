package com.laohu2151.shici

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ChevronLeft
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.laohu2151.shici.data.PoemViewModel
import com.laohu2151.shici.ui.components.BookPageCurlPager
import com.laohu2151.shici.ui.components.LiquidGlassSurface
import com.laohu2151.shici.ui.components.PoemPageContent
import com.laohu2151.shici.ui.components.VolumeFilterSheet
import com.laohu2151.shici.ui.theme.InkBlack
import com.laohu2151.shici.ui.theme.InkMuted
import com.laohu2151.shici.ui.theme.SealRed
import com.laohu2151.shici.ui.theme.ShiCiInkTheme
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            ShiCiInkTheme {
                ShiCiAppScreen()
            }
        }
    }
}

@Composable
fun ShiCiAppScreen(viewModel: PoemViewModel = viewModel()) {
    val uiState by viewModel.uiState.collectAsState()
    var showVolumeSheet by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    if (uiState.isLoading || uiState.deck.isEmpty()) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            CircularProgressIndicator(color = InkBlack, strokeWidth = 2.dp)
        }
        return
    }

    val pagerState = rememberPagerState(
        initialPage = 0,
        pageCount = { uiState.deck.size }
    )
    val currentPoem = uiState.deck[pagerState.currentPage.coerceIn(0, uiState.deck.lastIndex)]
    val isFav = currentPoem.id in uiState.favorites

    Box(modifier = Modifier.fillMaxSize()) {
        // 1. Realistic Book Page-Curl Pager (one poem + unique ink-wash illustration per page)
        BookPageCurlPager(pagerState = pagerState) { page ->
            PoemPageContent(poem = uiState.deck[page])
        }

        // 2. Top iOS 27 Frosted Capsule: Volume & Category
        LiquidGlassSurface(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .statusBarsPadding()
                .padding(top = 14.dp)
                .clip(CircleShape)
                .clickable { showVolumeSheet = true },
            shape = CircleShape,
            glassAlpha = 0.68f,
            blurRadius = 20.dp
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 18.dp, vertical = 9.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "${currentPoem.volume} · ${currentPoem.category}",
                    style = MaterialTheme.typography.labelSmall,
                    color = InkBlack
                )
                Spacer(modifier = Modifier.width(4.dp))
                Icon(
                    imageVector = Icons.Rounded.KeyboardArrowDown,
                    contentDescription = "选择诗卷",
                    tint = InkMuted,
                    modifier = Modifier.size(16.dp)
                )
            }
        }

        // 3. Bottom iOS 27 Minimalist Floating Liquid Glass Dock
        LiquidGlassSurface(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(bottom = 22.dp),
            shape = RoundedCornerShape(50),
            glassAlpha = 0.72f,
            blurRadius = 22.dp
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = {
                        scope.launch {
                            val prev = (pagerState.currentPage - 1).coerceAtLeast(0)
                            pagerState.animateScrollToPage(
                                page = prev,
                                animationSpec = tween(durationMillis = 760, easing = FastOutSlowInEasing)
                            )
                        }
                    },
                    enabled = pagerState.currentPage > 0
                ) {
                    Icon(
                        imageVector = Icons.Rounded.ChevronLeft,
                        contentDescription = "上一首",
                        tint = if (pagerState.currentPage > 0) InkBlack else InkMuted.copy(alpha = 0.4f)
                    )
                }

                IconButton(
                    onClick = {
                        viewModel.reshuffleDeck()
                        scope.launch { pagerState.scrollToPage(0) }
                    }
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Shuffle,
                        contentDescription = "随机一首",
                        tint = InkBlack,
                        modifier = Modifier.size(20.dp)
                    )
                }

                IconButton(onClick = { viewModel.toggleFavorite(currentPoem.id) }) {
                    Icon(
                        imageVector = if (isFav) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                        contentDescription = "收藏",
                        tint = if (isFav) SealRed else InkBlack,
                        modifier = Modifier.size(20.dp)
                    )
                }

                IconButton(
                    onClick = {
                        scope.launch {
                            val next = (pagerState.currentPage + 1).coerceAtMost(uiState.deck.lastIndex)
                            pagerState.animateScrollToPage(
                                page = next,
                                animationSpec = tween(durationMillis = 760, easing = FastOutSlowInEasing)
                            )
                        }
                    },
                    enabled = pagerState.currentPage < uiState.deck.lastIndex
                ) {
                    Icon(
                        imageVector = Icons.Rounded.ChevronRight,
                        contentDescription = "下一首",
                        tint = if (pagerState.currentPage < uiState.deck.lastIndex) InkBlack else InkMuted.copy(alpha = 0.4f)
                    )
                }
            }
        }
    }

    if (showVolumeSheet) {
        VolumeFilterSheet(
            volumes = uiState.volumes,
            selectedVolume = uiState.selectedVolume,
            onSelectVolume = { vol ->
                viewModel.selectVolume(vol)
                scope.launch { pagerState.scrollToPage(0) }
            },
            onDismiss = { showVolumeSheet = false }
        )
    }
}
