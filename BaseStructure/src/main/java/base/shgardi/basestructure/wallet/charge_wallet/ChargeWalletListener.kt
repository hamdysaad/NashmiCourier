package base.shgardi.basestructure.wallet.charge_wallet

interface ChargeWalletListener {

    fun clearRBFocus(amount: Float)
    fun clearETFocus()
    fun updateSelectValue(amount: Float)
}