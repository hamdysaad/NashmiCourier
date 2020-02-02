package com.mnasat.nashmi.courier.ui.compensation.activity

import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import androidx.navigation.NavController
import androidx.navigation.Navigation
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.ui.activity.base.BaseActivity

class CompensationActivity : BaseActivity() {

    var navController: NavController? = null


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_compensation)

        setupNavigation()

    }

    private fun setupNavigation() {

        navController = Navigation.findNavController(this, R.id.fragment_compensation_graph)
    }
}
