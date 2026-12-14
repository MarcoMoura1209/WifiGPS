package com.moura.wifigps.ui.form

import com.moura.wifigps.data.model.WifiNetwork

interface FormNetworkRepository {
    suspend fun getNetwork(id: Long): WifiNetwork?

    suspend fun insertNetwork(network: WifiNetwork): Long

    suspend fun updateNetwork(network: WifiNetwork): Int
}
