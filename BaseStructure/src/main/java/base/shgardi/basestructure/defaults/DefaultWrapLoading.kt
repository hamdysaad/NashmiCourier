package base.shgardi.basestructure.defaults

import android.content.Context
import android.view.*
import base.shgardi.basestructure.R
import base.shgardi.basestructure.interfaces.IWrapLoading

class DefaultWrapLoading(val context: Context) : IWrapLoading {


    private var loadingView: View? = null

    var layoutIdLoading : Int = R.layout.layout_loading_dialog_default

    override fun addLoadingView(root: ViewGroup?) {
        loadingView =  LayoutInflater.from(context).inflate(layoutIdLoading, null, false)
        root?.removeAllViews()
        root?.addView(loadingView)
    }
}