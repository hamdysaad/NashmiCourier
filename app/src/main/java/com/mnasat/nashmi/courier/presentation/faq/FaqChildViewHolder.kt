package com.mnasat.nashmi.courier.presentation.faq

import android.view.View
import android.widget.TextView
import com.mnasat.nashmi.courier.R
import com.thoughtbot.expandablerecyclerview.viewholders.ChildViewHolder

class FaqChildViewHolder(itemView: View) : ChildViewHolder(itemView) {
    var contactChild: TextView = itemView.findViewById(R.id.tv_contract_child)
    fun setChildName(name: String?) {
        contactChild.text = name
    }

}