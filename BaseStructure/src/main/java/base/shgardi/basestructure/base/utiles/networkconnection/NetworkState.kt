package base.shgardi.basestructure.base.utiles.networkconnection

// States represented as enums
enum class NetworkState(val isConnected : Boolean) {

  CONNECTED(true),

  DISCONNECTED(false),

  UNINITIALIZED(false)

}