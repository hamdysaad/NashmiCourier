package base.shgardi.basestructure

import android.view.View
import android.widget.EditText
import android.widget.ImageView
import android.widget.TextView
import androidx.annotation.ColorRes
import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.core.content.ContextCompat
import androidx.databinding.BindingAdapter
import base.shgardi.basestructure.App.Companion.context
import base.shgardi.basestructure.utils.DecimalDigitsInputFilter
import base.shgardi.basestructure.utils.setGlobalSafeClickListener
import base.shgardi.basestructure.utils.setSafeClickListener
import com.bumptech.glide.Glide


@BindingAdapter("setImage")
fun loadImageUri(view: ImageView, url: String) {
    if (url.isEmpty()) {
        Glide.with(App.appInstance?.applicationContext ?: return).load(url).into(view)
    }
}

@BindingAdapter("recommendedLoadImage")
fun recommendedLoadImage(view: ImageView, url: String?) {
    if (!url.isNullOrEmpty()) {
        Glide.with(context)
                .load(url)
                .into(view)
    }
}


@BindingAdapter("base:stringResId")
fun setTextRes(textView: TextView, @StringRes resId: Int?) {
    resId?.let { textView.setText(it) }
}

@BindingAdapter("base:nullableString")
fun setText(textView: TextView, string: String?) {
    if (!string.isNullOrEmpty())
        textView.text = string
}


//TODO to be replaced by
@BindingAdapter("base:imageCompleteUrl")
fun setImageUrl(image: ImageView, completeUrl: String?) {
    completeUrl?.let {
        Glide.with(image.context)
                .load(it)
                .into(image)
    }
}

@BindingAdapter("base:visibleOrGone")
fun setViewVisibility(view: View, isVisible: Boolean) {
    view.visibility = if (isVisible) View.VISIBLE else View.GONE
}

@BindingAdapter("base:visibleOrInvisible")
fun setupTags(view: View, isVisible: Boolean) {
    view.visibility = if (isVisible) View.VISIBLE else View.INVISIBLE
}

@BindingAdapter("base:drawableStart")
fun setDrawableStart(textView: TextView, @DrawableRes drawable: Int) {
    textView.setCompoundDrawablesWithIntrinsicBounds(drawable, 0, 0, 0)
}

@BindingAdapter(value = ["base:imageResId", "base:imageTintColorId"], requireAll = false)
fun setImageResources(
        imageView: ImageView,
        @DrawableRes drawableRes: Int?,
        @ColorRes tintColorResId: Int?
) {
    drawableRes?.let {
        imageView.setImageResource(it)
        tintColorResId?.let { colorResId ->
            if (colorResId != 0) //I really don't know why it come by 0 :'(
                imageView.setColorFilter(
                        ContextCompat.getColor(imageView.context, colorResId),
                        android.graphics.PorterDuff.Mode.SRC_IN
                );
        }
    }
}

@BindingAdapter("base:apply_text_color")
fun TextView.applyTextColor(color: Int) {
    setTextColor(ContextCompat.getColor(context, color))
}


@BindingAdapter("safeClick")
fun safeClick(view: View, listener: View.OnClickListener) {
    view.setSafeClickListener(listener)
}

@BindingAdapter("globalSafeClick")
fun globalSafeClick(view: View, listener: View.OnClickListener){
    view.setGlobalSafeClickListener(listener)
}

@BindingAdapter("app:digitsBeforeZero", "app:digitsAfterZero")
fun bindAmountInputFilter(view: EditText, digitsBeforeZero: Int, digitsAfterZero: Int) {
    view.filters = arrayOf(DecimalDigitsInputFilter(digitsBeforeZero, digitsAfterZero))
}