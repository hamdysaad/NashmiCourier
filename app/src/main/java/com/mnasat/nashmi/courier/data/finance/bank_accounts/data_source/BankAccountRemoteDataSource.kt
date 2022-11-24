package com.mnasat.nashmi.courier.data.finance.bank_accounts.data_source

import com.shgardi.network.NetworkResource
import base.shgardi.basestructure.data_layer.remoteDataLayerOf
import com.mnasat.nashmi.courier.data.finance.apiservices.FinanceApiServices
import com.mnasat.nashmi.courier.data.finance.bank_accounts.dto.BankAccountsResponse
import com.mnasat.nashmi.courier.data.finance.bank_accounts.dto.primaryAccount.MakeBankAsPrimaryResponse
import com.mnasat.nashmi.courier.domain.finance.bank_accounts.entity.primaryAccount.SetBankAccAsPrimaryModel
import javax.inject.Inject

class BankAccountRemoteDataSource @Inject constructor(
    private val apiServices: FinanceApiServices
) {

    suspend fun getBankAccount(PageIndex: Int, PageSize: Int): NetworkResource<BankAccountsResponse?> =
        remoteDataLayerOf {
            apiServices.getBankAccount(PageIndex, PageSize)
        }.run()

    suspend fun setPrimaryBankAccount(request: SetBankAccAsPrimaryModel): NetworkResource<MakeBankAsPrimaryResponse?> =
        remoteDataLayerOf {
            apiServices.setPrimaryBankAccount(request)
        }.run()

    suspend fun deleteBankAccount(request: SetBankAccAsPrimaryModel): NetworkResource<MakeBankAsPrimaryResponse?> =
        remoteDataLayerOf {
            apiServices.deleteBankAccount(request)
        }.run()

}
