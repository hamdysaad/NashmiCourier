package base.shgardi.basestructure.image_url

import android.webkit.URLUtil
import base.shgardi.basestructure.App
import base.shgardi.basestructure.base.FlavorType


fun handleImageUrl(imageUrl: String?): String? {
    return when {
        imageUrl?.contains("OrderItemsImages", true) == true -> imageOrderingURL + imageUrl
        imageUrl?.contains("ProductImages", true) == true -> imageCatalogUrl + imageUrl
        imageUrl?.contains("UsersProfileImages", true) == true ||
                imageUrl?.contains("StoreLogoImages", true) == true ||
                imageUrl?.contains(
                    "UsersProfileImages",
                    true
                ) == true -> imageIdentityURL + imageUrl

        URLUtil.isValidUrl(imageUrl) -> imageUrl
        else -> App.appInstance?.getImageBaseUrl() ?: "" + imageUrl
    }
}

fun isProd() = App.appInstance?.getFlavorType() == FlavorType.PROD.value

val imageBaseUrl = App.appInstance?.getImageBaseUrl() ?: ""

val imageOrderingURL =
    if (isProd()) handleImageProdUrl(BaseUrlTypes.ORDERING.value)
    else imageBaseUrl
        .plus(BaseUrlTypes.ORDERING.value)
        .plus("/")

val imageIdentityURL =
    if (isProd())
        handleImageProdUrl(BaseUrlTypes.IDENTITY.value)
    else imageBaseUrl
        .plus(BaseUrlTypes.IDENTITY.value)
        .plus("/")

val imageCatalogUrl =
    if (isProd())
        handleImageProdUrl(BaseUrlTypes.CATALOG.value)
    else imageBaseUrl
        .plus(BaseUrlTypes.CATALOG.value)
        .plus("/")

val imageBankUrl =
    if (isProd())
        handleImageProdUrl(BaseUrlTypes.BANK.value)
    else imageBaseUrl
        .plus(BaseUrlTypes.BANK.value)
        .plus("/")

val imageLogisticsUrl =
    if (isProd())
        handleImageProdUrl(BaseUrlTypes.LOGISTICS.value)
    else imageBaseUrl
        .plus(BaseUrlTypes.LOGISTICS.value)
        .plus("/")

val imageComplaintUrl =
    if (isProd())
        handleImageProdUrl(BaseUrlTypes.COMPLAINT.value)
    else imageBaseUrl
        .plus(BaseUrlTypes.COMPLAINT.value)
        .plus("/")


fun handleImageProdUrl(service: String?): String {
    return try {
        String.format(imageBaseUrl, service)
    } catch (ex: Exception) {
        imageBaseUrl
    }
}




