package com.moura.wifigps.ui.form

import com.moura.wifigps.data.model.WifiNetwork
import com.moura.wifigps.data.repository.WifiRepository
import javax.inject.Inject

class FormNetworkRepositoryAdapter @Inject constructor(
    private val wifiRepository: WifiRepository
) : FormNetworkRepository {
    override suspend fun getNetwork(id: Long): WifiNetwork? =
        wifiRepository.getNetwork(id)

    override suspend fun insertNetwork(network: WifiNetwork): Long =
        wifiRepository.insertNetwork(network, password = null)

    override suspend fun updateNetwork(network: WifiNetwork): Int =
        wifiRepository.updateNetwork(network, password = null)
}
