package com.mnasat.nashmi.courier.presentation.utiles

// States represented as enums
enum class NetworkState(val isConnected : Boolean) {

  CONNECTED(true),

  DISCONNECTED(false),

  UNINITIALIZED(false)

}