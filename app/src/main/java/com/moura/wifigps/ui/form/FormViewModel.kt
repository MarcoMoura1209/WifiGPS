package com.moura.wifigps.ui.form

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.moura.wifigps.data.model.WifiNetwork
import com.moura.wifigps.ui.navigation.WifiGpsRoutes
import com.moura.wifigps.util.geo.CoordinateParseError
import com.moura.wifigps.util.geo.CoordinateParseResult
import com.moura.wifigps.util.geo.CoordinateParser
import dagger.hilt.android.lifecycle.HiltViewModel
import java.util.concurrent.CancellationException
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

enum class FormFieldError {
    REQUIRED,
    TOO_LONG,
    EMPTY,
    INVALID,
    OUT_OF_RANGE
}

data class FormUiState(
    val ssid: String = "",
    val notes: String = "",
    val locationLabel: String = "",
    val latitude: String = "",
    val longitude: String = "",
    val ssidError: FormFieldError? = null,
    val latitudeError: FormFieldError? = null,
    val longitudeError: FormFieldError? = null,
    val isEditing: Boolean = false,
    val isLoading: Boolean = false,
    val isSaving: Boolean = false
)

sealed interface FormEvent {
    data object Saved : FormEvent
    data object UnexpectedError : FormEvent
}

@HiltViewModel
class FormViewModel @Inject constructor(
    private val repository: FormNetworkRepository,
    savedStateHandle: SavedStateHandle
) : ViewModel() {
    private val networkId = savedStateHandle
        .get<Long>(WifiGpsRoutes.NETWORK_ID_ARGUMENT)
        ?.takeIf { it > 0L }
    private var originalNetwork: WifiNetwork? = null

    private val _uiState = MutableStateFlow(
        FormUiState(
            isEditing = networkId != null,
            isLoading = networkId != null
        )
    )
    val uiState = _uiState.asStateFlow()

    private val eventChannel = Channel<FormEvent>(Channel.BUFFERED)
    val events = eventChannel.receiveAsFlow()

    init {
        networkId?.let(::loadNetwork)
    }

    fun updateSsid(value: String) {
        _uiState.update { it.copy(ssid = value, ssidError = null) }
    }

    fun updateNotes(value: String) {
        _uiState.update { it.copy(notes = value) }
    }

    fun updateLocationLabel(value: String) {
        _uiState.update { it.copy(locationLabel = value) }
    }

    fun updateLatitude(value: String) {
        _uiState.update { it.copy(latitude = value, latitudeError = null) }
    }

    fun updateLongitude(value: String) {
        _uiState.update { it.copy(longitude = value, longitudeError = null) }
    }

    fun save() {
        if (_uiState.value.isSaving || _uiState.value.isLoading) return

        val currentState = _uiState.value
        val ssid = currentState.ssid.trim()
        val ssidError = when {
            ssid.isEmpty() -> FormFieldError.REQUIRED
            ssid.toByteArray(Charsets.UTF_8).size > MAX_SSID_BYTES -> FormFieldError.TOO_LONG
            else -> null
        }
        val latitude = CoordinateParser.parseLatitude(currentState.latitude)
        val longitude = CoordinateParser.parseLongitude(currentState.longitude)
        val latitudeError = latitude.toFieldError()
        val longitudeError = longitude.toFieldError()

        _uiState.update {
            it.copy(
                ssidError = ssidError,
                latitudeError = latitudeError,
                longitudeError = longitudeError
            )
        }
        if (ssidError != null || latitudeError != null || longitudeError != null) return

        if (latitude !is CoordinateParseResult.Success ||
            longitude !is CoordinateParseResult.Success
        ) {
            return
        }
        val latitudeValue = latitude.value
        val longitudeValue = longitude.value
        val now = System.currentTimeMillis()
        val network = originalNetwork?.copy(
            ssid = ssid,
            notes = currentState.notes.trim(),
            latitude = latitudeValue,
            longitude = longitudeValue,
            locationLabel = currentState.locationLabel.trim(),
            passwordEncrypted = null,
            updatedAt = now
        ) ?: WifiNetwork(
            ssid = ssid,
            notes = currentState.notes.trim(),
            latitude = latitudeValue,
            longitude = longitudeValue,
            locationLabel = currentState.locationLabel.trim(),
            passwordEncrypted = null,
            createdAt = now,
            updatedAt = now
        )

        viewModelScope.launch {
            _uiState.update { it.copy(isSaving = true) }
            try {
                if (networkId == null) {
                    repository.insertNetwork(network)
                } else if (repository.updateNetwork(network) == 0) {
                    eventChannel.send(FormEvent.UnexpectedError)
                    return@launch
                }
                eventChannel.send(FormEvent.Saved)
            } catch (exception: Exception) {
                if (exception is CancellationException) throw exception
                eventChannel.send(FormEvent.UnexpectedError)
            } finally {
                _uiState.update { it.copy(isSaving = false) }
            }
        }
    }

    private fun loadNetwork(id: Long) {
        viewModelScope.launch {
            try {
                val network = repository.getNetwork(id)
                if (network == null) {
                    eventChannel.send(FormEvent.UnexpectedError)
                } else {
                    originalNetwork = network
                    _uiState.update {
                        it.copy(
                            ssid = network.ssid,
                            notes = network.notes,
                            locationLabel = network.locationLabel,
                            latitude = network.latitude.toString(),
                            longitude = network.longitude.toString(),
                            isLoading = false
                        )
                    }
                }
            } catch (exception: Exception) {
                if (exception is CancellationException) throw exception
                eventChannel.send(FormEvent.UnexpectedError)
            } finally {
                _uiState.update { it.copy(isLoading = false) }
            }
        }
    }

    private fun CoordinateParseResult.toFieldError(): FormFieldError? =
        when (this) {
            is CoordinateParseResult.Success -> null
            is CoordinateParseResult.Error -> when (reason) {
                CoordinateParseError.EMPTY -> FormFieldError.EMPTY
                CoordinateParseError.INVALID -> FormFieldError.INVALID
                CoordinateParseError.OUT_OF_RANGE -> FormFieldError.OUT_OF_RANGE
            }
        }

    private companion object {
        const val MAX_SSID_BYTES = 32
    }
}
