package com.mnasat.nashmi.courier.domain.finance.bank_accounts.repository

import base.shgardi.basestructure.data_layer.Resource
import com.mnasat.nashmi.courier.domain.finance.bank_accounts.entity.BankAccountModel
import com.mnasat.nashmi.courier.domain.finance.bank_accounts.entity.primaryAccount.SetBankAccAsPrimaryModel

interface BankAccountRepository {
    suspend fun getBankAccount(PageIndex: Int,PageSize: Int): Resource<List<BankAccountModel>>

    suspend fun setPrimaryBankAccount(request: SetBankAccAsPrimaryModel): Resource<BankAccountModel>
    suspend fun deleteBankAccount(request: SetBankAccAsPrimaryModel): Resource<BankAccountModel>

}