package com.mnasat.nashmi.courier.presentation

import android.text.Editable
import android.text.TextWatcher
import android.view.KeyEvent
import android.widget.EditText
import androidx.databinding.BindingAdapter



@BindingAdapter("moveCursorToEnd")
fun EditText.moveCursorToEnd(moveToEnd: Boolean) {
    if (moveToEnd) {
        setSelection(text.length)
    }
}

@BindingAdapter("moveCursorToEnd", "moveFocusOnFilled", "moveFocusOnEmpty", requireAll = false)
fun EditText.moveFocusAndCursorToEnd(moveToEnd: Boolean, nextEditText: EditText?, previousEditText: EditText?) {
    if (moveToEnd) {
        setSelection(text.length)
    }

    this.addTextChangedListener(object : TextWatcher {
        override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}

        override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}

        override fun afterTextChanged(s: Editable?) {
            if (s.isNullOrEmpty()) {
                // If the field is empty, move focus to the previous EditText only if text was deleted
                    if (text.toString().isEmpty() && previousEditText != null) {
                        previousEditText.requestFocus()
                    }
            } else {
                // If text was entered, move focus to the next EditText
                nextEditText?.requestFocus()
            }
            setSelection(text.length)
        }
    })
}
