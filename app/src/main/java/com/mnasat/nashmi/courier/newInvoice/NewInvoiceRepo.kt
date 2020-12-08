package com.mnasat.nashmi.courier.newInvoice

import androidx.lifecycle.LiveData
import base.shgardi.basestructure.data_layer.ApiResponse
import base.shgardi.basestructure.data_layer.ContextProviders
import base.shgardi.basestructure.data_layer.NetworkBoundResource
import base.shgardi.basestructure.data_layer.Resource
import com.mnasat.nashmi.courier.newInvoice.model.FinalOrderDet
import com.mnasat.nashmi.courier.repo.repo.BaseRepository
import com.mnasat.nashmi.courier.revamp.base_integration.data.ApiService

class NewInvoiceRepo(
        val apiService: ApiService,
        val contextProviders: ContextProviders) : BaseRepository() {

    fun getOrderDetails(orderId: String, isRunning: Boolean): LiveData<Resource<FinalOrderDet?>> {

        return object : NetworkBoundResource<FinalOrderDet?, FinalOrderDet?>(contextProviders) {
            override fun createCall(): LiveData<ApiResponse<FinalOrderDet?>> {
                return if (isRunning) apiService.getDriverStateAsync(orderId) else apiService.getOldOrdersDetails(orderId)
            }

            override fun getResult(): FinalOrderDet? = itemsData

            override fun saveCallResult(item: FinalOrderDet?) {
                itemsData = item
            }
        }.asLiveData()
    }

}