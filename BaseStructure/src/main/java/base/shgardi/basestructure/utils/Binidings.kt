package base.shgardi.basestructure.utils

import android.text.TextWatcher
import android.view.View
import android.widget.EditText
import androidx.annotation.ColorInt
import androidx.core.content.ContextCompat
import androidx.databinding.BindingAdapter
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout
import base.shgardi.basestructure.R
import base.shgardi.basestructure.app_base.ARABIC_SAUDIA
import base.shgardi.basestructure.app_base.LocalizationUtils

@BindingAdapter("app:yAxis")
fun setRotationY(view: View, dummy: Any?) {
    view.rotationY = if (LocalizationUtils.getAppLanguage() == ARABIC_SAUDIA) 180f else 0f
}

@BindingAdapter("app:textWatcher")
fun setTextWatcher(editText: EditText, textWatcher: TextWatcher?) {
    textWatcher?.let {
        editText.addTextChangedListener(it)
    }
}


@BindingAdapter("setSwipeRefreshColor")
fun setTheColorScheme(swipeRefreshLayout: SwipeRefreshLayout, @ColorInt color: Int?) {
    val colorTemp = swipeRefreshLayout.context.let {
        ContextCompat.getColor(it, R.color.orange_dimmed)
    }
    if (color == null) {
        swipeRefreshLayout.setColorSchemeColors(
            colorTemp,
            colorTemp,
            colorTemp
        )
    } else {
        swipeRefreshLayout.setColorSchemeColors(
            color,
            color,
            color
        )

    }
}
