package com.mnasat.nashmi.courier.ui.supportChat.ui.activity

import android.app.Activity
import android.content.Intent
import android.content.IntentFilter
import android.net.ConnectivityManager
import android.os.Bundle
import android.os.Handler
import androidx.lifecycle.Observer
import androidx.navigation.NavController
import androidx.navigation.Navigation
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.finalSupportSocket.SupportSignalRService
import com.mnasat.nashmi.courier.repo.local.SupportChatPrefs
import com.mnasat.nashmi.courier.service.GeneralConnectivityReceiver
import com.mnasat.nashmi.courier.ui.activity.base.BaseActivity
import com.mnasat.nashmi.courier.ui.supportChat.model.FloatingButtonObserver
import com.mnasat.nashmi.courier.ui.supportChat.model.LauncherType
import com.mnasat.nashmi.courier.ui.supportChat.socket.SupportChatSocketService
import com.mnasat.nashmi.courier.ui.supportChat.socket.startSupportChatSocketService
import com.mnasat.nashmi.courier.utilis.ARG_LAUNCH_SUPPORT
import com.mnasat.nashmi.courier.utilis.CHAT_SESSION_DATA
import com.mnasat.nashmi.courier.utilis.NetworkingUtils
import com.mnasat.nashmi.courier.utilis.SnackbarUtils
import com.mnasat.nashmi.model.chat_support.chat_sessions.Response
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch


class SupportChatActivity : BaseActivity() {


    var navController: NavController? = null
    var launcherType: Int = LauncherType.HOME_MENU
    private var connectivityReceiver: GeneralConnectivityReceiver? = null
    private var isNeedRefresh: Boolean = false


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_support_chat)

        openSocket()

        Handler().postDelayed({
            setupNavigation()
            determineLauncherType()
            navigate()
            registerBroadcastReceiver()
        }, 200)


    }

    private fun registerBroadcastReceiver() {
        connectivityReceiver = GeneralConnectivityReceiver()
        val filter = IntentFilter(ConnectivityManager.CONNECTIVITY_ACTION)
        registerReceiver(connectivityReceiver, filter)
        connectivityReceiver?.isConnect?.observe(this, Observer { isConnect ->

            if (isConnect) {
                isNeedRefresh = isConnect
                SnackbarUtils.showNoInternet(this, window.decorView.findViewById(android.R.id.content))
            }

//            if (!isConnect!!) {
//                if (isNeedRefresh) {
//                    finish()
//                    startSupportChat(this)
//                }
//            }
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
                val sessionInfo = Response()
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
        try {
            CoroutineScope(Dispatchers.IO).launch {
                SupportSignalRService.getInstance()?.openSocket()
            }
//            startSupportChatSocketService()
        } catch (e: Exception) {
        }
    }

    private fun setupNavigation() {

        navController = Navigation.findNavController(this, R.id.fragment_support_chat_host_fragment)
    }


    override fun onDestroy() {
        super.onDestroy()
//        if (SupportChatSocketService.instance != null)
//            SupportChatSocketService.instance!!.stopSelf()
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

