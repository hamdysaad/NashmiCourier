package com.mnasat.nashmi.courier.ui.fragment.chatJava;

import android.content.Context;
import android.support.annotation.NonNull;
import android.support.v7.widget.RecyclerView;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import com.mnasat.nashmi.courier.R;

import java.util.ArrayList;

public class ChatSheetFragmentAdapter extends RecyclerView.Adapter<ChatSheetFragmentAdapter.MyViewHolder>{

    public interface ButtonCallbacks {
        void onItemClick(int position);
    }

    private ArrayList<String> arrayList;
    private Context context;
    private final ButtonCallbacks callbacks;

    protected ChatSheetFragmentAdapter(ArrayList<String> arrayList, Context context, ButtonCallbacks callbacks) {
        this.arrayList = arrayList;
        this.context = context;
        this.callbacks = callbacks;

    }
    @NonNull
    @Override
    public MyViewHolder onCreateViewHolder(@NonNull ViewGroup viewGroup, int i) {
        View view = LayoutInflater.from(viewGroup.getContext()).inflate(
                R.layout.chat_sheet_item, viewGroup, false);

        return new ChatSheetFragmentAdapter.MyViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull MyViewHolder myViewHolder, final int position) {
        myViewHolder.tvAction.setText(arrayList.get(position));
        myViewHolder.tvAction.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                callbacks.onItemClick(position);
            }
        });

        if (position==arrayList.size()-1){
            myViewHolder.line.setVisibility(View.GONE);
        }
    }

    @Override
    public int getItemCount() {
        return arrayList.size();
    }

    public class MyViewHolder extends RecyclerView.ViewHolder{

        TextView tvAction;
        View line;


        public MyViewHolder(@NonNull View itemView) {
            super(itemView);
            tvAction = itemView.findViewById(R.id.tvAction);
            line = itemView.findViewById(R.id.line);
        }
    }
}
