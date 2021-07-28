package com.mnasat.nashmi.courier.presentation.wallet.chargewallet

import android.content.Context
import android.content.Intent
import base.shgardi.basestructure.wallet.charge_wallet.AbstractChargeWalletActivity
import com.mnasat.nashmi.courier.R

class CourierChargeWalletActivity : AbstractChargeWalletActivity() {

    override val schema: String
        get() = getString(R.string.courierSchemaCallback)


    companion object{


        fun startChargeWallet(context: Context?){

            context?.startActivity(Intent(context , CourierChargeWalletActivity::class.java))

        }
    }

}