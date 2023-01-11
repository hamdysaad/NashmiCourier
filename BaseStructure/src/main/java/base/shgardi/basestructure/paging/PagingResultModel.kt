package base.shgardi.basestructure.paging

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.paging.PagingData
import base.shgardi.basestructure.data_layer.Resource

class PagingResultModel <RESULT, T : Any> {

    var pagingDataLD: LiveData<PagingData<T>>? = null

    var result: MutableLiveData<RESULT>? = null

    var initialLoad  = MutableLiveData<Resource<List<Any>>>()
}