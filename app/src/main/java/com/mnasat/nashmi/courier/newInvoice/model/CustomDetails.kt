package com.mnasat.nashmi.courier.newInvoice.model

data class CustomDetails(private val shgardiDebt: String? = "",
                         private val formCustomer: String? = "",
                         private val toStore: String? = "", private val deliveryFee: String? = "")