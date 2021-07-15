package com.mnasat.nashmi.courier.presentation.faq

import android.view.LayoutInflater
import android.view.ViewGroup
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.domain.models.responses.Question
import com.mnasat.nashmi.courier.domain.models.responses.FaqResponse
import com.thoughtbot.expandablerecyclerview.ExpandableRecyclerViewAdapter
import com.thoughtbot.expandablerecyclerview.models.ExpandableGroup

class FaqExpandableAdapter(groups: List<FaqResponse?>?) :
    ExpandableRecyclerViewAdapter<FaqGroupViewHolder, FaqChildViewHolder>(groups) {
    override fun onCreateGroupViewHolder(parent: ViewGroup, viewType: Int): FaqGroupViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.faq_parent, parent, false)
        return FaqGroupViewHolder(view)
    }

    override fun onCreateChildViewHolder(parent: ViewGroup, viewType: Int): FaqChildViewHolder {
        val view =
            LayoutInflater.from(parent.context).inflate(R.layout.faq_child_item, parent, false)
        return FaqChildViewHolder(view)
    }

    override fun onBindChildViewHolder(
        holder: FaqChildViewHolder,
        flatPosition: Int,
        group: ExpandableGroup<*>,
        childIndex: Int
    ) {
        val question = group.items[childIndex] as Question
        holder.setChildName(question.answers?.get(0))
    }

    override fun onBindGroupViewHolder(
        holder: FaqGroupViewHolder,
        flatPosition: Int,
        group: ExpandableGroup<*>?
    ) {
        group?.let { holder.setTitle(it) }
    }
}