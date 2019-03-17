package com.mnasat.nashmi.courier.ui.activity.main

import android.arch.lifecycle.Observer
import android.os.Bundle
import android.support.design.widget.NavigationView
import android.support.v4.view.GravityCompat
import android.support.v4.widget.DrawerLayout
import android.support.v7.widget.Toolbar
import android.view.MenuItem
import android.view.View
import android.widget.ImageView
import androidx.navigation.NavController
import androidx.navigation.Navigation
import androidx.navigation.ui.NavigationUI
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.ui.activity.base.BaseActivity
import com.mnasat.nashmi.courier.utilis.NOTIFICATION_DATA
import com.mnasat.nashmi.courier.utilis.NOTIFICATION_INTENT
import com.mnasat.nashmi.courier.utilis.PrefsUtils
import com.mnasat.nashmi.courier.utilis.setImage
import kotlinx.android.synthetic.main.activity_main.*


class MainActivity : BaseActivity(), NavigationView.OnNavigationItemSelectedListener {

    companion object {
         var isUpdateLocationOn = false
    }

    var navController: NavController? = null
    lateinit var toolbar: Toolbar
    lateinit var drawerLayout: DrawerLayout
    lateinit var navigationView: NavigationView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        setupNavigation()

        customizeSideMenu()

        val intent = intent
        if (intent !=null){
//            val notificationClick = intent.getStringExtra(NOTIFICATION_INTENT)
            val notificationData = intent.getSerializableExtra(NOTIFICATION_DATA)

            val args = Bundle()
//            args.putString(NOTIFICATION_INTENT, notificationClick)
            args.putSerializable(NOTIFICATION_DATA, notificationData)
            Navigation.findNavController(this,R.id.my_nav_host_fragment).navigate(R.id.pickupLocationFragment, args)

        }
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
        if (!PrefsUtils.hasToken(applicationContext)) {
            navigationView.menu.findItem(R.id.nav_personal_profile).setVisible(false)

        }
    }


    private fun setupNavigation() {

        toolbar = findViewById(R.id.toolbar)
        setSupportActionBar(toolbar)
        supportActionBar!!.setDisplayHomeAsUpEnabled(true)
        supportActionBar!!.setDisplayShowHomeEnabled(true)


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
                navController!!.navigate(R.id.myOrdersFragment)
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
