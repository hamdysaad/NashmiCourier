package com.mnasat.nashmi.courier.presentation.courierprofile

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import base.shgardi.basestructure.data_layer.DataLayerError
import base.shgardi.basestructure.data_layer.Resource
import base.shgardi.basestructure.data_layer.remote.deferred.CallDeferedDataLayer
import com.mnasat.nashmi.courier.data.source.repositries.NewPersonalProfileRepo
import com.mnasat.nashmi.courier.domain.models.responses.DriverAreaCityResponse
import com.mnasat.nashmi.courier.domain.models.responses.EditDocumentItem
import com.mnasat.nashmi.courier.domain.models.responses.Image
import com.mnasat.nashmi.courier.domain.models.responses.UpdateDocumentResponse
import com.mnasat.nashmi.courier.domain.usecases.courierprofile.UpdateProfileDocuments
import com.mnasat.nashmi.courier.presentation.utiles.EditDocumentStatuesEnum
import com.mnasat.nashmi.courier.presentation.utiles.getAppLanguage
import kotlinx.coroutines.Deferred
import okhttp3.MultipartBody
import okhttp3.RequestBody
import retrofit2.Response
import timber.log.Timber

class NewPersonalProfileViewModel(
    var repo: NewPersonalProfileRepo,
    val updateProfileDocuments: UpdateProfileDocuments
) : ViewModel() {

    fun getDriverCityArea(): LiveData<Resource<DriverAreaCityResponse?>> {
        return repo.getDriverAreaCity()
    }

    val updateDocumentsLiveData: MutableLiveData<Resource<UpdateDocumentResponse>> =
        MutableLiveData<Resource<UpdateDocumentResponse>>()
    val getDocumentsLiveData: MutableLiveData<Resource<List<Image>>> =
        MutableLiveData<Resource<List<Image>>>()
    val documentsChangeStatuesLiveData: MutableLiveData<Pair<Int, String>> =
        MutableLiveData<Pair<Int, String>>()

    fun getProfileDocuments() {
        getDocumentsLiveData.postValue(Resource.loading(null))
        object : CallDeferedDataLayer<UpdateDocumentResponse?>() {
            override fun fetchData(): Deferred<Response<UpdateDocumentResponse?>> {
                return updateProfileDocuments.getWaitingCourierDocuments()
            }

            override fun onError(messageError: DataLayerError?) {
                getDocumentsLiveData.postValue(Resource.error(null))
            }

            override fun onFetchSuccess(response: UpdateDocumentResponse?) {
                if (response?.response?.images.isNullOrEmpty())
                    getDocumentsLiveData.postValue(Resource.success(null))
                else
                    getDocumentsLiveData.postValue(Resource.success(response?.response?.images))

                //// check if contain reject or approve
                checkEditDocumentsStatues(response)
            }

        }
    }

    private fun checkEditDocumentsStatues(response: UpdateDocumentResponse?) {
        if (response?.response?.images?.any { it.status == EditDocumentStatuesEnum.Rejected.value } == true) {
            // in case of rejected extract reason
            val rejectedReason = StringBuilder()
            response.response.images.filter{ it.status == EditDocumentStatuesEnum.Rejected.value}.forEach {
                if (getAppLanguage() == "en")
                    rejectedReason.append("${it.rejectReason.en} /n")
                else
                rejectedReason.append("${it.rejectReason.ar} /n")
            }
            documentsChangeStatuesLiveData.postValue(
                Pair(
                    first = EditDocumentStatuesEnum.Rejected.value,
                    second = rejectedReason.toString()
                )
            )
        } else if (response?.response?.images?.all { it.status == EditDocumentStatuesEnum.Approved.value } == true)
            documentsChangeStatuesLiveData.postValue(  Pair(
                first = EditDocumentStatuesEnum.Approved.value,
                second = ""
            ))
    }

    fun updateProfileDocuments(documents: List<EditDocumentItem>) {
        updateDocumentsLiveData.postValue(Resource.loading(null))
        val builder =
            MultipartBody.Builder().setType(MultipartBody.FORM)

        try {
            val updatedList = documents.filter { it.newImageSelected != null }
            updatedList.map {
                if (it.newImageSelected != null) {
                    builder.addFormDataPart(
                        "model[${updatedList.indexOf(it)}].ImageType",
                        it.editDocumentType.toString() ?: ""
                    )
                    builder.addFormDataPart(
                        "model[${updatedList.indexOf(it)}].Image",
                        it.newImageSelected?.name,
                        RequestBody.create(MultipartBody.FORM, it.newImageSelected!!)
                    )
                }
            }

            object : CallDeferedDataLayer<UpdateDocumentResponse?>() {
                override fun fetchData(): Deferred<Response<UpdateDocumentResponse?>> {
                    return updateProfileDocuments.invoke(builder.build())
                }

                override fun onError(messageError: DataLayerError?) {
                    Timber.d("updateDocumentError  $messageError.toString()")
                    updateDocumentsLiveData.postValue(Resource.error(null))
                }

                override fun onFetchSuccess(response: UpdateDocumentResponse?) {
                    Timber.d("updateDocumentSuccess  response.toString()")
                    updateDocumentsLiveData.postValue(Resource.success(null))
                    getDocumentsLiveData.postValue(Resource.success(response?.response?.images))
                }
            }

        } catch (e: Exception) {
        }
    }
}
