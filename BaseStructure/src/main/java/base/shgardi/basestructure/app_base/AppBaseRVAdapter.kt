package base.shgardi.basestructure.app_base

import android.content.Context
import androidx.databinding.ViewDataBinding
import base.shgardi.basestructure.R
import base.shgardi.basestructure.base.BaseRVAdapter
import base.shgardi.basestructure.data_layer.Resource
import base.shgardi.basestructure.data_layer.Status

abstract class AppBaseRVAdapter<T , BINDING : ViewDataBinding>(context: Context?,  resource: Resource<ArrayList<T>?>? = null) : BaseRVAdapter<T, BINDING>(context , resource) {


    override val errorMessage: String?
        get() = resource?.message?:super.errorMessage

    override val retryAgainText: String?
        get() = context?.getString(R.string.mpos_retry_button)  ?: super.retryAgainText


    override fun getItems(): List<T?>? {
        return when(resource?.status ?: Status.EMPTY){
            Status.SUCCESS -> super.getItems()
            else -> emptyList()
        }
    }
}