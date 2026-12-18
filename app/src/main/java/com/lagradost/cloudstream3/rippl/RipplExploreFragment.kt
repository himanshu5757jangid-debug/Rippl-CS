package com.lagradost.cloudstream3.rippl

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.ViewCompositionStrategy
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import com.lagradost.cloudstream3.MainActivity
import com.lagradost.cloudstream3.R
import com.lagradost.cloudstream3.ui.search.SearchFragment
import com.lagradost.cloudstream3.ui.search.SearchViewModel
import com.lagradost.cloudstream3.utils.AppContextUtils.loadSearchResult
import com.lagradost.cloudstream3.utils.UIHelper.navigate

class RipplExploreFragment : Fragment() {
    private val searchViewModel: SearchViewModel by activityViewModels()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        val pendingQuery = MainActivity.nextSearchQuery?.also {
            MainActivity.nextSearchQuery = null
        } ?: arguments?.getString(SearchFragment.SEARCH_QUERY)?.takeIf { it.isNotBlank() }

        return ComposeView(requireContext()).apply {
            setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnViewTreeLifecycleDestroyed)
            setContent {
                RipplTheme {
                    RipplExploreScreen(
                        searchViewModel = searchViewModel,
                        initialQuery = pendingQuery,
                        onOpenSearchResponse = { item ->
                            activity?.loadSearchResult(item)
                        },
                        onOpenExtensionsClick = {
                            activity?.navigate(R.id.navigation_settings_extensions)
                        }
                    )
                }
            }
        }
    }
}
