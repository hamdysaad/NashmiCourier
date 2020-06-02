package com.mnasat.nashmi.courier.ui.fragment.wallet

data class ClaimResponse(
        val name: String,
        //todo rename to isAvailable( reponses are available through swagger link)
        val isActivee: Boolean,
        //todo response has no id
        val id: String

)