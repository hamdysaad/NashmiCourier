package com.mnasat.nashmi.courier.ui.compensation.ordersDialog

import android.app.Activity
import android.app.Dialog
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.view.Gravity
import android.view.ViewGroup
import android.view.Window
import androidx.fragment.app.Fragment
import androidx.lifecycle.Observer
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.ui.compensation.add.AddCompensationViewModel
import com.mnasat.nashmi.courier.ui.compensation.model.OrderItem
import kotlinx.android.synthetic.main.dialog_compensation_order_number.*
import java.util.ArrayList

class SelectOrderDialog : CompensationOrdersAdapter.OnItemClickListener {

    interface SelectOrderNumberListener {
        fun onSelectOrderNumber(orderItem: OrderItem)
    }

    var mListener: SelectOrderNumberListener? = null
    private var layoutManager: LinearLayoutManager? = null
    private var ordersNumberAdapter: CompensationOrdersAdapter? = null
    private var orders = ArrayList<OrderItem>()
    var mContext: Activity? = null
    var ownerFragment: Fragment? = null
    var dialog: Dialog? = null


    fun showDialog(fragment: Fragment, activity: Activity, listener: SelectOrderNumberListener) {
        dialog = Dialog(activity)
        dialog?.requestWindowFeature(Window.FEATURE_NO_TITLE)
        dialog?.setCancelable(true)
        dialog?.setContentView(R.layout.dialog_compensation_order_number)
        mListener = listener
        mContext = activity
        ownerFragment = fragment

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

        getOrders()
    }

    private fun getOrders() {
        val model = AddCompensationViewModel()
        model.getMyOrdersToday()
        model.ordersLiveData.observe(ownerFragment!!.viewLifecycleOwner, Observer {
            orders.addAll(it)
            ordersNumberAdapter!!.notifyDataSetChanged()
        })
    }

    private fun initAdapter() {
        orders.clear()
        layoutManager = LinearLayoutManager(mContext!!)
        ordersNumberAdapter = CompensationOrdersAdapter(orders, mContext!!, this)
        dialog!!.rvCompensationOrderNumbers.layoutManager = layoutManager
        dialog!!.rvCompensationOrderNumbers.setHasFixedSize(true)
        dialog!!.rvCompensationOrderNumbers.adapter = ordersNumberAdapter
    }

    override fun onItemClick(pos: Int) {
        val orderItem = orders[pos]
        mListener!!.onSelectOrderNumber(orderItem)
        dialog!!.dismiss()
    }


}


