package com.mnasat.nashmi.courier.presentation.models


data class Case(var condition: Boolean = false, var value: Any? = null, var callback: (() -> Unit)? = null)

