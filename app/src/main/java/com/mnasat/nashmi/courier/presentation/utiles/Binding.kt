package com.mnasat.nashmi.courier.presentation.utiles

import android.view.View
import android.widget.ImageView
import android.widget.RadioButton
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.databinding.BindingAdapter
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.base.NashmiApplication.Companion.context
import com.shuhart.stepview.StepView
import timber.log.Timber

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

@BindingAdapter("setTextColor")
fun setTextColor(textView: TextView, color: Int) {
    textView.setTextColor(color)
}

@BindingAdapter("handleOrderStep")
fun handleOrderSteps(view: StepView, step: Int?) {
    view.go(
        (step ?: 0) - 2, true
    )
}

@BindingAdapter("handleOrderStepCount")
fun handleOrderStepCount(view: StepView, count: Int?) {
    view.setStepsNumber(count?:0)
}
