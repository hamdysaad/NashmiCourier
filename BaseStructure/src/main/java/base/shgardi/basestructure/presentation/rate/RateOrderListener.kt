package base.shgardi.basestructure.presentation.rate

interface RateOrderListener {

    /**
     * this function will be triggered only after the order have been rated successfully.
     */
    fun onOrderRated() {}
    /**
     * this function will be called from the dialog fragment onDismiss() function.
     */
    fun onFragmentDismissed() {}
}