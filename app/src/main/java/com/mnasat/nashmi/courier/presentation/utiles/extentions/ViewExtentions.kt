package com.mnasat.nashmi.courier.utilis.extentions

import android.view.View
import com.mnasat.nashmi.courier.presentation.utiles.SafeClickListener

fun View.setSafeOnClickListener(onSafeClick: (View) -> Unit) {
    val safeClickListener = SafeClickListener {
        onSafeClick(it)
    }
    setOnClickListener(safeClickListener)
}
