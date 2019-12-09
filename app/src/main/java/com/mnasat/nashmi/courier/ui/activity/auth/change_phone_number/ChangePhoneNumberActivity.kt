package com.mnasat.nashmi.courier.ui.activity.auth.change_phone_number

import android.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.view.View
import androidx.lifecycle.Observer
import androidx.lifecycle.ViewModelProviders
import com.appizona.yehiahd.fastsave.FastSave
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.model.auth.check_phone_with_password.CheckPhoneNumberWithPasswordModel
import com.mnasat.nashmi.courier.model.auth.validate_phone_number.ValidatePhoneNumberModel
import com.mnasat.nashmi.courier.ui.activity.auth.AuthViewModel
import com.mnasat.nashmi.courier.ui.activity.auth.create_password.checkInputPhoneLength
import com.mnasat.nashmi.courier.ui.activity.auth.create_password.checkTextValidity
import com.mnasat.nashmi.courier.utilis.FIREBASE_TOKEN
import com.mnasat.nashmi.courier.utilis.USER_TYPE
import dmax.dialog.SpotsDialog
import kotlinx.android.synthetic.main.activity_change_phone_number.*

class ChangePhoneNumberActivity : AppCompatActivity(), View.OnClickListener {

    private var currentCountryCode = ""
    private var newCountryCode = ""
    private var currentPhoneNumber = ""
    private var newPhoneNumber = ""
    private lateinit var viewModel: AuthViewModel
    private var dialog: AlertDialog? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_change_phone_number)
        viewModel = ViewModelProviders.of(this).get(AuthViewModel::class.java)
        dialog = SpotsDialog
                .Builder()
                .setCancelable(false)
                .setTheme(R.style.CustomSpotDialog)
                .setContext(this)
                .build()

        currentCountryCode = tvCurrentCountryCode.selectedCountryCode.toString()
        newCountryCode = tvNewCountryCode.selectedCountryCode.toString()

        checkTextValidity(etCurrentPhoneNumber,etNewPhoneNumber,btnNext)
        checkTextValidity(etNewPhoneNumber,etCurrentPhoneNumber,btnNext)

        observeChangePhoneNumberLiveData()

        btnNext.setOnClickListener(this)
    }

    override fun onClick(v: View?) {
        when(v){
            btnNext ->{
                dialog?.show()
                currentPhoneNumber = etCurrentPhoneNumber.text.toString().trim()
                newPhoneNumber = etNewPhoneNumber.text.toString().trim()
                if (checkInputPhoneLength(currentPhoneNumber) && checkInputPhoneLength(newPhoneNumber)){
                    ValidatePhoneNumberModel().apply {
                        phoneNumber = newPhoneNumber
                        viewModel.validatePhoneNumber(this)
                        observeValidatePhoneNumber()
                    }

                }
            }
        }
    }

    private fun observeValidatePhoneNumber(){
        viewModel.validatePhoneNumberLiveData.observe(this, Observer {
            if (it?.response == null) return@Observer

            dialog?.dismiss()
            if (it.response!!.valid!!){
                CheckPhoneNumberWithPasswordModel().apply {
                    phoneNumber = newPhoneNumber
                    userType = USER_TYPE
                    fcmToken = FastSave.getInstance().getString(FIREBASE_TOKEN,"")
                    viewModel.changePhoneNumber(this)
                }

            }

        })
    }

    private fun observeChangePhoneNumberLiveData(){
        viewModel.changePhoneNumberLiveData.observe(this, Observer {
            if (it?.response == null) return@Observer

            //show dialog
        })
    }

}
