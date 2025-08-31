package com.mnasat.nashmi.courier.presentation.base

import android.content.Context
import androidx.databinding.DataBindingUtil
import androidx.databinding.ViewDataBinding
import base.coreresource.BaseStrings
import base.shgardi.basestructure.R
import com.shgardi.network.NetworkResource
import com.shgardi.network.Status
import com.shgardi.basecore.presentation.interfaces.OnRetryClick
import com.mnasat.nashmi.courier.databinding.ErrorLayoutBinding


abstract class AppBaseRVAdapter<T , BINDING : ViewDataBinding>(context: Context?,  resource: NetworkResource<ArrayList<T>?>? = null) : BaseRVAdapter<T, BINDING>(context , resource) {


    override val errorMessage: String?
        get() = resource?.message?:super.errorMessage

    override val errorLayout: Int
        get() = com.mnasat.nashmi.courier.R.layout.error_layout

    override val retryAgainText: String?
        get() = context?.getString(BaseStrings.mpos_retry_button)  ?: super.retryAgainText

    override fun bindErrorViewHolder(holder: BaseRVAdapter<* ,*>.ErrorItem, resource: NetworkResource<ArrayList<T>?>?) {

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