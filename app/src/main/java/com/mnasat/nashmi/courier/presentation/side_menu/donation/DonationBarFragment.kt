package com.mnasat.nashmi.courier.presentation.side_menu.donation

import base.shgardi.basestructure.presentation.base_donation.BaseDonationFragment
import dagger.hilt.android.AndroidEntryPoint


@AndroidEntryPoint
class DonationBarFragment : BaseDonationFragment<DonationActivity>(){

    override fun getDonationClassName(): Class<DonationActivity> {
        return DonationActivity::class.java
    }



}

