package base.shgardi.basestructure.presentation.finance.moneytransfer.ui_state

import android.content.Context
import android.view.View
import base.shgardi.basestructure.R
import base.shgardi.basestructure.data.service.response.WalletTransferRequest
import base.shgardi.basestructure.data_layer.Status
import base.shgardi.basestructure.presentation.BaseUiState

class TransferStatusUiState(val walletTransferRequest: WalletTransferRequest) : BaseUiState() {

    fun statusIcon(): Int =
            if (walletTransferRequest.status == Status.SUCCESS)
                R.drawable.icon_awesome_check_circle
            else
                R.drawable.ic_fail

    fun titleText(context: Context): String =
            if (walletTransferRequest.status == Status.SUCCESS)
                context.getString(R.string.congratulation)
            else
                context.getString(R.string.transfer_faild)

    fun bodyText(context: Context): String =
            if (walletTransferRequest.status == Status.SUCCESS)
                context.getString(R.string.money_transfer_success)
            else
                context.getString(R.string.transfer_faild_msg)

    fun titleColor(): Int =
            if (walletTransferRequest.status == Status.SUCCESS)
                R.color.success_green
            else
                R.color.red

    fun statusVisibility(): Int =
            if (walletTransferRequest.status == Status.SUCCESS)
                View.VISIBLE
            else
                View.GONE

    fun buttonText(context: Context): String =
            if (walletTransferRequest.status == Status.SUCCESS)
                context.getString(R.string.done)
            else
                context.getString(R.string.try_again)

    fun transferNumber(context: Context): String =
            context.getString(R.string.transfer_to_nmber).plus(": ").plus(walletTransferRequest.phoneNumber)

    fun transferAmount(context: Context): String =
            context.getString(R.string.transfer_amount).plus(": ").plus(walletTransferRequest.amount).plus(" ").plus(context.getString(R.string.sar))

}