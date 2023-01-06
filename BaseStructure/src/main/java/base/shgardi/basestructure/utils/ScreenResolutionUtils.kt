package base.shgardi.basestructure.utils

import android.app.Activity
import android.content.Context
import android.content.res.Resources
import android.os.Build
import android.util.DisplayMetrics
import androidx.annotation.NonNull

object ScreenResolutionUtils {


    fun getWindowHeight(activity: Activity): Int {

        val displayMetrics = DisplayMetrics()

        val height = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            val display = activity.display
            display?.getRealMetrics(displayMetrics)
            displayMetrics.heightPixels - getNavigationBarHeight(activity) - getStatusBarHeight(
                activity
            )
        } else {
            @Suppress("DEPRECATION")
            val display = activity.windowManager.defaultDisplay
            @Suppress("DEPRECATION")
            display.getMetrics(displayMetrics)
            displayMetrics.heightPixels
        }

        return height
    }


    fun getNavigationBarHeight(@NonNull context: Context): Int {
        val resources: Resources = context.resources
        val resourceId: Int = resources.getIdentifier("navigation_bar_height", "dimen", "android")
        return if (resourceId > 0) {
            resources.getDimensionPixelSize(resourceId)
        } else 0
    }

    fun getStatusBarHeight(@NonNull context: Context): Int {
        val myResources = context.resources
        val idStatusBarHeight = myResources.getIdentifier("status_bar_height", "dimen", "android")
        return if (idStatusBarHeight > 0) {
            myResources.getDimensionPixelSize(idStatusBarHeight)
        } else {
            0
        }
    }

}