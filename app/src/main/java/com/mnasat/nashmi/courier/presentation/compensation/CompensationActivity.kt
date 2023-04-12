package com.mnasat.nashmi.courier.presentation.compensation

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.databinding.ViewDataBinding
import androidx.navigation.NavController
import androidx.navigation.Navigation
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.data.local.prefrences.NotificationPrefs
import com.mnasat.nashmi.courier.databinding.ActivityCompensationBinding
import com.mnasat.nashmi.courier.presentation.utiles.ARG_COMPENSATION_ID
import com.mnasat.nashmi.courier.presentation.utiles.NOTIFICATION_COMPENSATION_ID
import com.shgardi.basecore.presentation.bases.BaseActivity
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class CompensationActivity : BaseActivity<ActivityCompensationBinding>() {

    var navController: NavController? = null

    override fun initUI(savedInstanceState: Bundle?) {
        setupNavigation()

        checkNotification()
    }

    private fun checkNotification() {
        val compensationId = NotificationPrefs.getParameter(NOTIFICATION_COMPENSATION_ID)
        if (compensationId.isNotEmpty()) {
            val bundle = Bundle()
            bundle.putString(ARG_COMPENSATION_ID, compensationId)
            navController!!.navigate(R.id.compensationDetailsFragment, bundle)
            NotificationPrefs.setParameter(NOTIFICATION_COMPENSATION_ID, "")
            return
        }
    }

    private fun setupNavigation() {

        navController = Navigation.findNavController(this, R.id.fragment_compensation_graph)
    }

    override val layoutRes: Int
        get() = R.layout.activity_compensation

}
