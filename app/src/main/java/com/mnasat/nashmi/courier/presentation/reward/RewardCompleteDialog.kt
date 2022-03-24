package com.mnasat.nashmi.courier.presentation.reward

import android.app.Dialog
import android.content.Context
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.util.Log
import android.view.Gravity
import android.view.ViewGroup
import android.view.Window
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.presentation.completeprofile.NationalIdAvailabilityDialog
import com.mnasat.nashmi.courier.presentation.models.rewards.CourierRewardItemUiState
import kotlinx.android.synthetic.main.dialog_reward_complete.*
import timber.log.Timber

object RewardCompleteDialog {

    var dialog: Dialog? = null


    fun showDialog(context: Context, courierRewardItemUiState: CourierRewardItemUiState) {

        try {
            Timber.d("reward Dialog achieved")
            if(dialog == null){
                dialog = Dialog(context)
                dialog?.requestWindowFeature(Window.FEATURE_NO_TITLE)
                dialog?.setContentView(R.layout.dialog_reward_complete)
                dialog?.setCancelable(false)

                dialog?.btnConfirm?.setOnClickListener {
                    courierRewardItemUiState.showAchievedRewardPopup = false
                    dialog?.dismiss()
                }

                val window = dialog?.window
                window?.setLayout(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.WRAP_CONTENT
                )
                window?.setGravity(Gravity.CENTER)
                window?.setWindowAnimations(R.style.DialogAnimationSlideUp)
                dialog?.window!!.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))

            }

            if (dialog?.isShowing == false)
                dialog?.show()

        }catch (ex : Exception){
            ex.printStackTrace()
            Timber.d("reward Dialog exception")

        }



    }
}



