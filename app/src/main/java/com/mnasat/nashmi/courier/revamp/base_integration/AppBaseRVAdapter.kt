package com.mnasat.nashmi.courier.revamp.base_integration

import android.content.Context
import androidx.databinding.DataBindingUtil
import androidx.databinding.ViewDataBinding
import base.shgardi.basestructure.App.Companion.appInstance
import base.shgardi.basestructure.R
import base.shgardi.basestructure.data_layer.Resource
import base.shgardi.basestructure.data_layer.Status
import base.shgardi.basestructure.databinding.DefaultErrorLayoutBinding
import base.shgardi.basestructure.interfaces.OnRetryClick
import com.mnasat.nashmi.courier.databinding.ErrorLayoutBinding

abstract class AppBaseRVAdapter<T , BINDING : ViewDataBinding>(context: Context?,  resource: Resource<ArrayList<T>?>? = null) : BaseRVAdapter<T, BINDING>(context , resource) {


    override val errorMessage: String?
        get() = resource?.message?:super.errorMessage

    override val errorLayout: Int
        get() = com.mnasat.nashmi.courier.R.layout.error_layout

    override val retryAgainText: String?
        get() = appInstance.getString(R.string.mpos_retry_button)  ?: super.retryAgainText

    override fun bindErrorViewHolder(holder: BaseRVAdapter<* ,*>.ErrorItem, resource: Resource<ArrayList<T>?>?) {

        val binding = DataBindingUtil.bind<ErrorLayoutBinding>(holder.itemView)
        binding?.text = resource?.message?: errorMessage
        binding?.tryAgainText = retryAgainText
        binding?.iTryClick = object : OnRetryClick {
            override fun onRetry() {
                this@AppBaseRVAdapter.onRetry()
            }
        }
    }


    override fun getItems(): List<T?>? {
        return when(resource?.status ?: Status.EMPTY){
            Status.SUCCESS -> super.getItems()
            else -> emptyList()
        }
    }

}