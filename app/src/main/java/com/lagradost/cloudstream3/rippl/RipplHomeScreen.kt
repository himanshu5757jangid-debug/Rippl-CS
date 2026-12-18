package com.lagradost.cloudstream3.rippl

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import com.lagradost.cloudstream3.LoadResponse
import com.lagradost.cloudstream3.SearchResponse
import com.lagradost.cloudstream3.mvvm.Resource
import com.lagradost.cloudstream3.ui.APIRepository.Companion.noneApi
import com.lagradost.cloudstream3.ui.home.HomeFragment.Companion.getDisplayName
import com.lagradost.cloudstream3.ui.home.HomeViewModel

private data class RipplHeroItem(
    val title: String,
    val imageUrl: String?,
    val metaLine: String,
    val plot: String?,
    val loadResponse: LoadResponse? = null,
    val searchResponse: SearchResponse? = null
)

@Composable
fun RipplHomeScreen(
    homeViewModel: HomeViewModel,
    onSelectProviderClick: (String?) -> Unit,
    onOpenExtensionsClick: () -> Unit,
    onOpenSearchResponse: (SearchResponse) -> Unit,
    onOpenLoadResponse: (LoadResponse) -> Unit,
    onReloadClick: () -> Unit
) {
    val context = LocalContext.current
    val apiName by homeViewModel.apiName.observeAsRipplStateNullable()
    val pageState by homeViewModel.page.observeAsRipplState(Resource.Loading())
    val previewState by homeViewModel.preview.observeAsRipplState(Resource.Loading())
    val randomItems by homeViewModel.randomItems.observeAsRipplStateNullable()
    val resumeWatching by homeViewModel.resumeWatching.observeAsRipplState(emptyList())
    val bookmarksPair by homeViewModel.bookmarks.observeAsRipplState(false to emptyList())

    val displayApiName = remember(apiName) {
        context.getDisplayName(apiName)?.takeIf { it.isNotBlank() } ?: "Select Source"
    }
    val isNoneApi = apiName == null || apiName == noneApi.name

    val shelves = remember(pageState) {
        when (val res = pageState) {
            is Resource.Success -> res.value.values.map { exp ->
                exp.copy(list = exp.list.copy(list = exp.list.list.toList()))
            }.filter { it.list.list.isNotEmpty() }
            else -> emptyList()
        }
    }

    val heroItems = remember(previewState, randomItems, shelves) {
        val fromPreview = (previewState as? Resource.Success)?.value?.second
            .orEmpty()
            .take(6)
            .map { lr ->
                val meta = buildList {
                    add(lr.type.name.replace("TvSeries", "Series"))
                    lr.year?.let { add(it.toString()) }
                    if (lr.apiName.isNotBlank()) add(lr.apiName)
                }.joinToString(" • ")
                RipplHeroItem(
                    title = lr.name,
                    imageUrl = lr.backgroundPosterUrl?.takeIf { it.isNotBlank() } ?: lr.posterUrl,
                    metaLine = meta,
                    plot = lr.plot,
                    loadResponse = lr
                )
            }
        if (fromPreview.isNotEmpty()) {
            fromPreview
        } else {
            val fallbackPool = randomItems.orEmpty().ifEmpty {
                shelves.firstOrNull()?.list?.list.orEmpty()
            }
            fallbackPool.take(6).map { sr ->
                val meta = buildList {
                    sr.type?.name?.replace("TvSeries", "Series")?.let { add(it) }
                    sr.quality?.name?.let { add(it) }
                    if (sr.apiName.isNotBlank()) add(sr.apiName)
                }.joinToString(" • ")
                RipplHeroItem(
                    title = sr.name,
                    imageUrl = sr.posterUrl,
                    metaLine = meta,
                    plot = null,
                    searchResponse = sr
                )
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(RipplBackground)
    ) {
        when {
            pageState is Resource.Loading && shelves.isEmpty() -> {
                RipplLoadingSkeleton()
            }

            isNoneApi && shelves.isEmpty() && resumeWatching.isEmpty() -> {
                RipplEmptyOnboardingState(
                    title = "No Active Provider",
                    subtitle = "Install CloudStream repositories or select a provider to stream movies, series & anime with the Rippl AMOLED experience.",
                    primaryLabel = "Open Extensions",
                    onPrimaryClick = onOpenExtensionsClick,
                    secondaryLabel = "Switch Provider",
                    onSecondaryClick = { onSelectProviderClick(apiName) }
                )
            }

            pageState is Resource.Failure && shelves.isEmpty() -> {
                val errMsg = (pageState as Resource.Failure).errorString.ifBlank {
                    "Could not load homepage from $displayApiName."
                }
                RipplEmptyOnboardingState(
                    title = "Provider Unavailable",
                    subtitle = errMsg,
                    primaryLabel = "Retry $displayApiName",
                    onPrimaryClick = onReloadClick,
                    secondaryLabel = "Switch Provider",
                    onSecondaryClick = { onSelectProviderClick(apiName) }
                )
            }

            else -> {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(bottom = 116.dp),
                    verticalArrangement = Arrangement.spacedBy(22.dp)
                ) {
                    // 1. Full-Bleed Cinematic Hero Carousel
                    if (heroItems.isNotEmpty()) {
                        item(key = "rippl_hero") {
                            RipplHeroCarousel(
                                items = heroItems,
                                onHeroClick = { hero ->
                                    when {
                                        hero.loadResponse != null -> onOpenLoadResponse(hero.loadResponse)
                                        hero.searchResponse != null -> onOpenSearchResponse(hero.searchResponse)
                                    }
                                }
                            )
                        }
                    } else {
                        item(key = "top_spacer") {
                            Spacer(
                                modifier = Modifier
                                    .statusBarsPadding()
                                    .height(72.dp)
                            )
                        }
                    }

                    // 2. Continue Watching Rail
                    if (resumeWatching.isNotEmpty()) {
                        item(key = "continue_watching") {
                            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                RipplSectionHeader(
                                    title = "Continue Watching",
                                    subtitle = "Pick up right where you left off"
                                )
                                LazyRow(
                                    contentPadding = PaddingValues(horizontal = 16.dp),
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    items(
                                        items = resumeWatching.take(20),
                                        key = { "rw_${it.apiName}_${it.url}" }
                                    ) { item ->
                                        RipplPosterCard(
                                            item = item,
                                            isHorizontal = true,
                                            showPlayBadge = true,
                                            onClick = { onOpenSearchResponse(item) }
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // 3. Saved / Bookmarks Rail
                    if (bookmarksPair.first && bookmarksPair.second.isNotEmpty()) {
                        item(key = "bookmarks_rail") {
                            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                RipplSectionHeader(
                                    title = "Your Watchlist",
                                    subtitle = "${bookmarksPair.second.size} saved titles"
                                )
                                LazyRow(
                                    contentPadding = PaddingValues(horizontal = 16.dp),
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    items(
                                        items = bookmarksPair.second.take(20),
                                        key = { "bm_${it.apiName}_${it.url}" }
                                    ) { item ->
                                        RipplPosterCard(
                                            item = item,
                                            onClick = { onOpenSearchResponse(item) }
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // 4. Dynamic CloudStream Provider Shelves
                    items(
                        items = shelves,
                        key = { "shelf_${it.list.name}" }
                    ) { expandable ->
                        val hpList = expandable.list
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            RipplSectionHeader(
                                title = hpList.name,
                                actionLabel = "See All",
                                onActionClick = { homeViewModel.popup(expandable) }
                            )
                            LazyRow(
                                contentPadding = PaddingValues(horizontal = 16.dp),
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                items(
                                    items = hpList.list,
                                    key = { "${hpList.name}_${it.url}" }
                                ) { card ->
                                    RipplPosterCard(
                                        item = card,
                                        isHorizontal = hpList.isHorizontalImages,
                                        onClick = { onOpenSearchResponse(card) }
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Translucent Top Glass Header (Overlay on top of Hero / Content)
        RipplHomeTopHeader(
            providerName = displayApiName,
            onProviderClick = { onSelectProviderClick(apiName) },
            onExtensionsClick = onOpenExtensionsClick,
            onReloadClick = onReloadClick,
            modifier = Modifier.align(Alignment.TopCenter)
        )
    }
}

@Composable
private fun RipplHomeTopHeader(
    providerName: String,
    onProviderClick: () -> Unit,
    onExtensionsClick: () -> Unit,
    onReloadClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .background(
                Brush.verticalGradient(
                    listOf(
                        Color.Black.copy(alpha = 0.88f),
                        Color.Black.copy(alpha = 0.45f),
                        Color.Transparent
                    )
                )
            )
            .statusBarsPadding()
            .padding(horizontal = 16.dp, vertical = 12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Left: RIPPL Wordmark + Provider Picker Pill
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = "RIPPL",
                    color = Color.White,
                    fontSize = 19.sp,
                    fontWeight = FontWeight.Black,
                    letterSpacing = 1.6.sp
                )
                Spacer(modifier = Modifier.width(10.dp))
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(20.dp))
                        .background(RipplSurface.copy(alpha = 0.86f))
                        .border(1.dp, RipplPrimary.copy(alpha = 0.55f), RoundedCornerShape(20.dp))
                        .clickable(onClick = onProviderClick)
                        .padding(horizontal = 11.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = providerName,
                        color = Color.White,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Icon(
                        imageVector = RipplIcons.ChevronDown,
                        contentDescription = "Switch Provider",
                        tint = RipplPrimary,
                        modifier = Modifier.size(14.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.width(8.dp))

            // Right: Quick Reload & Extensions Buttons
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(RipplSurface.copy(alpha = 0.84f))
                        .border(1.dp, RipplBorderSubtle, CircleShape)
                        .clickable(onClick = onReloadClick),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = RipplIcons.Refresh,
                        contentDescription = "Reload",
                        tint = Color.White,
                        modifier = Modifier.size(17.dp)
                    )
                }
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(RipplPrimarySoft)
                        .border(1.dp, RipplPrimary.copy(alpha = 0.6f), CircleShape)
                        .clickable(onClick = onExtensionsClick),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = RipplIcons.Extensions,
                        contentDescription = "Extensions",
                        tint = RipplPrimary,
                        modifier = Modifier.size(17.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun RipplHeroCarousel(
    items: List<RipplHeroItem>,
    onHeroClick: (RipplHeroItem) -> Unit
) {
    val pagerState = rememberPagerState(pageCount = { items.size })

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(455.dp)
    ) {
        HorizontalPager(
            state = pagerState,
            modifier = Modifier.fillMaxSize()
        ) { pageIdx ->
            val hero = items[pageIdx]
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .clickable { onHeroClick(hero) }
            ) {
                if (!hero.imageUrl.isNullOrBlank()) {
                    AsyncImage(
                        model = hero.imageUrl,
                        contentDescription = hero.title,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(RipplSurfaceElevated)
                    )
                }

                // Pure AMOLED bottom fade into #000000
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                colorStops = arrayOf(
                                    0.0f to Color.Black.copy(alpha = 0.35f),
                                    0.45f to Color.Transparent,
                                    0.78f to Color.Black.copy(alpha = 0.85f),
                                    1.0f to RipplBackground
                                )
                            )
                        )
                )

                Column(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .fillMaxWidth()
                        .padding(horizontal = 18.dp, vertical = 22.dp)
                ) {
                    if (hero.metaLine.isNotBlank()) {
                        Text(
                            text = hero.metaLine.uppercase(),
                            color = RipplPrimary,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 0.8.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(modifier = Modifier.height(5.dp))
                    }

                    Text(
                        text = hero.title,
                        color = Color.White,
                        fontSize = 25.sp,
                        fontWeight = FontWeight.ExtraBold,
                        lineHeight = 30.sp,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )

                    if (!hero.plot.isNullOrBlank()) {
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = hero.plot,
                            color = Color(0xFFC8CCD8),
                            fontSize = 12.5.sp,
                            lineHeight = 17.sp,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            modifier = Modifier
                                .clip(RoundedCornerShape(24.dp))
                                .background(Color.White)
                                .clickable { onHeroClick(hero) }
                                .padding(horizontal = 20.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = RipplIcons.Play,
                                contentDescription = null,
                                tint = Color.Black,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Watch Now",
                                color = Color.Black,
                                fontSize = 13.5.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        Row(
                            modifier = Modifier
                                .clip(RoundedCornerShape(24.dp))
                                .background(RipplSurfaceElevated.copy(alpha = 0.85f))
                                .border(1.dp, RipplBorderSubtle, RoundedCornerShape(24.dp))
                                .clickable { onHeroClick(hero) }
                                .padding(horizontal = 16.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = RipplIcons.Info,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Details",
                                color = Color.White,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
            }
        }

        // Pager Indicator Dots
        if (items.size > 1) {
            Row(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(end = 18.dp, bottom = 26.dp),
                horizontalArrangement = Arrangement.spacedBy(5.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                repeat(items.size) { idx ->
                    val active = pagerState.currentPage == idx
                    Box(
                        modifier = Modifier
                            .height(6.dp)
                            .width(if (active) 18.dp else 6.dp)
                            .clip(RoundedCornerShape(3.dp))
                            .background(if (active) RipplPrimary else Color.White.copy(alpha = 0.35f))
                    )
                }
            }
        }
    }
}

@Composable
private fun RipplEmptyOnboardingState(
    title: String,
    subtitle: String,
    primaryLabel: String,
    onPrimaryClick: () -> Unit,
    secondaryLabel: String,
    onSecondaryClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 24.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(22.dp))
                .background(RipplSurface)
                .border(1.dp, RipplBorderSubtle, RoundedCornerShape(22.dp))
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(54.dp)
                    .clip(CircleShape)
                    .background(RipplPrimarySoft)
                    .border(1.dp, RipplPrimary.copy(alpha = 0.6f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = RipplIcons.Extensions,
                    contentDescription = null,
                    tint = RipplPrimary,
                    modifier = Modifier.size(24.dp)
                )
            }
            Spacer(modifier = Modifier.height(14.dp))
            Text(
                text = title,
                color = Color.White,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = subtitle,
                color = RipplTextSecondary,
                fontSize = 13.sp,
                lineHeight = 18.sp,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(18.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(20.dp))
                        .background(RipplPrimary)
                        .clickable(onClick = onPrimaryClick)
                        .padding(horizontal = 18.dp, vertical = 10.dp)
                ) {
                    Text(
                        text = primaryLabel,
                        color = Color.White,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(20.dp))
                        .background(RipplSurfaceElevated)
                        .border(1.dp, RipplBorderSubtle, RoundedCornerShape(20.dp))
                        .clickable(onClick = onSecondaryClick)
                        .padding(horizontal = 16.dp, vertical = 10.dp)
                ) {
                    Text(
                        text = secondaryLabel,
                        color = Color.White,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }
    }
}
