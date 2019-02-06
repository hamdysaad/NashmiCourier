package com.mnasat.nashmi.courier.ui.activity.chat;

import android.support.v7.widget.RecyclerView;
import android.view.View;
import android.widget.TextView;


import com.mnasat.nashmi.courier.R;

import de.hdodenhof.circleimageview.CircleImageView;


class ItemMessageFriendHolder extends RecyclerView.ViewHolder {
    public TextView txtContent;
    public CircleImageView avata;

    public ItemMessageFriendHolder(View itemView) {
        super(itemView);
        txtContent = (TextView) itemView.findViewById(R.id.textContentFriend);
        avata = (CircleImageView) itemView.findViewById(R.id.imageView3);
    }
}
