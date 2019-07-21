package com.mnasat.nashmi.courier.ui.dialogs.order_details

import android.app.Dialog
import android.content.Context
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import androidx.fragment.app.FragmentActivity
import androidx.recyclerview.widget.RecyclerView
import android.view.Window
import androidx.recyclerview.widget.LinearLayoutManager
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.adapters.OrderDetailsAdapter
import com.mnasat.nashmi.courier.model.driver_has_order_or_not_response.Item
import com.mnasat.nashmi.courier.model.my_orders.Response
import kotlin.collections.ArrayList


/**
 * Created by Shehab on 10/03/2018.
 */

class OrderDetailsDialog : View.OnClickListener, OrderDetailsAdapter.OnItemClickListener {

    interface OrderDetailsListener {
        fun onOrderDetailsInteraction(reasonId: Int)
    }

    var reasonPosition = -1
    var dialog: Dialog? = null

    private var ivClose: ImageView? = null
    private var rvDetails: androidx.recyclerview.widget.RecyclerView? = null
    var context: Context? = null
    var mListener: OrderDetailsListener? = null
    private var reasonsList: ArrayList<Response>? = null
    private var orderDetailsAdapter: OrderDetailsAdapter? = null

    fun showDialog(activity: androidx.fragment.app.FragmentActivity, items : ArrayList<Item>, listener: OrderDetailsListener) {
        reasonsList = ArrayList()
        dialog = Dialog(activity)
        context = activity
        dialog?.requestWindowFeature(Window.FEATURE_NO_TITLE)
        dialog?.setContentView(R.layout.order_details_layout)
        dialog?.setCancelable(false)

        mListener = listener
        rvDetails = dialog?.findViewById(R.id.rvDetails)
        ivClose = dialog?.findViewById(R.id.ivClose)

        rvDetails?.layoutManager = androidx.recyclerview.widget.LinearLayoutManager(context)
        orderDetailsAdapter = OrderDetailsAdapter(items, context!!, this)
        rvDetails?.adapter = orderDetailsAdapter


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
            ivClose -> {
                dialog?.dismiss()
            }
        }
    }

    override fun onOrderDetailsItemClick(pos: Int) {

    }
}
