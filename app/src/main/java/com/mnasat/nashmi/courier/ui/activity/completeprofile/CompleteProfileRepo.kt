package com.mnasat.nashmi.courier.ui.activity.completeprofile

import com.appizona.yehiahd.fastsave.FastSave
import com.mnasat.nashmi.courier.ResponseListener
import com.mnasat.nashmi.courier.repo.remote.retrofit.api.ApiManager
import com.mnasat.nashmi.courier.model.regions.RegionResponse
import com.mnasat.nashmi.courier.model.regions.RegionsBaseResponse
import com.mnasat.nashmi.courier.utilis.IS_TOKEN_REFRESHED
import io.reactivex.Observer
import io.reactivex.android.schedulers.AndroidSchedulers
import io.reactivex.disposables.CompositeDisposable
import io.reactivex.disposables.Disposable
import io.reactivex.schedulers.Schedulers
import retrofit2.Response

class CompleteProfileRepo {
    private val disposables = CompositeDisposable()
    private var repository: CompleteProfileRepo? = null


    val instance: CompleteProfileRepo?
        get() {
            if (repository == null) {
                repository = CompleteProfileRepo()
            }
            return repository
        }


    fun getRegions(responseListener: ResponseListener) {
        ApiManager().networkInterface.getRegions()
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(object : Observer<Response<RegionsBaseResponse>> {
                    override fun onComplete() {

                    }

                    override fun onSubscribe(d: Disposable) {
                        disposables.add(d)
                    }

                    override fun onNext(response: Response<RegionsBaseResponse>) {
                        val statusCode = response.code()
                        if (statusCode == 200) {
                            responseListener.onSuccess(response)
                        } else if (statusCode == 400 || statusCode == 401) {
                            if (FastSave.getInstance().getString(IS_TOKEN_REFRESHED, "") == "false") {
                                return
                            } else {
                              //  getRegions(responseListener)
                            }
                        } else {
                            responseListener.onFailure(response)
                        }
                    }

                    override fun onError(e: Throwable) {
                        e.printStackTrace()
                    }
                })
    }


    fun clearDisposables() {
        disposables.dispose()
    }
}