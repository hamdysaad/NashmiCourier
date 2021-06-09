package com.mnasat.nashmi.courier.domain.models.responses

import com.mnasat.nashmi.courier.socket.MessageResponse

class ReceiveMessageResponse {
    var chatSessionId: String = ""
    var chatSessionNumber: String = ""
    var id: String = ""
    var imageUrl: String = ""
    var locationUrl: MessageResponse.Location? = MessageResponse().Location()
    var meesageType: Int = 0
    var message: String = ""
    var messageDate: String = ""
    var receiverId: String = ""
    var receiverType: Int = 0
    var senderId: String = ""
    var senderType: Int = 0
    var voiceNoteUrl: String = ""

}