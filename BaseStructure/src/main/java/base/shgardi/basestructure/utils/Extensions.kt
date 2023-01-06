package base.shgardi.basestructure.utils

import android.view.View
import androidx.fragment.app.Fragment
import androidx.navigation.NavDirections
import androidx.navigation.NavOptions
import androidx.navigation.fragment.findNavController
import timber.log.Timber
import java.util.*

fun Double.toFloat2DigitString(): String? {

    return String.format(Locale.ENGLISH, "%.2f", this)
}

fun Double.to2DigitString(): String {

    return try {

        Timber.e("Double.to2DigitString()")
        if (isHasDecimal(this.toString())) {
            String.format(Locale.ENGLISH, "%.2f", this)
        } else
            this.toString()

    } catch (ex: Exception) {
        "0.0"
    }
}

fun isHasDecimal(n: String): Boolean {

    return (n.toFloat().rem(1) > 0.0).let {
        it
    }
}

fun String.removeZeroFromStart(): String {
    return if (this.startsWith("0"))
        this.replaceFirst("0", "")
    else
        this
}

const val CLICK_PERIOD = 500
fun View.setSafeClickListener(clickListener: View.OnClickListener) {
    var lastClickTime = 0L
    this.setOnClickListener {
        if (System.currentTimeMillis() - lastClickTime < CLICK_PERIOD) return@setOnClickListener
        lastClickTime = System.currentTimeMillis()
        clickListener.onClick(this)
    }
}

fun View.setGlobalSafeClickListener(clickListener: View.OnClickListener) {
    this.setOnClickListener {
        ClickUtils.canClick {
            clickListener.onClick(this)
        }
    }
}


fun Fragment.navigateSafe(directions: NavDirections, navOptions: NavOptions.Builder? = null) {
    findNavController().navigate(directions, navOptions?.build())
}

fun Fragment.backToPreviousScreen() {
    findNavController().navigateUp()
}