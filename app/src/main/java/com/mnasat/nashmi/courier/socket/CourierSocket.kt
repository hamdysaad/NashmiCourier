package com.mnasat.nashmi.courier.socket

import base.shgardi.basestructure.domain.models.SocketErrorModel
import base.shgardi.basestructure.domain.usecaes.socket.SocketErrorListenerUseCase
import base.shgardi.basestructure.huawei.map_handler.ShgardiLatLng
import base.shgardi.basestructure.socket.BaseSocket
import com.google.gson.JsonObject
import com.mnasat.nashmi.courier.base.signalr.enums.SocketMethodListener
import com.mnasat.nashmi.courier.domain.models.responses.IsCourierSuspended
import com.mnasat.nashmi.courier.domain.usecases.courierprofile.ReceiveIsSuspendedUseCase
import com.mnasat.nashmi.courier.domain.usecases.orders.*
import com.mnasat.nashmi.courier.presentation.models.OrderModel
import io.reactivex.subjects.PublishSubject
import kotlinx.coroutines.flow.MutableSharedFlow
import org.koin.core.KoinComponent
import org.koin.core.inject
import javax.inject.Inject

class CourierSocket @Inject constructor(): BaseSocket() {

    val socketErrorHandler by lazy { MutableSharedFlow<SocketErrorModel?>(0, extraBufferCapacity = 10) }
    val receivedOrder by lazy { MutableSharedFlow<OrderModel?>(0, extraBufferCapacity = 10) }
    val forceAssigned by lazy { MutableSharedFlow<OrderModel?>(0, extraBufferCapacity = 10) }
    val storePickupConfirmation by lazy { MutableSharedFlow<String?>(0, extraBufferCapacity = 10) }
    val StoreNotConfirmedPickup by lazy { MutableSharedFlow<String?>(0, extraBufferCapacity = 10) }
    val orderStatusUpdated by lazy {
        MutableSharedFlow<OrderModel?>(
            0,
            extraBufferCapacity = 10
        )
    }
    val orderHitMap by lazy { PublishSubject.create<JsonObject?>() }
    val orderDeclined by lazy { PublishSubject.create<String?>() }
    val isCourierSuspended by lazy { MutableSharedFlow<IsCourierSuspended?>(0, extraBufferCapacity = 10) }
    val orderDismissed by lazy { MutableSharedFlow<String?>(0, extraBufferCapacity = 10) }
    val orderedCanceled by lazy { MutableSharedFlow<String?>(0, extraBufferCapacity = 10) }
    val driverChanged by lazy { MutableSharedFlow<String?>(0, extraBufferCapacity = 10) }
    val storeOrderCanceled by lazy { MutableSharedFlow<String?>(0, extraBufferCapacity = 10) }
    val orderDropOffUpdated by lazy { MutableSharedFlow<String?>(0, extraBufferCapacity = 10) }
    val invoiceIssued by lazy {
        MutableSharedFlow<String?>(
            0,
            extraBufferCapacity = 10
        )
    }
    val invoiceIssuedUpdated by lazy { PublishSubject.create<String?>() }
    val closeOrderBySystem by lazy { MutableSharedFlow<String?>(0, extraBufferCapacity = 10) }
    val orderReassignedBySupport by lazy { PublishSubject.create<String?>() }
    val receiveListQueue by lazy { PublishSubject.create<JsonObject?>() }
    val removeOrderFromListQueue by lazy { MutableSharedFlow<String?>(0, extraBufferCapacity = 10) }
    val itemAddedToListQueue by lazy { MutableSharedFlow<JsonObject?>(0, extraBufferCapacity = 10) }
    val addToOrderQueue by lazy { MutableSharedFlow<OrderModel?>(0, extraBufferCapacity = 10) }
    val addToHitMap by lazy {
        MutableSharedFlow<Map<String?, ShgardiLatLng>?>(
            0,
            extraBufferCapacity = 10
        )
    }
    val driverAcceptedOrder by lazy {
        MutableSharedFlow<String?>(
            0,
            extraBufferCapacity = 10
        )
    }
    val userOrderDeliveredConfirmation by lazy {
        MutableSharedFlow<String?>(
            0,
            extraBufferCapacity = 10
        )
    }
    val userOrderPaymentTypeUpdated by lazy {
        MutableSharedFlow<String?>(
            0,
            extraBufferCapacity = 10
        )
    }
    val userOrderPaidConfirmation by lazy {
        MutableSharedFlow<String?>(
            0,
            extraBufferCapacity = 10
        )
    }



    var receivedOrderCallback: ((JsonObject) -> Unit)? = null
    var forceAssignedCallback: ((JsonObject) -> Unit)? = null
    var storePickupConfirmationCallback: ((JsonObject) -> Unit)? = null
    var StoreNotConfirmedPickupCallback: ((JsonObject) -> Unit)? = null
    var orderStatusUpdatedCallback: ((JsonObject) -> Unit)? = null
    var orderHitMapCallback: ((JsonObject) -> Unit)? = null
    var orderDeclineCallback: ((JsonObject) -> Unit)? = null
    var isCourierSuspendedCallback: ((JsonObject) -> Unit)? = null
    var orderDismissedCallback: ((JsonObject) -> Unit)? = null
    var orderedCanceledCallback: ((JsonObject) -> Unit)? = null
    var driverChangedCallback: ((JsonObject) -> Unit)? = null
    var storeOrderCanceledCallback: ((JsonObject) -> Unit)? = null
    var orderDropOffUpdatedCallback: ((JsonObject) -> Unit)? = null
    var invoiceIssuedCallback: ((JsonObject) -> Unit)? = null
    var invoiceIssuedUpdatedCallback: ((JsonObject) -> Unit)? = null
    var closeOrderBySystemCallback: ((JsonObject) -> Unit)? = null
    var orderReassignedBySupportCallback: ((JsonObject) -> Unit)? = null
    var receiveListQueueCallback: ((JsonObject) -> Unit)? = null
    var removeOrderFromListQueueCallback: ((JsonObject) -> Unit)? = null
    var itemAddedToListQueueCallback: ((JsonObject) -> Unit)? = null
    var addToOrderQueueCallback: ((JsonObject) -> Unit)? = null
    var addToHitMapCallback: ((JsonObject) -> Unit)? = null
    var driverAcceptedOrderCallback: ((JsonObject) -> Unit)? = null
    var userOrderDeliveredConfirmationCallback: ((JsonObject) -> Unit)? = null
    var userOrderPaymentTypeUpdatedCallback: ((JsonObject) -> Unit)? = null
    var userOrderPaidConfirmationCallback: ((JsonObject) -> Unit)? = null


//   private val  socketErrorListenerUseCase  : SocketErrorListenerUseCase by inject()
    init {
//        socketErrorListenerUseCase.subscribe{
//            socketErrorHandler.tryEmit(it)
//        }
        ReceiveOrderUseCase(this).subscribe{
            receivedOrder.tryEmit(it)
        }

        ForceAssignedUseCase(this).subscribe(){
            forceAssigned.tryEmit(it)
        }

        StorePickupConfirmationUseCase(this).subscribe(){
            storePickupConfirmation.tryEmit(it)
        }

        StorePickupNotConfirmationUseCase(this).subscribe(){
            StoreNotConfirmedPickup.tryEmit(it)
        }
        OrderStatusUpdatedUseCase(this).subscribe(){
            orderStatusUpdated.tryEmit(it)
        }

        OrderDeclinedUseCase(this).subscribe(){
            it ?: return@subscribe
            orderDeclined.onNext(it)
        }

        ReceiveIsSuspendedUseCase(this).subscribe(){
            isCourierSuspended.tryEmit(it)
        }

        OrderDismissedUseCase(this).subscribe(){
            orderDismissed.tryEmit(it)
        }
        OrderCanceledUseCase(this).subscribe(){
            orderedCanceled.tryEmit(it)
        }

        OrderDriverChangedUseCase(this).subscribe(){
            driverChanged.tryEmit(it)
        }

        StoreOrderCanceledUseCase(this).subscribe(){
            storeOrderCanceled.tryEmit(it)
        }

        OrderDropOffUpdatedUseCase(this).subscribe(){
            orderDropOffUpdated.tryEmit(it)
        }

        OrderInvoiceIssuedUseCase(this).subscribe(){
            invoiceIssued.tryEmit(it)
        }

        OrderInvoiceUpdatedUseCase(this).subscribe(){
            it ?: return@subscribe
            invoiceIssuedUpdated.onNext(it)
        }

        OrderClosedBySystemUseCase(this).subscribe(){
            closeOrderBySystem.tryEmit(it)
        }


        OrderReAssignedBySupportUseCase(this).subscribe(){
            it ?: return@subscribe
            orderReassignedBySupport.onNext(it)
        }

        RemoveOrderFromQueueListUseCase(this).subscribe(){
            removeOrderFromListQueue.tryEmit(it)
        }

        AddOrderToOrderQueueUseCase(this).subscribe(){
            addToOrderQueue.tryEmit(it)
        }

        AddToHitMapUseCase(this).subscribe(){
            addToHitMap.tryEmit(it)
        }
        DriverAcceptedOrderUseCase(this).subscribe(){
            driverAcceptedOrder.tryEmit(it)
        }

        OrderDeliveredConfirmationUseCase(this).subscribe(){
            userOrderDeliveredConfirmation.tryEmit(it)
        }

        OrderPaymentTypeUpdatedUseCase(this).subscribe(){
            userOrderPaymentTypeUpdated.tryEmit(it)
        }

        OrderPaidUseCase(this).subscribe(){
            userOrderPaidConfirmation.tryEmit(it)
        }

    }
    private val methodsListeners = listOf(
        SocketMethodListener.RECEIVED_ORDER             to {receivedOrderCallback},
        SocketMethodListener.STORE_PICKUP_CONFIRMATION  to {forceAssignedCallback},
        SocketMethodListener.STORE_PICKUP_CONFIRMATION  to {storePickupConfirmationCallback},
        SocketMethodListener.StoreNotConfirmedPickup    to {StoreNotConfirmedPickupCallback},
        SocketMethodListener.ORDER_STATUS_UPDATED       to {orderStatusUpdatedCallback},
        SocketMethodListener.ORDERS_HIT_MAP             to {orderHitMapCallback},
        SocketMethodListener.ORDER_DECLINED             to {orderDeclineCallback},
        SocketMethodListener.IS_SUSPENDED               to {isCourierSuspendedCallback},
        SocketMethodListener.IS_SUSPENDED               to {isCourierSuspendedCallback},
        SocketMethodListener.ORDERED_DISMISSED          to {orderDismissedCallback},
        SocketMethodListener.ORDERED_CANCELED           to {orderedCanceledCallback},
        SocketMethodListener.DRIVER_CHANGED             to {driverChangedCallback},
        SocketMethodListener.STORE_ORDER_CANCELED       to {storeOrderCanceledCallback},
        SocketMethodListener.STORE_ORDER_CANCELED       to {storeOrderCanceledCallback},
        SocketMethodListener.ORDER_DROP_OFF_UPDATED     to {orderDropOffUpdatedCallback},
        SocketMethodListener.INVOICE_ISSUED             to {invoiceIssuedCallback},
        SocketMethodListener.INVOICE_ISSUED_UPDATED     to {invoiceIssuedUpdatedCallback},
        SocketMethodListener.CLOSE_ORDER_BY_SYSTEM      to {closeOrderBySystemCallback},
        SocketMethodListener.ORDER_REASSIGNED_BY_SUPPORT   to {orderReassignedBySupportCallback},
        SocketMethodListener.RECEIVE_LIST_QUEUE            to {receiveListQueueCallback},
        SocketMethodListener.REMOVE_ORDER_FROM_LIST_QUEUE  to {removeOrderFromListQueueCallback},
        SocketMethodListener.ITEM_ADDED_TO_LIST_QUEUE      to {itemAddedToListQueueCallback},
        SocketMethodListener.ADD_TO_ORDER_QUEUE            to {addToOrderQueueCallback},
        SocketMethodListener.ADD_TO_HIT_MAP                to {addToHitMapCallback},
        SocketMethodListener.DRIVER_ACCEPTED_ORDER         to {driverAcceptedOrderCallback},
        SocketMethodListener.USER_ORDER_DELIVERED_CONFIRMATION      to {userOrderDeliveredConfirmationCallback},
        SocketMethodListener.USER_ORDER_PAYMENT_TYPE_UPDATED        to {userOrderPaymentTypeUpdatedCallback},
        SocketMethodListener.USER_ORDER__PAID_CONFIRMATION          to {userOrderPaidConfirmationCallback},
    )

    override fun getMethodsListeners(): MutableList<Pair<String, () -> ((JsonObject) -> Unit)?>> {
        val methods = super.getMethodsListeners()
        methods.addAll(methodsListeners.map { it.first.method to it.second })
        return methods
    }



}