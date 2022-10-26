package com.mnasat.nashmi.courier.presentation.compensation.addCompensation

import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import base.shgardi.basestructure.data_layer.APICallResult
import base.shgardi.basestructure.data_layer.toErrorMessage
import com.mnasat.nashmi.courier.data.repositories.repositries.CompensationRepo
import com.mnasat.nashmi.courier.domain.models.compensation.create.response.CreateCompensationResponse
import com.mnasat.nashmi.courier.domain.models.compensation.myOrdersToday.MyOrdersTodayResponse
import com.mnasat.nashmi.courier.domain.models.compensation.policy.CompensationPoliciesResponse
import com.mnasat.nashmi.courier.domain.models.compensation.questions.GetCompensationQuestionsResponse
import com.mnasat.nashmi.courier.presentation.models.CompensationItem
import com.mnasat.nashmi.courier.presentation.models.OrderItem
import com.mnasat.nashmi.courier.presentation.models.Policy
import com.mnasat.nashmi.courier.presentation.models.Question
import com.mnasat.nashmi.courier.presentation.utiles.Parser
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class AddCompensationViewModel @Inject constructor(
    private var repo: CompensationRepo
) : ViewModel() {

    internal val questionsLiveData = MutableLiveData<ArrayList<Question>>()
    internal val createLiveData = MutableLiveData<CreateCompensationResponse>()
    internal val ordersLiveData = MutableLiveData<ArrayList<OrderItem>>()
    internal val policiesLiveData = MutableLiveData<ArrayList<Policy>>()
    internal val errorSingleLiveEvent = MutableLiveData<Int>()
    internal val createCompensationError = MutableLiveData<Int>()


    fun getQuestions(type: Int) {
        viewModelScope.launch(Dispatchers.IO) {

            when (val response = repo.getQuestions(type)) {
                is APICallResult.Success<*> -> {
                    val questions =
                        Parser.getCompensationQuestions(response.data as GetCompensationQuestionsResponse?)
                    questionsLiveData.postValue(questions)
                }

                is APICallResult.Error<*> -> {
                    errorSingleLiveEvent.postValue(response.toErrorMessage())
                }
            }
        }
    }

    fun getMyOrdersToday() {
        viewModelScope.launch(Dispatchers.IO) {
            when (val response = repo.getMyOrdersToday()) {
                is APICallResult.Success<*> -> {
                    val orders = Parser.getMyOrdersToday(response.data as MyOrdersTodayResponse?)
                    ordersLiveData.postValue(orders)
                }

                is APICallResult.Error<*> -> {
                    errorSingleLiveEvent.postValue(response.toErrorMessage())
                }
            }
        }
    }

    fun getCompensationPolicies() {
        viewModelScope.launch(Dispatchers.IO) {

            when (val response = repo.getCompensationPolicies()) {
                is APICallResult.Success<*> -> {
                    val policies =
                        Parser.getCompensationsPolicies(response.data as CompensationPoliciesResponse?)
                    policiesLiveData.postValue(policies)
                }

                is APICallResult.Error<*> -> {
                    errorSingleLiveEvent.postValue(response.toErrorMessage())
                }
            }
        }
    }

    fun createCompensation(compensation: CompensationItem) {
        viewModelScope.launch(Dispatchers.IO) {

            val request = Parser.createCompensationRequest(compensation)

            when (val response = repo.createCompensation(request)) {
                is APICallResult.Success<*> -> {
                    createLiveData.postValue(response.data as CreateCompensationResponse?)
                }

                is APICallResult.Error<*> -> {
                    createCompensationError.postValue(response.toErrorMessage())
                }
            }
        }
    }


}