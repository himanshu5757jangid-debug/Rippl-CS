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
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.lagradost.cloudstream3.APIHolder.apis
import com.lagradost.cloudstream3.SearchResponse
import com.lagradost.cloudstream3.mvvm.Resource
import com.lagradost.cloudstream3.ui.search.ExpandableSearchList
import com.lagradost.cloudstream3.ui.search.SearchViewModel

@Composable
fun RipplExploreScreen(
    searchViewModel: SearchViewModel,
    initialQuery: String? = null,
    onOpenSearchResponse: (SearchResponse) -> Unit,
    onOpenExtensionsClick: () -> Unit
) {
    val keyboardController = LocalSoftwareKeyboardController.current
    val searchResource by searchViewModel.searchResponse.observeAsRipplState(
        Resource.Success(ExpandableSearchList(emptyList(), 0, false))
    )
    val groupedMap by searchViewModel.currentSearch.observeAsRipplState(emptyMap())
    val historyItems by searchViewModel.currentHistory.observeAsRipplState(emptyList())
    val suggestions by searchViewModel.searchSuggestions.observeAsRipplState(emptyList())

    var query by remember { mutableStateOf(initialQuery ?: searchViewModel.lastQuery.orEmpty()) }
    var selectedProvider by remember { mutableStateOf<String?>(null) } // null = All Providers
    var gridViewMode by remember { mutableStateOf(false) }

    val availableProviders = remember(groupedMap.size) {
        apis.withLock { apis.map { it.name }.distinct().sorted() }
    }

    fun triggerSearch(text: String, providerFilter: String? = selectedProvider) {
        val clean = text.trim()
        query = clean
        searchViewModel.clearSuggestions()
        keyboardController?.hide()
        if (clean.length <= 1) {
            searchViewModel.clearSearch()
            return
        }
        searchViewModel.reloadRepos()
        val activeSet = if (providerFilter != null) setOf(providerFilter) else emptySet()
        searchViewModel.searchAndCancel(
            query = clean,
            providersActive = activeSet,
            ignoreSettings = providerFilter == null,
            isQuickSearch = false
        )
    }

    LaunchedEffect(Unit) {
        searchViewModel.reloadRepos()
        searchViewModel.updateHistory()
    }

    LaunchedEffect(initialQuery) {
        if (!initialQuery.isNullOrBlank()) {
            triggerSearch(initialQuery)
        }
    }

    val isSearching = searchResource is Resource.Loading
    val providerRows = remember(groupedMap) {
        groupedMap.entries
            .map { (name, exp) -> name to exp.list.toList() }
            .filter { it.second.isNotEmpty() }
    }
    val unifiedResults = remember(searchResource, providerRows) {
        val fromRes = (searchResource as? Resource.Success)?.value?.list.orEmpty()
        if (fromRes.isNotEmpty()) fromRes else providerRows.flatMap { it.second }.distinctBy { it.url }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(RipplBackground)
            .statusBarsPadding()
    ) {
        // Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "Explore",
                    color = Color.White,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.ExtraBold
                )
                Text(
                    text = "Direct search across ${availableProviders.size} active providers",
                    color = RipplTextSecondary,
                    fontSize = 12.sp
                )
            }

            // Grid vs Grouped Row Toggle
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(14.dp))
                    .background(RipplSurface)
                    .border(1.dp, RipplBorderSubtle, RoundedCornerShape(14.dp))
                    .clickable { gridViewMode = !gridViewMode }
                    .padding(horizontal = 10.dp, vertical = 7.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = if (gridViewMode) RipplIcons.ListRows else RipplIcons.Grid,
                    contentDescription = "Toggle View",
                    tint = RipplPrimary,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(5.dp))
                Text(
                    text = if (gridViewMode) "Rows" else "Grid",
                    color = Color.White,
                    fontSize = 11.5.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }

        // Glass Pill Search Bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .height(50.dp)
                .clip(RoundedCornerShape(25.dp))
                .background(RipplSurface)
                .border(
                    1.dp,
                    if (query.isNotBlank()) RipplPrimary.copy(alpha = 0.7f) else RipplBorderSubtle,
                    RoundedCornerShape(25.dp)
                )
                .padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = RipplIcons.Search,
                contentDescription = "Search",
                tint = RipplPrimary,
                modifier = Modifier.size(19.dp)
            )
            Spacer(modifier = Modifier.width(10.dp))
            Box(modifier = Modifier.weight(1f)) {
                if (query.isEmpty()) {
                    Text(
                        text = "Search movies, web series, anime...",
                        color = RipplTextSecondary,
                        fontSize = 14.sp
                    )
                }
                BasicTextField(
                    value = query,
                    onValueChange = { next ->
                        query = next
                        searchViewModel.fetchSuggestions(next)
                    },
                    singleLine = true,
                    textStyle = TextStyle(color = Color.White, fontSize = 14.5.sp),
                    cursorBrush = SolidColor(RipplPrimary),
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                    keyboardActions = KeyboardActions(onSearch = { triggerSearch(query) }),
                    modifier = Modifier.fillMaxWidth()
                )
            }
            if (isSearching) {
                CircularProgressIndicator(
                    color = RipplPrimary,
                    strokeWidth = 2.dp,
                    modifier = Modifier.size(17.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
            }
            if (query.isNotEmpty()) {
                Box(
                    modifier = Modifier
                        .size(26.dp)
                        .clip(CircleShape)
                        .background(RipplSurfaceElevated)
                        .clickable {
                            query = ""
                            searchViewModel.clearSuggestions()
                            searchViewModel.clearSearch()
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = RipplIcons.Close,
                        contentDescription = "Clear",
                        tint = Color.White,
                        modifier = Modifier.size(14.dp)
                    )
                }
            }
        }

        // Provider Filter Chips
        if (availableProviders.isNotEmpty()) {
            Spacer(modifier = Modifier.height(12.dp))
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                item(key = "prov_all") {
                    RipplGlassChip(
                        label = "All (${availableProviders.size})",
                        selected = selectedProvider == null,
                        onClick = {
                            selectedProvider = null
                            if (query.length > 1) triggerSearch(query, null)
                        }
                    )
                }
                items(availableProviders, key = { "prov_$it" }) { prov ->
                    RipplGlassChip(
                        label = prov,
                        selected = selectedProvider == prov,
                        onClick = {
                            selectedProvider = prov
                            if (query.length > 1) triggerSearch(query, prov)
                        }
                    )
                }
            }
        }

        // Live Debounced Suggestions
        if (suggestions.isNotEmpty() && query.isNotBlank() && !isSearching) {
            Spacer(modifier = Modifier.height(8.dp))
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(7.dp)
            ) {
                items(suggestions.take(8), key = { "sug_$it" }) { suggestion ->
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(14.dp))
                            .background(RipplPrimarySoft)
                            .border(0.75.dp, RipplPrimary.copy(alpha = 0.5f), RoundedCornerShape(14.dp))
                            .clickable { triggerSearch(suggestion) }
                            .padding(horizontal = 11.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = suggestion,
                            color = Color.White,
                            fontSize = 12.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Main Content Body
        when {
            availableProviders.isEmpty() -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "No CloudStream plugins installed",
                            color = Color.White,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Add a repository in Extensions to unlock instant multi-provider search.",
                            color = RipplTextSecondary,
                            fontSize = 12.5.sp
                        )
                        Spacer(modifier = Modifier.height(14.dp))
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(20.dp))
                                .background(RipplPrimary)
                                .clickable(onClick = onOpenExtensionsClick)
                                .padding(horizontal = 18.dp, vertical = 10.dp)
                        ) {
                            Text("Open Extensions", color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            query.isBlank() && unifiedResults.isEmpty() -> {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 116.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    if (historyItems.isNotEmpty()) {
                        item {
                            Text(
                                text = "RECENT SEARCHES",
                                color = RipplTextSecondary,
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 0.8.sp
                            )
                        }
                        items(historyItems.take(12), key = { it.key }) { hist ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(RipplSurface)
                                    .border(1.dp, RipplBorderSubtle, RoundedCornerShape(14.dp))
                                    .clickable { triggerSearch(hist.searchText) }
                                    .padding(horizontal = 14.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = RipplIcons.Clock,
                                    contentDescription = null,
                                    tint = RipplTextSecondary,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Text(
                                    text = hist.searchText,
                                    color = Color.White,
                                    fontSize = 14.sp,
                                    modifier = Modifier.weight(1f),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Icon(
                                    imageVector = RipplIcons.ChevronRight,
                                    contentDescription = null,
                                    tint = RipplTextSecondary,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    } else {
                        item {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = 64.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "Type a movie, series, or anime title to search all installed providers.",
                                    color = RipplTextSecondary,
                                    fontSize = 13.sp
                                )
                            }
                        }
                    }
                }
            }

            isSearching && unifiedResults.isEmpty() -> {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        CircularProgressIndicator(color = RipplPrimary)
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = "Searching ${selectedProvider ?: "all installed providers"}...",
                            color = RipplTextSecondary,
                            fontSize = 13.sp
                        )
                    }
                }
            }

            unifiedResults.isEmpty() -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "No results found for \"$query\". Try switching to All providers above.",
                        color = RipplTextSecondary,
                        fontSize = 13.5.sp
                    )
                }
            }

            gridViewMode -> {
                LazyVerticalGrid(
                    columns = GridCells.Fixed(3),
                    contentPadding = PaddingValues(start = 14.dp, end = 14.dp, bottom = 116.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(
                        items = unifiedResults,
                        key = { "grid_${it.apiName}_${it.url}" }
                    ) { item ->
                        RipplPosterCard(
                            item = item,
                            width = 112.dp,
                            badgeOverride = item.apiName.take(10),
                            onClick = { onOpenSearchResponse(item) }
                        )
                    }
                }
            }

            else -> {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(bottom = 116.dp),
                    verticalArrangement = Arrangement.spacedBy(20.dp)
                ) {
                    items(
                        items = providerRows,
                        key = { "row_${it.first}" }
                    ) { (providerName, list) ->
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            RipplSectionHeader(
                                title = providerName,
                                subtitle = "${list.size} results"
                            )
                            LazyRow(
                                contentPadding = PaddingValues(horizontal = 16.dp),
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                items(
                                    items = list,
                                    key = { "${providerName}_${it.url}" }
                                ) { card ->
                                    RipplPosterCard(
                                        item = card,
                                        onClick = { onOpenSearchResponse(card) }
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
