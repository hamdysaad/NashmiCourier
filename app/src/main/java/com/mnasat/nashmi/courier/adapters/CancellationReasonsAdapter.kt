package com.mnasat.nashmi.courier.adapters

import android.content.Context
import com.mnasat.nashmi.courier.model.cancellation_reason.CancellationReasonsModel

class CancellationReasonsAdapter(context: Context, reasons: List<CancellationReasonsModel>, mListener: OnRadiobuttonItemClick) : RadioAdapter<CancellationReasonsModel>(context, reasons, mListener) {

    override fun onBindViewHolder(viewHolder: ViewHolder, position: Int) {
        super.onBindViewHolder(viewHolder, position)
        viewHolder.mText.text = mItems[position].reason
    }
}
