package com.moura.wifigps.ui.list

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.moura.wifigps.data.model.WifiNetwork
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

data class ListUiState(
    val networks: List<WifiNetwork> = emptyList(),
    val isLoading: Boolean = false
)

interface ListNetworkRepository {
    fun observeNetworks(): Flow<List<WifiNetwork>>
}

@HiltViewModel
class ListViewModel @Inject constructor(
    repository: ListNetworkRepository
) : ViewModel() {
    val uiState = repository.observeNetworks()
        .map { networks ->
            ListUiState(networks = networks)
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = ListUiState(isLoading = true)
        )
}
