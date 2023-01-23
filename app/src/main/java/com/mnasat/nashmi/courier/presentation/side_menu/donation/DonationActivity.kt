package com.mnasat.nashmi.courier.presentation.side_menu.donation

import android.content.Intent
import android.util.Log
import androidx.activity.result.ActivityResultLauncher
import com.mnasat.nashmi.courier.R
import com.shgardi.basecore.data.UserType
import com.shgardi.chargewallet.presentation.ChargeWalletActivity
import dagger.hilt.android.AndroidEntryPoint
import shgardi.finance.donation.presentation.donate.AbstractDonationActivity

@AndroidEntryPoint
class DonationActivity : AbstractDonationActivity() {


    override val schema: String
        get() = getString(R.string.courierDonationSchemaCallback)

    override fun navigateToChargeWallet(chargeWalletResult: ActivityResultLauncher<Intent>?) {
        Log.e("navigateToChargeWallet", "navigateToChargeWallet: ")
        val intent = Intent(this, ChargeWalletActivity::class.java)
        intent.putExtra("USERTYPE", UserType.DRIVER.typeId)
        startActivity(intent)
//        ChargeWalletActivity.startActivityForResult(
//            this,
//            chargeWalletResult,
//            UserType.DRIVER.typeId
//        )
    }

}
