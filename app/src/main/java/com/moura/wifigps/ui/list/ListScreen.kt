package com.moura.wifigps.ui.list

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.moura.wifigps.R
import com.moura.wifigps.data.model.WifiNetwork
import com.moura.wifigps.ui.theme.WifiGPSTheme

@Composable
fun ListScreen(
    onAddClick: () -> Unit,
    onEditClick: (Long) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: ListViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()

    ListScreenContent(
        uiState = uiState,
        onAddClick = onAddClick,
        onEditClick = onEditClick,
        modifier = modifier
    )
}

@Composable
private fun ListScreenContent(
    uiState: ListUiState,
    onAddClick: () -> Unit,
    onEditClick: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    val addNetworkDescription = stringResource(R.string.action_add_network)

    Scaffold(
        modifier = modifier,
        floatingActionButton = {
            FloatingActionButton(onClick = onAddClick) {
                Text(
                    text = "+",
                    modifier = Modifier.semantics {
                        contentDescription = addNetworkDescription
                    }
                )
            }
        }
    ) { contentPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(contentPadding)
        ) {
            Text(
                text = stringResource(R.string.list_title),
                style = MaterialTheme.typography.headlineSmall,
                modifier = Modifier.padding(horizontal = 24.dp, vertical = 16.dp)
            )

            when {
                uiState.isLoading -> LoadingContent()
                uiState.networks.isEmpty() -> EmptyContent(onAddClick)
                else -> NetworkList(
                    networks = uiState.networks,
                    onEditClick = onEditClick
                )
            }
        }
    }
}

@Composable
private fun LoadingContent() {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            CircularProgressIndicator()
            Text(
                text = stringResource(R.string.list_loading),
                modifier = Modifier.padding(top = 12.dp)
            )
        }
    }
}

@Composable
private fun EmptyContent(onAddClick: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = stringResource(R.string.list_empty_title),
            style = MaterialTheme.typography.titleLarge
        )
        Text(
            text = stringResource(R.string.list_empty_message),
            modifier = Modifier.padding(top = 8.dp, bottom = 24.dp)
        )
        Button(onClick = onAddClick) {
            Text(text = stringResource(R.string.action_add_network))
        }
    }
}

@Composable
private fun NetworkList(
    networks: List<WifiNetwork>,
    onEditClick: (Long) -> Unit
) {
    LazyColumn(
        contentPadding = PaddingValues(bottom = 88.dp)
    ) {
        items(
            items = networks,
            key = WifiNetwork::id
        ) { network ->
            ListItem(
                headlineContent = { Text(text = network.ssid) },
                supportingContent = network.locationLabel
                    .takeIf(String::isNotBlank)
                    ?.let { label -> ({ Text(text = label) }) },
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onEditClick(network.id) }
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun EmptyListPreview() {
    WifiGPSTheme {
        ListScreenContent(
            uiState = ListUiState(),
            onAddClick = {},
            onEditClick = {}
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun ListWithNetworksPreview() {
    WifiGPSTheme {
        ListScreenContent(
            uiState = ListUiState(
                networks = listOf(
                    WifiNetwork(
                        id = 1,
                        ssid = "Rede de casa",
                        latitude = -23.5505,
                        longitude = -46.6333,
                        locationLabel = "Casa"
                    ),
                    WifiNetwork(
                        id = 2,
                        ssid = "Rede do trabalho",
                        latitude = -23.5614,
                        longitude = -46.6559
                    )
                )
            ),
            onAddClick = {},
            onEditClick = {}
        )
    }
}
