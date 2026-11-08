package com.example.apiapplication.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.apiapplication.data.db.CourseEntity
import com.example.apiapplication.data.db.PdfEntity
import com.example.apiapplication.data.db.ScoreEntity
import com.example.apiapplication.data.repository.AppRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.io.IOException

sealed interface SyncState {
    data object Idle : SyncState
    data object Loading : SyncState
    data object Success : SyncState
    data class Error(val message: String) : SyncState
}

class ScoresViewModel(private val repo: AppRepository) : ViewModel() {

    val scores: StateFlow<List<ScoreEntity>> = repo.scores
        .catch { emit(emptyList()) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    private val _syncState = MutableStateFlow<SyncState>(SyncState.Idle)
    val syncState: StateFlow<SyncState> = _syncState.asStateFlow()

    init {
        refresh()
    }

    fun refresh() {
        if (_syncState.value == SyncState.Loading) return
        _syncState.value = SyncState.Loading
        viewModelScope.launch {
            try {
                repo.syncScores()
                _syncState.value = SyncState.Success
            } catch (e: IOException) {
                _syncState.value = SyncState.Error("Network error - showing saved data")
            } catch (e: Exception) {
                _syncState.value = SyncState.Error("Failed to sync: ${e.message}")
            }
        }
    }
}

class PdfsViewModel(private val repo: AppRepository) : ViewModel() {

    val pdfs: StateFlow<List<PdfEntity>> = repo.pdfs
        .catch { emit(emptyList()) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    private val _syncState = MutableStateFlow<SyncState>(SyncState.Idle)
    val syncState: StateFlow<SyncState> = _syncState.asStateFlow()

    init {
        refresh()
    }

    fun refresh() {
        if (_syncState.value == SyncState.Loading) return
        _syncState.value = SyncState.Loading
        viewModelScope.launch {
            try {
                repo.syncPdfs()
                _syncState.value = SyncState.Success
            } catch (e: IOException) {
                _syncState.value = SyncState.Error("Network error - showing saved data")
            } catch (e: Exception) {
                _syncState.value = SyncState.Error("Failed to sync: ${e.message}")
            }
        }
    }
}

class CoursesViewModel(private val repo: AppRepository) : ViewModel() {

    val courses: StateFlow<List<CourseEntity>> = repo.courses
        .catch { emit(emptyList()) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    private val _syncState = MutableStateFlow<SyncState>(SyncState.Idle)
    val syncState: StateFlow<SyncState> = _syncState.asStateFlow()

    init {
        refresh()
    }

    fun refresh() {
        if (_syncState.value == SyncState.Loading) return
        _syncState.value = SyncState.Loading
        viewModelScope.launch {
            try {
                repo.syncCourses()
                _syncState.value = SyncState.Success
            } catch (e: IOException) {
                _syncState.value = SyncState.Error("Network error - showing saved data")
            } catch (e: Exception) {
                _syncState.value = SyncState.Error("Failed to sync: ${e.message}")
            }
        }
    }
}
