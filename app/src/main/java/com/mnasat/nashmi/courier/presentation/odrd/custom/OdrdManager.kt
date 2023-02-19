package com.mnasat.nashmi.courier.presentation.odrd.custom

import android.app.Application
import app.shgardi.generalconfig.GeneralConfigSingle
import com.google.android.libraries.mapsplatform.transportation.driver.api.ridesharing.RidesharingDriverApi
import com.google.android.libraries.navigation.NavigationApi
import com.google.android.libraries.navigation.Navigator
import com.mnasat.nashmi.courier.domain.usecases.courierprofile.GetDriverStatusUseCase
import com.mnasat.nashmi.courier.presentation.home.main.MainActivity
import com.shgardi.gms_hms.GmsHmsModule
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class OdrdManager @Inject constructor(
    private val viewModel: OdrdViewModel,
    private val vehicleReporter: VehicleReporter,
    private val tokenFactory: TokenFactory,
    private val statusUseCase: GetDriverStatusUseCase,
    private val generalConfigSingle: GeneralConfigSingle,
    private val gmsHmsModule: GmsHmsModule,
    private val odrdPref: OdrdPref
) {
    private lateinit var activity: MainActivity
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
        CoroutineScope(Dispatchers.IO).launch {
            statusUseCase.driverStatusState.collectLatest {
                val isOnline = it.data?.canFetchOrdered() ?: return@collectLatest
                vehicleReporter.setVehicleStatus(isOnline)
            }
        }
    }

    private fun showTermsAndConditionsDialog() {
        NavigationApi.showTermsAndConditionsDialog(activity, "") { accepted ->
            if (accepted)
                initializeSDK()
            else
                showTermsAndConditionsDialog()
        }
    }

    fun initialize() {
        if (!isOdrdEnabled())
            return

        getVehicle()
        addObservers()
    }

    private fun getVehicle() {
        CoroutineScope(Dispatchers.IO).launch {
            viewModel.getVehicle(vehicleId) {
                tokenFactory.fetchNewToken(vehicleId) {
                    initializeSDK()
                }
            }
        }
    }

    private fun initializeSDK() {
        if (!NavigationApi.areTermsAccepted(application)) {
            showTermsAndConditionsDialog()
            return
        }


        NavigationApi.getNavigator(application, object : NavigationApi.NavigatorListener {
            override fun onNavigatorReady(navigator: Navigator) {
                mNavigator = navigator
                removeForegroundService()
                vehicleReporter.init(application, mNavigator)
            }

            override fun onError(@NavigationApi.ErrorCode errorCode: Int) {
                OdrdLog.initializeSDK(errorCode)
            }
        })
    }

    private fun removeForegroundService() {
        mNavigator?.unregisterServiceForNavUpdates()
    }

    fun isOdrdEnabled(): Boolean {
//        if (!gmsHmsModule.isGmsAvailable()) {
//            OdrdLog.i("isGmsAvailable Not available")
//            return false
//        }

        if (!generalConfigSingle.getGeneralConfigModel().isGoogleOdrdFeature()) {
            OdrdLog.i("isGoogleOdrdFeature not enabled")
            return false
        }

        return true
    }

    fun clear() {
        vehicleReporter.setVehicleStatus(false)
        RidesharingDriverApi.clearInstance()
        vehicleReporter.clear()
    }


}