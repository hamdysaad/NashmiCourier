package com.mnasat.nashmi.courier.domain.usecases.orders.di

import com.mnasat.nashmi.courier.domain.usecases.orders.*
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
        AddOrderToOrderQueueUseCase(courierSocket)

    @Provides
    fun provideDriverAcceptedOrderUseCase(courierSocket: CourierSocket) =
        DriverAcceptedOrderUseCase(courierSocket)

    @Provides
    fun provideForceAssignedUseCase(courierSocket: CourierSocket) =
        ForceAssignedUseCase(courierSocket)

    @Provides
    fun provideOrderCanceledUseCase(courierSocket: CourierSocket) =
        OrderCanceledUseCase(courierSocket)

    @Provides
    fun provideOrderClosedBySystemUseCase(courierSocket: CourierSocket) =
        OrderClosedBySystemUseCase(courierSocket)

    @Provides
    fun provideOrderDeclinedUseCase(courierSocket: CourierSocket) =
        OrderDeclinedUseCase(courierSocket)


    @Provides
    fun provideOrderDeliveredConfirmationUseCase(courierSocket: CourierSocket) =
        OrderDeliveredConfirmationUseCase(courierSocket)

    @Provides
    fun provideOrderDriverChangedUseCase(courierSocket: CourierSocket) =
        OrderDriverChangedUseCase(courierSocket)


    @Provides
    fun provideOrderInvoiceUpdatedUseCase(courierSocket: CourierSocket) =
        OrderInvoiceUpdatedUseCase(courierSocket)


    @Provides
    fun provideOrderPaidUseCase(courierSocket: CourierSocket) =
        OrderPaidUseCase(courierSocket)



    @Provides
    fun provideOrderPaymentTypeUpdatedUseCase(courierSocket: CourierSocket) =
        OrderPaymentTypeUpdatedUseCase(courierSocket)

    @Provides
    fun provideOrderReAssignedBySupportUseCase(courierSocket: CourierSocket) =
        OrderReAssignedBySupportUseCase(courierSocket)


//    @Provides
//    fun provideOrderStatusUpdatedUseCase(courierSocket: CourierSocket) =
//        OrderStatusUpdatedUseCase(courierSocket)


    @Provides
    fun provideReceiveOrderUseCase(courierSocket: CourierSocket) =
        ReceiveOrderUseCase(courierSocket)

    @Provides
    fun provideRemoveOrderFromQueueListUseCase(courierSocket: CourierSocket) =
        RemoveOrderFromQueueListUseCase(courierSocket)


    @Provides
    fun provideStoreOrderCanceledUseCase(courierSocket: CourierSocket) =
        StoreOrderCanceledUseCase(courierSocket)

    @Provides
    fun provideStorePickupConfirmationUseCase(courierSocket: CourierSocket) =
        StorePickupConfirmationUseCase(courierSocket)


    @Provides
    fun provideStorePickupNotConfirmationUseCase(courierSocket: CourierSocket) =
        StorePickupNotConfirmationUseCase(courierSocket)


}