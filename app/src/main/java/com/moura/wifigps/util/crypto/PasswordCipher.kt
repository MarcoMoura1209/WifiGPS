package com.moura.wifigps.util.crypto

interface PasswordCipher {
    fun encrypt(plainText: String): String

    fun decrypt(encrypted: String): String
}
