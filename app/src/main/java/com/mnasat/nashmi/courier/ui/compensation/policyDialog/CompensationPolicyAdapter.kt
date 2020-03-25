package com.mnasat.nashmi.courier.ui.compensation.policyDialog

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.ui.compensation.bean.OrderItem
import com.mnasat.nashmi.courier.ui.compensation.bean.Policy
import kotlinx.android.synthetic.main.item_compensation_order_number.view.*
import kotlinx.android.synthetic.main.item_compensation_policy.view.*
import java.util.ArrayList

class CompensationPolicyAdapter(private var policies: ArrayList<Policy>)
    : androidx.recyclerview.widget.RecyclerView.Adapter<CompensationPolicyAdapter.ViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val v = LayoutInflater.from(parent.context)
                .inflate(R.layout.item_compensation_policy, parent, false)
        return ViewHolder(v)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {

        val order = policies[position]
        holder.tvPolicyString.text = order.policy

    }


    override fun getItemCount(): Int {
        return policies.size
    }

    inner class ViewHolder(itemView: View) : androidx.recyclerview.widget.RecyclerView.ViewHolder(itemView) {
        var tvPolicyString: TextView = itemView.tvCompensationPolicyItem


    }

}
