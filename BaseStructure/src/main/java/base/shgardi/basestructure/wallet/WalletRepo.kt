package base.shgardi.basestructure.wallet

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import base.shgardi.basestructure.R
import base.shgardi.basestructure.app_base.WalletValueRes
import base.shgardi.basestructure.app_base.data.BaseApiService
import base.shgardi.basestructure.data_layer.*
import base.shgardi.basestructure.online_payment.CheckPaymentResultRes
import javax.inject.Inject

open class WalletRepo @Inject constructor(val apiService: BaseApiService) {

    fun getWalletValue(): LiveData<Resource<WalletValueRes?>> {
        return MutableLiveData<Resource<WalletValueRes?>>().apply {
            postValue(Resource.loading())
            DataLayerFactory.withDeferred {
                apiService.getWalletValue()
            }.addOnSuccess {
                postValue(Resource.success(it))
            }.addOnError {
                postValue(Resource.error(it ?: ErrorStringRes(R.string.anErrorOccured)))
            }.run()
        }
    }

}