package com.mnasat.nashmi.courier.presentation.side_menu.donation

import base.shgardi.basestructure.presentation.base_donation.BaseDonationFragment


class DonationBarFragment : BaseDonationFragment<DonationActivity>(){

    override fun getDonationClassName(): Class<DonationActivity> {
        return DonationActivity::class.java
    }



}

