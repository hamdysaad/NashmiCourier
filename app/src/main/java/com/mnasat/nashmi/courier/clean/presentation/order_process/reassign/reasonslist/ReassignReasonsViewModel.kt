package com.mnasat.nashmi.courier.clean.presentation.order_process.reassign.reasonslist

import com.mnasat.nashmi.courier.data.reassign.models.ReassignBody
import com.mnasat.nashmi.courier.data.reassign.models.ReassignResponse
import com.mnasat.nashmi.courier.data.reassign.models.CheckReassignDto
import com.mnasat.nashmi.courier.domain.reassign.CheckReassignDriverUseCase
import com.mnasat.nashmi.courier.domain.reassign.CreateReassignRequestUseCase
import com.mnasat.nashmi.courier.domain.reassign.GetReassignReasonsUseCase
import com.shgardi.basecore.presentation.bases.BaseEvent
import com.shgardi.basecore.presentation.bases.BaseViewModel2
import com.shgardi.network.Status
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.filterIsInstance
import javax.inject.Inject

@HiltViewModel
class ReassignReasonsViewModel @Inject constructor(
    private val getReassignReasonsUseCase: GetReassignReasonsUseCase,
    private val checkReassignDriverUseCase: CheckReassignDriverUseCase,
    private val reassignRequestUseCase: CreateReassignRequestUseCase
) : BaseViewModel2<ReassignReasonUiState, BaseEvent>() {


    fun loadReasons() {
        launchInViewModelScope {
            getReassignReasonsUseCase.invoke().collectLatest {
                when (it.status) {
                    Status.LOADING -> triggerLoadingState()
                    Status.SUCCESS -> {
                        triggerUiState(ReassignReasonUiState(list = it.data?.map { reason ->
                            ReassignReasonUiState.Reason(
                                id = reason.id, name = reason.getLocalizedName()
                            )
                        } ?: emptyList()))
                    }
                    else -> triggerErrorState(it.message)
                }
            }
        }
    }

    fun checkReassignDriver(orderId: String?, onSuccess: (CheckReassignDto?) -> Unit) {
        launchInViewModelScope {
            checkReassignDriverUseCase.invoke(orderId).collectLatest {
                when (it.status) {
                    Status.LOADING -> triggerLoadingState()
                    Status.SUCCESS -> {
                        onSuccess.invoke(it.data?.response)
                    }
                    else -> triggerErrorState(it.message)
                }
            }
        }
    }

    fun createReassignRequest(reassignBody: ReassignBody, onSuccess: (ReassignResponse?) -> Unit) {
        launchInViewModelScope {
            reassignRequestUseCase.invoke(reassignBody).collectLatest {
                when (it.status) {
                    Status.LOADING -> triggerLoadingState()
                    Status.SUCCESS -> {
                        onSuccess.invoke(it.data?.response)
                    }
                    else -> triggerErrorState(it.message)
                }
            }
        }
    }


    override fun state(): Flow<ReassignReasonUiState> {
        return state.filterIsInstance()
    }


}