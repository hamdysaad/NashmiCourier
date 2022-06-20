package com.mnasat.nashmi.courier.data.finance.bank_accounts.repository

import base.shgardi.basestructure.data_layer.Resource
import com.mnasat.nashmi.courier.data.finance.bank_accounts.data_source.BankAccountRemoteDataSource
import com.mnasat.nashmi.courier.data.finance.bank_accounts.mapBankAccountsResult
import com.mnasat.nashmi.courier.data.finance.bank_accounts.mapToBankAccountModel
import com.mnasat.nashmi.courier.domain.finance.bank_accounts.entity.BankAccountModel
import com.mnasat.nashmi.courier.domain.finance.bank_accounts.entity.primaryAccount.SetBankAccAsPrimaryModel

import com.mnasat.nashmi.courier.domain.finance.bank_accounts.repository.BankAccountRepository

class BankAccountRepositoryImpl(
    private val bankAccountRemoteDataSource: BankAccountRemoteDataSource
) : BankAccountRepository {

    override suspend fun getBankAccount(
        PageIndex: Int,
        PageSize: Int
    ): Resource<List<BankAccountModel>> {
        return bankAccountRemoteDataSource.getBankAccount(PageIndex, PageSize).map {
            mapBankAccountsResult(it?.response?.bankItems)
        }
    }

    override suspend fun setPrimaryBankAccount(request: SetBankAccAsPrimaryModel): Resource<BankAccountModel> =
        bankAccountRemoteDataSource.setPrimaryBankAccount(request).map {
            it?.response?.mapToBankAccountModel()!!
        }

    override suspend fun deleteBankAccount(request: SetBankAccAsPrimaryModel): Resource<BankAccountModel> =
        bankAccountRemoteDataSource.deleteBankAccount(request).map {
            BankAccountModel()
        }

}

