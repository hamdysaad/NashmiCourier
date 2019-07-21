package com.mnasat.nashmi.courier.ui.fragment.chatJava;

import android.os.Bundle;
import com.google.android.material.bottomsheet.BottomSheetDialogFragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;


import com.mnasat.nashmi.courier.R;

import java.util.ArrayList;



public class ChatSheetFragment extends BottomSheetDialogFragment {
    RecyclerView rvActions;
    ArrayList<String> actionsList = new ArrayList<>();


    public ChatSheetFragment() {
        // Required empty public constructor
    }


    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        View view = inflater.inflate(R.layout.chat_sheet_fragment, container, false);

        rvActions = view.findViewById(R.id.rvActions);
        rvActions.setLayoutManager(new LinearLayoutManager(getActivity(), LinearLayoutManager.VERTICAL, false));
        rvActions.setHasFixedSize(true);

        actionsList.add(getString(R.string.choose_image));
        actionsList.add(getString(R.string.close_order));
        actionsList.add(getString(R.string.share_location));
        actionsList.add(getString(R.string.change_driver));
        actionsList.add(getString(R.string.create_complain));

        if (getActivity() != null)
            rvActions.setAdapter(new ChatSheetFragmentAdapter(actionsList, getActivity(), new ChatSheetFragmentAdapter.ButtonCallbacks() {
                @Override
                public void onItemClick(int position) {

                }
            }));


        return view;
    }


}
