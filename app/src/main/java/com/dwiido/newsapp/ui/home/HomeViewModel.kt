package com.dwiido.newsapp.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.dwiido.newsapp.NewsApplication
import com.dwiido.newsapp.data.Article
import com.dwiido.newsapp.data.NewsRepository
import com.dwiido.newsapp.data.NewsResult
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

data class HomeState(
    val category: String = "general",
    val articles: List<Article> = emptyList(),
    val page: Int = 1,
    val totalResults: Int = 0,
    val loading: Boolean = false,
    val refreshing: Boolean = false,
    val loadingMore: Boolean = false,
    val error: NewsResult.Error? = null,
    val savedAt: Long = 0,
    val offline: Boolean = false,
    val lastPageSize: Int = 0,
) {
    val canLoadMore get() = lastPageSize > 0 && page * NewsRepository.PAGE_SIZE < minOf(totalResults, 100)
}

class HomeViewModel(private val repo: NewsRepository) : ViewModel() {
    private val _state = MutableStateFlow(HomeState())
    val state: StateFlow<HomeState> = _state

    private var job: Job? = null

    init { load(force = false, refresh = false) }

    fun select(category: String) {
        if (category == _state.value.category) return
        _state.value = HomeState(category = category)
        load(force = false, refresh = false)
    }

    fun refresh() = load(force = true, refresh = true)

    private fun load(force: Boolean, refresh: Boolean) {
        job?.cancel()
        _state.value = _state.value.copy(loading = !refresh, refreshing = refresh, loadingMore = false, error = null)
        job = viewModelScope.launch {
            val s = _state.value
            when (val r = repo.headlines(s.category, 1, force)) {
                is NewsResult.Success -> _state.value = s.copy(
                    lastPageSize = r.articles.size, articles = r.articles, page = 1, totalResults = r.totalResults, loading = false,
                    refreshing = false, savedAt = r.savedAt, offline = r.offline,
                )
                is NewsResult.Error -> _state.value = s.copy(loading = false, refreshing = false, error = r)
            }
        }
    }

    fun loadMore() {
        val s = _state.value
        if (s.loadingMore || s.loading || s.refreshing || !s.canLoadMore) return
        _state.value = s.copy(loadingMore = true, error = null)
        job = viewModelScope.launch {
            val cur = _state.value
            when (val r = repo.headlines(cur.category, cur.page + 1, false)) {
                is NewsResult.Success -> _state.value = cur.copy(
                    articles = (cur.articles + r.articles).distinctBy { it.url },
                    lastPageSize = r.articles.size, page = cur.page + 1, totalResults = r.totalResults, loadingMore = false,
                )
                is NewsResult.Error -> _state.value = cur.copy(loadingMore = false, error = r)
            }
        }
    }

    companion object {
        val Factory = viewModelFactory {
            initializer { HomeViewModel((this[APPLICATION_KEY] as NewsApplication).container.repository) }
        }
    }
}
