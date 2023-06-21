package com.mnasat.nashmi.courier.presentation.side_menu.donation

import android.content.Intent
import androidx.activity.result.ActivityResultLauncher
import com.mnasat.nashmi.courier.R
import com.shgardi.basecore.data.UserType
import com.shgardi.chargewallet.presentation.ChargeWalletActivity
import dagger.hilt.android.AndroidEntryPoint
import shgardi.finance.donation.presentation.donate.AbstractDonationActivity

@AndroidEntryPoint
class DonationActivity : AbstractDonationActivity() {


    override fun navigateToChargeWallet(chargeWalletResult: ActivityResultLauncher<Intent>?) {
        ChargeWalletActivity.startActivityForResult(
            this,
            chargeWalletResult,
            UserType.DRIVER.typeId
        )
    }

    override fun onDonationFinished() {
        //ignore
    }

    override fun onDonationFinished() {
        //ignore
    }

}
