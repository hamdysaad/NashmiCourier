package com.mnasat.nashmi.courier.presentation.reward

import android.app.Dialog
import android.content.Context
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.view.Gravity
import android.view.LayoutInflater
import android.view.ViewGroup
import android.view.Window
import base.coreresource.BaseStyles
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.databinding.DialogRewardFoundBinding
import com.mnasat.nashmi.courier.presentation.models.rewards.CourierRewardItemUiState

object RewardFoundDialog {

    var dialog: Dialog? = null

    fun showDialog(context: Context, rewardItem: CourierRewardItemUiState?) {

        try {
            if (dialog == null) {

                val binding = DialogRewardFoundBinding.inflate(
                    LayoutInflater.from(context), null, false
                )

                dialog = Dialog(context)
                dialog?.requestWindowFeature(Window.FEATURE_NO_TITLE)
                dialog?.setContentView(binding.root)
                dialog?.setCancelable(false)

                binding.btnConfirm.setOnClickListener {
                    rewardItem?.showAchievedRewardPopup = false
                    dialog?.dismiss()
                }

                binding.tvTitle.text = String.format(
                    context.getString(R.string.order_reward_message_title),
                    rewardItem?.driverRewardSegments?.last()?.orderCount,
                    rewardItem?.validPeriod,
                    rewardItem?.amount
                )
                val window = dialog?.window
                window?.setLayout(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT
                )
                window?.setGravity(Gravity.CENTER)
                window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
                window?.setWindowAnimations(BaseStyles.DialogAnimationSlideUp)
            }

            if (dialog?.isShowing == false) dialog?.show()

        } catch (ex: Exception) {
            ex.printStackTrace()
        }


    }
}



