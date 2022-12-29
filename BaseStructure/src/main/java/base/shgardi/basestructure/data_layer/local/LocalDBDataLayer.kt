package base.shgardi.basestructure.data_layer.local

import androidx.lifecycle.LiveData
import base.shgardi.basestructure.data_layer.*
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.GlobalScope
import kotlinx.coroutines.launch

abstract class LocalDBDataLayer<RESPONSE : BaseResponseModel?> : DataLayer<LiveData<RESPONSE>  , RESPONSE>() {


    init {
        createCall()
    }

    private fun createCall() {

        CoroutineScope(Dispatchers.IO).launch{
            call()
        }
    }


     override fun call() {

        //fetch from db
    }





}