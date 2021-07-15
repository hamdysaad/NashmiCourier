package com.mnasat.nashmi.courier.presentation.authentications

import androidx.lifecycle.ViewModel
import com.mnasat.nashmi.courier.data.source.repositries.AuthRepository
import com.mnasat.nashmi.courier.domain.models.requests.CheckPhoneNumberWithPasswordModel
import kotlinx.coroutines.Job


class AuthViewModel(val authRepository:AuthRepository ) : ViewModel() {
    private var myJob: Job? = null

    fun checkPhoneNumberWithPassword(request: CheckPhoneNumberWithPasswordModel) {
        authRepository.checkPhoneNumberWithPasswordAsync(request)
    }


}