package com.mnasat.nashmi.courier.data.repositories.repositries

import androidx.lifecycle.LiveData
import base.shgardi.basestructure.data_layer.ApiResponse
import base.shgardi.basestructure.data_layer.ContextProviders
import base.shgardi.basestructure.data_layer.NetworkBoundResource
import base.shgardi.basestructure.data_layer.Resource
import com.mnasat.nashmi.courier.data.remote.ApiServices
import com.mnasat.nashmi.courier.domain.models.responses.GetOldOrderDetailsResponse
import com.mnasat.nashmi.courier.data.remote.BaseRepository
import com.mnasat.nashmi.courier.presentation.models.*

class InvoiceOrderRepo(
    val apiService: ApiServices,
    val contextProviders: ContextProviders
) : BaseRepository() {

    fun getDetails(orderId: String, isRunning: Boolean): LiveData<Resource<FinalOrderDet?>> =
        if (isRunning) getRunningOrderDetails(orderId) else getOldOrderDetails(orderId)


    fun getRunningOrderDetails(orderId: String): LiveData<Resource<FinalOrderDet?>> {

        return object : NetworkBoundResource<FinalOrderDet?, FinalOrderDet?>(contextProviders) {
            override fun createCall(): LiveData<ApiResponse<FinalOrderDet?>> {
                return apiService.getRunningOrderDetailsAsync(orderId)
            }

            override fun getResult(): FinalOrderDet? = itemsData

            override fun saveCallResult(item: FinalOrderDet?) {
                item?.response?.order.let {
                    it?.orderExtraInfoParsed = it?.parseStoreInfo()
                }
                itemsData = item
            }
        }.asLiveData()
    }

    private fun getOldOrderDetails(orderId: String): LiveData<Resource<FinalOrderDet?>> {
        return object :
            NetworkBoundResource<FinalOrderDet?, GetOldOrderDetailsResponse?>(contextProviders) {
            override fun createCall(): LiveData<ApiResponse<GetOldOrderDetailsResponse?>> {
                return apiService.getOldOrdersDetails(orderId)
            }

            override fun getResult(): FinalOrderDet? {
                return itemsData
            }

            override fun saveCallResult(item: GetOldOrderDetailsResponse?) {
                itemsData = parseOldOrderDetailsResponse(item)
            }

        }.asLiveData()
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