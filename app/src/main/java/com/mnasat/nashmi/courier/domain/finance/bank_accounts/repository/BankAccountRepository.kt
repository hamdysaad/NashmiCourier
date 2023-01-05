package com.mnasat.nashmi.courier.domain.finance.bank_accounts.repository

import com.shgardi.network.NetworkResource
import com.mnasat.nashmi.courier.domain.finance.bank_accounts.entity.BankAccountModel
import com.mnasat.nashmi.courier.domain.finance.bank_accounts.entity.primaryAccount.SetBankAccAsPrimaryModel

interface BankAccountRepository {
    suspend fun getBankAccount(PageIndex: Int,PageSize: Int): NetworkResource<List<BankAccountModel>>

    suspend fun setPrimaryBankAccount(request: SetBankAccAsPrimaryModel): NetworkResource<BankAccountModel>
    suspend fun deleteBankAccount(request: SetBankAccAsPrimaryModel): NetworkResource<BankAccountModel>

}