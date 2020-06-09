package com.mnasat.nashmi.courier.ui.supportChat.socket.enums

enum class ChatSocketMethodListener(var method: String) {

    CONNECTION_INFO("ConnectionInfo"),
    SUPPORT_RECEIVE_MESSAGE("ReceiveMessage"),
    SUPPORT_CLOSE_MESSAGE("CloseMessage"),
    SOCKET_ERROR("SocketError")
}