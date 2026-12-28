package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.CommandCategory
import com.example.data.DeviceDiagnosticReport
import com.example.data.DeviceInspector
import com.example.data.MainTab
import com.example.data.ProgressPreferences
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class MainUiState(
    val selectedTab: MainTab = MainTab.HOME,
    val isScanning: Boolean = true,
    val report: DeviceDiagnosticReport? = null,
    val completedStepIds: Set<String> = emptySet(),
    val expandedStepId: String? = "step_1_backup",
    val expandedBrandId: String? = null,
    val brandQuery: String = "",
    val selectedCommandCategory: CommandCategory = CommandCategory.ALL,
    val isDarkTheme: Boolean = true,
)

class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val prefs = ProgressPreferences(application.applicationContext)

    private val localState = MutableStateFlow(MainUiState())

    val uiState: StateFlow<MainUiState> = combine(
        localState,
        prefs.completedStepsFlow,
        prefs.darkThemeFlow,
    ) { state, completed, darkTheme ->
        state.copy(
            completedStepIds = completed,
            isDarkTheme = darkTheme,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = MainUiState(),
    )

    init {
        runDeviceScan(initial = true)
    }

    fun selectTab(tab: MainTab) {
        localState.value = localState.value.copy(selectedTab = tab)
    }

    fun runDeviceScan(initial: Boolean = false) {
        if (!initial && localState.value.isScanning) return
        viewModelScope.launch {
            localState.value = localState.value.copy(isScanning = true)
            if (!initial) {
                delay(450L)
            }
            val result = DeviceInspector.inspect()
            val currentExpandedBrand = localState.value.expandedBrandId
                ?: result.matchedBrandKey.takeIf { it.isNotBlank() }
                ?: "pixel"
            localState.value = localState.value.copy(
                isScanning = false,
                report = result,
                expandedBrandId = currentExpandedBrand,
            )
        }
    }

    fun toggleStepCompleted(stepId: String) {
        viewModelScope.launch {
            prefs.toggleStep(stepId)
        }
    }

    fun resetProgress() {
        viewModelScope.launch {
            prefs.resetSteps()
        }
    }

    fun toggleStepExpanded(stepId: String) {
        val current = localState.value.expandedStepId
        localState.value = localState.value.copy(
            expandedStepId = if (current == stepId) null else stepId,
        )
    }

    fun toggleBrandExpanded(brandId: String) {
        val current = localState.value.expandedBrandId
        localState.value = localState.value.copy(
            expandedBrandId = if (current == brandId) null else brandId,
        )
    }

    fun updateBrandQuery(query: String) {
        localState.value = localState.value.copy(brandQuery = query)
    }

    fun selectCommandCategory(category: CommandCategory) {
        localState.value = localState.value.copy(selectedCommandCategory = category)
    }

    fun toggleTheme() {
        val target = !uiState.value.isDarkTheme
        viewModelScope.launch {
            prefs.setDarkTheme(target)
        }
    }
}
