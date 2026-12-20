package com.dwiido.newsapp.ui.search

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
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

data class SearchState(
    val query: String = "",
    val sortBy: String = "publishedAt",
    val articles: List<Article> = emptyList(),
    val page: Int = 1,
    val totalResults: Int = 0,
    val loading: Boolean = false,
    val loadingMore: Boolean = false,
    val error: NewsResult.Error? = null,
    val searched: Boolean = false,
    val browse: List<Article> = emptyList(),
    val lastPageSize: Int = 0,
) {
    val canLoadMore get() = lastPageSize > 0 && page * NewsRepository.PAGE_SIZE < minOf(totalResults, 100)
}

class SearchViewModel(private val repo: NewsRepository) : ViewModel() {
    private val _state = MutableStateFlow(SearchState())
    val state: StateFlow<SearchState> = _state

    private var job: Job? = null

    init {
        viewModelScope.launch {
            (repo.headlines("general", 1) as? NewsResult.Success)?.let { _state.value = _state.value.copy(browse = it.articles) }
        }
    }

    fun onQuery(q: String) {
        _state.value = _state.value.copy(query = q)
        run(debounceMs = 400)
    }

    fun onSort(sortBy: String) {
        if (sortBy == _state.value.sortBy) return
        _state.value = _state.value.copy(sortBy = sortBy)
        run(debounceMs = 0)
    }

    fun retry() = run(debounceMs = 0)

    private fun run(debounceMs: Long) {
        job?.cancel()
        val s = _state.value
        val q = s.query.trim()
        if (q.length < 2) {
            _state.value = s.copy(articles = emptyList(), loading = false, loadingMore = false, error = null, searched = false)
            return
        }
        _state.value = s.copy(loading = true, loadingMore = false, error = null)
        job = viewModelScope.launch {
            delay(debounceMs)
            val r = repo.search(q, s.sortBy, 1)
            _state.value = when (r) {
                is NewsResult.Success -> _state.value.copy(
                    lastPageSize = r.articles.size, articles = r.articles, page = 1, totalResults = r.totalResults, loading = false, searched = true,
                )
                is NewsResult.Error -> _state.value.copy(articles = emptyList(), loading = false, error = r, searched = true)
            }
        }
    }

    fun loadMore() {
        val s = _state.value
        if (s.loadingMore || s.loading || !s.canLoadMore) return
        _state.value = s.copy(loadingMore = true, error = null)
        job = viewModelScope.launch {
            val r = repo.search(s.query.trim(), s.sortBy, s.page + 1)
            _state.value = when (r) {
                is NewsResult.Success -> _state.value.copy(
                    articles = (s.articles + r.articles).distinctBy { it.url },
                    lastPageSize = r.articles.size, page = s.page + 1, totalResults = r.totalResults, loadingMore = false,
                )
                is NewsResult.Error -> _state.value.copy(loadingMore = false, error = r)
            }
        }
    }

    companion object {
        val Factory = viewModelFactory {
            initializer { SearchViewModel((this[APPLICATION_KEY] as NewsApplication).container.repository) }
        }
    }
}
