package com.mnasat.nashmi.courier.domain.finance.bank_accounts.use_case

import base.shgardi.basestructure.data_layer.Resource
import com.mnasat.nashmi.courier.domain.finance.bank_accounts.entity.primaryAccount.SetBankAccAsPrimaryModel
import com.mnasat.nashmi.courier.domain.finance.bank_accounts.repository.BankAccountRepository
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn

class SetBankAccountPrimaryUseCase(
    private val repository: BankAccountRepository
) {

    fun invoke(
        dispatcher: CoroutineDispatcher = Dispatchers.Default,
        request: SetBankAccAsPrimaryModel
    ) = flow {
        emit(Resource.loading())
        val result = repository.setPrimaryBankAccount(request)
        emit(result)
    }.flowOn(dispatcher)

}
