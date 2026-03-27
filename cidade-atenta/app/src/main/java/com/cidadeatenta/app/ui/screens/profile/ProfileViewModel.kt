package com.cidadeatenta.app.ui.screens.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.cidadeatenta.app.data.model.Report
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

data class ProfileState(
    val name: String = "Cidadão",
    val email: String = "",
    val avatarUrl: String? = null,
    val verified: Boolean = false,
    val memberSince: String = "2024",
    val totalReports: Int = 0,
    val resolvedReports: Int = 0,
    val impactScore: Int = 0,
    val recentReports: List<Report> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null
)

class ProfileViewModel : ViewModel() {
    private val _state = MutableStateFlow(ProfileState(isLoading = true))
    val state: StateFlow<ProfileState> = _state

    init {
        loadProfile()
    }

    private fun loadProfile() {
        viewModelScope.launch {
            kotlinx.coroutines.delay(400)
            // Mock data — in production, fetches from /api/v1/users/me
            _state.value = ProfileState(
                name = "Guilherme T.",
                email = "guilherme@cidadeatenta.app",
                verified = true,
                memberSince = "2024",
                totalReports = 12,
                resolvedReports = 8,
                impactScore = 4,
                isLoading = false
            )
        }
    }
}
