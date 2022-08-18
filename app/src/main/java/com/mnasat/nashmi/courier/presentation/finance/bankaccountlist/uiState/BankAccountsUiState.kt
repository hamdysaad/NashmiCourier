package com.mnasat.nashmi.courier.presentation.finance.bankaccountlist.uiState

import android.content.Context
import android.view.View
import androidx.databinding.DataBindingUtil
import androidx.databinding.ViewDataBinding
import base.shgardi.basestructure.image_url.imageBankUrl
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.databinding.ItemBankAccountsBinding
import com.mnasat.nashmi.courier.domain.finance.bank_accounts.entity.BankAccountModel
import com.mnasat.nashmi.courier.presentation.finance.bankaccountlist.listener.BankAccountsListeners
import com.mnasat.nashmi.courier.presentation.finance.bankaccountlist.listener.BankingAccountListeners
import kotlinx.android.synthetic.main.item_select_bank_account.view.*

class BankAccountsUiState(val item: BankAccountModel) : MainBankAccountUiState {
    override fun getLayoutRes(): Int = R.layout.item_bank_accounts
    lateinit var bankAccountsListeners: BankAccountsListeners

    override
    fun bind(
        item: ViewDataBinding?,
        position: Int,
        context: Context,
        bankAccountsListeners: BankingAccountListeners
    ) {
        if (item is ItemBankAccountsBinding) {
            val binding = item
            binding.uiState = this
            if (bankAccountsListeners is BankAccountsListeners)
                this.bankAccountsListeners = bankAccountsListeners
        }
    }

    override fun getId(): String = item.id
    override fun state(): BankAccountModel = item
    fun primaryVisibility(): Int = if (item.isPrimary) View.VISIBLE else View.INVISIBLE
    fun deleteVisibility(): Int = if (item.isPrimary) View.INVISIBLE else View.VISIBLE
    fun updateBankLogo(): String {
        return imageBankUrl.plus(item.bankLogoUrl)
    }

    fun accountNum(context: Context): String =
        context.getString(R.string.account_no).plus(" ").plus("......")
            .plus(item.number?.takeLast(4))

    fun selectPrimaryAccount() {
        bankAccountsListeners.setBankAccountPrimary(item)
    }

    fun deleteBankAccount() {
        bankAccountsListeners.deleteBankAccount(item.id)
    }
}