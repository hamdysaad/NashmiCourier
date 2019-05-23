package com.mnasat.nashmi.courier.ui.dialogs

import android.app.Activity
import android.app.Dialog
import android.content.Context
import android.graphics.Color
import android.graphics.drawable.ColorDrawable

import android.support.v7.widget.RecyclerView
import android.view.Window
import android.widget.Button
import android.support.v7.widget.LinearLayoutManager
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.adapters.CancellationReasonsAdapter
import com.mnasat.nashmi.courier.adapters.RadioAdapter
import com.mnasat.nashmi.courier.model.CancellationReasonsModel
import kotlin.collections.ArrayList


/**
 * Created by Shehab on 10/03/2018.
 */

class CancelOrderDialog : RadioAdapter.OnRadiobuttonItemClick {
    override fun onRadioButtonItemClick(position: Int) {
        reasonPosition = position
    }


    interface CancelOrderListener {
        fun cancelOrder(reasonId: Int)
    }

    var reasonPosition = -1
    var dialog: Dialog? = null
    private var btnProcceed: Button? = null
    private var btnCancel: Button? = null
    private var rvReasons: RecyclerView? = null
    var context: Context? = null
    var mListener: CancelOrderListener? = null
    private val reasonsList: ArrayList<CancellationReasonsModel> = ArrayList()

    fun showDialog(activity: Activity,listener :CancelOrderListener) {
        dialog = Dialog(activity)
        context = activity
        dialog?.requestWindowFeature(Window.FEATURE_NO_TITLE)
        dialog?.setContentView(R.layout.dialog_cancel_order)
        dialog?.setCancelable(true)

        mListener = listener
        btnProcceed = dialog?.findViewById(R.id.btnProcceed)
        btnCancel = dialog?.findViewById(R.id.btnCancel)
        rvReasons = dialog?.findViewById(R.id.rvReasons)
        rvReasons?.layoutManager = LinearLayoutManager(context)
        rvReasons?.adapter = CancellationReasonsAdapter(context!!, setReasons(),this)

        btnCancel?.setOnClickListener {
            dialog?.dismiss()
        }

        btnProcceed?.setOnClickListener{
            mListener?.cancelOrder(reasonsList[reasonPosition].id)
        }

        dialog?.window!!.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
        dialog?.show()
    }

    private fun setReasons() : ArrayList<CancellationReasonsModel>{
        val reason = CancellationReasonsModel()
        reason.reason="Tired"
        reason.id=1
        reasonsList.add(reason)

        reason.reason= "I Have Headache"
        reason.id=2
        reasonsList.add(reason)

        reason.reason="Because your dumb"
        reason.id=3
        reasonsList.add(reason)

        reason.reason="Because you speak nonsense"
        reason.id=4
        reasonsList.add(reason)
        return reasonsList
    }
}
