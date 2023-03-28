package com.mnasat.nashmi.courier.presentation.finance.loyalty.faq.adapter

import android.content.Context
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.content.res.AppCompatResources
import com.mnasat.nashmi.courier.R
import com.thoughtbot.expandablerecyclerview.models.ExpandableGroup
import com.thoughtbot.expandablerecyclerview.viewholders.GroupViewHolder
import com.mnasat.nashmi.courier.domain.finance.loyalty.entity.faq.LoyaltyQuestion

class LoyaltyFaqGroupViewHolder(itemView: View, val context: Context?) : GroupViewHolder(itemView) {

    var title: TextView
    var answer: TextView
    var arrow: ImageView
    var answers: ViewGroup

    fun setTitle(group: ExpandableGroup<*>) {
        title.text = group.title
        answer.text = (group.items[0] as LoyaltyQuestion).answers?.get(0)
    }

    override fun expand() {
        super.expand()
        animateExpand()
        answers.visibility = View.VISIBLE
        itemView.background = AppCompatResources.getDrawable(context!!, R.drawable.fag_selected_child_bg)
    }

    override fun collapse() {
        super.collapse()
        animateCollapse()
        answers.visibility = View.GONE
        itemView.background = AppCompatResources.getDrawable(context!!,R.drawable.fag_parent_bg)
    }

    private fun animateExpand() {
        arrow.animate().rotation(180f).start()
    }

    private fun animateCollapse() {
        arrow.animate().rotation(360f).start()
    }

    init {
        title = itemView.findViewById(R.id.tv_title)
        arrow = itemView.findViewById<View>(R.id.iv_arrow) as ImageView
        answer = itemView.findViewById(R.id.tv_child_data)
        answers = itemView.findViewById(R.id.answers)
    }
}