package com.mnasat.nashmi.courier.adapters;

import android.content.Context;
import android.support.annotation.NonNull;

import com.mnasat.nashmi.courier.model.CancellationReasonsModel;

import java.util.List;

public class CancellationReasonsAdapter extends RadioAdapter<CancellationReasonsModel> {
    public CancellationReasonsAdapter(Context context, List<CancellationReasonsModel> reasons,OnRadiobuttonItemClick mListener) {
        super(context, reasons,mListener);
    }

    @Override
    public void onBindViewHolder(@NonNull RadioAdapter.ViewHolder viewHolder, int position) {
        super.onBindViewHolder(viewHolder, position);
        viewHolder.mText.setText(mItems.get(position).getReason());
    }
}
