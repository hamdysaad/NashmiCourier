package com.mnasat.nashmi.courier.presentation.utiles

import android.annotation.SuppressLint
import android.app.*
import android.content.Context
import android.content.Intent
import android.graphics.BitmapFactory
import android.graphics.Color
import android.media.AudioAttributes
import android.media.RingtoneManager
import android.net.Uri
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.localbroadcastmanager.content.LocalBroadcastManager
import androidx.navigation.NavDeepLinkBuilder
import base.shgardi.basestructure.app_base.auth.ShgardiAuthenticate
import base.shgardi.basestructure.base.authentication.ProfilePref
import base.shgardi.basestructure.data_layer.getNotificationType
import base.shgardi.basestructure.huawei.push_notification.ShgardiRemoteMessages
import base.shgardi.basestructure.intercom.handlePush
import base.shgardi.basestructure.presentation.suspention.TempSuspendedActivity.Companion.IS_LOGGED_IN
import base.shgardi.basestructure.presentation.suspention.TempSuspendedActivity.Companion.IS_TEMP_SUSPENDED
import base.shgardi.basestructure.presentation.suspention.TempSuspendedActivity.Companion.SUSPENDED_REASON
import base.shgardi.basestructure.presentation.suspention.TempSuspendedActivity.Companion.SUSPENDED_TIME
import com.appizona.yehiahd.fastsave.FastSave
import com.google.gson.Gson
import com.google.gson.JsonObject
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.base.NashmiApplication
import com.mnasat.nashmi.courier.clean.presentation.chat.CourierChatActivity
import com.mnasat.nashmi.courier.data.local.prefrences.NotificationPrefs
import com.mnasat.nashmi.courier.data.local.prefrences.SupportChatPrefs
import com.mnasat.nashmi.courier.presentation.CourierSuspensionActivity
import com.mnasat.nashmi.courier.presentation.assigning.AssigningLog
import com.mnasat.nashmi.courier.presentation.assigning.AssigningSingle
import com.mnasat.nashmi.courier.presentation.assigning.AssigningSound
import com.mnasat.nashmi.courier.presentation.authentication.loginandsignup.CourierLoginAndSignupActivity
import com.mnasat.nashmi.courier.presentation.home.main.MainActivity
import com.mnasat.nashmi.courier.presentation.models.FloatingButtonObserver
import com.mnasat.nashmi.courier.presentation.models.OrderModel
import com.mnasat.nashmi.courier.presentation.notifications.NotificationsActivity
import com.mnasat.nashmi.courier.presentation.premiumProgram.single.ApproveShiftNotification
import com.mnasat.nashmi.courier.presentation.premiumProgram.single.RunningShiftSingle
import com.mnasat.nashmi.courier.presentation.splash.SplashActivity
import com.mnasat.nashmi.courier.socket.CourierSocket
import org.koin.core.KoinComponent
import org.koin.core.inject
import timber.log.Timber

class MyCustomNotificationHandler() : KoinComponent {

    private var withSound: Boolean = false
    internal var mNotificationId = 0
    private var notificationBuilder: NotificationCompat.Builder? = null
    private val TAG = "FCM Service"
    private val profilePref by inject<ProfilePref>()
    private val auth by inject<ShgardiAuthenticate>()
    private val courierSignalRService: CourierSocket by inject()
    private val logoutUtils by inject<LogoutUtils>()
    private val updateDriverLocationSingle by inject<UpdateDriverLocationSingle>()


    fun handleNotification(
        context: Context,
        shgardiRemoteMessages: ShgardiRemoteMessages
    ) {
        Timber.e("NEWNOTIFICATION - data ${shgardiRemoteMessages.data}")
        var remoteMessage = shgardiRemoteMessages
        AssigningLog.e(remoteMessage.data)
        NotificationsActivity.sendRefreshUnreadCountBroadCast(
            context,
            remoteMessage.getNotificationType()
        )

        handlePush(
            (NashmiApplication.context) as Application,
            ShgardiRemoteMessages(
                data = remoteMessage.data,
                isHasNotification = remoteMessage.isHasNotification,
                body = remoteMessage.body,
                title = remoteMessage.title,
                sound = remoteMessage.sound
            )
        )

        //premium shift
        if (remoteMessage.data["notificationType"] == NotificationType.PREMIUM_SHIFT) {
            ApproveShiftNotification(context, remoteMessage).sendNotification()
            RunningShiftSingle.loadActiveShifts()
            return
        }

        //NEW ORDER
        if (remoteMessage.data["notificationType"] == NotificationType.NEW_ORDER) {

            try {

                if (remoteMessage.isHasNotification.not()) {
                    val data = remoteMessage.data
                    val title = data["Title"] ?: ""
                    val body = data["Text"] ?: ""
                    val sound = data["Sound"] ?: ""
                    remoteMessage = ShgardiRemoteMessages(
                        title = title,
                        sound = sound,
                        body = body,
                        data = remoteMessage.data,
                        isHasNotification = true
                    )
                }

                sendNotification(context, remoteMessage, false)
                SoundUtils.playNewOrder()
                //  NotificationPrefs.setNotificationType(NotificationType.NEW_ORDER)
                NewOrder(remoteMessage)
            } catch (e: Exception) {
                e.printStackTrace()
            }

            return
        }

        //ForceOrderRequested
        if (remoteMessage.data["notificationType"] == NotificationType.FORCE_ORDER_REQUESTED) {
            updateDriverLocationSingle.blockForceAssign()
            AssigningLog.e("notification = FORCE_ORDER_REQUESTED")
            try {
                if (remoteMessage.isHasNotification.not()) {
                    val data = remoteMessage.data
                    val title = data["Title"] ?: ""
                    val body = data["Text"] ?: ""
                    val sound = data["Sound"] ?: ""
                    remoteMessage = ShgardiRemoteMessages(
                        title = title,
                        sound = sound,
                        body = body,
                        data = remoteMessage.data,
                        isHasNotification = true
                    )
                }

                (context as? NashmiApplication)?.isApplicationActive ?: return

                sendNotification(context, remoteMessage, false)
                AssigningSound.play(remoteMessage.data["orderId"])
                AssigningSingle.addOrder(remoteMessage.data["orderId"])
                forceOrderRequested(remoteMessage)
            } catch (e: Exception) {
                e.printStackTrace()
            }

            return
        }

        if (remoteMessage.data["notificationType"] == NotificationType.COMPENSATION_REQUEST) {
            val compensationId = remoteMessage.data[NOTIFICATION_COMPENSATION_ID_KEY]
            NotificationPrefs.setNotificationType(NotificationType.COMPENSATION_REQUEST)
            NotificationPrefs.setParameter(NOTIFICATION_COMPENSATION_ID, compensationId)
            sendNotification(context, remoteMessage)
            return
        }

        if (remoteMessage.data["notificationType"] == NotificationType.USER_CHANGE_COURIER) {
            sendNotification(context, remoteMessage)
            userChangeCourier(remoteMessage)
            return
        }

        if (remoteMessage.data["notificationType"] == NotificationType.CHAT_MESSAGE) {
            try {
                NotificationPrefs.setNotificationType(NotificationType.CHAT_MESSAGE)
                SoundUtils.playReceiveChatMessageSound()
                val orderId =
                    remoteMessage.data["message"].toString()
                Timber.d("notification message ${remoteMessage.data}")
                Timber.d("message body }")
                CourierChatActivity.sendNewMessagesFromNotificationBroadcast(
                    context,
                    orderId
                )
                if (!getTopActivity(context).equals("base.shgardi.basestructure.presentation.chat.ChatActivity")) {
                    sendNotification(context, remoteMessage)
                    context.sendBroadcast(
                        Intent(REFRESH_UNREAD_MESSAGES_COUNT_ACTION).apply {
                            putExtra(ORDER_ID_TAG, getRealOrderId(orderId))
                        }
                    )
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
            return
        }

        //chat support
        if (remoteMessage.data[FCM_NOTIFICATION_TYPE] == NotificationType.CHAT_SUPPORT_MESSAGE) {
            SupportChatPrefs.setSessionId(remoteMessage.data["chatSessionId"]!!)
            SoundUtils.playReceiveSupportMessageSound()
            FloatingButtonObserver.isVisible.postValue(true)
            FloatingButtonObserver.notificationCount.postValue(++FloatingButtonObserver.count)
            sendNotification(context, remoteMessage)
            return
        }

        //silent notification
        if (remoteMessage.data["Action"] == "logout") {
            doHandlerToast(context, context.getString(R.string.signed_in_from_another_device))
            logoutUtils.logOut()
            return
        }

        //order canceled by system
        if (remoteMessage.data["notificationType"] == NotificationType.ORDER_CANCELED_BY_SYSTEM) {
            try {
                doHandlerToast(context, context.getString(R.string.order_canceled_by_support))
                orderCancelledBySystem(remoteMessage)
                sendNotification(context, remoteMessage)
            } catch (e: Exception) {
                e.printStackTrace()
            }

            return
        }


        //order canceled
        if (remoteMessage.data["notificationType"] == NotificationType.ORDER_CANCELED) {
            try {
                doHandlerToast(context, context.getString(R.string.order_canceled))
                orderCancelledBySystem(remoteMessage)
            } catch (e: Exception) {
                e.printStackTrace()
            }

            return
        }


        //Courier SUSPENDED
        if (remoteMessage.data["notificationType"] == NotificationType.USER_SUSPENDED) {

            try {
                if (remoteMessage.data.containsKey("Suspend")) {
                    sendNotification(context, remoteMessage)

                    val isSuspended = remoteMessage.data["isSuspended"]?.toBoolean()
                    if (isSuspended == true) {
                        val objStr = remoteMessage.data["Suspend"]
                        Timber.i("SUSPENTION OBJECT = $objStr")
                        val suspend = Gson().fromJson(objStr, Suspend::class.java)
                        val isTemp = suspend.isTempSuspenden
                        val reason = suspend.reason
                        val time = suspend.suspendedTill
                        CourierSuspensionActivity.start(context,reason,isTemp,time,auth.isLoggedIn())
                    } else {
                        if (auth.isLoggedIn()) {
                            MainActivity.start(context,true)
                        } else {
                            CourierLoginAndSignupActivity.start(NashmiApplication.context)
                        }
                    }

                    profilePref.setUserInfo(profilePref.getUserInfo().apply {
                        this.isSuspended = isSuspended
                    })
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
            return
        }


        //USER ACTIVATED
        if (remoteMessage.data["notificationType"] == NotificationType.USER_ACTIVATED) {
            handleUserActivation(context, remoteMessage)
            return
        }


        //PAYMENT
        if (remoteMessage.data["notificationType"] == NotificationType.PAYMENT) {
            try {
                onWalletUpdated()
                sendNotification(context, remoteMessage)
            } catch (e: Exception) {
                e.printStackTrace()
            }
            return
        }

        /*Order recieve Confirmed  D/FCM Service: Message data : {orderId=cd862bda-ff76-445e-9570-f8d73e965ee6, notificationType=18} */
        if (remoteMessage.data["notificationType"] == NotificationType.USER_ORDER_DELIVERED_CONFIRMATION) {
            try {

                onUserOrderRecieveConfirmation(remoteMessage.data["orderId"])

            } catch (e: Exception) {
                e.printStackTrace()
            }
            return
        }


        /*USER_ORDER__PAID_CONFIRMATION*/
        if (remoteMessage.data["notificationType"] == NotificationType.USER_ORDER__PAID_CONFIRMATION) {
            try {
                onUserOrderPaid(remoteMessage.data["orderId"])
                sendNotification(context, remoteMessage)

            } catch (e: Exception) {
                e.printStackTrace()
            }
            return
        }

        /*USER ORDER PAID METHOS */
        if (remoteMessage.data["notificationType"] == NotificationType.ORDER_PAYMENT_METHOD) {
            try {
                onUserOrderPaid(remoteMessage.data["orderId"])
                sendNotification(context, remoteMessage)
            } catch (e: Exception) {
                e.printStackTrace()
            }
            return
        }

        /*ChangeProfileRequestReviewed */
        if (remoteMessage.data["notificationType"] == NotificationType.COURIER_DOCUMENTS_UPDATED) {
            try {
                sendActionToDocumentsScreen(context)
            } catch (e: Exception) {
                e.printStackTrace()
            }
            return
        }

        Timber.d("Message body : %s", remoteMessage.body)
        sendNotification(context, remoteMessage)

    }

    private fun sendActionToDocumentsScreen(context: Context) {
        LocalBroadcastManager.getInstance(context)
            .sendBroadcast(Intent(NotificationType.COURIER_DOCUMENTS_UPDATED))
    }


    private fun handleUserActivation(context: Context, remoteMessage: ShgardiRemoteMessages) {

        try {
            val isActivated = remoteMessage.data["isActivated"]?.toBoolean()
            val title = remoteMessage.data["title"]?.toString()
            val message = remoteMessage.data["message"]
                ?: (if (isActivated == true) context.getString(R.string.user_activated) else context.getString(
                    R.string.user_deactived_msg
                ))

            profilePref.setUserInfo(profilePref.getUserInfo().apply {
                this.isActivated = isActivated
                Timber.e("TestingIsActivated fcm ${remoteMessage.data["isActivated"]?.toBoolean()}")
            })

            LocalBroadcastManager.getInstance(context)
                .sendBroadcast(Intent(NotificationType.USER_ACTIVATED).apply {
                    putExtra("isActivated", isActivated)
                })


            sendNotification(
                context = context,
                remoteMessage = ShgardiRemoteMessages(
                    data = HashMap<String, String>().toMutableMap(),
                    body = message,
                    title = null,
                    isHasNotification = true,
                    sound = null
                ),
                withSoundB = true
            )

        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private fun onUserOrderRecieveConfirmation(orderId: String?) {
//        val intent = Intent(USER_ORDER_DELIVERED_CONFIRMATION)
        courierSignalRService.userOrderDeliveredConfirmation.tryEmit(orderId)
//        intent.putExtra(OrderContants.EXTRA_ORDER_ID , orderId)
//        LocalBroadcastManager.getInstance(applicationContext).sendBroadcast(intent)
    }

    private fun onUserOrderPaid(orderId: String?) {
//        val intent = Intent(USER_ORDER__PAID_CONFIRMATION)
        courierSignalRService.userOrderPaidConfirmation.tryEmit(orderId)
//        intent.putExtra(OrderContants.EXTRA_ORDER_ID , orderId)
//        LocalBroadcastManager.getInstance(applicationContext).sendBroadcast(intent)
    }


    private fun onWalletUpdated() {
        val mainActivityIntent = Intent(NotificationType.PAYMENT)
        LocalBroadcastManager.getInstance(NashmiApplication.context)
            .sendBroadcast(mainActivityIntent)
    }

    private fun orderCancelledBySystem(remoteMessage: ShgardiRemoteMessages) {
        Timber.e("orderCancelledBySystem $remoteMessage")

        courierSignalRService.orderedCanceled.tryEmit(remoteMessage.data["orderId"])

//        val mainActivityIntent = Intent(ORDER_CANCELED_BY_SYSTEM).putExtra("fcmOrderId", remoteMessage.data["orderId"])
//        LocalBroadcastManager.getInstance(applicationContext).sendBroadcast(mainActivityIntent)
    }

    private fun NewOrder(remoteMessage: ShgardiRemoteMessages) {
        Timber.e("NewOrder ${remoteMessage.data}")
        try {
            courierSignalRService.addToOrderQueue.tryEmit(
                Gson().fromJson(
                    remoteMessage.data["order"],
                    OrderModel::class.java
                )
            )
        } catch (ex: java.lang.Exception) {
        }


//        val mainActivityIntent = Intent(NEW_ORDER).putExtra("fcmOrderId", remoteMessage.data["orderId"])
//        LocalBroadcastManager.getInstance(applicationContext).sendBroadcast(mainActivityIntent)
    }

    private fun forceOrderRequested(remoteMessage: ShgardiRemoteMessages) {
        Timber.e("forceOrderRequested ${remoteMessage.data}")
        try {
            courierSignalRService.forceAssigned.tryEmit(
                Gson().fromJson(
                    remoteMessage.data["order"],
                    OrderModel::class.java
                )
            )
        } catch (ex: java.lang.Exception) {
        }
    }

    private fun userChangeCourier(remoteMessage: ShgardiRemoteMessages) {
        Timber.e("userChangeCourier ${remoteMessage.data}")
        try {
            courierSignalRService.driverChanged.tryEmit(remoteMessage.data["orderId"])
        } catch (ex: java.lang.Exception) {
        }
    }

    @SuppressLint("WrongConstant")
    private fun sendNotification(
        context: Context,
        remoteMessage: ShgardiRemoteMessages,
        withSoundB: Boolean = false
    ) {
        if (!remoteMessage.isHasNotification) return
        else if (remoteMessage.title == null && remoteMessage.body == null) return
        val notificationSound = null

        var withSound = withSoundB

        val intent = Intent(context, SplashActivity::class.java)

        intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP

        intent.putExtra(orderId, remoteMessage.data["orderId"])
        intent.putExtra("notificationType", remoteMessage.data["notificationType"])
        if (remoteMessage.data["notificationType"] == NotificationType.CHAT_MESSAGE) {
            FastSave.getInstance()
                .saveString(NOTIFICATION_TYPE, remoteMessage.data["notificationType"])
        }


        val pendingIntent: PendingIntent
        if (remoteMessage.data["notificationType"] == NotificationType.PAYMENT) {
            pendingIntent = NavDeepLinkBuilder(context)
                .setComponentName(MainActivity::class.java)
                .setGraph(R.navigation.nav_graph)
                .setDestination(R.id.walletFragment)
                .createPendingIntent()
        } else {
            pendingIntent = PendingIntent.getActivity(
                context,
                0,
                intent,
                getPendingIntentFlag()
            )
        }


        /*ON NEW ORDER NOTIFICATION*/
        if (remoteMessage.data["notificationType"] == NotificationType.NEW_ORDER) {

            try {
                withSound = remoteMessage.sound != null
                if (withSound) {
                    val alarmSound =
                        Uri.parse("android.resource://" + context.packageName.toString() + "/" + R.raw.order)
                    val notificationSound = alarmSound
                }
                setNotificationBuilder(context, withSound, remoteMessage, pendingIntent)
            } catch (e: KotlinNullPointerException) {
                e.printStackTrace()
            }

        } else if (remoteMessage.data["notificationType"] != NotificationType.PAYMENT) {
            withSound = false

            try {
                val notificationSound =
                    Uri.parse(SoundUtils.uriString + R.raw.send_chat_message)
                val ringTone =
                    RingtoneManager.getRingtone(NashmiApplication.context, notificationSound)

                setNotificationBuilder(context, withSound, remoteMessage, pendingIntent)
                ringTone.play()

                onWalletUpdated()

            } catch (e: KotlinNullPointerException) {
                e.printStackTrace()
            }

        } else {
            try {
                setNotificationBuilder(context, withSound, remoteMessage, pendingIntent)

            } catch (e: KotlinNullPointerException) {
                e.printStackTrace()
            }
        }

        val ringTone = RingtoneManager.getRingtone(context, notificationSound)

        try {

            val notificationManager: NotificationManager =
                context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                val attributes = AudioAttributes.Builder()
                    .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                    .setUsage(AudioAttributes.USAGE_NOTIFICATION)
                    .build()

                val importance = NotificationManager.IMPORTANCE_MAX
                val notificationChannel = NotificationChannel(
                    NOTIFICATION_CHANNEL_ID,
                    context.getString(R.string.app_name2),
                    importance
                )
                notificationChannel.enableLights(true)
                notificationChannel.lightColor = Color.RED
                notificationChannel.enableVibration(true)
                notificationChannel.setSound(notificationSound, attributes)
                notificationChannel.lockscreenVisibility = Notification.VISIBILITY_PUBLIC
                notificationChannel.vibrationPattern =
                    longArrayOf(100, 200, 300, 400, 500, 400, 300, 200, 400)
                notificationBuilder?.setChannelId(NOTIFICATION_CHANNEL_ID)
                notificationBuilder?.build()?.flags = NotificationCompat.PRIORITY_HIGH
                notificationManager.createNotificationChannel(notificationChannel)

            }

            notificationManager.notify(mNotificationId, notificationBuilder!!.build())

            // if (withSound)
            //   ringTone.play()

        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private fun setNotificationBuilder(
        context: Context,
        withSound: Boolean,
        remoteMessage: ShgardiRemoteMessages,
        pendingIntent: PendingIntent
    ) {
        if (withSound) {
            notificationBuilder = NotificationCompat.Builder(context, CHANNEL_ID2)
                .setLargeIcon(
                    BitmapFactory.decodeResource(
                        context.resources,
                        R.mipmap.ic_launcher
                    )
                )
                .setSmallIcon(R.drawable.ic_notification)
                .setContentTitle(remoteMessage?.title)
                .setContentText(remoteMessage?.body)
                .setAutoCancel(true)
                .setOngoing(false)
                .setLights(Color.RED, 1000, 1000)
                .setDefaults(Notification.DEFAULT_SOUND and Notification.DEFAULT_VIBRATE and Notification.DEFAULT_LIGHTS)
                .setVibrate(longArrayOf(1000, 1000, 1000, 1000, 1000))
                .setSound(null)
                .setContentIntent(pendingIntent)
                .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
                .setPriority(NotificationCompat.PRIORITY_MAX)
                .setStyle(NotificationCompat.BigTextStyle().bigText(remoteMessage?.body))

        } else {
            notificationBuilder = NotificationCompat.Builder(context, CHANNEL_ID2)
                .setLargeIcon(
                    BitmapFactory.decodeResource(
                        context.resources,
                        R.mipmap.ic_launcher
                    )
                )
                .setSmallIcon(R.drawable.ic_notification)
                .setContentTitle(remoteMessage?.title)
                .setContentText(remoteMessage?.body)
                .setAutoCancel(true)
                .setOngoing(false)
                .setLights(Color.RED, 1000, 1000)
                .setDefaults(Notification.DEFAULT_SOUND and Notification.DEFAULT_VIBRATE and Notification.DEFAULT_LIGHTS)
                .setVibrate(longArrayOf(1000, 1000, 1000, 1000, 1000))
                .setContentIntent(pendingIntent)
                .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
                .setPriority(NotificationCompat.PRIORITY_MAX)
                .setStyle(NotificationCompat.BigTextStyle().bigText(remoteMessage?.body))

        }
    }


    fun createChatMessageJson(dataString: String?): JsonObject? {
        val data = Gson().fromJson(dataString, JsonObject::class.java)
        val jsonObject = JsonObject()
        jsonObject.addProperty("orderId", data["OrderId"].asString)
        jsonObject.addProperty("type", data["Type"]?.asString)
        jsonObject.addProperty("isDriver", data["IsDriver"]?.asString)
        jsonObject.addProperty("messageDate", data["MessageDate"]?.asString)
        jsonObject.addProperty("senderName", data["SenderName"]?.asString)
        jsonObject.addProperty("senderType", data["SenderType"]?.asString)
        jsonObject.addProperty("senderImageUrl", data["SenderImageUrl"]?.asString)
        jsonObject.addProperty("message", data["Message"]?.asString)
        jsonObject.addProperty("imageUrl", data["ImageUrl"]?.asString)
        jsonObject.addProperty("voiceNoteUrl", data["VoiceNoteUrl"]?.asString)
        jsonObject.add("location", JsonObject().apply {
            addProperty("latitude", data["Latitude"]?.asString)
            addProperty("longitude", data["Longitude"]?.asString)
        })
        return jsonObject
    }

    private fun getRealOrderId(messageJson: String): String? {
        return try {
            val json = Gson().fromJson(messageJson, JsonObject::class.java)
            json["OrderId"].asString
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }

    }


    companion object {
        const val NOTIFICATION_CHANNEL_ID = "100012"

        const val REFRESH_UNREAD_MESSAGES_COUNT_ACTION = "refresh_unread_chat_count"
        const val ORDER_ID_TAG = "orderId"
    }

    private fun getTopActivity(context: Context): String? {
        try {
            val am = context.getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager
            val taskInfo = am.appTasks
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                Timber.d("CURRENT Activity ::%s", taskInfo[0].taskInfo.baseActivity?.className)
                val componentInfo = taskInfo[0].taskInfo.baseActivity
                return componentInfo?.className
            }
        } catch (ex: Exception) {
            ex.printStackTrace()
        }

        return ""
    }


    private fun getPendingIntentFlag(): Int {
        return when {
            Build.VERSION.SDK_INT >= 31 -> PendingIntent.FLAG_IMMUTABLE
            Build.VERSION.SDK_INT >= 23 -> PendingIntent.FLAG_UPDATE_CURRENT
            else -> PendingIntent.FLAG_CANCEL_CURRENT
        }
    }

}

data class Suspend(
    val isTempSuspenden: Boolean,
    val suspendedTill: Long,
    val reason: String
)