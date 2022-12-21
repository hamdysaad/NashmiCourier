package base.shgardi.basestructure.data_layer.wrappers.resourceswrapper

import android.content.Context
import android.graphics.drawable.Drawable
import androidx.core.content.ContextCompat

internal class ResourcesWrapperImpl(
    private val context: Context
) : ResourcesWrapper {

    override fun getString(resId: Int): String {
        return context.getString(resId)
    }

    override fun getString(resId: Int, vararg any: Any): String {
        return context.getString(resId, any)
    }

    override fun getQuantityString(resId: Int, quantity: Int): String {
        return context.resources.getQuantityString(resId, quantity)
    }

    override fun getQuantityString(resId: Int, quantity: Int, vararg any: Any): String {
        return context.resources.getQuantityString(resId, quantity, any)
    }

    override fun getStringArray(resId: Int): Array<String>{
        return context.resources.getStringArray(resId)
    }

    override fun getDrawable(resId: Int): Drawable? {
        return ContextCompat.getDrawable(context, resId)
    }
}