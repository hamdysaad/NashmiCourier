package base.shgardi.basestructure.data_layer.wrappers.resourceswrapper

import android.graphics.drawable.Drawable
import androidx.annotation.DrawableRes
import androidx.annotation.StringRes


/**
 * We use this Resources wrapper to access any resources from data or domain layer without the need to access the context.
 */
interface ResourcesWrapper {

    fun getString(@StringRes resId: Int): String
    fun getString(resId: Int, vararg any: Any): String
    fun getQuantityString(resId: Int, quantity: Int): String
    fun getQuantityString(resId: Int, quantity: Int, vararg any: Any): String
    fun getStringArray(resId: Int): Array<String>

    fun getDrawable(@DrawableRes resId: Int): Drawable?

    //TODO add any function needed to get resources only

}