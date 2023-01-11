package base.shgardi.basestructure.presentation.rate

import android.os.Parcelable
import base.shgardi.basestructure.data.identity.UserType
import kotlinx.android.parcel.Parcelize

@Parcelize
data class UnratedOrderModel(
    val orderId: String,
    val orderNumber: String,
    val orderType: OrderType.Type,
    val raterUserType: Int,
    val user: User? = null,
    val driver: User? = null,
    val store: User? = null
) : Parcelable {

    @Parcelize
    data class User(
        val id: String,
        val userType: Int,
        val raterUserType: Int,
        val name: String = "",
        val image: String? = null
    ): Parcelable{

        fun getRatingType(): RatingTypeEnum {
            return when(raterUserType){
                UserType.USER.typeId -> if (userType == UserType.STORE.typeId) RatingTypeEnum.USER_RATES_STORE else RatingTypeEnum.USER_RATES_COURIER
                UserType.DRIVER.typeId -> RatingTypeEnum.COURIER_RATES_USER
                else -> throw Exception("Type of user $userType not authorized to rate")
            }
        }

    }


    fun getUsersList(): List<User> {
        return when (raterUserType) {
            UserType.USER.typeId -> listOfNotNull(store, driver)
            UserType.DRIVER.typeId -> listOfNotNull(user)
            else -> throw Exception("Type of user $raterUserType not authorized to rate")
        }
    }

}
