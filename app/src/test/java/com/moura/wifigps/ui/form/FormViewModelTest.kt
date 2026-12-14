package com.moura.wifigps.ui.form

import androidx.lifecycle.SavedStateHandle
import com.moura.wifigps.data.model.WifiNetwork
import com.moura.wifigps.ui.navigation.WifiGpsRoutes
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class FormViewModelTest {
    @Before
    fun setMainDispatcher() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
    }

    @After
    fun resetMainDispatcher() {
        Dispatchers.resetMain()
    }

    @Test
    fun save_validNewNetwork_persistsTrimmedValuesAndMatchingTimestamps() = runTest {
        val repository = FakeFormNetworkRepository()
        val viewModel = FormViewModel(repository, SavedStateHandle())
        viewModel.updateSsid("  Casa  ")
        viewModel.updateNotes("  Anotações  ")
        viewModel.updateLocationLabel("  Casa da vó  ")
        viewModel.updateLatitude("-19,9167")
        viewModel.updateLongitude("-43.9345")

        viewModel.save()

        val saved = requireNotNull(repository.insertedNetwork)
        assertEquals("Casa", saved.ssid)
        assertEquals("Anotações", saved.notes)
        assertEquals("Casa da vó", saved.locationLabel)
        assertEquals(-19.9167, saved.latitude, 0.00001)
        assertEquals(-43.9345, saved.longitude, 0.00001)
        assertNull(saved.passwordEncrypted)
        assertEquals(saved.createdAt, saved.updatedAt)
        assertEquals(FormEvent.Saved, viewModel.events.first())
    }

    @Test
    fun save_emptySsid_doesNotCallRepositoryAndSetsFieldError() = runTest {
        val repository = FakeFormNetworkRepository()
        val viewModel = FormViewModel(repository, SavedStateHandle())
        viewModel.updateLatitude("0")
        viewModel.updateLongitude("0")

        viewModel.save()

        assertEquals(0, repository.writeCalls)
        assertEquals(FormFieldError.REQUIRED, viewModel.uiState.value.ssidError)
    }

    @Test
    fun save_invalidCoordinate_doesNotCallRepositoryAndSetsFieldError() = runTest {
        val repository = FakeFormNetworkRepository()
        val viewModel = FormViewModel(repository, SavedStateHandle())
        viewModel.updateSsid("Casa")
        viewModel.updateLatitude("90.1")
        viewModel.updateLongitude("0")

        viewModel.save()

        assertEquals(0, repository.writeCalls)
        assertEquals(FormFieldError.OUT_OF_RANGE, viewModel.uiState.value.latitudeError)
    }

    @Test
    fun save_ssidOver32Utf8Bytes_doesNotCallRepository() = runTest {
        val repository = FakeFormNetworkRepository()
        val viewModel = FormViewModel(repository, SavedStateHandle())
        viewModel.updateSsid("é".repeat(17))
        viewModel.updateLatitude("0")
        viewModel.updateLongitude("0")

        viewModel.save()

        assertEquals(0, repository.writeCalls)
        assertEquals(FormFieldError.TOO_LONG, viewModel.uiState.value.ssidError)
    }

    @Test
    fun save_ssidAt32Utf8Bytes_isAccepted() = runTest {
        val repository = FakeFormNetworkRepository()
        val viewModel = FormViewModel(repository, SavedStateHandle())
        val ssid = "é".repeat(16)
        viewModel.updateSsid(ssid)
        viewModel.updateLatitude("0")
        viewModel.updateLongitude("0")

        viewModel.save()

        assertEquals(1, repository.writeCalls)
        assertEquals(ssid, repository.insertedNetwork?.ssid)
        assertNull(viewModel.uiState.value.ssidError)
    }

    @Test
    fun edit_loadsNetworkAndPreservesIdAndCreationTime() = runTest {
        val existing = WifiNetwork(
            id = 14,
            ssid = "Rede antiga",
            notes = "Observação antiga",
            latitude = -23.5,
            longitude = -46.6,
            locationLabel = "Casa",
            createdAt = 1234L,
            updatedAt = 2345L
        )
        val repository = FakeFormNetworkRepository(listOf(existing))
        val viewModel = FormViewModel(
            repository,
            SavedStateHandle(mapOf(WifiGpsRoutes.NETWORK_ID_ARGUMENT to existing.id))
        )

        assertTrue(viewModel.uiState.value.isEditing)
        assertEquals("Rede antiga", viewModel.uiState.value.ssid)
        assertFalse(viewModel.uiState.value.isLoading)

        viewModel.updateSsid("Rede atualizada")
        viewModel.save()

        val updated = requireNotNull(repository.updatedNetwork)
        assertEquals(existing.id, updated.id)
        assertEquals(existing.createdAt, updated.createdAt)
        assertEquals("Rede atualizada", updated.ssid)
        assertTrue(updated.updatedAt > existing.updatedAt)
        assertEquals(FormEvent.Saved, viewModel.events.first())
    }

    @Test
    fun idZero_isTreatedAsNewNetwork() = runTest {
        val repository = FakeFormNetworkRepository()
        val viewModel = FormViewModel(
            repository,
            SavedStateHandle(mapOf(WifiGpsRoutes.NETWORK_ID_ARGUMENT to 0L))
        )
        viewModel.updateSsid("Casa")
        viewModel.updateLatitude("0")
        viewModel.updateLongitude("0")

        viewModel.save()

        assertFalse(viewModel.uiState.value.isEditing)
        assertEquals(1, repository.writeCalls)
        assertNull(repository.insertedNetwork?.passwordEncrypted)
    }

    private class FakeFormNetworkRepository(
        networks: List<WifiNetwork> = emptyList()
    ) : FormNetworkRepository {
        private val networksById = networks.associateBy(WifiNetwork::id)
        var insertedNetwork: WifiNetwork? = null
            private set
        var updatedNetwork: WifiNetwork? = null
            private set
        var writeCalls = 0
            private set

        override suspend fun getNetwork(id: Long): WifiNetwork? = networksById[id]

        override suspend fun insertNetwork(network: WifiNetwork): Long {
            writeCalls += 1
            insertedNetwork = network
            return 1L
        }

        override suspend fun updateNetwork(network: WifiNetwork): Int {
            writeCalls += 1
            updatedNetwork = network
            return 1
        }
    }
}
