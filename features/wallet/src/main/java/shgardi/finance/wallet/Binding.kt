package shgardi.finance.wallet

import android.graphics.drawable.Drawable
import android.util.Log
import android.widget.ImageView
import androidx.databinding.BindingAdapter
import com.bumptech.glide.Glide
import com.bumptech.glide.request.RequestOptions

@BindingAdapter(value = ["app:imageCompleteUrl", "app:placeHolder"], requireAll = false)
fun setImageUrl(image: ImageView, completeUrl: String?, placeHolder: Drawable?) {
    Log.e("setImageUrl", "setImageUrl: " + completeUrl)
    val requestOptions = RequestOptions()
    placeHolder?.let { requestOptions.placeholder(it) }
    completeUrl?.let {
        Glide.with(image.context)
            .load(it)
            .apply(requestOptions)
            .into(image)
    }
}