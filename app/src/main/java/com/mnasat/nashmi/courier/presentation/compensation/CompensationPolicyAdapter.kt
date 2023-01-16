package com.mnasat.nashmi.courier.presentation.compensation

import android.view.LayoutInflater
import android.view.ViewGroup
import android.widget.TextView
import com.mnasat.nashmi.courier.databinding.ItemCompensationPolicyBinding
import com.mnasat.nashmi.courier.presentation.models.Policy

class CompensationPolicyAdapter(private var policies: ArrayList<Policy>) :
    androidx.recyclerview.widget.RecyclerView.Adapter<CompensationPolicyAdapter.ViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        return ViewHolder(
            ItemCompensationPolicyBinding.inflate(
                LayoutInflater.from(parent.context), parent, false
            )
        )
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {

        val order = policies[position]
        holder.tvPolicyString.text = order.policy

    }


    override fun getItemCount(): Int {
        return policies.size
    }

    inner class ViewHolder(itemView: ItemCompensationPolicyBinding) :
        androidx.recyclerview.widget.RecyclerView.ViewHolder(itemView.root) {
        var tvPolicyString: TextView = itemView.tvCompensationPolicyItem


    }

}
