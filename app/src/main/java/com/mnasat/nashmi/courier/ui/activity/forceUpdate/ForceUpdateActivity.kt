package com.mnasat.nashmi.courier.ui.activity.forceUpdate

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.util.Log
import android.view.View
import base.shgardi.basestructure.App_base.auth.Auth
import com.appizona.yehiahd.fastsave.FastSave
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.ui.activity.base.BaseActivity
import com.mnasat.nashmi.courier.ui.activity.login.LoginActivity
import com.mnasat.nashmi.courier.ui.activity.main.MainActivity
import com.mnasat.nashmi.courier.utilis.USER_ACCESS_TOKEN
import com.mnasat.nashmi.courier.utilis.getVersionName

import kotlinx.android.synthetic.main.activity_force_update.*
import org.koin.android.ext.android.inject

class ForceUpdateActivity : BaseActivity() {

    val auth by inject<Auth>()

    lateinit var storeVersion: String
    lateinit var minimumVersion: String
    lateinit var currentVersion: String

    companion object{
        val TAG: String = ForceUpdateActivity::class.java.simpleName
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_force_update)

        storeVersion = intent.getStringExtra("storeVersion")
        minimumVersion = intent.getStringExtra("minimumVersion")
        currentVersion = applicationContext.getVersionName()

        Log.e(TAG ,storeVersion)
        Log.e(TAG ,minimumVersion)
        Log.e(TAG ,currentVersion)

        btn_skip_update.visibility = if (currentVersion < minimumVersion) View.GONE else View.VISIBLE


        btnUpdate.setOnClickListener {
            startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("market://details?id=$packageName")))
        }

        btn_skip_update.setOnClickListener {
            if (auth.getAccessToken() == "" /*&& NashmiPrefs.getTutorialState() != "displayed"*/) {
                startActivity(Intent(this, LoginActivity::class.java))
                finish()
                return@setOnClickListener
            }
            val intent = Intent(this, MainActivity::class.java)
            finish()
            startActivity(intent)
        }
    }

}
