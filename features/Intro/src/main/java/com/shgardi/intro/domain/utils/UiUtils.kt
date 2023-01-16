package com.shgardi.intro.domain.utils

import android.graphics.drawable.Drawable
import android.os.Build
import android.text.Html
import android.view.View
import android.view.WindowManager
import android.widget.ImageView
import android.widget.TextView
import androidx.databinding.BindingAdapter
import com.bumptech.glide.Glide
import com.bumptech.glide.request.RequestOptions

fun enableFullScreen(activity: androidx.fragment.app.FragmentActivity?) {
    //show system UI
    activity!!.window?.setFlags(
        WindowManager.LayoutParams.FLAG_FULLSCREEN,
        WindowManager.LayoutParams.FLAG_FULLSCREEN
    )

    //show navigation bar
    activity.window!!.decorView.systemUiVisibility =
        View.SYSTEM_UI_FLAG_HIDE_NAVIGATION or
                View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY


}

@BindingAdapter(value = ["app:imageCompleteUrl", "app:placeHolder"], requireAll = false)
fun setImageUrl(image: ImageView, completeUrl: String?, placeHolder: Drawable?) {
    val requestOptions = RequestOptions()
    placeHolder?.let { requestOptions.placeholder(it) }
    completeUrl?.let {
        Glide.with(image.context)
            .load(it)
            .apply(requestOptions)
            .into(image)
    }
}
