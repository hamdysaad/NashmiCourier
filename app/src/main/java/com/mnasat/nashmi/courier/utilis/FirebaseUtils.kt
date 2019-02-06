package com.mnasat.nashmi.courier.utilis

import com.google.firebase.auth.FirebaseAuth

fun getUserPhoneNumber(): String {
    return FirebaseAuth.getInstance().currentUser!!.getPhoneNumber()!!
}