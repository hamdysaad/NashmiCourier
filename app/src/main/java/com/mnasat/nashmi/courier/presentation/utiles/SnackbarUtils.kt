package com.mnasat.nashmi.courier.presentation.utiles

import android.annotation.SuppressLint
import android.content.Context
import android.graphics.Color
import android.os.Build
import android.view.View
import android.widget.TextView
import androidx.core.content.ContextCompat
import com.google.android.material.snackbar.Snackbar
import com.mnasat.nashmi.courier.R

@Suppress("DEPRECATION")
object SnackbarUtils {
    @SuppressLint("StaticFieldLeak")
    lateinit var snackbar: Snackbar

    fun showNoInternet(context: Context, view: View): Snackbar {

        snackbar = Snackbar.make(view, context.getString(R.string.no_internet_connection), Snackbar.LENGTH_INDEFINITE).apply {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                getView().setBackgroundColor(ContextCompat.getColor(context, R.color.quantum_vanillaredA700))
            } else {
                getView().setBackgroundColor(ContextCompat.getColor(context, R.color.quantum_vanillaredA700))
            }
            getView().findViewById<TextView>(R.id.snackbar_text).setTextColor(Color.WHITE)
            show()
        }
        return snackbar
    }

    fun dismissNoInternet() {
        snackbar.dismiss()
    }

    fun clear() {
        try {
            snackbar.dismiss()
        } catch (e: Exception) {
        }
    }


}