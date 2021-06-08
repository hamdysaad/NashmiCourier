package com.mnasat.nashmi.courier

import android.widget.EditText
import androidx.core.widget.addTextChangedListener


inline fun EditText.addMyCustomTextChangedListener(crossinline listener: (String?) -> Unit) {
    this.addTextChangedListener {
        listener(it?.toString())
    }
}
