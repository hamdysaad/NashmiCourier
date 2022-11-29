package com.mnasat.nashmi.courier.data

import base.shgardi.basestructure.app_base.auth.Auth
import base.shgardi.basestructure.app_base.auth.ShgardiAuthenticate
import base.shgardi.basestructure.domain.usecaes.authentication.RefreshTokenUseCase
import com.shgardi.basecore.App
import com.shgardi.network.*
import kotlinx.coroutines.*
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response


abstract class BasicNetworkBoundResource<ResultType, ResponseType>() {

    var itemsData: ResultType? = null

    val refreshTokenUseCase = RefreshTokenUseCase.getInstance()

    val authenticate: ShgardiAuthenticate? = Auth.getInstance()


    init {
        recreateCall()
    }

    fun recreateCall() {

        CoroutineScope(Dispatchers.IO).launch(Dispatchers.IO) {
            onResource(NetworkResource.loading(null))
            while (refreshTokenUseCase?.isRefreshingToken() == true) delay(200L)
            val dataFromDB = loadFromDb()
            onResource(NetworkResource.loading(dataFromDB))
            if (shouldFetch(dataFromDB)) {
                fetchFromNetwork(dataFromDB)
            } else {
                onResource(NetworkResource.success(dataFromDB))
            }
        }

    }


    private fun fetchFromNetwork(data: ResultType?) {

        createCall().enqueue(object : Callback<ResponseType> {
            override fun onFailure(call: Call<ResponseType>, t: Throwable) {
                onFetchFailed()
                onResource(NetworkResource.error(NetworkErrorHandler.getHttpExceptionError(t)))
            }

            override fun onResponse(call: Call<ResponseType>, response: Response<ResponseType>) {
                if (response.isSuccessful) {
                    val body = response.body()
                    if (body is BaseResponseModel && body.getError() != null) {
                        onFetchFailed()
                        onResource(NetworkResource.error(body.getError()))

                    } else if (body == null || (body is BaseResponseModel && body.isEmpty() == true)) {
                        onResource(NetworkResource.empty())
                    } else {
                        saveCallResult(processResponse(response))
                        onResource(NetworkResource.success(loadFromDb() ?: itemsData))
                    }
                } else if (response.code() == 401 && authenticate?.isLoggedIn() == true) {
                    //TODO (wil be refactoring)
                    CoroutineScope(Dispatchers.IO).launch {
                        val result = refreshTokenUseCase?.invoke()
                        if (result?.status == Status.SUCCESS && result.data != null)
                            fetchFromNetwork(data)
                        else {
                            onResource(NetworkResource.error(null))
                            logout()
                        }
                    }

                } else {
                    val errorBody = response.errorBody()?.string()

                    val errorFromBody = NetworkErrorHandler.getErrorFromBody(errorBody)

                    val errorMsg = if (errorBody == null) response.message() else errorFromBody

                    onResource(NetworkResource.error(errorMsg))
                }
            }


        })
    }

    private fun logout() {
        App.appInstance?.getLogoutCallback()?.onLogout()
    }

    abstract fun onResource(resource: NetworkResource<ResultType>)


    protected open fun onFetchFailed() {}

    abstract fun saveCallResult(item: ResponseType?)

    abstract fun getResult(): ResultType?

    protected fun processResponse(response: Response<ResponseType>) = response.body()

    abstract fun createCall(): Call<ResponseType>


    protected open fun shouldFetch(data: ResultType?): Boolean = true

    protected open fun loadFromDb(): ResultType? = null

}