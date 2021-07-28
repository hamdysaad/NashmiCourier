package com.mnasat.nashmi.courier.data.source.repositries


import android.util.Log
import base.shgardi.basestructure.App_base.auth.Auth
import com.appizona.yehiahd.fastsave.FastSave
import com.mnasat.nashmi.courier.data.remote.ApiManager
import com.mnasat.nashmi.courier.domain.models.responses.BaseResponse
import com.mnasat.nashmi.courier.domain.models.responses.LoginResponse
import com.mnasat.nashmi.courier.presentation.utiles.IS_TOKEN_REFRESHED
import io.reactivex.Observer
import io.reactivex.android.schedulers.AndroidSchedulers
import io.reactivex.disposables.CompositeDisposable
import io.reactivex.disposables.Disposable
import io.reactivex.schedulers.Schedulers
import kotlinx.coroutines.Deferred
import org.koin.core.KoinComponent
import org.koin.core.inject
import retrofit2.Response


class SplashScreenRepository : KoinComponent {

    val auth : Auth by inject()

    private var repository: SplashScreenRepository? = null

    // use singleton design pattern to create single instance of SplashScreenRepository for the app
    val instance: SplashScreenRepository?
        get() {
            if (repository == null) {
                repository = SplashScreenRepository()
            }
            return repository
        }



     fun getDriverActivationStateAsync() : Deferred<BaseResponse<LoginResponse>> {
        return  ApiManager().networkInterface.getDriverActivationStateAsync()
    }

}