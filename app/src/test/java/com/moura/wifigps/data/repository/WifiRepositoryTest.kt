package com.moura.wifigps.data.repository

import com.moura.wifigps.data.db.WifiNetworkDao
import com.moura.wifigps.data.model.WifiNetwork
import com.moura.wifigps.util.crypto.PasswordCipher
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class WifiRepositoryTest {
    @Test
    fun observeNetworksSortedByDistance_emitsNearestFirst() = runBlocking {
        val networks = listOf(
            WifiNetwork(ssid = "Far", latitude = 1.0, longitude = 0.0),
            WifiNetwork(ssid = "Near", latitude = 0.1, longitude = 0.0)
        )
        val repository = WifiRepository(FakeWifiNetworkDao(networks), FakePasswordCipher())

        val sortedNetworks = repository.observeNetworksSortedByDistance(
            latitude = 0.0,
            longitude = 0.0
        ).first()

        assertEquals(listOf("Near", "Far"), sortedNetworks.map(WifiNetwork::ssid))
    }

    @Test
    fun insertNetwork_encryptsPasswordAndStoresOnlyCiphertext() = runBlocking {
        val dao = FakeWifiNetworkDao()
        val repository = WifiRepository(dao, FakePasswordCipher())
        val network = WifiNetwork(
            ssid = "Home",
            latitude = 1.0,
            longitude = 2.0,
            passwordEncrypted = "stale-value"
        )

        repository.insertNetwork(network, "secret")

        assertEquals("encrypted:secret", dao.insertedNetwork?.passwordEncrypted)
        assertEquals("Home", dao.insertedNetwork?.ssid)
    }

    @Test
    fun insertNetwork_storesNullForEmptyPassword() = runBlocking {
        val dao = FakeWifiNetworkDao()
        val repository = WifiRepository(dao, FakePasswordCipher())

        repository.insertNetwork(
            WifiNetwork(ssid = "Open", latitude = 1.0, longitude = 2.0),
            ""
        )

        assertNull(dao.insertedNetwork?.passwordEncrypted)
    }

    @Test
    fun getPassword_decryptsOnlyWhenRequested() = runBlocking {
        val cipher = FakePasswordCipher()
        val dao = FakeWifiNetworkDao(
            networks = listOf(
                WifiNetwork(
                    id = 4,
                    ssid = "Home",
                    latitude = 1.0,
                    longitude = 2.0,
                    passwordEncrypted = "encrypted:secret"
                )
            )
        )
        val repository = WifiRepository(dao, cipher)

        assertEquals(0, cipher.decryptCalls)
        assertEquals("secret", repository.getPassword(4))
        assertEquals(1, cipher.decryptCalls)
    }

    private class FakeWifiNetworkDao(
        private val networks: List<WifiNetwork> = emptyList()
    ) : WifiNetworkDao {
        var insertedNetwork: WifiNetwork? = null
            private set

        override suspend fun insert(network: WifiNetwork): Long =
            1L.also { insertedNetwork = network }

        override fun observeAll(): Flow<List<WifiNetwork>> =
            kotlinx.coroutines.flow.flowOf(networks)

        override suspend fun getById(id: Long): WifiNetwork? =
            networks.firstOrNull { it.id == id }

        override suspend fun update(network: WifiNetwork): Int =
            1

        override suspend fun delete(network: WifiNetwork): Int =
            throw UnsupportedOperationException()
    }

    private class FakePasswordCipher : PasswordCipher {
        var decryptCalls = 0
            private set

        override fun encrypt(plainText: String): String = "encrypted:$plainText"

        override fun decrypt(encrypted: String): String {
            decryptCalls += 1
            return encrypted.removePrefix("encrypted:")
        }
    }
}
