package com.mnasat.nashmi.courier.presentation

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import base.shgardi.basestructure.data_layer.Status
import base.shgardi.basestructure.domain.usecaes.notifications.UnreadCountUseCase
import base.shgardi.basestructure.polygons.Geometries
import base.shgardi.basestructure.polygons.PolygonsResponse
import com.mnasat.nashmi.courier.data.remote.APICallResult
import com.mnasat.nashmi.courier.data.remote.toErrorMessage
import com.mnasat.nashmi.courier.data.source.repositries.HomeRepo
import com.mnasat.nashmi.courier.domain.models.responses.GeneralConfig
import com.mnasat.nashmi.courier.domain.models.responses.GetGeneralConfigurationResponse
import com.mnasat.nashmi.courier.presentation.home.main.NotificationsCountUiState
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.launch

class HomeViewModel(
    private val unreadCountUseCase: UnreadCountUseCase
) : ViewModel() {

    private var repo = HomeRepo()

    //api observers

    val getPolygonsLiveData = MutableLiveData<List<Geometries>>()
    val getGeneralConfigLiveData = MutableLiveData<GetGeneralConfigurationResponse>()
    val errorMessage = MutableLiveData<String>()

    private val _unreadNotificationsCount = MutableLiveData<NotificationsCountUiState>()
    val unreadNotificationsCount: LiveData<NotificationsCountUiState> = _unreadNotificationsCount


    fun getPolygonsGeometry() {
        viewModelScope.launch(Dispatchers.Main) {

            when (val response = repo.getPolygonsGeometryAsync()) {
                is APICallResult.Success<*> -> {
                    val polygonsResponse = response.data as PolygonsResponse
                    polygonsResponse.response
                    getPolygonsLiveData.postValue(polygonsResponse.response.geometries)
                }

                is APICallResult.Error<*> -> {
                    errorMessage.postValue(response.toErrorMessage().toString())
                }
            }

        }
    }

    fun getGeneralConfiguration() {
        viewModelScope.launch(Dispatchers.Main) {

            when (val response = repo.getGeneralConfiguration()) {
                is APICallResult.Success<*> -> {
                    val generalConfigurationResponse =
                        response.data as GetGeneralConfigurationResponse
                    if (generalConfigurationResponse.response == null)
                        return@launch
                    GeneralConfig.instance = generalConfigurationResponse.response
                    getGeneralConfigLiveData.postValue(generalConfigurationResponse)
                }

                is APICallResult.Error<*> -> {
                    errorMessage.postValue(response.toErrorMessage().toString())
                }
            }
        }
    }

    fun loadUnreadNotificationsCount() {
        viewModelScope.launch {
            unreadCountUseCase()
                .catch {
                    //ignore
                }
                .collect {
                when (it.status) {
                    Status.SUCCESS -> {
                        it.data?.let { count ->
                            updateUnreadCountUiState(
                                NotificationsCountUiState(
                                    unreadNotificationsCount = count.notificationsUnreadCount,
                                    unreadInboxCount = count.inboxUnreadCount
                                )
                            )
                        }
                    }
                    else -> {
                        //Ignore
                    }
                }
            }
        }
    }

    private fun updateUnreadCountUiState(notificationsCountUiState: NotificationsCountUiState) {
        viewModelScope.launch {
            _unreadNotificationsCount.value = notificationsCountUiState
        }
    }

    fun setResultCountState(updateCountState: NotificationsCountUiState) {
        updateUnreadCountUiState(updateCountState)
    }


}