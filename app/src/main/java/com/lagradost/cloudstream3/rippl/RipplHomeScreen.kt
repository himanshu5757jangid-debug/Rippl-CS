package com.lagradost.cloudstream3.rippl

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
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
import androidx.compose.ui.unit.Dp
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

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(RipplBackground)
    ) {
        // Exactly 50% of screen height on every phone / DPI scaling
        val heroHeight = (maxHeight * 0.50f).coerceAtLeast(300.dp)

        when {
            pageState is Resource.Loading && shelves.isEmpty() -> {
                RipplLoadingSkeleton(heroHeight = heroHeight)
            }

            isNoneApi && shelves.isEmpty() && resumeWatching.isEmpty() -> {
                RipplEmptyOnboardingState(
                    title = "No Active Provider",
                    subtitle = "Install CloudStream repositories or select a provider to stream movies, series & anime with the Rippl glass AMOLED experience.",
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
                    contentPadding = PaddingValues(bottom = 118.dp),
                    verticalArrangement = Arrangement.spacedBy(22.dp)
                ) {
                    // 1. 50% Screen-Height Cinematic Hero Carousel
                    if (heroItems.isNotEmpty()) {
                        item(key = "rippl_hero") {
                            RipplHeroCarousel(
                                items = heroItems,
                                heroHeight = heroHeight,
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
                                    .height(74.dp)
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

        // Floating Glassmorphism Top Header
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
                        Color.Black.copy(alpha = 0.78f),
                        Color.Black.copy(alpha = 0.28f),
                        Color.Transparent
                    )
                )
            )
            .statusBarsPadding()
            .padding(horizontal = 16.dp, vertical = 10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Left: RIPPL Wordmark + Glass Provider Picker Pill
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
                        .ripplGlass(shape = RoundedCornerShape(22.dp), elevated = true)
                        .clickable(onClick = onProviderClick)
                        .padding(horizontal = 12.dp, vertical = 6.5.dp),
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
                        tint = RipplPrimaryBright,
                        modifier = Modifier.size(14.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.width(8.dp))

            // Right: Frosted Glass Reload & Extensions Circle Buttons
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .ripplGlass(shape = CircleShape, elevated = true)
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
                        .size(38.dp)
                        .ripplGlassAccent(shape = CircleShape)
                        .clickable(onClick = onExtensionsClick),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = RipplIcons.Extensions,
                        contentDescription = "Extensions",
                        tint = Color.White,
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
    heroHeight: Dp,
    onHeroClick: (RipplHeroItem) -> Unit
) {
    val pagerState = rememberPagerState(pageCount = { items.size })

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(heroHeight)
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

                // Seamless AMOLED fade into #000000
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                colorStops = arrayOf(
                                    0.0f to Color.Black.copy(alpha = 0.36f),
                                    0.42f to Color.Transparent,
                                    0.76f to Color.Black.copy(alpha = 0.84f),
                                    1.0f to RipplBackground
                                )
                            )
                        )
                )

                Column(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .fillMaxWidth()
                        .padding(horizontal = 18.dp, vertical = 18.dp)
                ) {
                    if (hero.metaLine.isNotBlank()) {
                        Box(
                            modifier = Modifier
                                .ripplGlass(shape = RoundedCornerShape(12.dp), borderWidth = 0.75.dp)
                                .padding(horizontal = 9.dp, vertical = 3.5.dp)
                        ) {
                            Text(
                                text = hero.metaLine.uppercase(),
                                color = RipplPrimaryBright,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 0.8.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Spacer(modifier = Modifier.height(7.dp))
                    }

                    Text(
                        text = hero.title,
                        color = Color.White,
                        fontSize = 23.sp,
                        fontWeight = FontWeight.ExtraBold,
                        lineHeight = 28.sp,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )

                    if (!hero.plot.isNullOrBlank()) {
                        Spacer(modifier = Modifier.height(5.dp))
                        Text(
                            text = hero.plot,
                            color = Color(0xFFD0D4E0),
                            fontSize = 12.sp,
                            lineHeight = 16.5.sp,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            modifier = Modifier
                                .clip(RoundedCornerShape(24.dp))
                                .background(Color.White)
                                .clickable { onHeroClick(hero) }
                                .padding(horizontal = 19.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = RipplIcons.Play,
                                contentDescription = null,
                                tint = Color.Black,
                                modifier = Modifier.size(15.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Watch Now",
                                color = Color.Black,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        Row(
                            modifier = Modifier
                                .ripplGlass(shape = RoundedCornerShape(24.dp), elevated = true)
                                .clickable { onHeroClick(hero) }
                                .padding(horizontal = 16.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = RipplIcons.Info,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(15.dp)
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

        // Frosted Glass Pager Indicator Capsule
        if (items.size > 1) {
            Row(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(end = 16.dp, bottom = 22.dp)
                    .ripplGlass(shape = RoundedCornerShape(14.dp), borderWidth = 0.75.dp)
                    .padding(horizontal = 8.dp, vertical = 5.dp),
                horizontalArrangement = Arrangement.spacedBy(5.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                repeat(items.size) { idx ->
                    val active = pagerState.currentPage == idx
                    Box(
                        modifier = Modifier
                            .height(5.dp)
                            .width(if (active) 16.dp else 5.dp)
                            .clip(RoundedCornerShape(3.dp))
                            .background(if (active) RipplPrimaryBright else Color.White.copy(alpha = 0.35f))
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
                .ripplGlass(shape = RoundedCornerShape(24.dp), elevated = true)
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(54.dp)
                    .ripplGlassAccent(shape = CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = RipplIcons.Extensions,
                    contentDescription = null,
                    tint = Color.White,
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
                        .ripplGlassAccent(shape = RoundedCornerShape(20.dp))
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
                        .ripplGlass(shape = RoundedCornerShape(20.dp))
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
