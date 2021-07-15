package com.mnasat.nashmi.courier.presentation.complainorder

import android.content.Context
import com.mnasat.nashmi.courier.domain.models.responses.ComplainReasonsResponse

class ComplainReasonsAdapter(context: Context, reasons: List<ComplainReasonsResponse>, mListener: OnRadiobuttonItemClick) : RadioAdapter<ComplainReasonsResponse>(context, reasons, mListener) {

    override fun onBindViewHolder(viewHolder: ViewHolder, position: Int) {
        super.onBindViewHolder(viewHolder, position)
        viewHolder.mText.text = mItems[position].name
    }
}
