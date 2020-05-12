package com.mnasat.nashmi.courier.ui.fragment.hegazy.dialogs;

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
import com.mnasat.nashmi.courier.ui.fragment.hegazy.Constants;

import butterknife.BindView;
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
        return view;
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

    }

    @OnClick(R.id.btnAgreeToDelete)
    public void btnAgreeToDelete(View v) {


    }


    @OnClick(R.id.btnDismissDeletion)
    public void btnDismissDeletion(View v) {
        dismiss();
    }

}
