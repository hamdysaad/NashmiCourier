package com.mnasat.nashmi.courier.push_notification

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
import android.os.Parcelable
import androidx.core.app.NotificationCompat
import androidx.localbroadcastmanager.content.LocalBroadcastManager
import com.example.shgardilogger.data.db.notification.NotificationTable
import com.example.shgardilogger.data.db.notification.NotificationTypeEnum
import com.example.shgardilogger.presentation.handler.ShgardiLoggerHandler
import com.example.shgardilogger.presentation.notification.NotificationLogger
import com.google.gson.Gson
import com.google.gson.JsonObject
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.clean.domain.useCases.base.NashmiApplication
import com.mnasat.nashmi.courier.clean.presentation.chat.CourierChatActivity
import com.mnasat.nashmi.courier.data.local.prefrences.NotificationPrefs
import com.mnasat.nashmi.courier.domain.CourierLogoutManger
import com.mnasat.nashmi.courier.domain.usecases.courierprofile.GetDriverStatusUseCase
import com.mnasat.nashmi.courier.domain.usecases.orders.OrdersQueue
import com.mnasat.nashmi.courier.domain.usecases.orders.RunningOrders
import com.mnasat.nashmi.courier.domain.usecases.orders.order_cancellation.OrderCancellation
import com.mnasat.nashmi.courier.domain.usecases.orders.order_cancellation.OrderCancellationStatus
import com.mnasat.nashmi.courier.domain.usecases.orders.socket.OrderPaidSocketListener
import com.mnasat.nashmi.courier.domain.usecases.orders.socket.OrderPaymentTypeUpdatedSocketListener
import com.mnasat.nashmi.courier.getNotificationType
import com.mnasat.nashmi.courier.presentation.assigning.AssigningLog
import com.mnasat.nashmi.courier.presentation.authentication.suspension.CourierSuspensionActivity
import com.mnasat.nashmi.courier.presentation.base.LifecycleApp
import com.mnasat.nashmi.courier.presentation.home.main.MainActivity
import com.mnasat.nashmi.courier.presentation.models.OrderModel
import com.mnasat.nashmi.courier.presentation.notifications.NotificationsActivity
import com.mnasat.nashmi.courier.presentation.premiumProgram.single.RunningShiftSingle
import com.mnasat.nashmi.courier.presentation.splash.SplashActivity
import com.mnasat.nashmi.courier.presentation.updatelocation.UpdateDriverLocationSingle
import com.mnasat.nashmi.courier.presentation.utiles.*
import com.mnasat.nashmi.courier.presentation.utiles.SoundUtils.playOrderIsCancelledSound
import com.shgardi.basecore.App
import com.shgardi.basecore.pref.ProfilePref
import com.shgardi.basecore.pref.ShgardiAuthenticate
import com.shgardi.basecore.push_notification.ShgardiRemoteMessages
import com.shgardi.courier.talqa.domain.TalqaRunningShiftHandler
import com.shgardi.intercom.handlePush
import kotlinx.android.parcel.Parcelize
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import shgardi.finance.wallet.presentation.WalletCourierActivity
import timber.log.Timber
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class MyCustomNotificationHandler @Inject constructor(
    private val profilePref: ProfilePref,
    private val auth: ShgardiAuthenticate,
    private val logoutUtils: CourierLogoutManger,
    private val updateDriverLocationSingle: UpdateDriverLocationSingle,
    private val runningShiftSingle: RunningShiftSingle,
    private val orderCancellation: OrderCancellation,
    private val ordersQueue: OrdersQueue,
    private val runningOrders: RunningOrders,
    private val getDriverStatusUseCase: GetDriverStatusUseCase,
    private val orderPaidListenerUseCase: OrderPaidSocketListener,
    private val orderPaymentTypeUpdatedSocketListener: OrderPaymentTypeUpdatedSocketListener,
    private val app: App,
    private val talqaRunningShiftHandler: TalqaRunningShiftHandler,
) {

    private var mNotificationId = 0
    private var notificationBuilder: NotificationCompat.Builder? = null


    private lateinit var notificationHandler: NotificationLogger

    fun handleNotification(
        context: Context, shgardiRemoteMessages: ShgardiRemoteMessages
    ) {

        notificationHandler = ShgardiLoggerHandler.getInstance().getNotificationHandler()
        Timber.e("NEWNOTIFICATION - data ${shgardiRemoteMessages.data}")
        Timber.e("NEWNOTIFICATION - body ${shgardiRemoteMessages.body}")
        var remoteMessage = shgardiRemoteMessages
        AssigningLog.e(remoteMessage.data)
        NotificationsActivity.sendRefreshUnreadCountBroadCast(
            context, remoteMessage.getNotificationType()
        )

        //Intercome push
        handlePush(
            (NashmiApplication.context) as Application, shgardiRemoteMessages.data
        )

        val notificationType = remoteMessage.data["notificationType"]

        //log into shgardi logger
        logNotification(remoteMessage, notificationType)

        //premium shift
        if (notificationType in listOf(
                NotificationType.PREMIUM_SHIFT_ACCEPTED,
                NotificationType.PREMIUM_SHIFT_UPDATED,
                NotificationType.PREMIUM_SHIFT_SUSPENDED
            )
        ) {
            sendNotification(context, remoteMessage, false)
            runningShiftSingle.loadActiveShifts()
            return
        }

        //NEW ORDER
        if (notificationType == NotificationType.NEW_ORDER) {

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
                        isHasNotification = true,
                        image = remoteMessage.image
                    )
                }

                sendNotification(context, remoteMessage, false)
                SoundUtils.playNewOrder()
                //  NotificationPrefs.setNotificationType(NotificationType.NEW_ORDER)
                newOrder(remoteMessage)
            } catch (e: Exception) {
                e.printStackTrace()
            }

            return
        }

        //ForceOrderRequested
        if (notificationType == NotificationType.FORCE_ORDER_REQUESTED) {
            if (auth.isLoggedIn().not()) return
            if (profilePref.getUserInfo().isSuspended == true) return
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
                        isHasNotification = true,
                        image = remoteMessage.image
                    )
                }

                (context as? NashmiApplication)?.isApplicationActive ?: return
                sendNotification(context, remoteMessage, false)
                forceOrderRequested(remoteMessage)
            } catch (e: Exception) {
                e.printStackTrace()
            }

            return
        }

        if (notificationType == NotificationType.COMPENSATION_REQUEST) {
            val compensationId = remoteMessage.data[NOTIFICATION_COMPENSATION_ID_KEY]
            NotificationPrefs.setNotificationType(NotificationType.COMPENSATION_REQUEST)
            NotificationPrefs.setParameter(NOTIFICATION_COMPENSATION_ID, compensationId)
            sendNotification(context, remoteMessage)
            return
        }

        if (notificationType == NotificationType.USER_CHANGE_COURIER) {
            sendNotification(context, remoteMessage)
            userChangeCourier(remoteMessage)
            return
        }

        if (notificationType == NotificationType.CHAT_MESSAGE) {
            onNewChatMessage(remoteMessage, context)
            return
        }

        //chat support
        if (remoteMessage.data[FCM_NOTIFICATION_TYPE] == NotificationType.CHAT_SUPPORT_MESSAGE) {
            return
        }

        //silent notification
        if (remoteMessage.data["Action"] == "logout") {
            val currActivity = (app as LifecycleApp).mCurrentActivity
            currActivity?.getString(R.string.signed_in_from_another_device)
                ?.let { doHandlerToast(context, it) }
            logoutUtils.logout(context)
            return
        }

        //order canceled by system
        if (notificationType == NotificationType.ORDER_CANCELED_BY_SYSTEM) {
            try {
                playOrderIsCancelledSound()
                doHandlerToast(context, context.getString(R.string.order_canceled_by_support))
                orderCancelledBySystem(remoteMessage)
                sendNotification(context, remoteMessage)
            } catch (e: Exception) {
                e.printStackTrace()
            }

            return
        }

        // stackHolder feature
        if (notificationType == NotificationType.StackHolderFeature) {
            if (remoteMessage.body == null) return
            try {
                sendNotification(context, remoteMessage)
                talqaRunningShiftHandler.setStackHolderFeature(
                    remoteMessage.data["IsActive"].toBoolean(),
                    remoteMessage.data["StakeholdersFeature"]?.toInt() ?: 0
                )
            } catch (e: Exception) {
                e.printStackTrace()
            }
            return
        }


        //order canceled
        if (notificationType == NotificationType.ORDER_CANCELED) {
            try {
                playOrderIsCancelledSound()
                doHandlerToast(context, context.getString(R.string.order_canceled))
                orderCancelledBySystem(remoteMessage)
                val data = remoteMessage.data
                val title = data["Title"] ?: ""
                val body = data["Text"] ?: ""
                val sound = data["Sound"] ?: ""
                remoteMessage = ShgardiRemoteMessages(
                    title = title,
                    sound = sound,
                    body = body,
                    data = remoteMessage.data,
                    isHasNotification = true,
                    image = remoteMessage.image
                )
                sendNotification(context, remoteMessage)
            } catch (e: Exception) {
                e.printStackTrace()
            }

            return
        }


        //Courier SUSPENDED
        if (notificationType == NotificationType.USER_SUSPENDED) {
            try {
                sendNotification(context, remoteMessage)
                handleSuspend(remoteMessage, context)
            } catch (e: Exception) {
                e.printStackTrace()
            }
            return
        }


        //USER ACTIVATED
        if (notificationType == NotificationType.USER_ACTIVATED) {
            handleUserActivation(context, remoteMessage)
            return
        }


        //Is dedicated
        if (notificationType == NotificationType.IS_DEDICATED_COURIER && remoteMessage.isHasNotification.not()) {
            val isDedicated = remoteMessage.data["IsDedicatedCourier"].toBoolean()
            updateDriverLocationSingle.setIsDedicated(isDedicated)
        }


        //PAYMENT
        if (notificationType == NotificationType.PAYMENT) {
            try {
                onWalletUpdated()
                sendNotification(context, remoteMessage)
            } catch (e: Exception) {
                e.printStackTrace()
            }
            return
        }

        /*Order recieve Confirmed  D/FCM Service: Message data : {orderId=cd862bda-ff76-445e-9570-f8d73e965ee6, notificationType=18} */
        if (notificationType == NotificationType.USER_ORDER_DELIVERED_CONFIRMATION) {
            try {

                onUserOrderRecieveConfirmation(remoteMessage.data["orderId"])

            } catch (e: Exception) {
                e.printStackTrace()
            }
            return
        }


        /*USER_ORDER__PAID_CONFIRMATION*/
        if (notificationType == NotificationType.USER_ORDER__PAID_CONFIRMATION) {
            try {
                val orderId = remoteMessage.data["orderId"]
                orderPaidListenerUseCase.notify(orderId ?: return)
                sendNotification(context, remoteMessage)
            } catch (e: Exception) {
                e.printStackTrace()
            }
            return
        }

        /*USER ORDER PAID METHOS */
        if (notificationType == NotificationType.ORDER_PAYMENT_METHOD) {
            try {
                val orderId = remoteMessage.data["orderId"]
                onOrderPaymentTypeUpdated(orderId)
                sendNotification(context, remoteMessage)
            } catch (e: Exception) {
                e.printStackTrace()
            }
            return
        }

        /*ChangeProfileRequestReviewed */
        if (notificationType == NotificationType.COURIER_DOCUMENTS_UPDATED) {
            try {
                sendActionToDocumentsScreen(context)
                sendNotification(context, remoteMessage)
            } catch (e: Exception) {
                e.printStackTrace()
            }
            return
        }

        //Order manually assigned
        if (notificationType == NotificationType.ORDER_MANUALLY_ASSIGNED) {
            try {
                ordersQueue.refresh()
                runningOrders.refresh()
                sendNotification(context, remoteMessage)
            } catch (e: Exception) {
                e.printStackTrace()
            }
            return
        }

        if (notificationType in listOf(
                NotificationType.RE_ASSIGN_REQUEST_APPROVED,
                NotificationType.RE_ASSIGN_REQUEST_REJECTED
            )
        ) {
            ordersQueue.refresh()
            runningOrders.refresh()
        }

        if (notificationType in NotificationType.talqaNotificationTypes) {
            talqaRunningShiftHandler.loadTalqaRunningShift()
        }

        if (notificationType == NotificationType.SupportSuspendTalqaProgram) {
            remoteMessage.data["ProgramId"]?.toLong()?.let {
                talqaRunningShiftHandler.programSuspended(it)
            }
        }

        Timber.d("Message body : %s", remoteMessage.body)
        sendNotification(context, remoteMessage)

    }

    private fun logNotification(remoteMessage: ShgardiRemoteMessages, notificationType: String?) {
        CoroutineScope(Dispatchers.IO).launch {
            notificationHandler.log(
                this.coroutineContext, NotificationTable(
                    notificationTypeName = notificationType,
                    notificationType = NotificationTypeEnum.PUSH.type,
                    notificationHeader = remoteMessage.title,
                    notificationBody = remoteMessage.body,
                    notificationData = remoteMessage.data.toString(),
                )
            )
        }
    }

    private fun onNewChatMessage(remoteMessage: ShgardiRemoteMessages, context: Context) {
        val currentActivity = (context as? NashmiApplication)?.mCurrentActivity
        try {
            NotificationPrefs.setNotificationType(NotificationType.CHAT_MESSAGE)
            SoundUtils.playReceiveChatMessageSound()
            val orderId = remoteMessage.data["orderId"].toString()
            Timber.d("notification message ${remoteMessage.data}")
            Timber.d("message body }")
            CourierChatActivity.sendNewMessagesFromNotificationBroadcast(context, orderId)
            if (currentActivity !is CourierChatActivity || currentActivity.getOrderId() != orderId) {
                sendNotification(context, remoteMessage)
                context.sendBroadcast(Intent(REFRESH_UNREAD_MESSAGES_COUNT_ACTION).apply {
                    putExtra(ORDER_ID_TAG, getRealOrderId(orderId))
                })
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private fun handleSuspend(remoteMessage: ShgardiRemoteMessages, context: Context) {

        if (remoteMessage.data.containsKey("Suspend")) {
            val isSuspended = remoteMessage.data["isSuspended"]?.toBoolean()
            isSuspended?.let { suspended ->

                profilePref.setUserInfo(profilePref.getUserInfo().apply {
                    this.isSuspended = suspended
                })

                if (auth.isLoggedIn()) {
                    val mCurrentActivity =
                        (context.applicationContext as NashmiApplication).mCurrentActivity
                    if (mCurrentActivity is SplashActivity) return
                    if (suspended) {
                        val objStr = remoteMessage.data["Suspend"]
                        val suspend = Gson().fromJson(objStr, Suspend::class.java)
                        if (suspend.isTempSuspenden) {
                            getDriverStatusUseCase.onTempSuspendFromNotificationListener(context)
                        } else {
                            CourierSuspensionActivity.start(
                                context = context, loggedIn = true
                            )
                        }
                    } else {
                        if ((mCurrentActivity is MainActivity).not()) {
                            if (NashmiApplication.isAppInForeground) MainActivity.start(context)
                            else launchActivityByPackage(context)
                        }
                        getDriverStatusUseCase.onUnTempSuspendNotificationListener(context)
                    }
                }
            }
        }
    }

    private fun sendActionToDocumentsScreen(context: Context) {
        LocalBroadcastManager.getInstance(context)
            .sendBroadcast(Intent(NotificationType.COURIER_DOCUMENTS_UPDATED))
    }


    private fun handleUserActivation(context: Context, remoteMessage: ShgardiRemoteMessages) {
        try {
            updateDriverLocationSingle.refreshGetCurrentLocation()
            val isActivated = remoteMessage.data["isActivated"]?.toBoolean()
            val title = remoteMessage.data["title"]
            val message = remoteMessage.data["message"]
                ?: (if (isActivated == true) context.getString(R.string.user_activated) else context.getString(
                    R.string.user_deactived_msg
                ))

            profilePref.setUserInfo(profilePref.getUserInfo().apply {
                this.isActivated = isActivated
            })

            context.sendBroadcast(Intent(MainActivity.USER_ACTIVATED_INTENT_FILTER).apply {
                putExtra(MainActivity.IS_ACTIVE_TAG, isActivated)
            })

            sendNotification(
                context = context, remoteMessage = ShgardiRemoteMessages(
                    data = HashMap<String, String>().toMutableMap(),
                    body = message,
                    title = title,
                    isHasNotification = true,
                    sound = null,
                    image = remoteMessage.image
                ), withSoundB = true
            )

        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private fun onUserOrderRecieveConfirmation(orderId: String?) {
//        val intent = Intent(USER_ORDER_DELIVERED_CONFIRMATION)
//        courierSignalRService.userOrderDeliveredConfirmation.tryEmit(orderId)
//        intent.putExtra(OrderContants.EXTRA_ORDER_ID , orderId)
//        LocalBroadcastManager.getInstance(applicationContext).sendBroadcast(intent)
    }

    private fun onOrderPaymentTypeUpdated(orderId: String?) {
        orderPaymentTypeUpdatedSocketListener.notify(orderId)
    }


    private fun onWalletUpdated() {
        val mainActivityIntent = Intent(NotificationType.PAYMENT)
        LocalBroadcastManager.getInstance(NashmiApplication.context)
            .sendBroadcast(mainActivityIntent)
    }

    private fun orderCancelledBySystem(remoteMessage: ShgardiRemoteMessages) {
        Timber.e("orderCancelledBySystem $remoteMessage")
        val orderId = remoteMessage.data["orderId"]
        orderCancellation.onOrderCancelledFromPushNotification(
            OrderCancellationStatus.OrderCancelled(
                orderId
            )
        )
//        val mainActivityIntent = Intent(ORDER_CANCELED_BY_SYSTEM).putExtra("fcmOrderId", remoteMessage.data["orderId"])
//        LocalBroadcastManager.getInstance(applicationContext).sendBroadcast(mainActivityIntent)
    }

    private fun newOrder(remoteMessage: ShgardiRemoteMessages) {
        Timber.e("NewOrder ${remoteMessage.data}")
        try {
            val orderModel = Gson().fromJson(remoteMessage.data["order"], OrderModel::class.java)
            ordersQueue.newOrderFromPushNotification(orderModel)
        } catch (ex: java.lang.Exception) {
            ex.printStackTrace()
        }


//        val mainActivityIntent = Intent(NEW_ORDER).putExtra("fcmOrderId", remoteMessage.data["orderId"])
//        LocalBroadcastManager.getInstance(applicationContext).sendBroadcast(mainActivityIntent)
    }

    private fun forceOrderRequested(remoteMessage: ShgardiRemoteMessages) {
        Timber.e("forceOrderRequested ${remoteMessage.data}")
        try {
//            courierSignalRService.forceAssigned.tryEmit(
//                Gson().fromJson(
//                    remoteMessage.data["order"], OrderModel::class.java
//                )
//            )
        } catch (ex: java.lang.Exception) {
            ex.printStackTrace()
        }
    }

    private fun userChangeCourier(remoteMessage: ShgardiRemoteMessages) {
        Timber.e("userChangeCourier ${remoteMessage.data}")
        try {
            val orderId = remoteMessage.data["orderId"]
            orderCancellation.onOrderCancelledFromPushNotification(
                OrderCancellationStatus.DriverChanged(
                    orderId
                )
            )
        } catch (ex: java.lang.Exception) {
            ex.printStackTrace()
        }
    }

    @SuppressLint("WrongConstant")
    fun sendNotification(
        context: Context, remoteMessage: ShgardiRemoteMessages, withSoundB: Boolean = false
    ) {
        val notificationType = remoteMessage.data["notificationType"]
        Timber.e("notificationType $notificationType")
        Timber.e("remoteMessage.data[notificationType] ${remoteMessage.data["notificationType"]}")
        Timber.e("remoteMessage.getNotificationType() ${remoteMessage.getNotificationType()}")
        if (!remoteMessage.isHasNotification) return
        else if (remoteMessage.title == null && remoteMessage.body == null) return
        val notificationSound = null
        var withSound = withSoundB
        val intent = Intent(context, SplashActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP
        intent.putExtra(orderId, remoteMessage.data["orderId"])
        intent.putExtra("notificationType", notificationType)

        val pendingIntent: PendingIntent
        if (notificationType == NotificationType.PAYMENT) {
            val walletIntent = Intent(context, WalletCourierActivity::class.java)
            pendingIntent = PendingIntent.getActivity(
                context, 0, walletIntent, getPendingIntentFlag()
            )
        } else {
            pendingIntent = PendingIntent.getActivity(context, 0, intent, getPendingIntentFlag())
        }
        /*ON NEW ORDER NOTIFICATION*/
        if (notificationType == NotificationType.NEW_ORDER) {
            try {
                withSound = remoteMessage.sound != null
                setNotificationBuilder(context, withSound, remoteMessage, pendingIntent)
            } catch (e: KotlinNullPointerException) {
                e.printStackTrace()
            }
        } else if (notificationType != NotificationType.PAYMENT) {
            withSound = false
            try {
                val notificationSound = Uri.parse(SoundUtils.uriString + R.raw.send_chat_message)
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

        try {
            val notificationManager: NotificationManager =
                context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                val attributes = AudioAttributes.Builder()
                    .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                    .setUsage(AudioAttributes.USAGE_NOTIFICATION).build()

                val importance = NotificationManager.IMPORTANCE_MAX
                val notificationChannel = NotificationChannel(
                    NOTIFICATION_CHANNEL_ID, context.getString(R.string.app_name2), importance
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
            notificationBuilder = NotificationCompat.Builder(context, CHANNEL_ID2).setLargeIcon(
                BitmapFactory.decodeResource(
                    context.resources, R.mipmap.ic_launcher
                )
            ).setSmallIcon(R.drawable.ic_notification).setContentTitle(remoteMessage?.title)
                .setContentText(remoteMessage?.body).setAutoCancel(true).setOngoing(false)
                .setLights(Color.RED, 1000, 1000)
                .setDefaults(Notification.DEFAULT_SOUND and Notification.DEFAULT_VIBRATE and Notification.DEFAULT_LIGHTS)
                .setVibrate(longArrayOf(1000, 1000, 1000, 1000, 1000)).setSound(null)
                .setContentIntent(pendingIntent).setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
                .setPriority(NotificationCompat.PRIORITY_MAX)
                .setStyle(NotificationCompat.BigTextStyle().bigText(remoteMessage?.body))

        } else {
            notificationBuilder = NotificationCompat.Builder(context, CHANNEL_ID2).setLargeIcon(
                BitmapFactory.decodeResource(
                    context.resources, R.mipmap.ic_launcher
                )
            ).setSmallIcon(R.drawable.ic_notification).setContentTitle(remoteMessage?.title)
                .setContentText(remoteMessage?.body).setAutoCancel(true).setOngoing(false)
                .setLights(Color.RED, 1000, 1000)
                .setDefaults(Notification.DEFAULT_SOUND and Notification.DEFAULT_VIBRATE and Notification.DEFAULT_LIGHTS)
                .setVibrate(longArrayOf(1000, 1000, 1000, 1000, 1000))
                .setContentIntent(pendingIntent).setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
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

@Parcelize
data class Suspend(
    val isTempSuspenden: Boolean, val suspendedTill: Long, val reason: String
) : Parcelable {}