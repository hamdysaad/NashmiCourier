package base.shgardi.basestructure.online_payment

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import base.shgardi.basestructure.R
import base.shgardi.basestructure.app_base.data.AppBaseResponse
import base.shgardi.basestructure.app_base.data.BaseApiService
import base.shgardi.basestructure.data_layer.DataLayerFactory
import base.shgardi.basestructure.data_layer.ErrorStringRes
import base.shgardi.basestructure.data_layer.Resource
import base.shgardi.basestructure.data_layer.remoteDataLayerOf
import base.shgardi.basestructure.domain.entities.CancelPaymentRequest
import javax.inject.Inject

open class PaymentRepo @Inject constructor(
    val apiService: BaseApiService
) {


    fun fetchCheckoutId(checkoutIdRequest: CheckoutIdRequest): LiveData<Resource<CheckoutIdRes?>> {
        return MutableLiveData<Resource<CheckoutIdRes?>>().apply {
            postValue(Resource.loading())
            DataLayerFactory.withDeferred {
                val map = HashMap<String, Any>()
                map["methodType"] = checkoutIdRequest.methodType!!.value
                map["amount"] = checkoutIdRequest.amount
                map["currency"] = checkoutIdRequest.currency
                map["orderId"] = checkoutIdRequest.orderId ?: ""
                apiService.fetchCheckoutId(map)
            }.addOnSuccess {
                postValue(Resource.success(it))
            }.addOnError {
                postValue(Resource.error(it ?: ErrorStringRes(R.string.anErrorOccured)))
            }.run()
        }
    }

    fun checkPaymentResultRes(it: String, id: String): LiveData<Resource<CheckPaymentResultRes?>> {
        return MutableLiveData<Resource<CheckPaymentResultRes?>>().apply {
            postValue(Resource.loading())
            DataLayerFactory.withDeferred {
                val map = HashMap<String, Any>()
                map["resourcePath"] = it
                map["id"] = id
                apiService.checkPaymentResult(map)
            }.addOnSuccess {
                postValue(Resource.success(it))
            }.addOnError {
                postValue(Resource.error(it ?: ErrorStringRes(R.string.anErrorOccured)))
            }.run()
        }
    }


    suspend fun cancelCheckPaymentResult(
        checkoutId: String
    ): Resource<AppBaseResponse?> {
        return remoteDataLayerOf {
            apiService.cancelPayment(CancelPaymentRequest(checkoutId))
        }.run()

    }

}