package base.shgardi.basestructure.online_payment


class CheckoutIdRequest(
        val amount: String,
        val currency: String,
        val orderId: String? = null,
        val methodType: HyperPayMethodType? = HyperPayMethodType.VisaMaster


)