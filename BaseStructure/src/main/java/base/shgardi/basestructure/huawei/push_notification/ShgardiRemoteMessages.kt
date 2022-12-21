package base.shgardi.basestructure.huawei.push_notification

class ShgardiRemoteMessages(
    val data: MutableMap<String, String>,
    val isHasNotification: Boolean,
    val title: String?,
    val body: String?,
    val sound: String?,
    val image : String?,
    val isBraze : Boolean ?= null
)