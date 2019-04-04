package com.mnasat.nashmi.courier.ui.activity.main

import android.arch.lifecycle.Observer
import android.arch.lifecycle.ViewModelProviders
import android.os.Bundle
import android.support.design.widget.NavigationView
import android.support.v4.view.GravityCompat
import android.support.v4.widget.DrawerLayout
import android.support.v7.widget.Toolbar
import android.util.LayoutDirection
import android.view.MenuItem
import android.view.View
import android.widget.ImageView
import androidx.navigation.NavController
import androidx.navigation.Navigation
import androidx.navigation.ui.NavigationUI
import com.appizona.yehiahd.fastsave.FastSave
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.data.Courier
import com.mnasat.nashmi.courier.driver_has_order_or_not_response.GetDriverOrderStatesResponse
import com.mnasat.nashmi.courier.model.get_order_status.GetOrderStatusResponse
import com.mnasat.nashmi.courier.ui.activity.base.BaseActivity
import com.mnasat.nashmi.courier.ui.fragment.orderprocess.OrderProcessFragment
import com.mnasat.nashmi.courier.utilis.*
import kotlinx.android.synthetic.main.activity_main.*


class MainActivity : BaseActivity(), NavigationView.OnNavigationItemSelectedListener {

    companion object {
        var isUpdateLocationOn = false
        var isFcmSent = false
    }

    var navController: NavController? = null
    lateinit var toolbar: Toolbar
    lateinit var drawerLayout: DrawerLayout
    lateinit var navigationView: NavigationView
    private lateinit var model: MainActivityViewModel
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
        drawer_layout.layoutDirection = setAppViewDirection()
        model = ViewModelProviders.of(this).get(MainActivityViewModel::class.java)


        setupNavigation()
        customizeSideMenu()

        val intent = intent
        if (intent != null) {

            if (intent.getStringExtra(NOTIFICATION_DATA) != null) {
                val notificationData = intent.getStringExtra(NOTIFICATION_DATA)

                val args = Bundle()
//              args.putString(NOTIFICATION_INTENT, notificationClick)
                args.putString(NOTIFICATION_DATA, notificationData)
                Navigation.findNavController(this, R.id.my_nav_host_fragment).navigate(R.id.pickupLocationFragment, args)
            } else if (intent.getBooleanExtra(IS_FCM_TOKEN_SENT, false)) {
                isFcmSent = intent.getBooleanExtra(IS_FCM_TOKEN_SENT, false)

            }
        }
    }


    override fun onResume() {
        super.onResume()

        if (FastSave.getInstance().getObject(REQUESTED_ORDER_DETAILS, GetDriverOrderStatesResponse::class.java) != null) {
            model.getDriverState()
            model.MLDDriverStateResponse.observe(this, Observer {
                if (it != null) {
//                FastSave.getInstance().saveObject(DRIVER_STATE_OBEJCT,it)
                    val args = Bundle()
                    args.putSerializable(DRIVER_STATE_OBEJCT, it)
                    navController!!.navigate(R.id.orderProcessFragment, args)
//                    Navigation.findNavController(drawer_layout).navigate(R.id.orderProcessFragment, args)
                }
            })
        }
    }
    fun disableActionBarBackButton() {
        supportActionBar?.setDisplayHomeAsUpEnabled(false)
        supportActionBar?.setDisplayShowHomeEnabled(false)
    }

    fun enableActionBarBackButton() {
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.setDisplayShowHomeEnabled(true)
    }

    private fun customizeSideMenu() {

        //display profile picture
        val navigationView = findViewById<View>(R.id.nav_view) as NavigationView
        val headerView = navigationView.getHeaderView(0)
        val ivProfilePicture: ImageView = headerView.findViewById(R.id.iv_profile_picture_menu)
        val user = PrefsUtils.getUserInfo(context = baseContext)
        PrefsUtils.profilePicturePath.observe(this, Observer {
            setImage(user.profilePicturePath, ivProfilePicture, applicationContext)
        })
        setImage(user.profilePicturePath, ivProfilePicture, applicationContext)


        //hide not needed items menu
        if (FastSave.getInstance().getString(USER_ACCESS_TOKEN, "").isEmpty()) {
            navigationView.menu.findItem(R.id.nav_personal_profile).isVisible = false
        }
    }


    private fun setupNavigation() {

        toolbar = findViewById(R.id.toolbar)
        setSupportActionBar(toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.setDisplayShowHomeEnabled(true)


        drawerLayout = findViewById(R.id.drawer_layout)
        navigationView = findViewById(R.id.nav_view)
        navController = Navigation.findNavController(this, R.id.my_nav_host_fragment)
        NavigationUI.setupActionBarWithNavController(this, navController!!, drawerLayout)
        NavigationUI.setupWithNavController(navigationView, navController!!)
        navigationView.setNavigationItemSelectedListener(this)

    }

    override fun onBackPressed() {
        if (drawerLayout.isDrawerOpen(GravityCompat.START)) {
            drawerLayout.closeDrawer(GravityCompat.START)
        } else {
            super.onBackPressed()
        }

    }

    override fun onSupportNavigateUp(): Boolean {
        return NavigationUI.navigateUp(this.navController!!, drawerLayout)
    }

    override fun onNavigationItemSelected(item: MenuItem): Boolean {
        item.isChecked = true
        // Handle navigation view item clicks here.
        when (item.itemId) {
            R.id.nav_personal_profile -> {
                navController!!.navigate(R.id.personalProfileFragment)
            }
            R.id.nav_my_orders -> {
                val args = Bundle()
                val courier = Courier()
                courier.phoneNumber = "01113587336"
                courier.name = "Shehab ElSarky"
                courier.rating = 2.5
                args.putSerializable(ARG_COURIER, courier)
                navController!!.navigate(R.id.chatFragment, args)
            }

            R.id.nav_help -> {
                navController!!.navigate(R.id.helpFragment)
            }
            R.id.nav_my_balance -> {
                navController!!.navigate(R.id.callUsFragment)
            }
            R.id.nav_liver -> {
                navController!!.navigate(R.id.myWalletFragment)
            }
            R.id.nav_settings -> {
                navController!!.navigate(R.id.settingsFragment)
            }


        }

        drawer_layout.closeDrawer(GravityCompat.START)
        return true
    }

}
