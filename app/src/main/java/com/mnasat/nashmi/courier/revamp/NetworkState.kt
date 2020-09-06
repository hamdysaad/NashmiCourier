package com.mnasat.nashmi.courier.revamp

// States represented as enums
enum class NetworkState(val isConnected : Boolean) {

  CONNECTED(true),

  DISCONNECTED(false),

  UNINITIALIZED(false)

}