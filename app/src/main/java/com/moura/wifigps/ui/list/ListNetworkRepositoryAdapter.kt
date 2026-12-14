package com.moura.wifigps.ui.list

import com.moura.wifigps.data.repository.WifiRepository
import com.moura.wifigps.data.model.WifiNetwork
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class ListNetworkRepositoryAdapter @Inject constructor(
    private val wifiRepository: WifiRepository
) : ListNetworkRepository {
    override fun observeNetworks(): Flow<List<WifiNetwork>> =
        wifiRepository.observeNetworks()
}
