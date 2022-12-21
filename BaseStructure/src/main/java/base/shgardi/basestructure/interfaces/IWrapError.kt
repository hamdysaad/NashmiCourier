package base.shgardi.basestructure.interfaces

import android.view.ViewGroup

interface IWrapError {

    fun addErrorView(root: ViewGroup?, msge: String?, onRetryClick: OnRetryClick)
}