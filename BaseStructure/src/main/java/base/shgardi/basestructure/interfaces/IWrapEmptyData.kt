package base.shgardi.basestructure.interfaces

import android.view.ViewGroup

interface IWrapEmptyData {

    fun addEmptyView(root: ViewGroup? , msge : String? = null)
    fun addEmptyView(root: ViewGroup? )
}