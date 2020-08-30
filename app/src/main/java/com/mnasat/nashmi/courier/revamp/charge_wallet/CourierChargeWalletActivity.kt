package com.mnasat.nashmi.courier.revamp.charge_wallet

import base.shgardi.basestructure.wallet.charge_wallet.ChargeWalletActivity
import com.mnasat.nashmi.courier.R

class CourierChargeWalletActivity : ChargeWalletActivity() {

    override val schema: String
        get() = getString(R.string.courierSchemaCallback)

}