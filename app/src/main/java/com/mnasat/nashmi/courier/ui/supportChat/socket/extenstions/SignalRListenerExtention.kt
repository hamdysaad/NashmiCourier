//package com.mnasat.nashmi.courier.ui.supportChat.socket.extenstions
//
//import android.util.Log
//import base.shgardi.basestructure.App_base.auth.Auth
//import com.google.gson.JsonObject
//import com.microsoft.signalr.Action1
//import com.mnasat.nashmi.courier.service.refreshAccessToken
//import com.mnasat.nashmi.courier.service.signalr.SignalRService
//import com.mnasat.nashmi.courier.ui.supportChat.socket.enums.ChatSocketMethodListener
//import com.mnasat.nashmi.courier.socket.INVALID_TOKEN
//import com.mnasat.nashmi.courier.socket.SOCKET_TAG
//import com.mnasat.nashmi.courier.ui.supportChat.socket.SupportChatSocketService
//import kotlinx.coroutines.Dispatchers
//import kotlinx.coroutines.GlobalScope
//import kotlinx.coroutines.launch
//
//fun SupportChatSocketService.initialListener(auth: Auth) {
//    subscribeConnectionInfo()
//    subscribeSocketError(auth)
//
//
//}
//
//private fun SupportChatSocketService.subscribeConnectionInfo() {
//
//    subscribe(ChatSocketMethodListener.CONNECTION_INFO.method, Action1 { infoObject: JsonObject ->
//        Log.e(SOCKET_TAG, "$infoObject")
//        SignalRService.connectionId = infoObject.get("connectionId").asString
//    })
//
//}
//
//private fun SupportChatSocketService.supportReceiveMessage() {
//    subscribe(ChatSocketMethodListener.SUPPORT_RECEIVE_MESSAGE.method, Action1 { infoObject: JsonObject ->
//        Log.e(SOCKET_TAG, "$infoObject")
//        supportReceiveMessage.onNext(infoObject)
//
//    })
//
//}
//
//private fun SupportChatSocketService.closedMessage() {
//
//    subscribe(ChatSocketMethodListener.SUPPORT_CLOSE_MESSAGE.method, Action1 { infoObject: JsonObject ->
//        Log.e(SOCKET_TAG, "$infoObject")
//        closedMessage.onNext(infoObject)
//    })
//
//}
//
//private fun SupportChatSocketService.subscribeSocketError(auth : Auth) {
//    subscribe(ChatSocketMethodListener.SOCKET_ERROR.method, Action1 { infoObject: JsonObject ->
//        val errorType = infoObject.get("errorType").asInt
//        if (errorType == INVALID_TOKEN) {
//            GlobalScope.launch(Dispatchers.Main) {
//                refreshAccessToken(auth)
//                restartService()
//            }
//        }
//    })
//}