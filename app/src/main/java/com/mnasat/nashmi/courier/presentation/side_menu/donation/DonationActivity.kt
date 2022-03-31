package com.mnasat.nashmi.courier.presentation.side_menu.donation

import android.content.Intent
import androidx.activity.result.ActivityResultLauncher
import base.shgardi.basestructure.presentation.base_donation.donate.AbstractDonationActivity
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.presentation.wallet.chargewallet.CourierChargeWalletActivity

class DonationActivity : AbstractDonationActivity() {


    override val schema: String
        get() = getString(R.string.courierDonationSchemaCallback)

    override fun navigateToChargeWallet(chargeWalletResult: ActivityResultLauncher<Intent>?) {
        CourierChargeWalletActivity.startActivityForResult(this, chargeWalletResult)
    }

}
