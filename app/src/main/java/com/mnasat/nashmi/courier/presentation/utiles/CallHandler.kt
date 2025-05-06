package com.mnasat.nashmi.courier.presentation.utiles

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import base.coreresource.BaseStrings
import com.mnasat.nashmi.courier.R

class CallHandler {


    private var onPermissionDenied: (() -> Unit)? = {
        context?.let {
            doToast(it , it.getString(BaseStrings.should_give_permission))
        }
    }
    private var phone: String? = null
    private var requestPermissionForResult: ActivityResultLauncher<String>? = null
    private val permission: String = Manifest.permission.CALL_PHONE
    var context : Context? = null


    constructor(fragment : Fragment , onPermissionDenied: (() -> Unit)? = null , phone : String ? = null){
        context = fragment.requireContext()
        this.onPermissionDenied = onPermissionDenied
        this.phone = phone

        try {
            requestPermissionForResult =  fragment.registerForActivityResult(ActivityResultContracts.RequestPermission()){
                onPermissionResult(it)
            }
        }catch (ex : Exception){
            ex.printStackTrace()
        }
    }



    constructor(activity: AppCompatActivity , onPermissionDenied: (() -> Unit)? = null , phone : String ? = null){
        context = activity
        this.onPermissionDenied = onPermissionDenied
        this.phone = phone
        try {
            requestPermissionForResult =
                activity.registerForActivityResult(ActivityResultContracts.RequestPermission()) {
                    onPermissionResult(it)
                }
        }catch (ex : Exception){
            ex.printStackTrace()
        }
    }


    private fun onPermissionResult(it: Boolean?) {

        if(it == true){
            startCallActivity()
            return
        }

        onPermissionDenied?.invoke()
    }


    fun makeCall(phone : String ? = this.phone ){

        this.phone = phone

        val context = context ?: return

        if(ContextCompat.checkSelfPermission(context, permission) == PackageManager.PERMISSION_GRANTED ){
            startCallActivity()
            return
        }

        requestPermissionForResult?.launch(permission)

    }

    private fun startCallActivity() {
        val intent = Intent(Intent.ACTION_CALL, Uri.parse("tel:".plus(phone)))
        context?.startActivity(intent)
    }
}