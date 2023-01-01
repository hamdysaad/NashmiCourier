package base.shgardi.basestructure.utils

import android.annotation.SuppressLint
import android.app.Activity
import android.view.Gravity
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.core.content.ContextCompat
import base.shgardi.basestructure.R

object ToastUtils {

    @SuppressLint("InflateParams")
    fun showErrorToast(context: Activity, message: String) {
        val inflater = context.layoutInflater
        val layout = inflater.inflate(R.layout.custom_toast_layout, null)
        val tvToastText: TextView = layout.findViewById(R.id.tvToastText)
        val toastContainer: LinearLayout = layout.findViewById(R.id.toastContainer)
        toastContainer.background = ContextCompat.getDrawable(context, R.drawable.error_toast_bg)
        if (message == "")
            tvToastText.text = context.getString(R.string.something_went_wrong)
        else
            tvToastText.text = message
        val icon: ImageView = layout.findViewById(R.id.icon)
        icon.setImageResource(R.drawable.ic_wrong)
        val toast = Toast(context.applicationContext)
        toast.setGravity(Gravity.FILL_HORIZONTAL or Gravity.BOTTOM, 10, 30)
        toast.duration = Toast.LENGTH_SHORT
        toast.view = layout
        toast.show()
    }

    @SuppressLint("InflateParams")
    fun showSuccessToast(context: Activity, message: String) {
        val inflater = context.layoutInflater
        val layout = inflater.inflate(R.layout.custom_toast_layout, null)
        val tvToastText: TextView = layout.findViewById(R.id.tvToastText)
        val toastContainer: LinearLayout = layout.findViewById(R.id.toastContainer)
        toastContainer.background = ContextCompat.getDrawable(context, R.drawable.success_toast_bg)
        if (message == "")
            tvToastText.text = context.getString(R.string.something_went_wrong)
        else
            tvToastText.text = message
        val icon: ImageView = layout.findViewById(R.id.icon)
        icon.setImageResource(R.drawable.ic_succes_confirm)
        val toast = Toast(context.applicationContext)
        toast.setGravity(Gravity.FILL_HORIZONTAL or Gravity.BOTTOM, 10, 30)
        toast.duration = Toast.LENGTH_SHORT
        toast.view = layout
        toast.show()
    }
}