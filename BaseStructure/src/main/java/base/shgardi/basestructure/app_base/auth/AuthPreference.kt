package base.shgardi.basestructure.app_base.auth

import android.content.Context
import androidx.lifecycle.MutableLiveData
import base.shgardi.basestructure.base.BasePreferenceStorage
import com.google.gson.Gson
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AuthPreference @Inject constructor(
    @ApplicationContext context: Context
) : BasePreferenceStorage(context) {

    private val authDataLD = MutableLiveData<AuthData>()

    private val AUTH_DATA: String = "auth_data"
    private val AUTH_STEP_PREF: String = "auth_step_pref"
    private val AUTH_STEP_TYPE_PREF: String = "auth_step_type_pref"

    fun saveAuthData(authData: AuthData) {
        putString(AUTH_DATA, authData.toString())
        authDataLD.postValue(authData)
    }

    fun getAuthDataLD(): MutableLiveData<AuthData> {
        return authDataLD
    }


    fun getAuthData(): AuthData {

        return try {
            val authData = getString(AUTH_DATA, null)
            Gson().fromJson(authData, AuthData::class.java)
        } catch (ex: Exception) {
//            ex.printStackTrace()
            AuthData()
        }
    }

    fun resetAuthData() {
        putString(AUTH_DATA, null)
        authDataLD.postValue(getAuthData())
    }

    fun isLoggedIn() = getAuthData().isLoggedIn

}