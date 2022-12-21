package base.shgardi.basestructure.binding

import android.graphics.drawable.Drawable
import android.net.Uri
import android.widget.ImageView
import androidx.annotation.DrawableRes
import androidx.databinding.BindingAdapter
import base.shgardi.basestructure.utils.ImageLoader

object ImageLoaderBinding{

    @JvmStatic
    @BindingAdapter("imageUri")
     fun loadImageUri(view: ImageView, uri: Uri?) {
        ImageLoader.loadImageUri(view , uri)
    }

    @Synchronized
    @JvmStatic
    @BindingAdapter(value = ["imageUrl" , "error" , "placeholder" , "isProgress" ],requireAll = false)
     fun loadImageUrl(view: ImageView?, url: String?, error : Drawable? = null, placeholder : Drawable? = null, isProgress : Boolean = true) {
        ImageLoader.loadImageUrl(view ,  url  , error , placeholder , isProgress)
    }

    @JvmStatic
    @BindingAdapter("imageDrawable")
     fun loadImageDrawable(view: ImageView,  @DrawableRes drawableId: Int) {
        ImageLoader.loadDrawable(view ,drawableId)
    }


}
