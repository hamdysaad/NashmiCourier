//package com.mnasat.nashmi.courier.presentation.odrd.utils
//
//import android.annotation.SuppressLint
//import android.content.Context
//import android.content.Intent
//import android.os.Bundle
//import android.view.WindowManager
//import android.widget.Toast
//import androidx.appcompat.app.AppCompatActivity
//import com.google.android.gms.maps.GoogleMap
//import com.google.android.gms.maps.GoogleMap.CameraPerspective
//import com.google.android.gms.maps.model.LatLng
//import com.google.android.libraries.navigation.*
//import com.google.android.libraries.navigation.NavigationApi.NavigatorListener
//import com.google.android.libraries.navigation.Navigator.*
//import com.google.android.libraries.places.api.model.Place
//import com.mnasat.nashmi.courier.BuildConfig
//import com.mnasat.nashmi.courier.R
//import com.mnasat.nashmi.courier.presentation.odrd.custom.OdrdNavFragment
//
//class NavFragmentActivity : AppCompatActivity() {
//
//    override fun onCreate(savedInstanceState: Bundle?) {
//        super.onCreate(savedInstanceState)
//        setContentView(R.layout.activity_nav_fragment)
//
//        supportFragmentManager
//            .beginTransaction()
//            .add(R.id.fragment, OdrdNavFragment(), null)
//            .setReorderingAllowed(true)
//            .commit()
//    }
//
//
//
//    companion object {
//        fun start(context: Context) {
//            context.startActivity(
//                Intent(context, NavFragmentActivity::class.java)
//            )
//        }
//    }
//}