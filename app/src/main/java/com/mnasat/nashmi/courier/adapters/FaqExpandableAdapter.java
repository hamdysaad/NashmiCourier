package com.mnasat.nashmi.courier.adapters;

import android.content.Context;
import android.support.annotation.NonNull;
import android.support.v7.widget.RecyclerView;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;

import com.mnasat.nashmi.courier.R;
import com.mnasat.nashmi.courier.repo.remote.retrofit.dto.faq.Question;
import com.mnasat.nashmi.courier.repo.remote.retrofit.dto.faq.Response;
import com.mnasat.nashmi.courier.viewholder.FaqChildViewHolder;
import com.mnasat.nashmi.courier.viewholder.FaqGroupViewHolder;
import com.thoughtbot.expandablerecyclerview.ExpandableRecyclerViewAdapter;
import com.thoughtbot.expandablerecyclerview.models.ExpandableGroup;

import java.util.List;

public class FaqExpandableAdapter extends ExpandableRecyclerViewAdapter<FaqGroupViewHolder,FaqChildViewHolder> {

    private int lastPosition = -1;
    private Context mContext;

    public FaqExpandableAdapter(Context mContext , List<Response> groups) {
        super(groups);
        this.mContext=mContext;
    }

    @Override
    public FaqGroupViewHolder onCreateGroupViewHolder(ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.faq_parent, parent, false);
        return new FaqGroupViewHolder(view);
    }

    @Override
    public FaqChildViewHolder onCreateChildViewHolder(ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.faq_child_item, parent, false);
        return new FaqChildViewHolder(view);
    }

    @Override
    public void onBindChildViewHolder(FaqChildViewHolder holder, int flatPosition, ExpandableGroup group, int childIndex) {
        Question question = (Question) group.getItems().get(childIndex);
        holder.setChildName(question.getAnswers().get(0));
    }

    @Override
    public void onBindGroupViewHolder(FaqGroupViewHolder holder, int flatPosition, ExpandableGroup group) {
        holder.setTitle(group);
//        setAnimation(holder.itemView, flatPosition);
    }



   /* private void setAnimation(View viewToAnimate, int position)
    {
        // If the bound view wasn't previously displayed on screen, it's animated
        if (position > lastPosition)
        {
            Animation animation = AnimationUtils.loadAnimation(mContext, android.R.anim.slide_in_left);
            viewToAnimate.startAnimation(animation);
            lastPosition = position;
        }
    }*/


}
