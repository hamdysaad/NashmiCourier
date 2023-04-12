package com.mnasat.nashmi.courier.presentation.selectorder

import android.app.Dialog
import android.content.Context
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.view.Gravity
import android.view.LayoutInflater
import android.view.ViewGroup
import android.view.Window
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.databinding.DialogCompensationOrderNumberBinding
import com.mnasat.nashmi.courier.presentation.compensation.addCompensation.AddCompensationViewModel
import com.mnasat.nashmi.courier.presentation.models.OrderItem

class SelectOrderDialog : OrderNumberAdapter.OnItemClickListener {

    interface SelectOrderNumberListener {
        fun onSelectOrderNumber(orderItem: OrderItem)
    }

    var mListener: SelectOrderNumberListener? = null
    private var layoutManager: LinearLayoutManager? = null
    private var ordersNumberAdapter: OrderNumberAdapter? = null
    private var orders = ArrayList<OrderItem>()
    var mContext: Context? = null
    var ownerFragment: Fragment? = null
    var dialog: Dialog? = null

    fun showDialog(
        activity: Context, listener: SelectOrderNumberListener, viewModel: AddCompensationViewModel
    ) {

        val binding = DialogCompensationOrderNumberBinding.inflate(
            LayoutInflater.from(activity), null, false
        )

        dialog = Dialog(activity)
        dialog?.requestWindowFeature(Window.FEATURE_NO_TITLE)
        dialog?.setCancelable(true)
        dialog?.setContentView(binding.root)
        mListener = listener
        mContext = activity

        val window = dialog?.window
        window?.setLayout(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT
        )
        window?.setGravity(Gravity.BOTTOM)
        window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
        window?.setWindowAnimations(R.style.DialogAnimation)
        dialog?.show()

        orders.clear()
        layoutManager = LinearLayoutManager(mContext!!)
        ordersNumberAdapter = OrderNumberAdapter(orders, mContext!!, this)
        binding.rvCompensationOrderNumbers.layoutManager = layoutManager
        binding.rvCompensationOrderNumbers.setHasFixedSize(true)
        binding.rvCompensationOrderNumbers.adapter = ordersNumberAdapter
        getOrders(viewModel)
    }

    private fun getOrders(viewModel: AddCompensationViewModel) {
        viewModel.getMyOrdersToday()
        viewModel.ordersLiveData.observe(ownerFragment!!.viewLifecycleOwner) {
            orders.addAll(it!!)
            ordersNumberAdapter!!.notifyDataSetChanged()
        }
    }


    override fun onItemClick(pos: Int) {
        val orderItem = orders[pos]
        mListener!!.onSelectOrderNumber(orderItem)
        dialog!!.dismiss()
    }


}


