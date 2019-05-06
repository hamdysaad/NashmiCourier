package com.mnasat.nashmi.courier.ui.activity.main

import android.arch.lifecycle.Observer
import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.support.annotation.IdRes
import android.support.constraint.ConstraintLayout
import android.support.design.widget.NavigationView
import android.support.v4.content.ContextCompat
import android.support.v4.view.GravityCompat
import android.support.v4.widget.DrawerLayout
import android.support.v7.widget.Toolbar
import android.view.MenuItem
import android.view.View
import android.widget.ImageView
import androidx.navigation.NavController
import androidx.navigation.NavOptions
import androidx.navigation.Navigation
import androidx.navigation.ui.NavigationUI
import com.appizona.yehiahd.fastsave.FastSave
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.model.driver_has_order_or_not_response.GetDriverOrderStatesResponse
import com.mnasat.nashmi.courier.model.driver_has_order_or_not_response.User
import com.mnasat.nashmi.courier.repo.remote.retrofit.api.APICaller.context
import com.mnasat.nashmi.courier.ui.activity.base.BaseActivity
import com.mnasat.nashmi.courier.utilis.*
import kotlinx.android.synthetic.main.activity_main.*
import kotlinx.android.synthetic.main.custom_toolbar.*


class MainActivity : BaseActivity(), NavigationView.OnNavigationItemSelectedListener {

    companion object {
        var isUpdateLocationOn = false
        var isFcmSent = false
    }

    lateinit var navOptions: NavOptions
    var navController: NavController? = null
    lateinit var toolbar: Toolbar
    lateinit var drawerLayout: DrawerLayout
    lateinit var navigationView: NavigationView
    private lateinit var model: MainActivityViewModel
    var cl_custom_header_main: ConstraintLayout? = null


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        drawer_layout.layoutDirection = setAppViewDirection()
        when (getAppLanguage()) {
            "en-US" -> ib_menu_main_fragment.rotationY = -180f
            "ar-EG" -> ib_menu_main_fragment.rotationY = 180f
        }

        cl_custom_header_main = appToolbar.findViewById(R.id.cl_custom_header_main)

        setupNavigation()
        customizeSideMenu()

        navOptions = NavOptions.Builder()
                .setEnterAnim(R.anim.anim_slide_in_from_right)
                .setExitAnim(R.anim.anim_slide_out_from_right)
                .setPopEnterAnim(R.anim.anim_slide_in_from_left)
                .setPopExitAnim(R.anim.anim_slide_out_from_left)
                .build()


        val intent = intent
        if (intent != null) {
            if (intent.getStringExtra(NOTIFICATION_DATA) != null) {
                val notificationData = intent.getStringExtra(NOTIFICATION_DATA)

                val args = Bundle()
                args.putString(NOTIFICATION_DATA, notificationData)
                Navigation.findNavController(this, R.id.my_nav_host_fragment).navigate(R.id.pickupLocationFragment, args)
            } else if (intent.getBooleanExtra(IS_FCM_TOKEN_SENT, false)) {
                isFcmSent = intent.getBooleanExtra(IS_FCM_TOKEN_SENT, false)

            }
        }

        ib_menu_main_fragment.setOnClickListener {
            if (drawerLayout.isDrawerOpen(GravityCompat.START))
                drawerLayout.closeDrawer(GravityCompat.START)
            else
                drawerLayout.openDrawer(GravityCompat.START)
        }
    }

    fun removeMarginBetweenToolbarAndFrag() {
        emptyView.visibility = View.GONE
    }

    fun setMarginBetweenToolbarAndFrag() {
        emptyView.visibility = View.VISIBLE
    }

    fun hideToolbarButtons() {
        ib_menu_main_fragment.visibility = View.GONE
        ib_notification_main.visibility = View.GONE
    }

    fun showToolbarButtonsButton() {
        ib_menu_main_fragment.visibility = View.VISIBLE
        ib_notification_main.visibility = View.VISIBLE
    }

    fun showMaskImage(){
        ivMask.visibility = View.VISIBLE
    }
    fun hideMaskImage(){
        ivMask.visibility = View.GONE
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
        drawerLayout = findViewById(R.id.drawer_layout)
        navigationView = findViewById(R.id.nav_view)
        navController = Navigation.findNavController(this, R.id.my_nav_host_fragment)
//        NavigationUI.setupActionBarWithNavController(this, navController!!, drawerLayout)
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

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
    }

    override fun onSupportNavigateUp(): Boolean {
        return NavigationUI.navigateUp(this.navController!!, drawerLayout)
    }

    override fun onNavigationItemSelected(item: MenuItem): Boolean {
        item.isChecked = true
        // Handle navigation view item clicks here.
        when (item.itemId) {
            R.id.nav_personal_profile -> {
                setFragmentDestination(R.id.personalProfileFragment,null)
            }
            R.id.nav_my_orders -> {
                /*val args = Bundle()
                val user = User()
                user.phoneNumber = "01113587336"
                user.fullName = "Shehab ElSarky"
                user.rate = 2.5
                args.putSerializable(ARG_COURIER, user)
                navController!!.navigate(R.id.chatFragment, args)*/
            }

            R.id.nav_help -> {
                setFragmentDestination(R.id.helpFragment,null)
            }
            R.id.nav_my_balance -> {
                setFragmentDestination(R.id.callUsFragment,null)
            }
            R.id.nav_liver -> {
                setFragmentDestination(R.id.myWalletFragment,null)
            }
            R.id.nav_settings -> {
                setFragmentDestination(R.id.settingsFragment,null)
            }
        }

        drawer_layout.closeDrawer(GravityCompat.START)
        return true
    }

    private fun setFragmentDestination(@IdRes resId: Int, bundle : Bundle?) {
        Handler().postDelayed({
            navController!!.navigate(resId, bundle, navOptions)
        }, 0)
    }

}
