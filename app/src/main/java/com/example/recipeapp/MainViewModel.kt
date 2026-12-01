package com.example.recipeapp

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class RecipeState(val list: List<Category> = emptyList(), val loading: Boolean = true, val failed: Boolean = false, val savedCopy: Boolean = false)

class MainViewModel(application: Application, private val source: CategorySource) : AndroidViewModel(application) {
    constructor(application: Application) : this(application, RecipeRepository(application))
    private val current = MutableStateFlow(RecipeState())
    val state = current.asStateFlow()
    private var request: Job? = null

    init { reload() }

    fun reload() {
        request?.cancel()
        current.value = current.value.copy(loading = true, failed = false)
        request = viewModelScope.launch {
            if (current.value.list.isEmpty()) {
                try { source.cached()?.let { current.value = current.value.copy(list = it, savedCopy = true) } }
                catch (e: CancellationException) { throw e }
                catch (_: Exception) { }
            }
            try {
                current.value = RecipeState(list = source.fetch(), loading = false)
            } catch (e: CancellationException) { throw e }
            catch (_: Exception) { current.value = current.value.copy(loading = false, failed = true) }
        }
    }
}
