package com.mnasat.nashmi.courier.presentation.side_menu.donation

import android.content.Intent
import androidx.activity.result.ActivityResultLauncher
import base.shgardi.basestructure.presentation.base_donation.donate.AbstractDonationActivity
import base.shgardi.basestructure.wallet.charge_wallet.ChargeWalletActivity
import com.mnasat.nashmi.courier.R
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class DonationActivity : AbstractDonationActivity() {


    override val schema: String
        get() = getString(R.string.courierDonationSchemaCallback)

    override fun navigateToChargeWallet(chargeWalletResult: ActivityResultLauncher<Intent>?) {
        ChargeWalletActivity.startActivityForResult(this, chargeWalletResult)
    }

}
