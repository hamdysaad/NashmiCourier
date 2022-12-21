package base.shgardi.basestructure.presentation.reviews

import android.widget.ImageView
import android.widget.TextView
import androidx.databinding.BindingAdapter
import base.shgardi.basestructure.R

@BindingAdapter("base:rateToRateName")
fun getRateName(textView: TextView, rate: Float) {
    textView.setText(
        when (rate) {
            in 1.0f..2.0f -> R.string.fair_rate
            in 2.0f..3.0f -> R.string.good_rate
            in 3.0f..4.0f -> R.string.very_good_rate
            in 4.0f..5.0f -> R.string.excellent_rate
            else -> R.string.excellent_rate
        }
    )
}

@BindingAdapter("base:rateToRateImage")
fun getRateSmileImage(imageView: ImageView, rate: Float) {
    imageView.setImageResource(
        when (rate) {
            in 1.0f..2.0f -> R.drawable.ic_icon_feather_smile
            in 2.0f..3.0f -> R.drawable.ic_icon_feather_smile
            in 3.0f..4.0f -> R.drawable.icon_feather_smile
            in 4.0f..5.0f -> R.drawable.icon_feather_smile
            else -> R.drawable.icon_feather_smile
        }
    )
}