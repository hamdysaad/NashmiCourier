package com.mnasat.nashmi.courier.presentation.faq

import android.view.View
import android.widget.ImageView
import android.widget.TextView
import com.mnasat.nashmi.courier.R
import com.thoughtbot.expandablerecyclerview.models.ExpandableGroup
import com.thoughtbot.expandablerecyclerview.viewholders.GroupViewHolder

class FaqGroupViewHolder(itemView: View) : GroupViewHolder(itemView) {
    var title: TextView = itemView.findViewById(R.id.tv_title)
    var arrow: ImageView = itemView.findViewById<View>(R.id.iv_arrow) as ImageView
    fun setTitle(group: ExpandableGroup<*>) {
        title.text = group.title
    }

    override fun expand() {
        super.expand()
        animateExpand()
    }

    override fun collapse() {
        super.collapse()
        animateCollapse()
    }

    private fun animateExpand() {
        arrow.animate().rotation(180f).start()
    }

    private fun animateCollapse() {
        arrow.animate().rotation(360f).start()
    }

}