package com.mnasat.nashmi.courier.domain.usecases.orders.di

import com.mnasat.nashmi.courier.domain.usecases.orders.socket.*
import com.mnasat.nashmi.courier.socket.CourierSocket
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
object DomainOrdersDiModule {

    @Provides
    fun provideAddOrderToOrderQueueUseCase(courierSocket: CourierSocket) =
        AddOrderToOrderQueueSocketListener(courierSocket)

    @Provides
    fun provideDriverAcceptedOrderUseCase(courierSocket: CourierSocket) =
        DriverAcceptedOrderSocketListener(courierSocket)

    @Provides
    fun provideForceAssignedUseCase(courierSocket: CourierSocket) =
        ForceAssignedSocketListener(courierSocket)

    @Provides
    fun provideOrderCanceledUseCase(courierSocket: CourierSocket) =
        OrderCanceledSocketListener(courierSocket)

    @Provides
    fun provideOrderClosedBySystemUseCase(courierSocket: CourierSocket) =
        OrderClosedBySystemSocketListener(courierSocket)

    @Provides
    fun provideOrderDeclinedUseCase(courierSocket: CourierSocket) =
        OrderDeclinedSocketListener(courierSocket)


    @Provides
    fun provideOrderDeliveredConfirmationUseCase(courierSocket: CourierSocket) =
        OrderDeliveredConfirmationSocketListener(courierSocket)

    @Provides
    fun provideOrderDriverChangedUseCase(courierSocket: CourierSocket) =
        OrderDriverChangedSocketListener(courierSocket)


    @Provides
    fun provideOrderInvoiceUpdatedUseCase(courierSocket: CourierSocket) =
        OrderInvoiceUpdatedSocketListener(courierSocket)


    @Provides
    fun provideOrderPaidUseCase(courierSocket: CourierSocket) =
        OrderPaidSocketListener(courierSocket)



    @Provides
    fun provideOrderPaymentTypeUpdatedUseCase(courierSocket: CourierSocket) =
        OrderPaymentTypeUpdatedSocketListener(courierSocket)

    @Provides
    fun provideOrderReAssignedBySupportUseCase(courierSocket: CourierSocket) =
        OrderReAssignedBySupportSocketListener(courierSocket)


//    @Provides
//    fun provideOrderStatusUpdatedUseCase(courierSocket: CourierSocket) =
//        OrderStatusUpdatedUseCase(courierSocket)


    @Provides
    fun provideReceiveOrderUseCase(courierSocket: CourierSocket) =
        ReceiveOrderSocketListener(courierSocket)

    @Provides
    fun provideRemoveOrderFromQueueListUseCase(courierSocket: CourierSocket) =
        RemoveOrderFromQueueListSocketListener(courierSocket)


    @Provides
    fun provideStoreOrderCanceledUseCase(courierSocket: CourierSocket) =
        StoreOrderCanceledSocketListener(courierSocket)

    @Provides
    fun provideStorePickupConfirmationUseCase(courierSocket: CourierSocket) =
        StorePickupConfirmationSocketListener(courierSocket)


    @Provides
    fun provideStorePickupNotConfirmationUseCase(courierSocket: CourierSocket) =
        StorePickupNotConfirmationSocketListener(courierSocket)


}