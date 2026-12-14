package com.moura.wifigps.ui.form

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.moura.wifigps.R
import com.moura.wifigps.ui.theme.WifiGPSTheme
import kotlinx.coroutines.flow.collect

@Composable
fun FormScreen(
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: FormViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }
    val unexpectedError = stringResource(R.string.form_unexpected_error)

    LaunchedEffect(viewModel) {
        viewModel.events.collect { event ->
            when (event) {
                FormEvent.Saved -> onBack()
                FormEvent.UnexpectedError -> snackbarHostState.showSnackbar(unexpectedError)
            }
        }
    }

    FormScreenContent(
        uiState = uiState,
        onSsidChange = viewModel::updateSsid,
        onNotesChange = viewModel::updateNotes,
        onLocationLabelChange = viewModel::updateLocationLabel,
        onLatitudeChange = viewModel::updateLatitude,
        onLongitudeChange = viewModel::updateLongitude,
        onSave = viewModel::save,
        onCancel = onBack,
        modifier = modifier,
        snackbarHostState = snackbarHostState
    )
}

@Composable
private fun FormScreenContent(
    uiState: FormUiState,
    onSsidChange: (String) -> Unit,
    onNotesChange: (String) -> Unit,
    onLocationLabelChange: (String) -> Unit,
    onLatitudeChange: (String) -> Unit,
    onLongitudeChange: (String) -> Unit,
    onSave: () -> Unit,
    onCancel: () -> Unit,
    modifier: Modifier = Modifier,
    snackbarHostState: SnackbarHostState = remember { SnackbarHostState() }
) {
    val focusManager = LocalFocusManager.current
    val title = if (uiState.isEditing) {
        stringResource(R.string.edit_registration_title)
    } else {
        stringResource(R.string.registration_title)
    }

    Scaffold(
        modifier = modifier,
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { contentPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(contentPadding)
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.headlineSmall
            )

            OutlinedTextField(
                value = uiState.ssid,
                onValueChange = onSsidChange,
                modifier = Modifier.fillMaxWidth(),
                label = { Text(stringResource(R.string.form_ssid_label)) },
                isError = uiState.ssidError != null,
                supportingText = uiState.ssidError?.let { error ->
                    { Text(stringResource(error.ssidMessage())) }
                },
                singleLine = true,
                keyboardOptions = KeyboardOptions(
                    imeAction = ImeAction.Next
                ),
                keyboardActions = KeyboardActions(
                    onNext = { focusManager.moveFocus(FocusDirection.Down) }
                )
            )

            OutlinedTextField(
                value = uiState.notes,
                onValueChange = onNotesChange,
                modifier = Modifier.fillMaxWidth(),
                label = { Text(stringResource(R.string.form_notes_label)) },
                minLines = 3,
                keyboardOptions = KeyboardOptions(
                    imeAction = ImeAction.Next
                ),
                keyboardActions = KeyboardActions(
                    onNext = { focusManager.moveFocus(FocusDirection.Down) }
                )
            )

            OutlinedTextField(
                value = uiState.locationLabel,
                onValueChange = onLocationLabelChange,
                modifier = Modifier.fillMaxWidth(),
                label = { Text(stringResource(R.string.form_location_label)) },
                singleLine = true,
                keyboardOptions = KeyboardOptions(
                    imeAction = ImeAction.Next
                ),
                keyboardActions = KeyboardActions(
                    onNext = { focusManager.moveFocus(FocusDirection.Down) }
                )
            )

            OutlinedTextField(
                value = uiState.latitude,
                onValueChange = onLatitudeChange,
                modifier = Modifier.fillMaxWidth(),
                label = { Text(stringResource(R.string.form_latitude_label)) },
                isError = uiState.latitudeError != null,
                supportingText = uiState.latitudeError?.let { error ->
                    { Text(stringResource(error.coordinateMessage(isLatitude = true))) }
                },
                singleLine = true,
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Decimal,
                    imeAction = ImeAction.Next
                ),
                keyboardActions = KeyboardActions(
                    onNext = { focusManager.moveFocus(FocusDirection.Down) }
                )
            )

            OutlinedTextField(
                value = uiState.longitude,
                onValueChange = onLongitudeChange,
                modifier = Modifier.fillMaxWidth(),
                label = { Text(stringResource(R.string.form_longitude_label)) },
                isError = uiState.longitudeError != null,
                supportingText = uiState.longitudeError?.let { error ->
                    { Text(stringResource(error.coordinateMessage(isLatitude = false))) }
                },
                singleLine = true,
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Decimal,
                    imeAction = ImeAction.Done
                ),
                keyboardActions = KeyboardActions(
                    onDone = { focusManager.clearFocus() }
                )
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedButton(
                    onClick = onCancel,
                    modifier = Modifier.weight(1f),
                    enabled = !uiState.isSaving
                ) {
                    Text(stringResource(R.string.action_cancel))
                }
                Button(
                    onClick = onSave,
                    modifier = Modifier.weight(1f),
                    enabled = !uiState.isSaving && !uiState.isLoading
                ) {
                    if (uiState.isSaving) {
                        CircularProgressIndicator()
                    } else {
                        Text(stringResource(R.string.action_save))
                    }
                }
            }
        }
    }
}

private fun FormFieldError.ssidMessage(): Int =
    when (this) {
        FormFieldError.REQUIRED -> R.string.form_error_ssid_required
        FormFieldError.TOO_LONG -> R.string.form_error_ssid_too_long
        else -> R.string.form_error_ssid_required
    }

private fun FormFieldError.coordinateMessage(isLatitude: Boolean): Int =
    when (this) {
        FormFieldError.EMPTY -> R.string.form_error_coordinate_empty
        FormFieldError.INVALID -> R.string.form_error_coordinate_invalid
        FormFieldError.OUT_OF_RANGE -> if (isLatitude) {
            R.string.form_error_latitude_range
        } else {
            R.string.form_error_longitude_range
        }
        else -> R.string.form_error_coordinate_invalid
    }

@Preview(showBackground = true)
@Composable
private fun NewNetworkFormPreview() {
    WifiGPSTheme {
        FormScreenContent(
            uiState = FormUiState(),
            onSsidChange = {},
            onNotesChange = {},
            onLocationLabelChange = {},
            onLatitudeChange = {},
            onLongitudeChange = {},
            onSave = {},
            onCancel = {}
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun EditNetworkFormPreview() {
    WifiGPSTheme {
        FormScreenContent(
            uiState = FormUiState(
                ssid = "Rede de casa",
                notes = "Perto da sala",
                locationLabel = "Casa",
                latitude = "-23,5505",
                longitude = "-46,6333",
                isEditing = true
            ),
            onSsidChange = {},
            onNotesChange = {},
            onLocationLabelChange = {},
            onLatitudeChange = {},
            onLongitudeChange = {},
            onSave = {},
            onCancel = {}
        )
    }
}
