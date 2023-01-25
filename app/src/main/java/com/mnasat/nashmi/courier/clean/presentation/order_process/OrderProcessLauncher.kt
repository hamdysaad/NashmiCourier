package com.mnasat.nashmi.courier.clean.presentation.order_process

import android.content.Context
import android.content.Intent
import androidx.activity.result.ActivityResultLauncher
import com.mnasat.nashmi.courier.presentation.odrd.custom.OdrdManager
import com.mnasat.nashmi.courier.presentation.odrd.custom.OdrdOrderProcessActivity
import com.mnasat.nashmi.courier.presentation.utiles.EXTRA_ORDER_ID
import javax.inject.Inject


class OrderProcessLauncher @Inject constructor(
    private val odrdManager: OdrdManager
) {
    private var orderId: String? = null
    private var context: Context? = null
    private var startForResult: ActivityResultLauncher<Intent>? = null

    fun orderId(orderId: String?): OrderProcessLauncher {
        this.orderId = orderId
        return this
    }

    fun from(context: Context?): OrderProcessLauncher {
        this.context = context
        return this

    }

    fun result(startForResult: ActivityResultLauncher<Intent>?): OrderProcessLauncher {
        this.startForResult = startForResult
        return this
    }

    fun start() {
        if (startForResult != null) startForResult?.launch(getIntent())
        else context?.startActivity(getIntent())
    }

    private fun getIntent(): Intent {
        val intent = if (odrdManager.isOdrdEnabled())
            Intent(context, OdrdOrderProcessActivity::class.java)
        else
            Intent(context, NewOrderProcessActivity::class.java)


        return intent.putExtra(
            EXTRA_ORDER_ID, orderId
        )
    }
}