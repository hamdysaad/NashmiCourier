package com.mnasat.nashmi.courier.newest_login

import android.os.Bundle
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.newest_login.fragments.CompleteProfileFragment
import com.mnasat.nashmi.courier.newest_login.fragments.DrivingLiscenceFragment
import com.mnasat.nashmi.courier.newest_login.fragments.IDCardFragment
import com.mnasat.nashmi.courier.ui.activity.base.BaseActivity
import com.mnasat.nashmi.courier.utilis.doToast
import kotlinx.android.synthetic.main.activity_main_auth.*

class MainAuthActivity : BaseActivity(), AuthNavigationListener {

    var fragments = arrayOf(CompleteProfileFragment(), IDCardFragment(), DrivingLiscenceFragment())
    var step = 0
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main_auth)

        addCompleteProfileFragment()

    }

    private fun setStepView() {
        step_view_auth.go(step, true)
    }

    private fun addCompleteProfileFragment() {
        supportFragmentManager.beginTransaction()
                .replace(R.id.main_container, CompleteProfileFragment())
                .addToBackStack(null)
                .commit()
    }

    override fun onNavigate() {
        step++
        setStepView()
        navigateToNextStep()
    }

    override fun onBack() {
        onBackPressed()
    }

    fun navigateToNextStep() {
        supportFragmentManager.beginTransaction()
                .replace(R.id.main_container, fragments[step])
                .addToBackStack(null)
                .commit()
    }

    override fun onBackPressed() {
        super.onBackPressed()
        if (step != 0) step--
        setStepView()
        doToast(this@MainAuthActivity, "DECREMENT STEPVIEW")
    }
}

interface AuthNavigationListener {
    fun onNavigate()
    fun onBack()
}