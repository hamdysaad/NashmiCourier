package com.mnasat.nashmi.courier.push_notification

import com.mnasat.nashmi.courier.domain.CourierLogoutManger
import com.mnasat.nashmi.courier.domain.usecases.courierprofile.GetDriverStatusUseCase
import com.mnasat.nashmi.courier.domain.usecases.orders.OrdersQueue
import com.mnasat.nashmi.courier.domain.usecases.orders.RunningOrders
import com.mnasat.nashmi.courier.domain.usecases.orders.order_cancellation.OrderCancellation
import com.mnasat.nashmi.courier.domain.usecases.orders.socket.OrderPaidSocketListener
import com.mnasat.nashmi.courier.domain.usecases.orders.socket.OrderPaymentTypeUpdatedSocketListener
import com.mnasat.nashmi.courier.presentation.premiumProgram.single.RunningShiftSingle
import com.mnasat.nashmi.courier.presentation.updatelocation.UpdateDriverLocationSingle
import com.mnasat.nashmi.courier.presentation.utiles.NotificationType
import com.mnasat.nashmi.courier.push_notification.notification_types.ChatMessageNotification
import com.mnasat.nashmi.courier.push_notification.notification_types.ChatSupportMessageNotification
import com.mnasat.nashmi.courier.push_notification.notification_types.CompensationRequestNotification
import com.mnasat.nashmi.courier.push_notification.notification_types.CourierDocumentsUpdatedNotification
import com.mnasat.nashmi.courier.push_notification.notification_types.ForceOrderRequestNotification
import com.mnasat.nashmi.courier.push_notification.notification_types.IsDedicatedCourierNotification
import com.mnasat.nashmi.courier.push_notification.notification_types.NewOrderNotification
import com.mnasat.nashmi.courier.push_notification.notification_types.OrderCanceledBySystemNotification
import com.mnasat.nashmi.courier.push_notification.notification_types.OrderCanceledNotification
import com.mnasat.nashmi.courier.push_notification.notification_types.OrderDeliveredConfirmationNotification
import com.mnasat.nashmi.courier.push_notification.notification_types.OrderManuallyAssignedNotification
import com.mnasat.nashmi.courier.push_notification.notification_types.OrderPaidConfirmationNotification
import com.mnasat.nashmi.courier.push_notification.notification_types.OrderPaymentMethodNotification
import com.mnasat.nashmi.courier.push_notification.notification_types.OtherNotifications
import com.mnasat.nashmi.courier.push_notification.notification_types.PaymentNotification
import com.mnasat.nashmi.courier.push_notification.notification_types.PremiumShiftsNotification
import com.mnasat.nashmi.courier.push_notification.notification_types.ReAssignRequestNotification
import com.mnasat.nashmi.courier.push_notification.notification_types.StackHolderNotification
import com.mnasat.nashmi.courier.push_notification.notification_types.SupportSuspendTalqaProgramNotification
import com.mnasat.nashmi.courier.push_notification.notification_types.TalqaNotification
import com.mnasat.nashmi.courier.push_notification.notification_types.UserActivatedNotification
import com.mnasat.nashmi.courier.push_notification.notification_types.UserChangeCourierNotification
import com.mnasat.nashmi.courier.push_notification.notification_types.UserSuspendedNotification
import com.shgardi.basecore.App
import com.shgardi.basecore.pref.ProfilePref
import com.shgardi.basecore.pref.ShgardiAuthenticate
import com.shgardi.basecore.push_notification.ShgardiRemoteMessages
import com.shgardi.courier.talqa.domain.TalqaRunningShiftHandler
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class NotificationFactory @Inject constructor(
    private val runningShiftSingle: RunningShiftSingle,
    private val ordersQueue: OrdersQueue,
    private val profilePref: ProfilePref,
    private val auth: ShgardiAuthenticate,
    private val updateDriverLocationSingle: UpdateDriverLocationSingle,
    private val orderCancellation: OrderCancellation,
    private val app: App,
    private val logoutUtils: CourierLogoutManger,
    private val talqaRunningShiftHandler: TalqaRunningShiftHandler,
    private val getDriverStatusUseCase: GetDriverStatusUseCase,
    private val orderPaidListenerUseCase: OrderPaidSocketListener,
    private val orderPaymentTypeUpdatedSocketListener: OrderPaymentTypeUpdatedSocketListener,
    private val runningOrders: RunningOrders,
) {

    fun createNotificationInstance(
        notificationType: String,
        shgardiRemoteMessages: ShgardiRemoteMessages
    ): NotificationHandler {
        return when (notificationType) {
            NotificationType.PREMIUM_SHIFT_ACCEPTED,
            NotificationType.PREMIUM_SHIFT_UPDATED,
            NotificationType.PREMIUM_SHIFT_SUSPENDED -> {
                PremiumShiftsNotification(runningShiftSingle)
            }

            NotificationType.NEW_ORDER -> NewOrderNotification(ordersQueue)
            NotificationType.FORCE_ORDER_REQUESTED -> ForceOrderRequestNotification(
                profilePref,
                auth,
                updateDriverLocationSingle
            )

            NotificationType.COMPENSATION_REQUEST -> CompensationRequestNotification()
            NotificationType.USER_CHANGE_COURIER -> UserChangeCourierNotification(orderCancellation)
            NotificationType.CHAT_MESSAGE -> ChatMessageNotification()
            NotificationType.CHAT_SUPPORT_MESSAGE -> ChatSupportMessageNotification()
            NotificationType.ORDER_CANCELED_BY_SYSTEM -> OrderCanceledBySystemNotification(
                orderCancellation
            )

            NotificationType.StackHolderFeature -> StackHolderNotification(talqaRunningShiftHandler)
            NotificationType.ORDER_CANCELED -> OrderCanceledNotification(orderCancellation)
            NotificationType.USER_SUSPENDED -> UserSuspendedNotification(
                auth,
                profilePref,
                getDriverStatusUseCase
            )

            NotificationType.USER_ACTIVATED -> UserActivatedNotification(
                updateDriverLocationSingle,
                profilePref
            )

            NotificationType.IS_DEDICATED_COURIER -> IsDedicatedCourierNotification(
                updateDriverLocationSingle
            )

            NotificationType.PAYMENT -> PaymentNotification()
            NotificationType.USER_ORDER_DELIVERED_CONFIRMATION -> OrderDeliveredConfirmationNotification()
            NotificationType.USER_ORDER__PAID_CONFIRMATION -> OrderPaidConfirmationNotification(
                orderPaidListenerUseCase
            )

            NotificationType.ORDER_PAYMENT_METHOD -> OrderPaymentMethodNotification(
                orderPaymentTypeUpdatedSocketListener
            )

            NotificationType.COURIER_DOCUMENTS_UPDATED -> CourierDocumentsUpdatedNotification()
            NotificationType.ORDER_MANUALLY_ASSIGNED -> OrderManuallyAssignedNotification(
                ordersQueue,
                runningOrders,
                shgardiRemoteMessages
            )

            NotificationType.RE_ASSIGN_REQUEST_APPROVED,
            NotificationType.RE_ASSIGN_REQUEST_REJECTED -> ReAssignRequestNotification(
                ordersQueue,
                runningOrders
            )

            NotificationType.InComingTalqaShift, NotificationType.SupportAcceptTalqaProgram -> TalqaNotification(
                talqaRunningShiftHandler
            )

            NotificationType.SupportSuspendTalqaProgram -> SupportSuspendTalqaProgramNotification(
                talqaRunningShiftHandler
            )

            else -> OtherNotifications(app, logoutUtils)
        }
    }
}