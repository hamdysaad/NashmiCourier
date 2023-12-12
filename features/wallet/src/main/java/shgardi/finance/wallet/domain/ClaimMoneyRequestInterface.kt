package shgardi.finance.wallet.domain

interface ClaimMoneyRequestInterface {


    suspend  fun canWithdraw() : Boolean
    fun showCantWithdraw()
}