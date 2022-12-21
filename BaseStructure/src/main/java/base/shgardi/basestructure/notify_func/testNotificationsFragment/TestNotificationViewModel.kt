package base.shgardi.basestructure.notify_func.testNotificationsFragment

import android.app.NotificationManager
import android.content.Context
import android.os.Build
import android.os.PowerManager
import androidx.core.app.NotificationManagerCompat
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import base.shgardi.basestructure.App
import base.shgardi.basestructure.R
import base.shgardi.basestructure.data_layer.Resource
import base.shgardi.basestructure.data_layer.Status
import base.shgardi.basestructure.notify_func.testNotificationsFragment.model.TestNotificationModel
import base.shgardi.basestructure.utils.HmsGmsUtil
import com.google.android.gms.common.ConnectionResult
import com.google.android.gms.common.GoogleApiAvailability
import com.huawei.hms.api.HuaweiApiAvailability
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class TestNotificationViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val testNotificationRepo: TestNotificationRepo,
) : ViewModel() {

    val myContext: Context?
        get() = App.appInstance?.getAndroidContext()

    var myToken: String? = ""

    val statusPassed = MutableLiveData<Resource<Boolean?>>(Resource.loading(false))

    val dummyListLD = MutableLiveData<MutableList<TestNotificationCustomItem>>()


    fun setDummyItems(context: Context?) {


        val items = mutableListOf<TestNotificationCustomItem>()
        items.add(
            TestNotificationCustomItem(
                TestNotificationType.TokenRegistration,
                NotificationStatus.StatusPending
            )
        )

        items.add(
            TestNotificationCustomItem(
                TestNotificationType.TestNotification,
                NotificationStatus.StatusPending
            )
        )

        if (HmsGmsUtil.isGmsAvailable(context)) {
            items.add(
                TestNotificationCustomItem(
                    TestNotificationType.GooglePlayService,
                    NotificationStatus.StatusPending
                )
            )
        }

        items.add(
            TestNotificationCustomItem(
                TestNotificationType.DeviceSettings,
                NotificationStatus.StatusPending
            )
        )

        items.add(
            TestNotificationCustomItem(
                TestNotificationType.BatteryOptimization,
                NotificationStatus.StatusPending
            )
        )


        items.add(
            TestNotificationCustomItem(
                TestNotificationType.DontDisturbMode,
                NotificationStatus.StatusPending
            )
        )

        dummyListLD.value = mutableListOf()
        dummyListLD.value = items
    }


    fun handleItems(context: Context) {
        viewModelScope.launch {
            statusPassed.value = Resource.loading(false)
            val items = dummyListLD.value
            items?.forEachIndexed { index, testNotificationCustomItem ->
                val response = checkItem(testNotificationCustomItem, context)
                dummyListLD.value = dummyListLD.value?.apply {
                    get(index).status = response.status
                }
            }
        }
    }


    private suspend fun checkItem(
        it: TestNotificationCustomItem,
        context: Context
    ): TestNotificationCustomItem {
        delay(1000)
        val item = doItem(it, context)
        return item

    }

    suspend fun doItem(
        it: TestNotificationCustomItem,
        context: Context
    ): TestNotificationCustomItem {


        val item = when (it.type) {
            TestNotificationType.DontDisturbMode -> checkDontDisturb(it)
            TestNotificationType.TokenRegistration -> checkTokenRegisteration(it)
            TestNotificationType.TestNotification -> checkTestNotification(context, it)
            TestNotificationType.GooglePlayService -> checkGooglePlayServices(it)
            TestNotificationType.DeviceSettings -> checkDeviceSettings(it)
            else -> {
                checkBatteryOptimization(it)
            }
        }

        if (item.status == NotificationStatus.StatusFailed) statusPassed.value =
            Resource.success(false)
        if (item.status == NotificationStatus.StatusPassed && item.type == TestNotificationType.DontDisturbMode) statusPassed.value =
            Resource.success(true)
        return item
    }

    private suspend fun checkTestNotification(
        context: Context,
        it: TestNotificationCustomItem
    ): TestNotificationCustomItem {
        return it.apply {
            status = when (updateNotificationToken(
                TestNotificationModel(
                    token = myToken,
                    body = context.getString(
                        R.string.notification_body
                    )
                )
            ).status) {
                Status.SUCCESS -> NotificationStatus.StatusPassed
                else -> NotificationStatus.StatusFailed
            }
        }
    }

    private fun checkTokenRegisteration(
        it: TestNotificationCustomItem
    ): TestNotificationCustomItem {
        return it.apply {
            App.appInstance?.generateFcmTokenHandlingException {
                myToken = it
                status =
                    if (it?.isEmpty() == true) NotificationStatus.StatusFailed else NotificationStatus.StatusPassed
            }
        }
    }

    private fun checkDontDisturb(
        it: TestNotificationCustomItem
    ): TestNotificationCustomItem {
        return it.apply {
            val notificationManager =
                myContext?.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            status = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M
                && !notificationManager.isNotificationPolicyAccessGranted
            ) NotificationStatus.StatusFailed else NotificationStatus.StatusPassed
        }

    }

    private fun checkBatteryOptimization(
        it: TestNotificationCustomItem
    ): TestNotificationCustomItem {
        try {
            val pm = App.appInstance?.getAndroidContext()
                ?.getSystemService(Context.POWER_SERVICE) as? PowerManager
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                it.status =
                    if (pm?.isIgnoringBatteryOptimizations(App.appInstance?.getAndroidContext()?.packageName) == false) NotificationStatus.StatusFailed else NotificationStatus.StatusPassed

            }
        } catch (e: Exception) {

        }
        return it
    }

    private fun checkGooglePlayServices(
        it: TestNotificationCustomItem
    ): TestNotificationCustomItem {
        return if (HmsGmsUtil.isGmsAvailable(myContext)) {
            it.apply {
                this.status =
                    if (isGooglePlayServicesAvailable(myContext)) NotificationStatus.StatusPassed else NotificationStatus.StatusFailed
            }
        } else if (HmsGmsUtil.isHmsAvailable(myContext)) {
            it.apply {
                this.status =
                    if (isHuaweiServiceAvailable(myContext)) NotificationStatus.StatusPassed else NotificationStatus.StatusFailed
            }
        } else {
            it.apply {
                this.status = NotificationStatus.StatusFailed
            }
        }
    }

    fun isGooglePlayServicesAvailable(context: Context?): Boolean {
        val googleApiAvailability = GoogleApiAvailability.getInstance()
        val resultCode = googleApiAvailability.isGooglePlayServicesAvailable(context!!)
        return resultCode == ConnectionResult.SUCCESS
    }

    fun isHuaweiServiceAvailable(context: Context?): Boolean {
        val huaweiApiAvailability = HuaweiApiAvailability.getInstance()
        val resultCode = huaweiApiAvailability.isHuaweiMobileServicesAvailable(context)
        return resultCode == com.huawei.hms.api.ConnectionResult.SUCCESS
    }

    fun checkDeviceSettings(
        it: TestNotificationCustomItem
    ): TestNotificationCustomItem {
        return it.apply {
            status = if (NotificationManagerCompat.from(
                    myContext ?: return@apply
                ).areNotificationsEnabled()
            ) NotificationStatus.StatusPassed else NotificationStatus.StatusFailed
        }
    }

    suspend fun updateNotificationToken(testNotificationModel: TestNotificationModel): Resource<Unit> {
        return testNotificationRepo.updateNotificationToken(testNotificationModel)
    }
}