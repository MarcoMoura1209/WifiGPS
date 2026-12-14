package com.moura.wifigps.ui.navigation

object WifiGpsRoutes {
    const val LIST = "lista"
    const val REGISTRATION = "cadastro"
    const val EDIT_REGISTRATION = "cadastro/{networkId}"
    const val NETWORK_ID_ARGUMENT = "networkId"

    fun cadastroRoute(id: Long?): String =
        id?.let { "$REGISTRATION/$it" } ?: REGISTRATION
}
