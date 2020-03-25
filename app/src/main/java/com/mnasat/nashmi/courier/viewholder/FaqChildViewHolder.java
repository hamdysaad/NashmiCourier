package com.mnasat.nashmi.courier.viewholder;

import android.view.View;
import android.widget.TextView;


import com.mnasat.nashmi.courier.R;
import com.thoughtbot.expandablerecyclerview.viewholders.ChildViewHolder;

public class FaqChildViewHolder extends ChildViewHolder {

    public TextView contactChild;
    public FaqChildViewHolder(View itemView) {
        super(itemView);
        contactChild=itemView.findViewById(R.id.tv_contract_child);

    }

    public void setChildName(String name) {
        contactChild.setText(name);
    }

}
