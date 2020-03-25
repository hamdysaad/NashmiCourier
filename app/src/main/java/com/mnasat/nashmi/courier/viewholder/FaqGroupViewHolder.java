package com.mnasat.nashmi.courier.viewholder;

import android.view.View;
import android.view.animation.RotateAnimation;
import android.widget.ImageView;
import android.widget.TextView;


import com.mnasat.nashmi.courier.R;
import com.thoughtbot.expandablerecyclerview.models.ExpandableGroup;
import com.thoughtbot.expandablerecyclerview.viewholders.GroupViewHolder;

import static android.view.animation.Animation.RELATIVE_TO_SELF;

public class FaqGroupViewHolder extends GroupViewHolder {

    public TextView title;
    public ImageView arrow;

    public FaqGroupViewHolder(View itemView) {
        super(itemView);
        title=itemView.findViewById(R.id.tv_title);
        arrow = (ImageView) itemView.findViewById(R.id.iv_arrow);
    }


    public void setTitle(ExpandableGroup group){
        title.setText(group.getTitle());
    }


    @Override
    public void expand() {
        super.expand();
        animateExpand();

    }

    @Override
    public void collapse() {
        super.collapse();
        animateCollapse();
    }

    private void animateExpand() {
       /* RotateAnimation rotate =
                new RotateAnimation(360, 180, RELATIVE_TO_SELF, 0.5f, RELATIVE_TO_SELF, 0.5f);
        rotate.setDuration(300);
        rotate.setFillAfter(true);
        arrow.setAnimation(rotate);*/

        arrow.animate().rotation(180f).start();

    }

    private void animateCollapse() {
        /*RotateAnimation rotate =
                new RotateAnimation(180, 360, RELATIVE_TO_SELF, 0.5f, RELATIVE_TO_SELF, 0.5f);
        rotate.setDuration(300);
        rotate.setFillAfter(true);
        arrow.setAnimation(rotate);*/

        arrow.animate().rotation(360f).start();
    }

}
