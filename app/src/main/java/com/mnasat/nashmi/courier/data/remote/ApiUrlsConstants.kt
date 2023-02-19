package com.mnasat.nashmi.courier.data.remote

/**
 * Created by shehab on 11/2/2019.
 */

object ApiUrlsConstants {

    const val LOYALITY_URL = "loyalty/api/1"
    const val FAQ = "common/api/1.0/Faq/driver/faqs"
    const val DRIVER_STATUS = "ordering/api/1.0/Drivers/status"
    const val IS_DRIVER_ACTIVE = "commonquery/api/1/CommonQuery/Driver/IsActive"
    const val COMPLAINS = "complaint/api/1.0/Complaints"
    const val SUGGEST = "complaint/api/1.0/Proposals"
    const val DRIVER_STATE = "ordering/api/1/Orders/Driver/State"

    const val ORDERS_IDS = "ordering/api/1/Orders/GetOrdersIds"
    const val MY_ORDERS = "commonquery/api/1/CommonQuery/Driver/myOrderPaginated"
    const val CANCELLATION_REASONS = "ordering/api/1.0/CancellationReason/CancelationReasons"
    const val RATE = "rating/api/1.1/OrderRating/orderrate"
    const val ORDER_RATE = "rating/api/1/OrderRating/rating"
    const val ORDER_ID = "orderId"

    //    const val ORDER_DETAILS = "ordering/api/1/Orders/GetOrder"
    const val OLD_ORDER_DETAILS = "commonquery/api/1/CommonQuery/Order/GetOrder"


    const val GET_COMPLAIN_REASONS = "complaint/api/1/ComplaintTypes/GetAllLight"

    const val ORDERS_HIT_MAP = "ordering/api/1/Orders/OrdersHitMap"
    const val GET_COMPENSATION_QUESTIONS = "complaint/api/1/CompensationQuestion/GetAll"
    const val GET_MY_ORDERS_TODAY = "commonquery/Api/1/CommonQuery/Driver/myOrderToday"
    const val GET_COMPENSATION_LIST = "complaint/api/1/Compensation/GetPage"
    const val GET_COMPENSATION_POLICIES = "complaint/api/1/CompensationPolicy/GetAll"
    const val GET_COMPENSATION_DETAILS = "/complaint/api/1/Compensation/{id}/"
    const val CREATE_COMPENSATION = "/complaint/api/1/Compensation/Create"
    const val GENERAL_CONFIGURATION =
        "/common/api/1/GeneralConfiguration/GeneralConfigurationMobile"
    const val RUNNING_ORDERS = "commonquery/api/1/CommonQuery/Driver/CurrentOrders"
    const val ORDER_QUEUE = "ordering/api/1/Orders/OrderQueue"
    const val NEW_RUNNING_ORDERS = "ordering/api/1/Orders/Driver/CurrentOrders"
    const val DRIVER_AREA_CITY = "location/api/1/DriverLocation/DriverAreaCity"
    const val DRIVER_GENERAL_REASONS = "ordering/api/1/GeneralReason/GeneralReasonDriver"
    const val CHECK_REASSIGN_DRIVER = "ordering/api/1/GeneralRequest/CheckReAssignDriver"
    const val CREATE_REASSIGN_REQUEST = "ordering/api/1/GeneralRequest/Save"


    ////////////// Payment    //////////////
    const val SET_BANK_ACCOUNT_PRIMARY = "payments/api/1.0/BankAccount/setAsPrimary"
    const val DELETE_BANK_ACCOUNT = "payments/api/1.0/BankAccount"
    const val CLAIM_REQUEST_TYPE = "payments/api/1/PaymentSetting/ClaimRequestType"
    const val GET_AVAILABLE_CURRENCIES = "payments/api/1/Currency/GetActive"
    const val BANK_ACCOUNT = "payments/api/1/BankAccount"
    const val GET_BANK_ACCOUNT = "payments/api/1/BankAccount/page"
    const val GET_BANKS_LIST = "payments/api/1/Bank/All"


    ////////////// IDENTITY   //////////////
    const val COURIER_DOCUMENTS = "/identity/api/3.2/Account/ChangeProfileImage"


    ///////////// loyalty   /////////////
    const val GET_REWARD_LIST = "/Rewards/RewardList"
    const val GET_REWARD_PROGRESS = "/Rewards/ProgressReward"


    ///////// nPay    ////
    const val NPAY_SERVICE = "npay/api/1/"
    const val WALLET_CONFIGURATIONS = "WalletChargingConfigurations/UserType"


    ///////// logistics    ////
    const val LOGISTICS_SERVICE = "logistics/api/1/"
    const val getGuaranteeConfiguration = "GuaranteeConfiguration/GetGuaranteeConfiguration"
    const val getGovernments = "Governorate/GetByCountry"
    const val getCites = "City/GetByGovernorate"
    const val getZones = "Zone/GetByCity"
    const val getGuaranteeShifts = "GuaranteeShift/ShiftsByZone"
    const val calculateShiftPrice = "GuaranteeShift/CalculateShiftPrice"
    const val applyShift = "DriverShift/CreateDriverSelectShiftsDto"
    const val getShifts = "DriverShift/AllDriverShift"
    const val getZoneDetails = "Zone/ZoneDetails"
    const val getRunningShift = "DriverHistory/GetRunningShift"
    const val activeShifts = "Drivers/GetActiveShifts"
    const val DriverShiftDetails = "DriverShift/{id}/"
    const val getShiftDetailsForDate = "Drivers/GetShiftDetailsForDate"

}
