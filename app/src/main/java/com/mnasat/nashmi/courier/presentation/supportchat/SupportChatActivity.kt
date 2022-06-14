package com.mnasat.nashmi.courier.presentation.supportchat

import android.app.Activity
import android.content.Intent
import android.content.IntentFilter
import android.net.ConnectivityManager
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import androidx.lifecycle.Observer
import androidx.navigation.NavController
import androidx.navigation.Navigation
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.base.socket.SupportCourierSignalRService
import com.mnasat.nashmi.courier.base.socket.recievers.ConnectivityReceiver
import com.mnasat.nashmi.courier.data.local.prefrences.SupportChatPrefs
import com.mnasat.nashmi.courier.presentation.base.BaseActivity
import com.mnasat.nashmi.courier.presentation.models.FloatingButtonObserver
import com.mnasat.nashmi.courier.presentation.models.LauncherType
import com.mnasat.nashmi.courier.presentation.utiles.ARG_LAUNCH_SUPPORT
import com.mnasat.nashmi.courier.presentation.utiles.CHAT_SESSION_DATA
import com.mnasat.nashmi.courier.presentation.utiles.NetworkingUtils
import com.mnasat.nashmi.courier.presentation.utiles.SnackbarUtils
import com.mnasat.nashmi.courier.domain.models.responses.ChatSessionsResponse
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import org.koin.android.ext.android.inject


class SupportChatActivity : BaseActivity() {


    var navController: NavController? = null
    private var launcherType: Int = LauncherType.HOME_MENU
    private var connectivityReceiver: ConnectivityReceiver? = null
    private var isNeedRefresh: Boolean = false
    private val supportCourierSignalRService by inject<SupportCourierSignalRService>()


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_support_chat)

        openSocket()

        Handler(Looper.getMainLooper()).postDelayed({
            setupNavigation()
            determineLauncherType()
            navigate()
            registerBroadcastReceiver()
        }, 200)

    }

    private fun registerBroadcastReceiver() {
        connectivityReceiver = ConnectivityReceiver()
        val filter = IntentFilter(ConnectivityManager.CONNECTIVITY_ACTION)
        registerReceiver(connectivityReceiver, filter)
        connectivityReceiver?.isConnect?.observe(this, Observer { isConnect ->

            if (isConnect) {
                isNeedRefresh = isConnect
                SnackbarUtils.showNoInternet(
                    this,
                    window.decorView.findViewById(android.R.id.content)
                )
            }

        })
    }

    private fun navigate() {
        when (launcherType) {
            LauncherType.HOME_MENU -> {
            }
            LauncherType.COMPLAIN_ORDER -> {
                navController!!.navigate(R.id.supportChatFragment)
            }
            LauncherType.NOTIFICATION -> {
                val sessionInfo = ChatSessionsResponse()
                sessionInfo.id = SupportChatPrefs.getSessionId()!!

                val args = Bundle()
                args.putSerializable(CHAT_SESSION_DATA, sessionInfo)
                navController!!.navigate(R.id.supportChatFragment, args)
            }
        }
    }

    private fun determineLauncherType() {
        try {
            launcherType = intent.getIntExtra(ARG_LAUNCH_SUPPORT, LauncherType.HOME_MENU)
        } catch (e: Exception) {
        }
    }

    private fun openSocket() {
       /* try {
            supportCourierSignalRService.connectToSocket()
        } catch (e: Exception) {
        }*/
    }

    private fun setupNavigation() {

        navController = Navigation.findNavController(this, R.id.fragment_support_chat_host_fragment)
    }


    override fun onDestroy() {
        super.onDestroy()
        if (connectivityReceiver != null)
            unregisterReceiver(connectivityReceiver)
    }
}

fun startSupportChat(activity: Activity, launcherType: Int = LauncherType.HOME_MENU) {
    if (!NetworkingUtils.isNetworkConnected)
        return


    //clear floating button
    FloatingButtonObserver.isVisible.postValue(false)
    SupportChatPrefs.setFloatingButtonCounter(0)
    FloatingButtonObserver.count = 0

    val intent = Intent(activity, SupportChatActivity::class.java)
    intent.putExtra(ARG_LAUNCH_SUPPORT, launcherType)
    activity.startActivity(intent)
}

