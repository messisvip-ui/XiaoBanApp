package com.xiaoban.app.ui.screens.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.xiaoban.app.data.local.AppDatabase
import com.xiaoban.app.data.local.LocalDataExporter
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import javax.inject.Inject

/**
 * 数据管理 ViewModel。
 */
@HiltViewModel
class DataManageViewModel @Inject constructor(
    private val database: AppDatabase,
    private val dataExporter: LocalDataExporter
) : ViewModel() {

    data class DataManageUiState(
        val isExporting: Boolean = false,
        val isClearing: Boolean = false,
        val lastExportPath: String? = null,
        val message: String? = null,
        val error: String? = null
    )

    private val _uiState = MutableStateFlow(DataManageUiState())
    val uiState: StateFlow<DataManageUiState> = _uiState.asStateFlow()

    fun exportLocalRecords() {
        if (_uiState.value.isExporting) return

        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isExporting = true, message = null, error = null)

            try {
                val file = withContext(Dispatchers.IO) {
                    dataExporter.exportToJsonFile()
                }
                _uiState.value = _uiState.value.copy(
                    isExporting = false,
                    lastExportPath = file.absolutePath,
                    message = "数据已导出"
                )
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isExporting = false,
                    error = "导出失败: ${e.message}"
                )
            }
        }
    }

    fun clearLocalRecords() {
        if (_uiState.value.isClearing) return

        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isClearing = true, message = null, error = null)

            try {
                withContext(Dispatchers.IO) {
                    database.clearAllTables()
                }
                _uiState.value = _uiState.value.copy(
                    isClearing = false,
                    message = "本地记录已清除"
                )
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isClearing = false,
                    error = "清除失败: ${e.message}"
                )
            }
        }
    }

    fun clearNotice() {
        _uiState.value = _uiState.value.copy(message = null, error = null)
    }
}
