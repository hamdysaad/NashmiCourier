package com.mnasat.nashmi.courier.ui.activity.forceUpdate

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.util.Log
import android.view.View
import base.shgardi.basestructure.App_base.auth.Auth
import com.appizona.yehiahd.fastsave.FastSave
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.ui.activity.LibraryLoginActivity
import com.mnasat.nashmi.courier.ui.activity.base.BaseActivity
import com.mnasat.nashmi.courier.ui.activity.main.MainActivity
import com.mnasat.nashmi.courier.utilis.USER_ACCESS_TOKEN
import com.mnasat.nashmi.courier.utilis.getVersionName

import kotlinx.android.synthetic.main.activity_force_update.*
import org.koin.android.ext.android.inject

class ForceUpdateActivity : BaseActivity() {

    val auth by inject<Auth>()

     var storeVersion: String? = null
     var minimumVersion: String ?= null
     var currentVersion: String ?= null

    companion object{
        val TAG: String = ForceUpdateActivity::class.java.simpleName
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_force_update)

        storeVersion = intent.getStringExtra("storeVersion")
        minimumVersion = intent.getStringExtra("minimumVersion")
        currentVersion = applicationContext.getVersionName()

        Log.e(TAG ,storeVersion ?: "")
        Log.e(TAG ,minimumVersion ?: "")
        Log.e(TAG ,currentVersion ?: "")

        btn_skip_update.visibility = if (currentVersion?.toInt() ?: 0 < minimumVersion?.toInt() ?: 0) View.GONE else View.VISIBLE


        btnUpdate.setOnClickListener {
            startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("market://details?id=$packageName")))
        }

        btn_skip_update.setOnClickListener {
            if (auth.getAccessToken().isNullOrEmpty() || !auth.isLoggedIn()) {
                startActivity(Intent(this, LibraryLoginActivity::class.java))
                finish()
                return@setOnClickListener
            }
            val intent = Intent(this, MainActivity::class.java)
            finish()
            startActivity(intent)
        }
    }

}
