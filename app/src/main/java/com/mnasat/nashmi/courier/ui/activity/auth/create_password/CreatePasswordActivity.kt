package com.mnasat.nashmi.courier.ui.activity.auth.create_password

import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.text.InputType
import android.view.View
import android.widget.EditText
import com.jakewharton.rxbinding.widget.RxTextView
import com.mnasat.nashmi.courier.R
import kotlinx.android.synthetic.main.activity_create_password.*
import rx.android.schedulers.AndroidSchedulers
import java.util.concurrent.TimeUnit

class CreatePasswordActivity : AppCompatActivity(), View.OnClickListener {

    private var isClicked = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_create_password)


        ivPasswordVisibility.setOnClickListener(this)
        btnConfirm.setOnClickListener(this)
    }



    private fun checkTextValidity(editTextChanges: EditText, editText1: EditText){
        RxTextView.textChanges(editTextChanges).debounce(0, TimeUnit.SECONDS)
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe {
                    when {
                        editTextChanges.text.toString().isNotEmpty() && editText1.text.toString().isNotEmpty() -> {

                        }
                        else -> {

                        }
                    }
                }
    }


    private fun setIcVisibilityIcon(){
        if (isClicked) {
            isClicked = false
            ivPasswordVisibility?.setImageResource(R.drawable.ic_password_invisible)
            etPassword?.inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_PASSWORD
        } else {
            isClicked = true
            ivPasswordVisibility?.setImageResource(R.drawable.ic_password_visible)
            etPassword?.inputType = InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD

        }
    }


    override fun onClick(v: View?) {
        when(v){
            btnConfirm ->{

            }

            ivPasswordVisibility ->{
                setIcVisibilityIcon()
            }
        }
    }
}
