package com.mnasat.nashmi.courier.ui.dialogs.cancel_order

import android.app.Dialog
import androidx.lifecycle.Observer
import androidx.lifecycle.ViewModelProviders
import android.content.Context
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import androidx.fragment.app.FragmentActivity
import androidx.recyclerview.widget.RecyclerView
import android.view.Window
import android.widget.Button
import androidx.recyclerview.widget.LinearLayoutManager
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.Toast
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.adapters.CancellationReasonsAdapter
import com.mnasat.nashmi.courier.adapters.RadioAdapter
import com.mnasat.nashmi.courier.model.cancellation_reason.CancellationReasonsModel
import com.mnasat.nashmi.courier.utilis.NetworkingUtils
import kotlin.collections.ArrayList


/**
 * Created by Shehab on 10/03/2018.
 */

class CancelOrderDialog : RadioAdapter.OnRadiobuttonItemClick, View.OnClickListener {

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
    private var ivClose: ImageView? = null
    private var rvReasons: androidx.recyclerview.widget.RecyclerView? = null
    var context: Context? = null
    var mListener: CancelOrderListener? = null
    private var reasonsList: ArrayList<CancellationReasonsModel>? = null
    private var cancellationReasonsAdapter: CancellationReasonsAdapter? = null

    private lateinit var viewModel: CancellationReasonsViewModel

    fun showDialog(activity: FragmentActivity,orderType: Int, listener: CancelOrderListener) {

        reasonsList = ArrayList()
        dialog = Dialog(activity)
        context = activity
        dialog?.requestWindowFeature(Window.FEATURE_NO_TITLE)
        dialog?.setContentView(R.layout.dialog_cancel_order)
        dialog?.setCancelable(false)

        viewModel = ViewModelProviders.of(activity).get(CancellationReasonsViewModel::class.java)
        viewModel.getCancellationReasons(orderType)

        mListener = listener
        btnProcceed = dialog?.findViewById(R.id.btnProcceed)
        btnCancel = dialog?.findViewById(R.id.btnCancel)
        rvReasons = dialog?.findViewById(R.id.rvReasons)
        ivClose = dialog?.findViewById(R.id.ivClose)

        rvReasons?.layoutManager = androidx.recyclerview.widget.LinearLayoutManager(context)
        cancellationReasonsAdapter = CancellationReasonsAdapter(context!!, reasonsList!!, this)
        rvReasons?.adapter = cancellationReasonsAdapter

        viewModel.observedCancelReasonsResponse.observe(activity, Observer {
            if (it != null) {
                reasonsList?.clear()
                reasonsList?.addAll(it.response)
                cancellationReasonsAdapter?.notifyDataSetChanged()
            }
        })

        btnCancel?.setOnClickListener(this)
        btnProcceed?.setOnClickListener(this)
        ivClose?.setOnClickListener(this)

        val window = dialog?.window
        window?.setLayout(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
        )
        window?.setGravity(Gravity.BOTTOM)
        window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
        window?.setWindowAnimations(R.style.DialogAnimation)
        dialog?.show()
    }

    override fun onClick(v: View?) {
        when (v) {
            btnCancel -> {
                if (NetworkingUtils.isNetworkConnected)
                    dialog?.dismiss()
                else
                    Toast.makeText(context, context?.getString(R.string.no_internet_connection), Toast.LENGTH_SHORT).show()
            }
            btnProcceed -> {
                if (NetworkingUtils.isNetworkConnected) {
                    if (reasonsList != null)
                        try {
                            mListener?.cancelOrder(reasonsList!![reasonPosition].id)
                            dialog?.dismiss()
                        } catch (e: ArrayIndexOutOfBoundsException) {
                            Toast.makeText(context, context!!.getString(R.string.please_select_reason), Toast.LENGTH_SHORT).show()
                        }
                } else
                    Toast.makeText(context, context?.getString(R.string.no_internet_connection), Toast.LENGTH_SHORT).show()
            }
            ivClose -> {
                if (NetworkingUtils.isNetworkConnected)
                    dialog?.dismiss()
                else
                    Toast.makeText(context, context?.getString(R.string.no_internet_connection), Toast.LENGTH_SHORT).show()

            }
        }
    }
}
