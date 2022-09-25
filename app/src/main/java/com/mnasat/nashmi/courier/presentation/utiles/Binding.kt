package com.mnasat.nashmi.courier.presentation.utiles

import android.graphics.drawable.Drawable
import android.util.Log
import android.util.TypedValue
import android.view.View
import android.widget.ImageView
import android.widget.RadioButton
import android.widget.TextView
import androidx.annotation.StringRes
import androidx.core.content.ContextCompat
import androidx.databinding.BindingAdapter
import com.bumptech.glide.Glide
import com.bumptech.glide.request.RequestOptions
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.base.NashmiApplication.Companion.context
import com.shuhart.stepview.StepView
import timber.log.Timber



@BindingAdapter("app:visibility")
fun setViewVisibility(view: View?, b : Boolean?) {
    view ?: return
    b ?: return
    view.visibility = if(b) View.VISIBLE else View.GONE
}

@BindingAdapter("app:yAxis")
fun setRotationY(view: View, dummy: Any?) {
    view.rotationY = if (getAppLanguage() == ARABIC_SAUDIA) -180f else 0f
}

@BindingAdapter("handleSelected")
fun handleSelected(view: RadioButton, selectedTag: String?) {
    Timber.e("SelectedObs fired ${view.tag}")
    view.isChecked = selectedTag == view.tag.toString()
}

@BindingAdapter("loadImage")
fun loadImage(view: ImageView, url: String?) {
    if (!url.isNullOrEmpty()) {
        setImage(handleImageUrl(url), view, context)
    } else {
        view.setImageDrawable(
            ContextCompat.getDrawable(
                context,
                R.drawable.ic_avatar_person
            )
        )
    }
}

@BindingAdapter(value = ["app:imageCompleteUrl", "app:placeHolder"], requireAll = false)
fun setImageUrl(image: ImageView, completeUrl: String?, placeHolder: Drawable?) {
    Log.e("setImageUrl", "setImageUrl: "+completeUrl)
    val requestOptions = RequestOptions()
    placeHolder?.let { requestOptions.placeholder(it) }
    completeUrl?.let {
        Glide.with(image.context)
            .load(it)
            .apply(requestOptions)
            .into(image)
    }
}


@BindingAdapter("app:stringResId")
fun setTextRes(textView: TextView, @StringRes resId: Int?) {
    resId?.let { textView.setText(it) }
}

@BindingAdapter(value = ["app:textString", "app:textStringRes"], requireAll = false)
fun setTextWithDefault(textView: TextView, text: String?, @StringRes resId: Int?) {
    if (!text.isNullOrEmpty())
        textView.text = text
    else if (resId != null)
        textView.setText(resId)
}

@BindingAdapter("setTextColor")
fun setTextColor(textView: TextView, color: Int) {
    textView.setTextColor(color)
}


@BindingAdapter("setTextSize")
fun setTextSize(textView: TextView, size: Float) {
    textView.setTextSize(TypedValue.COMPLEX_UNIT_SP, size)
}

@BindingAdapter("handleOrderStep")
fun handleOrderSteps(view: StepView, step: Int?) {
    view.go(
        (step ?: 0) - 2, true
    )
}

@BindingAdapter("handleOrderStepCount")
fun handleOrderStepCount(view: StepView, count: Int?) {
    view.setStepsNumber(count ?: 0)
}
