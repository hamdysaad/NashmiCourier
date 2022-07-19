package com.mnasat.nashmi.courier.presentation.cancelorder

import android.content.Context
import android.view.Gravity
import android.view.ViewGroup
import android.view.Window
import base.shgardi.basestructure.data_layer.APICallResult
import base.shgardi.basestructure.data_layer.toErrorMessage
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.presentation.models.OrderCancelReason
import com.mnasat.nashmi.courier.domain.models.responses.CancellationReasonResponse
import com.mnasat.nashmi.courier.data.repositories.repositries.CancellationReasonsRepo
import com.mnasat.nashmi.courier.presentation.utiles.checkInternet
import com.mnasat.nashmi.courier.presentation.utiles.doToast
import kotlinx.android.synthetic.main.dialog_cancel_order.*
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.GlobalScope
import kotlinx.coroutines.launch


/**
 * Created by Shehab on 10/03/2018.
 */

class CancelOrderDialog : CancellationReasonAdapter.OrderCancelReasonClickListener {


    lateinit var dialog: BottomSheetDialog
    private lateinit var mAdapter: CancellationReasonAdapter
    private lateinit var recyclerView: androidx.recyclerview.widget.RecyclerView
    private var reasons: MutableList<OrderCancelReason> = mutableListOf()
    private lateinit var selectedReason: OrderCancelReason


    fun showDialog(context: Context, listener: ConfirmOrderCanclationListener?, orderType: Int, orderStatus: Int?) {

        if (!checkInternet(context))
            return


        dialog = BottomSheetDialog(context)
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE)
        dialog.setCancelable(false)
        dialog.setCanceledOnTouchOutside(true)
        dialog.setContentView(R.layout.dialog_cancel_order)


        CoroutineScope(Dispatchers.IO).launch {
            var result: CancellationReasonResponse? = null
            when (val response = CancellationReasonsRepo().getCancellationReason(orderType,orderStatus!!)) {
                is APICallResult.Success<*> -> {
                    result = response.data as CancellationReasonResponse?
                }
                is APICallResult.Error<*> -> {
                    try {
                        doToast(context, response.toErrorMessage().toString())
                        dialog.dismiss()
                    } catch (e: Exception) {
                    }

                    return@launch
                }
            }
            reasons = result!!.response
            recyclerView = dialog.findViewById(R.id.rv_reasons_cancel_order)!!
            recyclerView.layoutManager = androidx.recyclerview.widget.LinearLayoutManager(context)
            mAdapter = CancellationReasonAdapter(this@CancelOrderDialog, reasons, context)
            recyclerView.adapter = mAdapter


        }


        dialog.btn_cancel_dialog_reasons.setOnClickListener {
            dialog.dismiss()
        }


        dialog.btn_confirm_cancel_order_dialog.setOnClickListener {
            if(selectedReason.id == 3){
                if(mAdapter.getExtra().isNullOrEmpty()){
                    doToast(context, context.getString(R.string.please_add_extra_reason))
                    return@setOnClickListener
                }
                listener!!.onConfirm(selectedReason, mAdapter.getExtra())
            }else
                listener!!.onConfirm(selectedReason, null)
            dialog.dismiss()

        }

        val window = dialog.window
        window?.setLayout(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
        )
        window?.setGravity(Gravity.BOTTOM)
        dialog.show()


    }

    override fun onReasonChecked(position: Int, isChecked: Boolean) {
        dialog.btn_confirm_cancel_order_dialog.isEnabled = true

        for (i in 0 until reasons.size) {
            reasons[i].isChecked = (i == position)
            selectedReason = reasons[position]
        }

        recyclerView.post {
            mAdapter.notifyDataSetChanged()
        }

    }

    interface ConfirmOrderCanclationListener {
        fun onConfirm(reason: OrderCancelReason, extra: String?)
    }
}