package com.mnasat.nashmi.courier.revamp.base_integration.auth

import android.app.Activity
import android.content.Context
import com.google.android.gms.auth.api.signin.GoogleSignIn
import com.google.android.gms.auth.api.signin.GoogleSignInOptions
import com.mnasat.nashmi.courier.revamp.base_integration.auth.AuthData
import com.mnasat.nashmi.courier.revamp.base_integration.auth.AuthPreference


class Auth(val context: Context?) {


    fun isAuth(): Boolean {

        context ?: return false

        return AuthPreference(context).getAuthData()?.accessToken != null
    }




    fun getAuthData(): AuthData? {
        context ?: return null
        return AuthPreference(context).getAuthData()
    }

    fun logout(activity: Activity?) {
        activity ?: return

        //Logout from Google
        val gso = GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
            .requestEmail()
            .build()
        GoogleSignIn.getClient(activity, gso).signOut()

        AuthPreference(activity).resetAuthData()
//        AuthActivity.openLogin(activity)
        activity.finish()

    }


}