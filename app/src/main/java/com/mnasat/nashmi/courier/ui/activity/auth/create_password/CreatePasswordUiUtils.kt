package com.mnasat.nashmi.courier.ui.activity.auth.create_password

import android.widget.Button
import android.widget.EditText
import com.jakewharton.rxbinding.widget.RxTextView
import com.mnasat.nashmi.courier.R
import rx.android.schedulers.AndroidSchedulers
import java.util.concurrent.TimeUnit

fun checkInputTextLength(txt: String): Boolean{
    return txt.length >=6
}

fun checkInputTextIsEmpty(txt: String): Boolean{
    return txt.isNotEmpty()
}

fun checkInputPhoneLength(txt: String): Boolean{
    return txt.length in 9..11
}

fun checkIsTheSamePhoneNumber(firstPhoneNumber: String,secondPhoneNumber:String): Boolean{
    return firstPhoneNumber == secondPhoneNumber
}

fun checkTextValidity(editTextChanges: EditText, button: Button){
    RxTextView.textChanges(editTextChanges).debounce(0, TimeUnit.SECONDS)
            .observeOn(AndroidSchedulers.mainThread())
            .subscribe {
                when {
                    editTextChanges.text.toString().trim().length in 9..11-> {
                        button.setBackgroundResource(R.drawable.active_btn_rounded_bg)
                    }
                    else -> {
                        button.setBackgroundResource(R.drawable.btn_confirm_inactive_bg)
                    }
                }
            }
}