package com.mnasat.nashmi.courier.ui.fragment.hegazy.dialogs;

import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.DialogFragment;

import com.mnasat.nashmi.courier.R;

import java.util.Objects;

import butterknife.ButterKnife;
import butterknife.OnClick;

public class DialogFragmentDeleteAccount extends DialogFragment {


    private static final String TAG = "DialogFragmentDeleteAcc";

    public static DialogFragmentDeleteAccount newInstance() {

        Bundle args = new Bundle();
        DialogFragmentDeleteAccount fragment = new DialogFragmentDeleteAccount();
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
        View view = inflater.inflate(R.layout.fragment_delete_account,
                container, false);
        ButterKnife.bind(DialogFragmentDeleteAccount.this, view);

        //cant-make-the-custom-dialogfragment-transparent-over-the-fragment
        getDialog().getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
        Objects.requireNonNull(getDialog().getWindow()).setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));

        setCancelable(false);



        return view;
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

    }

    @OnClick(R.id.btnAgreeToDelete)
    public void btnAgreeToDelete(View v) {
        dismiss();
    }


    @OnClick(R.id.btnDismissDeletion)
    public void btnDismissDeletion(View v) {
        dismiss();
    }


    @Override
    public void onResume() {
        super.onResume();

        //custom w and h
        int width = getResources().getDimensionPixelSize(R.dimen.popup_width);
        int height = getResources().getDimensionPixelSize(R.dimen.popup_height);
        Objects.requireNonNull(Objects.requireNonNull(getDialog()).getWindow()).setLayout(width, height);


    }
}
