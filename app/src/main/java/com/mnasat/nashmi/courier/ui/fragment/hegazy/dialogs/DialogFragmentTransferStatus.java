package com.mnasat.nashmi.courier.ui.fragment.hegazy.dialogs;

import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.widget.AppCompatImageView;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.DialogFragment;

import com.mnasat.nashmi.courier.R;
import com.mnasat.nashmi.courier.utilis.ConstantsKt;

import java.util.Objects;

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

    @Override
    public void onResume() {
        super.onResume();

        //custom w and h
        int width = getResources().getDimensionPixelSize(R.dimen.popup_width);
        int height = getResources().getDimensionPixelSize(R.dimen.popup_height);
        Objects.requireNonNull(Objects.requireNonNull(getDialog()).getWindow()).setLayout(width, height);


    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_transfer_done,
                container, false);
        ButterKnife.bind(DialogFragmentTransferStatus.this, view);

        //cant-make-the-custom-dialogfragment-transparent-over-the-fragment
        getDialog().getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
        Objects.requireNonNull(getDialog().getWindow()).setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));

        setCancelable(false);

        return view;
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        if (getArguments() != null) {
            if (getArguments().containsKey(ConstantsKt.TRANSFER_STATUS)) {
                String transferStatus = getArguments().getString(ConstantsKt.TRANSFER_STATUS);
                if (transferStatus != null) {
                    switch (transferStatus) {
                        case ConstantsKt.TRANSFER_DONE:
                            ivTransferStatus.setImageResource(R.drawable.icon_awesome_check_circle);
                            tvDoneSend.setText(getString(R.string.transfer_done));
                            tvApplicableAmount.setText(getString(R.string.transfer_applicable_amount));
                            break;
                        case ConstantsKt.TRANSFER_FAILED:
                            ivTransferStatus.setImageResource(R.drawable.icon_material_error_outline);
                            tvDoneSend.setText(getString(R.string.transfer_sorry));
                            tvDoneSend.setTextColor(ContextCompat.getColor(getActivity(), R.color.coral_red));
                            tvApplicableAmount.setText(getString(R.string.transfer_try_again));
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


    @Override
    public void setCancelable(boolean cancelable) {
        super.setCancelable(cancelable);
    }
}
