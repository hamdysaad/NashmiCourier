package base.shgardi.basestructure.defaults

import android.content.Context
import android.view.*
import androidx.databinding.DataBindingUtil
import base.shgardi.basestructure.R
import base.shgardi.basestructure.databinding.DefaultErrorLayoutBinding
import base.shgardi.basestructure.interfaces.IWrapError
import base.shgardi.basestructure.interfaces.OnRetryClick

class DefaultWrapError(val context: Context , val retryText : String? ="Retry") : IWrapError {

    private var databinding: DefaultErrorLayoutBinding? = null

    var layoutId : Int = R.layout.default_error_layout

    override fun addErrorView(root: ViewGroup?, msge: String?, onRetryClick: OnRetryClick) {
        databinding =  DataBindingUtil.bind(LayoutInflater.from(context).inflate(layoutId , null) )
        root?.removeAllViews()
        databinding?.text = msge
        databinding?.tryAgainText = retryText
        databinding?.iTryClick = onRetryClick
        root?.addView(databinding?.root)
    }
}