package com.moura.wifigps.ui.list

import com.moura.wifigps.data.model.WifiNetwork
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.Assert.assertEquals
import org.junit.After
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class ListViewModelTest {
    @Before
    fun setMainDispatcher() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
    }

    @After
    fun resetMainDispatcher() {
        Dispatchers.resetMain()
    }

    @Test
    fun emptyRepository_emitsEmptyListState() = runTest {
        val viewModel = ListViewModel(FakeListNetworkRepository(emptyList()))

        val state = viewModel.uiState.first { !it.isLoading }

        assertEquals(ListUiState(), state)
    }

    @Test
    fun repositoryWithNetworks_emitsNetworksInState() = runTest {
        val networks = listOf(
            WifiNetwork(
                id = 7,
                ssid = "Rede de casa",
                latitude = -23.5505,
                longitude = -46.6333,
                locationLabel = "Casa"
            )
        )
        val viewModel = ListViewModel(FakeListNetworkRepository(networks))

        val state = viewModel.uiState.first { !it.isLoading }

        assertEquals(ListUiState(networks = networks), state)
    }

    private class FakeListNetworkRepository(
        private val networks: List<WifiNetwork>
    ) : ListNetworkRepository {
        override fun observeNetworks(): Flow<List<WifiNetwork>> = flowOf(networks)
    }
}
