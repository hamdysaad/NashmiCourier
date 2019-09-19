package com.mnasat.nashmi.courier.ui.activity

import android.content.Intent
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.view.View
import androidx.lifecycle.ViewModelProviders
import com.appizona.yehiahd.fastsave.FastSave
import com.google.firebase.auth.FirebaseAuth
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.fcm.FCMManager
import com.mnasat.nashmi.courier.ui.activity.login.LoginActivity
import com.mnasat.nashmi.courier.ui.dialogs.LogoutDialog
import com.mnasat.nashmi.courier.ui.fragment.settings.SettingViewModel
import com.mnasat.nashmi.courier.utilis.*
import kotlinx.android.synthetic.main.activity_pending.*

class PendingActivity : AppCompatActivity(), View.OnClickListener {

    var isSuspended: String = ""
    private lateinit var model: SettingViewModel

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_pending)
        model = ViewModelProviders.of(this).get(SettingViewModel::class.java)

        val intent = intent
        if (intent?.getStringExtra(IS_SUSPENDED) != null) {
            isSuspended = intent.getStringExtra(IS_SUSPENDED)
            if (isSuspended == "1") {
                tvSuspended.visibility = View.VISIBLE
                tvWaiting.text = getString(R.string.make_sure_account_is_activated)
                imageView.setImageResource(R.drawable.ic_user_suspended)
            }
        }


        model.isLoggedOut.observe(this, androidx.lifecycle.Observer { isLoggedOut ->
            doLogout(isLoggedOut!!)
        })

        btnLogout.setOnClickListener(this)
    }

    override fun onClick(v: View?) {
        when (v) {
            btnLogout -> {
                val logoutDialog = LogoutDialog()
                logoutDialog.showDialog(this, object : LogoutDialog.LogoutDialogListener {
                    override fun onLogout() {
                        model.logout()
                    }
                })
            }
        }
    }



    private fun doLogout(isLoggedOut: Boolean) {
        if (isLoggedOut) {
            FCMManager.deleteFCMToken()
            FastSave.getInstance().clearSession()
            FirebaseAuth.getInstance().signOut()
            FastSave.getInstance().saveString(IS_FIRST_LOGIN, FALSE)
            val restartApp = Intent(this, LoginActivity::class.java)
            restartApp.flags = Intent.FLAG_ACTIVITY_NEW_TASK
            restartApp.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP
            restartApp.flags = Intent.FLAG_ACTIVITY_CLEAR_TASK
            finish()
            startActivity(restartApp)
        } else {
            doToast(this, getString(R.string.failed_to_logout))
        }
    }
}
