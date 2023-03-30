package shgardi.finance.wallet.presentation

interface WalletListeners {
    fun openWithDraw()
    fun openWalletTransactions()
    fun openSavedCards()
    fun chargeWalletWithOnLinePayment()
}