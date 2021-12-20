package com.mnasat.nashmi.courier.presentation.courierprofile

import android.util.Log
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import base.shgardi.basestructure.data_layer.DataLayerError
import base.shgardi.basestructure.data_layer.Resource
import base.shgardi.basestructure.data_layer.remote.deferred.CallDeferedDataLayer
import com.mnasat.nashmi.courier.data.source.repositries.NewPersonalProfileRepo
import com.mnasat.nashmi.courier.domain.models.responses.DriverAreaCityResponse
import com.mnasat.nashmi.courier.domain.models.responses.EditDocumentItem
import com.mnasat.nashmi.courier.domain.models.responses.UpdateDocumentResponse
import com.mnasat.nashmi.courier.domain.models.responses.WaitingCourierDocuments
import com.mnasat.nashmi.courier.domain.usecases.courierprofile.UpdateProfileDocuments
import kotlinx.coroutines.Deferred
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody
import retrofit2.Response

class NewPersonalProfileViewModel(
    var repo: NewPersonalProfileRepo,
    val updateProfileDocuments: UpdateProfileDocuments
) : ViewModel() {

    fun getDriverCityArea(): LiveData<Resource<DriverAreaCityResponse?>> {
        return repo.getDriverAreaCity()
    }

    val updateDocumentsLiveData : MutableLiveData<Resource<UpdateDocumentResponse>> = MutableLiveData<Resource<UpdateDocumentResponse>>()
    val getDocumentsLiveData : MutableLiveData<Resource<WaitingCourierDocuments>> = MutableLiveData<Resource<WaitingCourierDocuments>>()

    fun getProfileDocuments() {
        getDocumentsLiveData.postValue(Resource.loading(null))
        object : CallDeferedDataLayer<WaitingCourierDocuments?>(){
            override fun fetchData(): Deferred<Response<WaitingCourierDocuments?>> {
                return updateProfileDocuments.getWaitingCourierDocuments()
            }

            override fun onError(messageError: DataLayerError?) {
                getDocumentsLiveData.postValue(Resource.error(null))

            }

            override fun onFetchSuccess(response: WaitingCourierDocuments?) {
                getDocumentsLiveData.postValue(Resource.success(null))

            }

        }
    }

    fun updateProfileDocuments(documents: List<EditDocumentItem>) {
        updateDocumentsLiveData.postValue(Resource.loading(null))
        val builder =
            MultipartBody.Builder().setType(MultipartBody.FORM)

        try {
            documents.map {
                if (it.newImageSelected != null) {
                    builder.addFormDataPart("model[${documents.indexOf(it)}].ImageType",it.editDocumentType.value.toString() ?: "")
                    builder.addFormDataPart("model[${documents.indexOf(it)}].Image",
                        it.newImageSelected?.name,
                        RequestBody.create(MultipartBody.FORM,it.newImageSelected!!))
                }
            }

            object : CallDeferedDataLayer<UpdateDocumentResponse?>() {
                override fun fetchData(): Deferred<Response<UpdateDocumentResponse?>> {
                    return updateProfileDocuments.invoke(builder.build())
                }

                override fun onError(messageError: DataLayerError?) {
                    Log.d("onError", messageError.toString())
                    updateDocumentsLiveData.postValue(Resource.error(null))
                }

                override fun onFetchSuccess(response: UpdateDocumentResponse?) {
                    Log.d("onFetchSuccess", response.toString())
                    updateDocumentsLiveData.postValue(Resource.success(null))
                }
            }

        } catch (e: Exception) {
        }
    }
}
