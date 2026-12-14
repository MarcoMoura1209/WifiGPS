package com.moura.wifigps.util.crypto

import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class CryptoManagerTest {
    private val cryptoManager = CryptoManager()

    @Test
    fun encryptAndDecrypt_roundTrips() {
        val encrypted = cryptoManager.encrypt("wifi-password")

        assertEquals("wifi-password", cryptoManager.decrypt(encrypted))
    }

    @Test
    fun encrypt_usesDifferentIvForEachCall() {
        val first = cryptoManager.encrypt("wifi-password")
        val second = cryptoManager.encrypt("wifi-password")

        assertNotEquals(first, second)
    }
}
