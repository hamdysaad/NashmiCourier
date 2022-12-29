package base.shgardi.basestructure.online_payment

enum class PaymentTypeEnum(val value : Int) {

    Cash(1),
    CreditCard (2),
    DebitCard (3),
    NWallet ( 4),
    Bank (5),
    Online(6),


    //TODO ERROR the next two types should be deleted from this Enum
    VisaMaster(1),
    Mada(2)
}