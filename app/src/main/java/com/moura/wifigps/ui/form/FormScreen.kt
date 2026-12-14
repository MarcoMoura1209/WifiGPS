package com.moura.wifigps.ui.form

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.moura.wifigps.R

@Composable
fun FormScreen(
    networkId: Long?,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val title = if (networkId == null) {
        stringResource(R.string.registration_title)
    } else {
        stringResource(R.string.edit_registration_title)
    }
    val placeholder = if (networkId == null) {
        stringResource(R.string.registration_placeholder)
    } else {
        stringResource(R.string.edit_registration_placeholder)
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(text = title, style = MaterialTheme.typography.headlineSmall)
        Text(
            text = placeholder,
            modifier = Modifier.padding(top = 8.dp, bottom = 24.dp)
        )
        Button(onClick = onBack) {
            Text(text = stringResource(R.string.action_back))
        }
    }
}
