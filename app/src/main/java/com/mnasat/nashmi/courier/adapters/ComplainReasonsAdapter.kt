package com.mnasat.nashmi.courier.adapters

import android.content.Context
import com.mnasat.nashmi.courier.model.cancellation_reason.CancellationReasonsModel
import com.mnasat.nashmi.courier.model.complain_reasons.Response

class ComplainReasonsAdapter(context: Context, reasons: List<Response>, mListener: OnRadiobuttonItemClick) : RadioAdapter<Response>(context, reasons, mListener) {

    override fun onBindViewHolder(viewHolder: ViewHolder, position: Int) {
        super.onBindViewHolder(viewHolder, position)
        viewHolder.mText.text = mItems[position].name
    }
}
