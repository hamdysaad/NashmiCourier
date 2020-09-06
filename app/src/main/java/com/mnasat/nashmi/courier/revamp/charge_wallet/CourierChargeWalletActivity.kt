package com.mnasat.nashmi.courier.revamp.charge_wallet

import android.content.Context
import android.content.Intent
import base.shgardi.basestructure.wallet.charge_wallet.ChargeWalletActivity
import com.mnasat.nashmi.courier.R

class CourierChargeWalletActivity : ChargeWalletActivity() {

    override val schema: String
        get() = getString(R.string.courierSchemaCallback)


    companion object{


        fun startChargeWallet(context: Context?){

            context?.startActivity(Intent(context , CourierChargeWalletActivity::class.java))

        }
    }

}