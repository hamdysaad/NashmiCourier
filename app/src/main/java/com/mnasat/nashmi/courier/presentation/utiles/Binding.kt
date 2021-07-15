package com.mnasat.nashmi.courier.presentation.utiles

import android.view.View
import androidx.databinding.BindingAdapter

@BindingAdapter("app:yAxis")
fun setRotationY(view: View, dummy: Any?) {
    view.rotationY = if (getAppLanguage() == ARABIC_SAUDIA) -180f else 0f
}