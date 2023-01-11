package base.shgardi.basestructure.data.identity.models.responses

data class UserExtraProperty(
    var fodxToken: String? = "",
    var fodxTokenExpire: String? = "",
    var isDonatedUser: Boolean? = false,
    var isFodx: Boolean? = false,
    var isIntegrationPartner: Boolean? = false
)