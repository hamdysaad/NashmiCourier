package com.mnasat.nashmi.courier.clean.presentation.order_process.handlers

import android.app.Activity
import android.content.Context
import android.content.Intent
import androidx.activity.result.ActivityResultLauncher
import base.shgardi.basestructure.domain.entities.ChatOtherSideInfo
import base.shgardi.basestructure.intercom.startIntercom
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.clean.presentation.chat.CourierChatActivity
import com.mnasat.nashmi.courier.clean.presentation.complaint.ComplaintActivity
import com.mnasat.nashmi.courier.domain.models.responses.GeneralConfig
import com.mnasat.nashmi.courier.presentation.customerProfile.CustomerProfileActivity
import com.mnasat.nashmi.courier.presentation.invoiceorder.running_order_details.OrderDetailsRunningActivity
import com.mnasat.nashmi.courier.presentation.issueinvoice.AttachInvoiceActivity
import com.mnasat.nashmi.courier.presentation.models.LauncherType
import com.mnasat.nashmi.courier.presentation.supportchat.startSupportChat
import com.mnasat.nashmi.courier.presentation.utiles.VIDEO_TUTORIAL_URL
import com.mnasat.nashmi.courier.presentation.utiles.openWebViewActivity

object NavigationHandler {

    fun navigateToPutPriceFragment(
        startForResult: ActivityResultLauncher<Intent>?,
        context: Context,
        orderId: String?
    ) {

        AttachInvoiceActivity.startForResult(startForResult, context, orderId)

    }

    fun navigateToOrderDetails(activity: Activity?, orderId: String?) {
        OrderDetailsRunningActivity.start(activity ?: return, orderId.orEmpty(), true)
    }

    fun navigateToChat(
        context: Context,
        resultLauncher: ActivityResultLauncher<Intent>,
        orderId: String,
        chatOtherSideInfo: ChatOtherSideInfo
    ) {
        CourierChatActivity.startWithActivityLauncherResult(
            context,
            resultLauncher,
            orderId,
            chatOtherSideInfo
        )
    }

    fun navigateToVideTutorial(activity: Activity) {
        openWebViewActivity(
            GeneralConfig.instance?.videoTutorialLink,
            activity.getString(R.string.video_tutorial),
            activity
        )
    }

    fun navigateToCustomerSupport(activity: Activity) {
        if (GeneralConfig.instance?.useIntercomeChat == true) {
            startIntercom()
        } else
            startSupportChat(activity, LauncherType.HOME_MENU)
    }

    fun navigateToComplaintRunningOrder(
        activity: Activity,
        orderId: String?,
        orderType: Int?,
        orderNumber: String?
    ) {
        ComplaintActivity.start(
            activity = activity,
            orderId = orderId,
            orderType = orderType,
            orderNumber = orderNumber
        )
    }

    fun navigateToCustomerProfileActivity(activity: Activity, orderId: String?) {
        CustomerProfileActivity.start(activity, orderId.orEmpty())
    }
}