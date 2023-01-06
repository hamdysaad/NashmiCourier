package base.shgardi.basestructure.domain

import android.content.Context
import androidx.annotation.CallSuper
import base.shgardi.basestructure.domain.usecaes.authentication.LogoutUseCase
import base.shgardi.basestructure.utils.HmsGmsUtil
import com.google.firebase.messaging.FirebaseMessaging
import com.huawei.agconnect.config.AGConnectServicesConfig
import com.huawei.hms.aaid.HmsInstanceId
import kotlinx.coroutines.*

abstract class BaseLogoutManger(
    private val logoutUseCase: LogoutUseCase
) {

    @CallSuper
    open fun logout(context: Context,triggerLogoutAPI: Boolean = false) {
        CoroutineScope(Dispatchers.IO).launch {
            awaitAll(
                async { logoutUseCase.invoke(triggerLogoutAPI) },
                //async { deleteFCMToken(context) }
            )
            cancel()
        }
    }

    private fun deleteFCMToken(context: Context) {
        try {
            if (HmsGmsUtil.isGmsAvailable(context)) {
                FirebaseMessaging.getInstance().deleteToken()
            } else if (HmsGmsUtil.isHmsAvailable(context)) {
                HmsInstanceId.getInstance(context).deleteToken(
                    AGConnectServicesConfig.fromContext(context).getString("client/app_id"),
                    "HCM"
                )
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }

    }
}