package com.mnasat.nashmi.courier.ui.fragment.hegazy.dialogs;

import android.content.Context;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.widget.AppCompatImageView;
import androidx.fragment.app.DialogFragment;

import com.mnasat.nashmi.courier.R;
import com.mnasat.nashmi.courier.ui.fragment.hegazy.Constants;
import com.mnasat.nashmi.courier.utilis.ConstantsKt;

import butterknife.BindView;
import butterknife.ButterKnife;
import butterknife.OnClick;

public class DialogFragmentTransferStatus extends DialogFragment {


    private static final String TAG = "DialogFragmentTransferS";
    @BindView(R.id.tvApplicableAmount)
    TextView tvApplicableAmount;
    @BindView(R.id.tvDoneSend)
    TextView tvDoneSend;
    @BindView(R.id.ivTransferStatus)
    AppCompatImageView ivTransferStatus;


    public static DialogFragmentTransferStatus newInstance() {

        Bundle args = new Bundle();
        DialogFragmentTransferStatus fragment = new DialogFragmentTransferStatus();
        fragment.setArguments(args);
        return fragment;
    }

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_transfer_done,
                container, false);
        ButterKnife.bind(DialogFragmentTransferStatus.this, view);
        return view;
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        if (getArguments() != null) {
            if (getArguments().containsKey(Constants.TRANSFER_STATUS)) {
                String transferStatus = getArguments().getString(Constants.TRANSFER_STATUS);
                if (transferStatus != null) {
                    switch (transferStatus) {
                        case Constants.TRANSFER_DONE:

                            break;
                        case Constants.TRANSFER_FAILED:

                            break;
                        default:
                            break;

                    }
                }
            }
        }
    }

    @OnClick(R.id.btnAgree)
    public void btnAgreeClicked(View v) {
        dismiss();
    }


}
