package com.mnasat.nashmi.courier.data.repositories.repositries

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import base.shgardi.basestructure.App
import base.shgardi.basestructure.R
import base.shgardi.basestructure.app_base.auth.ShgardiAuthenticate
import base.shgardi.basestructure.data_layer.BaseRepository
import base.shgardi.basestructure.data_layer.DataLayerFactory
import base.shgardi.basestructure.data_layer.ErrorStringRes
import base.shgardi.basestructure.data_layer.Resource
import base.shgardi.basestructure.domain.usecaes.authentication.RefreshTokenUseCase
import com.mnasat.nashmi.courier.data.remote.ApiServices
import com.mnasat.nashmi.courier.domain.models.responses.GetOldOrderDetailsResponse
import com.mnasat.nashmi.courier.presentation.models.BuyerInfo
import com.mnasat.nashmi.courier.presentation.models.DropOffLocation
import com.mnasat.nashmi.courier.presentation.models.FinalOrderDet
import com.mnasat.nashmi.courier.presentation.models.Order
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class InvoiceOrderRepo @Inject constructor(
    refreshTokenUseCase: RefreshTokenUseCase,
    authenticate: ShgardiAuthenticate,
    app: App,
    private val apiService: ApiServices
) : BaseRepository(refreshTokenUseCase, authenticate, app) {

    fun getDetails(orderId: String, isRunning: Boolean): LiveData<Resource<FinalOrderDet?>> =
        if (isRunning) getRunningOrderDetails(orderId) else getOldOrderDetails(orderId)


    fun getRunningOrderDetails(orderId: String): LiveData<Resource<FinalOrderDet?>> {
        return MutableLiveData<Resource<FinalOrderDet?>>().apply {
            postValue(Resource.loading())
            DataLayerFactory.withDeferred {
                apiService.getRunningOrderDetailsAsync(orderId)
            }.addOnSuccess {
                it?.response?.order?.let { order ->
                    order.orderExtraInfoParsed = order.parseStoreInfo()
                }
                postValue(Resource.success(it))
            }.addOnError {
                postValue(Resource.error(it ?: ErrorStringRes(R.string.anErrorOccured)))
            }.run()
        }
    }

    private fun getOldOrderDetails(orderId: String): LiveData<Resource<FinalOrderDet?>> {
        return MutableLiveData<Resource<FinalOrderDet?>>().apply {
            postValue(Resource.loading())
            DataLayerFactory.withDeferred {
                apiService.getOldOrdersDetails(orderId)
            }.addOnSuccess {
                postValue(Resource.success(parseOldOrderDetailsResponse(it)))
            }.addOnError {
                postValue(Resource.error(it ?: ErrorStringRes(R.string.anErrorOccured)))
            }.run()
        }
    }

    fun parseOldOrderDetailsResponse(response: GetOldOrderDetailsResponse?): FinalOrderDet {
        val new = FinalOrderDet()
        val old = response?.response

        val oldOrder = old?.order
        val oldUser = old?.user
        val oldStore = old?.store
        //driver data
        val oldDriver = old?.driver

        new.response?.order = Order(
            orderType = oldOrder?.orderType ?: 0,
            orderStatus = oldOrder?.orderStatus ?: 0,
            id = oldOrder?.id ?: "",
            deliveryFee = oldOrder?.deliveryFee ?: 0.0,
            deliveryFeeAfterDiscount = oldOrder?.deliveryFeeAfterDiscount ?: 0.0,
            distance = oldOrder?.distance ?: 0.0,
            driverId = oldOrder?.driverId ?: "",
            finalTotal = oldOrder?.finalTotal ?: 0.0,
            extraFee = oldOrder?.extraFee ?: 0.0,
            extraStoreFee = oldOrder?.extraStoreFee ?: 0.0,
            deliveryPaymentType = oldOrder?.deliveryPaymentType ?: 0,
            femaleFee = oldOrder?.femaleFee ?: 0.0,
            invoiceImageUrl = oldOrder?.invoiceImageUrl ?: "",
            notes = oldOrder?.notes ?: "",
            orderNumber = oldOrder?.orderNumber ?: "",
            price = oldOrder?.price ?: 0.0,
            partnerPromoDiscount = oldOrder?.partnerPromoDiscount,
            storeDiscount = oldOrder?.storeDiscount ?: 0.0,
            buyerId = oldOrder?.buyerId ?: "",
            paymentType = oldOrder?.paymentType ?: 0,
            storeReceivables = oldOrder?.storeReceivables ?: 0.0,
            promoCode = oldOrder?.promoCode ?: "",
            dropOffGeoLocation = oldOrder?.dropOffGeoLocation ?: "",
            dropOffLocationDetails = oldOrder?.dropOffLocationDetails ?: "",
            pickupLocation = DropOffLocation(
                oldOrder?.pickupLocation?.latitude ?: 0.0,
                oldOrder?.pickupLocation?.longitude ?: 0.0
            ),
            pickupGeoLocation = oldOrder?.pickupGeoLocation ?: "",
            pickupLocationDetails = oldOrder?.pickupLocationDetails ?: "",
            dropOffLocation = DropOffLocation(
                oldOrder?.dropOffLocation?.latitude ?: 0.0,
                oldOrder?.dropOffLocation?.longitude ?: 0.0
            ),
            buyerInfo = BuyerInfo(
                oldUser?.fullName ?: "",
                oldUser?.id ?: "",
                oldUser?.phoneNumber ?: "",
                oldUser?.profilePictureUrl ?: "",
                oldUser?.rate ?: 0.0
            ),
            storeId = old?.store?.id ?: "",
            storeInfo = BuyerInfo(
                oldStore?.fullName ?: "",
                oldStore?.id ?: "",
                oldStore?.phoneNumber ?: "",
                oldStore?.profilePictureUrl ?: "",
                oldStore?.rate ?: 0.0
            ),
            items = oldOrder?.items ?: listOf(),
            createdAt = oldOrder?.date ?: "",
            driverInfo = BuyerInfo(
                oldDriver?.fullName ?: "",
                oldDriver?.id ?: "",
                oldDriver?.phoneNumber ?: "",
                oldDriver?.profilePictureUrl ?: "",
                oldDriver?.rate ?: 0.0
            )
        )

        return new
    }

}