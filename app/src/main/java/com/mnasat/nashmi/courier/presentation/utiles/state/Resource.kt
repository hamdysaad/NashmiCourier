package com.mnasat.nashmi.courier.presentation.utiles.state


class Resource<out T> constructor(
    val status: ResourceState,
    val data: T? = null,
    val message: String? = null,
    val throwable: Throwable? = null
)