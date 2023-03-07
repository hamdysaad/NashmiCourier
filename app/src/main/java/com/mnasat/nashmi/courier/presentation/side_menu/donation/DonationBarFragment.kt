package com.mnasat.nashmi.courier.presentation.side_menu.donation

import dagger.hilt.android.AndroidEntryPoint
import shgardi.finance.donation.presentation.BaseDonationFragment


@AndroidEntryPoint
class DonationBarFragment : BaseDonationFragment<DonationActivity>(){

    override fun getDonationClassName(): Class<DonationActivity> {
        return DonationActivity::class.java
    }

    override fun openLogInDialog() {
        //TODO("Not yet implemented")
    }
}

