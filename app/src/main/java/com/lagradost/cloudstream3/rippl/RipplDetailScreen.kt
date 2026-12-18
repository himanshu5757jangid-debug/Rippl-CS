package com.lagradost.cloudstream3.rippl

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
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
import com.lagradost.cloudstream3.SearchResponse
import com.lagradost.cloudstream3.mvvm.Resource
import com.lagradost.cloudstream3.ui.WatchType
import com.lagradost.cloudstream3.ui.result.ResultData
import com.lagradost.cloudstream3.ui.result.ResultEpisode
import com.lagradost.cloudstream3.ui.result.ResultViewModel2
import com.lagradost.cloudstream3.ui.result.VideoWatchState
import com.lagradost.cloudstream3.utils.DataStoreHelper.getVideoWatchState

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun RipplDetailScreen(
    viewModel: ResultViewModel2,
    fallbackTitle: String,
    hasDownloadSupport: Boolean,
    onBackClick: () -> Unit,
    onRetryClick: () -> Unit,
    onPlayEpisode: (ResultEpisode) -> Unit,
    onShowEpisodeOptions: (ResultEpisode) -> Unit,
    onDownloadEpisode: (ResultEpisode) -> Unit,
    onResumeClick: (ResultEpisode) -> Unit,
    onBookmarkClick: (WatchType) -> Unit,
    onFavoriteClick: () -> Unit,
    onSubscribeClick: () -> Unit,
    onSearchOtherSources: (String) -> Unit,
    onShareClick: (ResultData) -> Unit,
    onOpenInBrowser: (String) -> Unit,
    onSelectSeasonClick: () -> Unit,
    onSelectRangeClick: () -> Unit,
    onSelectDubSubClick: () -> Unit,
    onSelectSortClick: () -> Unit,
    onRecommendationClick: (SearchResponse) -> Unit
) {
    val context = LocalContext.current
    val pageState by viewModel.page.observeAsRipplStateNullable()
    val episodesState by viewModel.episodes.observeAsRipplStateNullable()
    val movieState by viewModel.movie.observeAsRipplStateNullable()
    val resumeState by viewModel.resumeWatching.observeAsRipplStateNullable()
    val watchStatus by viewModel.watchStatus.observeAsRipplState(WatchType.NONE)
    val isFavorite by viewModel.favoriteStatus.observeAsRipplStateNullable()
    val isSubscribed by viewModel.subscribeStatus.observeAsRipplStateNullable()
    val recommendations by viewModel.recommendations.observeAsRipplState(emptyList())
    val episodesCountText by viewModel.episodesCountText.observeAsRipplStateNullable()

    val selectedSeasonText by viewModel.selectedSeason.observeAsRipplStateNullable()
    val selectedRangeText by viewModel.selectedRange.observeAsRipplStateNullable()
    val selectedDubText by viewModel.selectedDubStatus.observeAsRipplStateNullable()
    val selectedSortText by viewModel.selectedSorting.observeAsRipplStateNullable()

    var plotExpanded by remember { mutableStateOf(false) }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(RipplBackground)
    ) {
        val heroHeight = (maxHeight * 0.48f).coerceAtLeast(310.dp)

        when (val res = pageState) {
            null, is Resource.Loading -> {
                RipplLoadingSkeleton(heroHeight = heroHeight)
            }

            is Resource.Failure -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .ripplGlass(shape = RoundedCornerShape(22.dp), elevated = true)
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = fallbackTitle.ifBlank { "Unable to Load" },
                            color = Color.White,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = res.errorString.ifBlank { "Provider failed to load details." },
                            color = RipplTextSecondary,
                            fontSize = 12.5.sp,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Box(
                                modifier = Modifier
                                    .ripplGlassAccent(shape = RoundedCornerShape(20.dp))
                                    .clickable(onClick = onRetryClick)
                                    .padding(horizontal = 18.dp, vertical = 10.dp)
                            ) {
                                Text("Retry", color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                            }
                            if (fallbackTitle.isNotBlank()) {
                                Box(
                                    modifier = Modifier
                                        .ripplGlass(shape = RoundedCornerShape(20.dp))
                                        .clickable { onSearchOtherSources(fallbackTitle) }
                                        .padding(horizontal = 16.dp, vertical = 10.dp)
                                ) {
                                    Text("Search Other", color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                                }
                            }
                        }
                    }
                }
            }

            is Resource.Success -> {
                val data = res.value
                val moviePair = (movieState as? Resource.Success)?.value
                val epList = (episodesState as? Resource.Success)?.value.orEmpty()
                val isEpisodesLoading = episodesState is Resource.Loading

                val yearStr = data.yearText?.asStringNull(context)?.takeIf { it.isNotBlank() }
                val durStr = data.durationText?.asStringNull(context)?.takeIf { it.isNotBlank() }
                val ratingStr = data.ratingText?.asStringNull(context)?.takeIf { it.isNotBlank() }
                val typeStr = data.typeText.asStringNull(context)?.takeIf { it.isNotBlank() }
                val statusStr = data.onGoingText?.asStringNull(context)?.takeIf { it.isNotBlank() }
                val siteStr = data.apiName.asStringNull(context)?.takeIf { it.isNotBlank() }
                val plotStr = data.plotText.asStringNull(context)?.takeIf { it.isNotBlank() }
                val countStr = episodesCountText?.asStringNull(context)?.takeIf { it.isNotBlank() }
                val seasonStr = selectedSeasonText?.asStringNull(context)?.takeIf { it.isNotBlank() }
                val rangeStr = selectedRangeText?.asStringNull(context)?.takeIf { it.isNotBlank() }
                val dubStr = selectedDubText?.asStringNull(context)?.takeIf { it.isNotBlank() }
                val sortStr = selectedSortText?.asStringNull(context)?.takeIf { it.isNotBlank() }

                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .navigationBarsPadding(),
                    contentPadding = PaddingValues(bottom = 36.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    // 1. Full-Bleed Backdrop Hero (48% screen height)
                    item(key = "detail_hero") {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(heroHeight)
                        ) {
                            val backdrop = data.posterBackgroundImage ?: data.posterImage
                            if (!backdrop.isNullOrBlank()) {
                                AsyncImage(
                                    model = backdrop,
                                    contentDescription = data.title,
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

                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(
                                        Brush.verticalGradient(
                                            colorStops = arrayOf(
                                                0.0f to Color.Black.copy(alpha = 0.55f),
                                                0.38f to Color.Transparent,
                                                0.74f to Color.Black.copy(alpha = 0.86f),
                                                1.0f to RipplBackground
                                            )
                                        )
                                    )
                            )

                            Column(
                                modifier = Modifier
                                    .align(Alignment.BottomStart)
                                    .fillMaxWidth()
                                    .padding(horizontal = 18.dp, vertical = 14.dp)
                            ) {
                                // Glass Metadata Pills
                                LazyRow(
                                    horizontalArrangement = Arrangement.spacedBy(7.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    if (!siteStr.isNullOrBlank()) {
                                        item {
                                            DetailMetaGlassPill(
                                                text = siteStr,
                                                accent = true,
                                                onClick = { onOpenInBrowser(data.url) }
                                            )
                                        }
                                    }
                                    if (!typeStr.isNullOrBlank()) {
                                        item { DetailMetaGlassPill(text = typeStr) }
                                    }
                                    if (!yearStr.isNullOrBlank()) {
                                        item { DetailMetaGlassPill(text = yearStr) }
                                    }
                                    if (!durStr.isNullOrBlank()) {
                                        item { DetailMetaGlassPill(text = durStr) }
                                    }
                                    if (!ratingStr.isNullOrBlank()) {
                                        item {
                                            DetailMetaGlassPill(
                                                text = ratingStr,
                                                showStar = true
                                            )
                                        }
                                    }
                                    if (!statusStr.isNullOrBlank()) {
                                        item { DetailMetaGlassPill(text = statusStr) }
                                    }
                                }

                                Spacer(modifier = Modifier.height(10.dp))

                                Text(
                                    text = data.title,
                                    color = Color.White,
                                    fontSize = 25.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    lineHeight = 30.sp,
                                    maxLines = 3,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }

                    // 2. Primary Play / Resume + Glass Quick Action Bar
                    item(key = "detail_actions") {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            val resume = resumeState
                            if (resume != null) {
                                val resumeTitle = if (resume.isMovie) {
                                    "Resume Movie"
                                } else {
                                    val s = resume.result.season?.let { "S$it " }.orEmpty()
                                    "Resume ${s}E${resume.result.episode}"
                                }
                                val remText = resume.progress?.progressLeft?.asStringNull(context)
                                    ?.replace("\n", " ")

                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(20.dp))
                                        .background(Color.White)
                                        .combinedClickable(
                                            onClick = { onResumeClick(resume.result) },
                                            onLongClick = { onShowEpisodeOptions(resume.result) }
                                        )
                                        .padding(horizontal = 18.dp, vertical = 13.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.Center
                                    ) {
                                        Icon(
                                            imageVector = RipplIcons.Play,
                                            contentDescription = null,
                                            tint = Color.Black,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(
                                            text = resumeTitle,
                                            color = Color.Black,
                                            fontSize = 15.sp,
                                            fontWeight = FontWeight.ExtraBold
                                        )
                                        if (!remText.isNullOrBlank()) {
                                            Spacer(modifier = Modifier.width(8.dp))
                                            Text(
                                                text = "• $remText",
                                                color = Color(0xFF424554),
                                                fontSize = 12.sp,
                                                fontWeight = FontWeight.SemiBold
                                            )
                                        }
                                    }
                                    resume.progress?.let { p ->
                                        if (p.maxProgress > 0) {
                                            Spacer(modifier = Modifier.height(8.dp))
                                            val frac = (p.progress.toFloat() / p.maxProgress.toFloat()).coerceIn(0.03f, 1f)
                                            Box(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .height(4.dp)
                                                    .clip(RoundedCornerShape(2.dp))
                                                    .background(Color.Black.copy(alpha = 0.16f))
                                            ) {
                                                Box(
                                                    modifier = Modifier
                                                        .fillMaxWidth(frac)
                                                        .height(4.dp)
                                                        .clip(RoundedCornerShape(2.dp))
                                                        .background(RipplPrimary)
                                                )
                                            }
                                        }
                                    }
                                }
                            } else if (moviePair != null) {
                                val playLabel = moviePair.first.asStringNull(context) ?: "Play Movie"
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(20.dp))
                                        .background(Color.White)
                                        .combinedClickable(
                                            onClick = { onPlayEpisode(moviePair.second) },
                                            onLongClick = { onShowEpisodeOptions(moviePair.second) }
                                        )
                                        .padding(vertical = 13.5.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.Center
                                ) {
                                    Icon(
                                        imageVector = RipplIcons.Play,
                                        contentDescription = null,
                                        tint = Color.Black,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = playLabel,
                                        color = Color.Black,
                                        fontSize = 15.sp,
                                        fontWeight = FontWeight.ExtraBold
                                    )
                                }
                            } else if (epList.isNotEmpty()) {
                                val firstEp = epList.first()
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(20.dp))
                                        .background(Color.White)
                                        .combinedClickable(
                                            onClick = { onPlayEpisode(firstEp) },
                                            onLongClick = { onShowEpisodeOptions(firstEp) }
                                        )
                                        .padding(vertical = 13.5.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.Center
                                ) {
                                    Icon(
                                        imageVector = RipplIcons.Play,
                                        contentDescription = null,
                                        tint = Color.Black,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = "Play Episode ${firstEp.episode}",
                                        color = Color.Black,
                                        fontSize = 15.sp,
                                        fontWeight = FontWeight.ExtraBold
                                    )
                                }
                            }

                            // Secondary Glass Action Row (Watchlist + Download / Switch Source + More)
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                val isBookmarked = watchStatus != WatchType.NONE
                                val watchLabel = context.getString(watchStatus.stringRes)
                                Row(
                                    modifier = Modifier
                                        .weight(1f)
                                        .then(
                                            if (isBookmarked) Modifier.ripplGlassAccent(RoundedCornerShape(16.dp))
                                            else Modifier.ripplGlass(RoundedCornerShape(16.dp), elevated = true)
                                        )
                                        .clickable { onBookmarkClick(watchStatus) }
                                        .padding(horizontal = 12.dp, vertical = 11.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.Center
                                ) {
                                    Icon(
                                        imageVector = if (isBookmarked) RipplIcons.BookmarkFilled else RipplIcons.Library,
                                        contentDescription = null,
                                        tint = if (isBookmarked) RipplPrimaryBright else Color.White,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = if (isBookmarked) watchLabel else "Watchlist",
                                        color = Color.White,
                                        fontSize = 12.5.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }

                                if (moviePair != null && hasDownloadSupport) {
                                    Row(
                                        modifier = Modifier
                                            .weight(1f)
                                            .ripplGlass(RoundedCornerShape(16.dp), elevated = true)
                                            .clickable { onDownloadEpisode(moviePair.second) }
                                            .padding(horizontal = 12.dp, vertical = 11.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.Center
                                    ) {
                                        Icon(
                                            imageVector = RipplIcons.Download,
                                            contentDescription = "Download",
                                            tint = Color.White,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = "Download",
                                            color = Color.White,
                                            fontSize = 12.5.sp,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                    }
                                } else {
                                    Row(
                                        modifier = Modifier
                                            .weight(1f)
                                            .ripplGlass(RoundedCornerShape(16.dp), elevated = true)
                                            .clickable { onSearchOtherSources(data.title) }
                                            .padding(horizontal = 12.dp, vertical = 11.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.Center
                                    ) {
                                        Icon(
                                            imageVector = RipplIcons.Search,
                                            contentDescription = "Other Plugins",
                                            tint = RipplPrimaryBright,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = "Other Sources",
                                            color = Color.White,
                                            fontSize = 12.5.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            maxLines = 1
                                        )
                                    }
                                }

                                if (moviePair != null) {
                                    Box(
                                        modifier = Modifier
                                            .size(44.dp)
                                            .ripplGlass(RoundedCornerShape(16.dp), elevated = true)
                                            .clickable { onShowEpisodeOptions(moviePair.second) },
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = RipplIcons.MoreVertical,
                                            contentDescription = "Options",
                                            tint = Color.White,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // 3. Plot & Genre Tags
                    if (!plotStr.isNullOrBlank() || data.tags.isNotEmpty()) {
                        item(key = "detail_plot") {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp)
                                    .ripplGlass(shape = RoundedCornerShape(18.dp))
                                    .clickable { plotExpanded = !plotExpanded }
                                    .padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                if (!plotStr.isNullOrBlank()) {
                                    Text(
                                        text = plotStr,
                                        color = Color(0xFFD5D8E4),
                                        fontSize = 13.sp,
                                        lineHeight = 19.sp,
                                        maxLines = if (plotExpanded) Int.MAX_VALUE else 4,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                if (data.tags.isNotEmpty()) {
                                    LazyRow(horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                                        items(data.tags.take(10)) { tag ->
                                            Box(
                                                modifier = Modifier
                                                    .ripplGlass(shape = RoundedCornerShape(12.dp), borderWidth = 0.7.dp)
                                                    .padding(horizontal = 10.dp, vertical = 4.dp)
                                            ) {
                                                Text(
                                                    text = tag,
                                                    color = Color(0xFFD0D4E4),
                                                    fontSize = 11.sp,
                                                    fontWeight = FontWeight.Medium
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // 4. Episodes Section (Season / Range / Dub-Sub / Sort Glass Selectors + Episode Cards)
                    if (isEpisodesLoading || epList.isNotEmpty() || seasonStr != null || rangeStr != null) {
                        item(key = "detail_ep_controls") {
                            Column(
                                modifier = Modifier.fillMaxWidth(),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                RipplSectionHeader(
                                    title = "Episodes",
                                    subtitle = countStr
                                )

                                val hasSelectors = seasonStr != null || rangeStr != null || dubStr != null || sortStr != null
                                if (hasSelectors) {
                                    LazyRow(
                                        contentPadding = PaddingValues(horizontal = 16.dp),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        if (seasonStr != null) {
                                            item {
                                                DetailSelectorGlassChip(
                                                    label = seasonStr,
                                                    accent = true,
                                                    onClick = onSelectSeasonClick
                                                )
                                            }
                                        }
                                        if (dubStr != null) {
                                            item {
                                                DetailSelectorGlassChip(
                                                    label = dubStr,
                                                    onClick = onSelectDubSubClick
                                                )
                                            }
                                        }
                                        if (rangeStr != null) {
                                            item {
                                                DetailSelectorGlassChip(
                                                    label = rangeStr,
                                                    onClick = onSelectRangeClick
                                                )
                                            }
                                        }
                                        if (sortStr != null) {
                                            item {
                                                DetailSelectorGlassChip(
                                                    label = sortStr,
                                                    onClick = onSelectSortClick
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        if (isEpisodesLoading) {
                            item(key = "ep_loading") {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 24.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    CircularProgressIndicator(
                                        color = RipplPrimaryBright,
                                        strokeWidth = 2.5.dp,
                                        modifier = Modifier.size(28.dp)
                                    )
                                }
                            }
                        } else {
                            items(
                                items = epList,
                                key = { "ep_${it.id}_${it.episode}" }
                            ) { ep ->
                                RipplEpisodeGlassCard(
                                    episode = ep,
                                    fallbackPoster = data.posterBackgroundImage ?: data.posterImage,
                                    hasDownloadSupport = hasDownloadSupport,
                                    onClick = { onPlayEpisode(ep) },
                                    onLongClick = { onShowEpisodeOptions(ep) },
                                    onDownloadClick = { onDownloadEpisode(ep) },
                                    onMoreClick = { onShowEpisodeOptions(ep) }
                                )
                            }
                        }
                    }

                    // 5. Cast Rail
                    val castList = data.actors.orEmpty()
                    if (castList.isNotEmpty()) {
                        item(key = "detail_cast") {
                            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                RipplSectionHeader(title = "Cast")
                                LazyRow(
                                    contentPadding = PaddingValues(horizontal = 16.dp),
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    items(castList.take(15)) { actorData ->
                                        Column(
                                            modifier = Modifier.width(78.dp),
                                            horizontalAlignment = Alignment.CenterHorizontally
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .size(66.dp)
                                                    .ripplGlass(shape = CircleShape)
                                            ) {
                                                val img = actorData.actor.image
                                                if (!img.isNullOrBlank()) {
                                                    AsyncImage(
                                                        model = img,
                                                        contentDescription = actorData.actor.name,
                                                        contentScale = ContentScale.Crop,
                                                        modifier = Modifier
                                                            .fillMaxSize()
                                                            .clip(CircleShape)
                                                    )
                                                } else {
                                                    Box(
                                                        modifier = Modifier.fillMaxSize(),
                                                        contentAlignment = Alignment.Center
                                                    ) {
                                                        Text(
                                                            text = actorData.actor.name.take(2).uppercase(),
                                                            color = RipplPrimaryBright,
                                                            fontSize = 15.sp,
                                                            fontWeight = FontWeight.Bold
                                                        )
                                                    }
                                                }
                                            }
                                            Spacer(modifier = Modifier.height(6.dp))
                                            Text(
                                                text = actorData.actor.name,
                                                color = Color.White,
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.Medium,
                                                maxLines = 2,
                                                textAlign = TextAlign.Center,
                                                overflow = TextOverflow.Ellipsis,
                                                lineHeight = 14.sp
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // 6. Recommendations Rail
                    if (recommendations.isNotEmpty()) {
                        item(key = "detail_recs") {
                            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                RipplSectionHeader(
                                    title = "More Like This",
                                    subtitle = "${recommendations.size} recommendations"
                                )
                                LazyRow(
                                    contentPadding = PaddingValues(horizontal = 16.dp),
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    items(
                                        items = recommendations.take(20),
                                        key = { "rec_${it.apiName}_${it.url}" }
                                    ) { rec ->
                                        RipplPosterCard(
                                            item = rec,
                                            onClick = { onRecommendationClick(rec) }
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Top Floating Glass Action Bar (Back + Search / Favorite / Subscribe / Share)
        Row(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 14.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .ripplGlass(shape = CircleShape, elevated = true)
                    .clickable(onClick = onBackClick),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = RipplIcons.ArrowBack,
                    contentDescription = "Back",
                    tint = Color.White,
                    modifier = Modifier.size(20.dp)
                )
            }

            val loadedData = (pageState as? Resource.Success)?.value
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                val searchTitle = loadedData?.title ?: fallbackTitle
                if (searchTitle.isNotBlank()) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .ripplGlass(shape = CircleShape, elevated = true)
                            .clickable { onSearchOtherSources(searchTitle) },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = RipplIcons.Search,
                            contentDescription = "Search other extensions",
                            tint = Color.White,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
                if (isFavorite != null) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .then(
                                if (isFavorite == true) Modifier.ripplGlassAccent(CircleShape)
                                else Modifier.ripplGlass(CircleShape, elevated = true)
                            )
                            .clickable(onClick = onFavoriteClick),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = if (isFavorite == true) RipplIcons.HeartFilled else RipplIcons.Heart,
                            contentDescription = "Favorite",
                            tint = if (isFavorite == true) RipplErrorRed else Color.White,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
                if (isSubscribed != null) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .then(
                                if (isSubscribed == true) Modifier.ripplGlassAccent(CircleShape)
                                else Modifier.ripplGlass(CircleShape, elevated = true)
                            )
                            .clickable(onClick = onSubscribeClick),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = RipplIcons.Bell,
                            contentDescription = "Subscribe",
                            tint = if (isSubscribed == true) RipplPrimaryBright else Color.White,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
                if (loadedData != null) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .ripplGlass(shape = CircleShape, elevated = true)
                            .clickable { onShareClick(loadedData) },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = RipplIcons.Share,
                            contentDescription = "Share",
                            tint = Color.White,
                            modifier = Modifier.size(17.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun DetailMetaGlassPill(
    text: String,
    accent: Boolean = false,
    showStar: Boolean = false,
    onClick: (() -> Unit)? = null
) {
    val shape = RoundedCornerShape(12.dp)
    Row(
        modifier = Modifier
            .then(
                if (accent) Modifier.ripplGlassAccent(shape = shape, borderWidth = 0.8.dp)
                else Modifier.ripplGlass(shape = shape, borderWidth = 0.8.dp)
            )
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
            .padding(horizontal = 9.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (showStar) {
            Icon(
                imageVector = RipplIcons.Star,
                contentDescription = null,
                tint = RipplStarYellow,
                modifier = Modifier.size(11.dp)
            )
            Spacer(modifier = Modifier.width(4.dp))
        }
        Text(
            text = text,
            color = Color.White,
            fontSize = 11.sp,
            fontWeight = if (accent) FontWeight.Bold else FontWeight.SemiBold,
            maxLines = 1
        )
    }
}

@Composable
private fun DetailSelectorGlassChip(
    label: String,
    accent: Boolean = false,
    onClick: () -> Unit
) {
    val shape = RoundedCornerShape(16.dp)
    Row(
        modifier = Modifier
            .then(
                if (accent) Modifier.ripplGlassAccent(shape = shape)
                else Modifier.ripplGlass(shape = shape, elevated = true)
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 13.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            color = Color.White,
            fontSize = 12.5.sp,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1
        )
        Spacer(modifier = Modifier.width(5.dp))
        Icon(
            imageVector = RipplIcons.ChevronDown,
            contentDescription = null,
            tint = RipplPrimaryBright,
            modifier = Modifier.size(14.dp)
        )
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun RipplEpisodeGlassCard(
    episode: ResultEpisode,
    fallbackPoster: String?,
    hasDownloadSupport: Boolean,
    onClick: () -> Unit,
    onLongClick: () -> Unit,
    onDownloadClick: () -> Unit,
    onMoreClick: () -> Unit
) {
    val thumb = episode.poster?.takeIf { it.isNotBlank() } ?: fallbackPoster
    val progress = remember(episode.id, episode.position, episode.duration) {
        if (episode.duration > 0L) {
            (episode.position.toFloat() / episode.duration.toFloat()).coerceIn(0f, 1f)
        } else {
            0f
        }
    }
    val isWatched = remember(episode.id, episode.videoWatchState) {
        getVideoWatchState(episode.id) == VideoWatchState.Watched
    }
    val epTitle = episode.name?.takeIf { it.isNotBlank() } ?: "Episode ${episode.episode}"

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .ripplGlass(shape = RoundedCornerShape(16.dp))
            .combinedClickable(
                onClick = onClick,
                onLongClick = onLongClick
            )
            .padding(10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Episode Thumbnail (16:9) with Play Badge & Progress Bar
        Box(
            modifier = Modifier
                .width(126.dp)
                .height(74.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(RipplSurfaceElevated)
        ) {
            if (!thumb.isNullOrBlank()) {
                AsyncImage(
                    model = thumb,
                    contentDescription = epTitle,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            }
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.25f))
            )
            Box(
                modifier = Modifier
                    .align(Alignment.Center)
                    .size(30.dp)
                    .ripplGlass(shape = CircleShape, elevated = true),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = RipplIcons.Play,
                    contentDescription = "Play",
                    tint = Color.White,
                    modifier = Modifier.size(13.dp)
                )
            }

            if (isWatched) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(5.dp)
                        .size(18.dp)
                        .clip(CircleShape)
                        .background(RipplSuccessGreen),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = RipplIcons.Check,
                        contentDescription = "Watched",
                        tint = Color.Black,
                        modifier = Modifier.size(11.dp)
                    )
                }
            }

            if (progress > 0.02f) {
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .fillMaxWidth()
                        .height(3.dp)
                        .background(Color.White.copy(alpha = 0.24f))
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(progress)
                            .height(3.dp)
                            .background(RipplPrimaryBright)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.width(12.dp))

        Column(modifier = Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "EP ${episode.episode}",
                    color = RipplPrimaryBright,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold
                )
                episode.runTime?.takeIf { it > 0 }?.let { mins ->
                    Text(
                        text = " • ${mins}m",
                        color = RipplTextSecondary,
                        fontSize = 11.sp
                    )
                }
            }
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = epTitle,
                color = Color.White,
                fontSize = 13.5.sp,
                fontWeight = FontWeight.SemiBold,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                lineHeight = 17.sp
            )
            episode.description?.takeIf { it.isNotBlank() }?.let { desc ->
                Spacer(modifier = Modifier.height(3.dp))
                Text(
                    text = desc,
                    color = RipplTextSecondary,
                    fontSize = 11.sp,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    lineHeight = 14.5.sp
                )
            }
        }

        Spacer(modifier = Modifier.width(6.dp))

        Column(
            verticalArrangement = Arrangement.spacedBy(6.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            if (hasDownloadSupport) {
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .ripplGlass(shape = CircleShape)
                        .clickable(onClick = onDownloadClick),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = RipplIcons.Download,
                        contentDescription = "Download Episode",
                        tint = Color.White,
                        modifier = Modifier.size(14.dp)
                    )
                }
            }
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .ripplGlass(shape = CircleShape)
                    .clickable(onClick = onMoreClick),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = RipplIcons.MoreVertical,
                    contentDescription = "More Options",
                    tint = RipplTextSecondary,
                    modifier = Modifier.size(14.dp)
                )
            }
        }
    }
}
