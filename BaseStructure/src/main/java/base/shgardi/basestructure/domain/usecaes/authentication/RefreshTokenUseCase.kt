package base.shgardi.basestructure.domain.usecaes.authentication

import base.shgardi.basestructure.App
import base.shgardi.basestructure.app_base.RefreshTokenModel
import base.shgardi.basestructure.app_base.auth.Auth
import base.shgardi.basestructure.app_base.auth.AuthData
import base.shgardi.basestructure.app_base.auth.AuthPreference
import base.shgardi.basestructure.app_base.auth.ShgardiAuthenticate
import base.shgardi.basestructure.app_base.data.identity.IdentityApiConfig
import base.shgardi.basestructure.base.authentication.ProfilePref
import base.shgardi.basestructure.data.identity.datasources.user.UserDataSourceImpl
import base.shgardi.basestructure.data.identity.datasources.verification.VerificationDataSourceImpl
import base.shgardi.basestructure.data.identity.repositories.AuthenticationRepository
import base.shgardi.basestructure.data.identity.repositories.AuthenticationRepositoryImpl
import base.shgardi.basestructure.data_layer.ApiServiceFactory
import base.shgardi.basestructure.data_layer.Resource
import base.shgardi.basestructure.data_layer.Status
import kotlinx.coroutines.*
import timber.log.Timber
import java.util.*

class RefreshTokenUseCase(
    private val authenticationRepository: AuthenticationRepository,
    private val shgardiAuthenticate: ShgardiAuthenticate,
    private val app: App
) {
    private val diff: Long = 3 * 1000L
    private var lastTimeRefreshed: Long? = null
    private var refreshingJob: Job? = null
    private var refreshing: Boolean = false

    operator fun invoke(): Resource<AuthData?> = synchronized(this) {
        return@synchronized runBlocking {
            Timber.e("invoke")
            if (!mustRefresh()) {
                return@runBlocking Resource.success(shgardiAuthenticate.getAuthData())
            }

            Timber.e("isRefreshingToken ${isRefreshingToken()}")
            if (isRefreshingToken()) {
                while (isRefreshingToken()) {
                    delay(1000L)
                    Timber.e("isRefreshingToken ${isRefreshingToken()}")
                }
                Timber.e("isRefreshingToken ${isRefreshingToken()} done")
                setRefreshing(false)
                return@runBlocking if (shgardiAuthenticate.getAccessToken().isNullOrEmpty().not())
                    Resource.success(shgardiAuthenticate.getAuthData())
                else
                    Resource.error(null)
            }

            setRefreshing(true)
            Timber.e("call refreshToken")

            val result = authenticationRepository.refreshToken(
                RefreshTokenModel(
                    shgardiAuthenticate.getAccessToken() ?: "",
                    shgardiAuthenticate.getRefreshToken() ?: ""
                )
            )
            setRefreshing(false)
            if (result.status == Status.SUCCESS && result.data == null) {
                app.getLogoutCallback().onLogout()
            } else
                lastTimeRefreshed = Date().time
            return@runBlocking result
        }
    }


    private fun mustRefresh(): Boolean {
        val currentTime = Date().time
        val timeDiff = currentTime - (lastTimeRefreshed ?: 0L)
        Timber.e("currentTime = $currentTime , lastTimeRefreshed = $lastTimeRefreshed")
        Timber.e("timeDiff = $timeDiff , diff = $diff")
        return timeDiff > diff
    }

    private fun setRefreshing(b: Boolean) {
        refreshing = b
        if (b) {
            refreshingJob?.cancel()
            refreshingJob = CoroutineScope(Dispatchers.IO).launch {
                delay(30 * 100L)
                refreshing = false
            }
        }
    }

    fun isRefreshingToken(): Boolean = refreshing

    companion object {

        private var instance: RefreshTokenUseCase? = null

        @Synchronized
        fun getInstance(
            authenticationRepository: AuthenticationRepository,
            shgardiAuthenticate: ShgardiAuthenticate,
            app: App
        ) = instance ?: RefreshTokenUseCase(
            authenticationRepository,
            shgardiAuthenticate,
            app
        ).also {
            instance = it
        }

        @Synchronized
        fun getInstance(): RefreshTokenUseCase? {

            if (instance != null)
                return instance

            val app = App.appInstance
            app ?: return null
            val context = app.applicationContext
            context ?: return null

            val authPreference = AuthPreference(app.applicationContext)
            val authenticate = Auth(app.applicationContext, authPreference)

            val identityApiServices =
                ApiServiceFactory.getService(IdentityApiConfig(app, authenticate))
            val serverDataSource = VerificationDataSourceImpl(identityApiServices)
            val userDataSource = UserDataSourceImpl(identityApiServices)
            val profilePref = ProfilePref(context)

            val authRepo = AuthenticationRepositoryImpl(
                serverDataSource,
                userDataSource,
                app,
                authenticate,
                profilePref,
                Dispatchers.IO
            )

            return getInstance(authRepo, authenticate, app)

        }
    }

}