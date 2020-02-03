package com.mnasat.nashmi.courier.ui.compensation.ordersDialog

import android.app.Activity
import android.app.Dialog
import android.content.Context
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.view.Gravity
import android.view.ViewGroup
import android.view.Window
import androidx.recyclerview.widget.LinearLayoutManager
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.ui.compensation.list.CompensationListAdapter
import com.mnasat.nashmi.courier.ui.compensation.model.CompensationItem
import com.mnasat.nashmi.courier.ui.compensation.model.CompensationStatus
import com.mnasat.nashmi.courier.ui.compensation.model.OrderItem
import kotlinx.android.synthetic.main.dialog_compensation_order_number.*
import java.util.ArrayList

class SelectOrderDialog:CompensationOrdersAdapter.OnItemClickListener {

    interface SelectOrderNumberListener {
        fun onSelectOrderNumber()
    }

    var mListener: SelectOrderNumberListener? = null
    private var layoutManager: LinearLayoutManager? = null
    private var ordersNumberAdapter: CompensationOrdersAdapter? = null
    private var orders = ArrayList<OrderItem>()
    var mContext: Activity? = null
    var dialog: Dialog? = null


    fun showDialog(activity: Activity, listener: SelectOrderNumberListener) {
        dialog = Dialog(activity)
        dialog?.requestWindowFeature(Window.FEATURE_NO_TITLE)
        dialog?.setCancelable(true)
        dialog?.setContentView(R.layout.dialog_compensation_order_number)
        mListener = listener
        mContext=activity



        val window = dialog?.window
        window?.setLayout(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
        )
        window?.setGravity(Gravity.BOTTOM)
        window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
        window?.setWindowAnimations(R.style.DialogAnimation)
        dialog?.show()
        initAdapter()
    }

    private fun initAdapter() {
        orders.clear()
        orders.add(OrderItem(orderNumber = "200107DGJKC"))
        orders.add(OrderItem(orderNumber = "200107DGJKC"))
        orders.add(OrderItem(orderNumber = "200107DGJKC"))
        orders.add(OrderItem(orderNumber = "200107DGJKC"))
        orders.add(OrderItem(orderNumber = "200107DGJKC"))

        layoutManager = LinearLayoutManager(mContext!!)
        ordersNumberAdapter = CompensationOrdersAdapter(orders, mContext!!, this)
        dialog!!.rvCompensationOrderNumbers.layoutManager = layoutManager
        dialog!!.rvCompensationOrderNumbers.setHasFixedSize(true)
        dialog!!.rvCompensationOrderNumbers.adapter = ordersNumberAdapter
    }

    override fun onItemClick(pos: Int) {
        mListener!!.onSelectOrderNumber()
    }


}


