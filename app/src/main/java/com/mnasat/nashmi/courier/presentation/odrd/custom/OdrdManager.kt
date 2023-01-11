package com.mnasat.nashmi.courier.presentation.odrd.custom

import android.app.Application
import androidx.lifecycle.MutableLiveData
import com.google.android.libraries.navigation.NavigationApi
import com.google.android.libraries.navigation.Navigator
import com.mnasat.nashmi.courier.presentation.home.main.MainActivity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class OdrdManager @Inject constructor(
    private val viewModel: OdrdViewModel,
    private val vehicleReporter: VehicleReporter,
    private val odrdPref: OdrdPref
) {
    private lateinit var activity: MainActivity
    var isOnline = MutableLiveData<Boolean>()


    var mNavigator: Navigator? = null

    fun with(activity: MainActivity): OdrdManager {
        this.activity = activity
        return this
    }

    private val application: Application
        get() = activity.applicationContext as Application

    private val vehicleId: String
        get() = odrdPref.getVehicleId()


    private fun addObservers() {
        isOnline.observeForever {
            vehicleReporter.setVehicleStatus(it)
        }
    }

    fun initialize() {
        getVehicle()
        addObservers()
    }

    private fun getVehicle() {
        CoroutineScope(Dispatchers.IO).launch {
            viewModel.getVehicle(vehicleId) {
                initializeSDK()
            }
        }
    }

    private fun initializeSDK() {
        if (!NavigationApi.areTermsAccepted(application)) {
            NavigationApi.showTermsAndConditionsDialog(activity, "") {
                initializeSDK()
            }
            return
        }

        NavigationApi.getNavigator(application, object : NavigationApi.NavigatorListener {
            override fun onNavigatorReady(navigator: Navigator) {
                mNavigator = navigator
                vehicleReporter.init(application, mNavigator)
            }

            override fun onError(@NavigationApi.ErrorCode errorCode: Int) {
                OdrdLog.initializeSDK(errorCode)
            }
        })
    }


}