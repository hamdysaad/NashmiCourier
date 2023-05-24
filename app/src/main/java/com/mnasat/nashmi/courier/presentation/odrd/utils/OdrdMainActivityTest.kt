///* Copyright 2022 Google LLC
// *
// * Licensed under the Apache License, Version 2.0 (the "License");
// * you may not use this file except in compliance with the License.
// * You may obtain a copy of the License at
// *
// *     https://www.apache.org/licenses/LICENSE-2.0
// *
// * Unless required by applicable law or agreed to in writing, software
// * distributed under the License is distributed on an "AS IS" BASIS,
// * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
// * See the License for the specific language governing permissions and
// * limitations under the License.
// */
//package com.mnasat.nashmi.courier.presentation.odrd.utils
//
//import android.content.Context
//import android.content.Intent
//import android.os.Bundle
//import android.view.View
//import androidx.appcompat.app.AppCompatActivity
//import com.google.android.libraries.navigation.SupportNavigationFragment
//import com.mnasat.nashmi.courier.R
//
///*
// * NOTE: BEFORE BUILDING THIS APPLICATION YOU MUST COPY THE GOOGLE NAVIGATION API
// * ANDROID LIBRARY (AAR FILE) INTO THE libs/ DIRECTORY OF THIS APP.
// */
///** Main activity for the DriverSDK test app. */
//class OdrdMainActivityTest : AppCompatActivity() {
//    private lateinit var navFragment: SupportNavigationFragment
//
//    override fun onCreate(savedInstanceState: Bundle?) {
//        super.onCreate(savedInstanceState)
//        setContentView(R.layout.activity_main_odrd_test)
//
//        setupNavFragment()
//}
//
//    private fun setupNavFragment() {
//        navFragment = SupportNavigationFragment.newInstance()
//        supportFragmentManager
//            .beginTransaction()
//            .add(R.id.nav_fragment_frame_test, navFragment, null)
//            .setReorderingAllowed(true)
//            .commit()
//    }
//
//
//    companion object {
//        private const val TAG = "MainActivity"
//        private const val TRIP_VIEW_INITIAL_STATE = View.GONE
//
//        fun start(context: Context) {
//            context.startActivity(
//                Intent(context, OdrdMainActivityTest::class.java)
//            )
//        }
//
//    }
//}
