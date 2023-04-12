package shgardi.finance.wallet.presentation

interface WalletListeners {
    fun openWithDraw()
    fun openWalletTransactions()
    fun chargeWalletWithOnLinePayment()
}