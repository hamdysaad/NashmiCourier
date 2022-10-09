package com.mnasat.nashmi.courier.di.coin


import base.shgardi.basestructure.app_base.koin.io
import base.shgardi.basestructure.domain.usecaes.authentication.profile.GetUserProfileUseCase
import com.mnasat.nashmi.courier.clean.domain.useCases.*
import com.mnasat.nashmi.courier.clean.domain.useCases.reating.GetUserReviewsUseCase
import com.mnasat.nashmi.courier.data.remote.repositries.CourierProfileDataRepository
import com.mnasat.nashmi.courier.data.repositries.FinanceDataRepository
import com.mnasat.nashmi.courier.domain.finance.wallet.use_case.GetWalletTransactionsUseCase
import com.mnasat.nashmi.courier.domain.usecases.courierprofile.*
import com.mnasat.nashmi.courier.domain.usecases.courierprofile.GetCourierProfileUseCase
import com.mnasat.nashmi.courier.domain.usecases.courierprofile.GetDriverCityAreaUseCase
import com.mnasat.nashmi.courier.domain.finance.bank_accounts.use_case.BankAccountUseCase
import com.mnasat.nashmi.courier.domain.finance.bank_accounts.use_case.DeleteBankAccountUseCase
import com.mnasat.nashmi.courier.domain.finance.bank_accounts.use_case.SetBankAccountPrimaryUseCase
import com.mnasat.nashmi.courier.domain.finance.loyalty.use_case.BadgesUseCase
import com.mnasat.nashmi.courier.domain.finance.loyalty.use_case.GetMyPointsUseCase
import com.mnasat.nashmi.courier.domain.finance.loyalty.use_case.GetPointsSegmentsUseCase
import com.mnasat.nashmi.courier.domain.finance.loyalty.use_case.RedeemPointsUseCase
import com.mnasat.nashmi.courier.domain.usecases.citc.GetMCITCDriverStatus
import com.mnasat.nashmi.courier.domain.usecases.courierprofile.UpdateProfileDocuments
import com.mnasat.nashmi.courier.domain.usecases.orders.GetOrderDetails
import com.mnasat.nashmi.courier.domain.usecases.orders.GetOrderHistoryUseCase
import com.mnasat.nashmi.courier.domain.usecases.orders.historyOrder.GetHistoryOrderDetailsUseCase
import com.mnasat.nashmi.courier.domain.usecases.ratesandreviews.GetUserRatingUseCase
import com.mnasat.nashmi.courier.domain.usecases.rewards.GetCourierRewardProgressUseCase
import com.mnasat.nashmi.courier.domain.usecases.rewards.GetCourierRewardsUseCase
import com.mnasat.nashmi.courier.domain.usecases.rewards.RewardPopupVisibilityUseCase
import com.mnasat.nashmi.courier.domain.usecases.wallet.GetChargeWalletConfiguration
import com.mnasat.nashmi.courier.presentation.authentication.loginandsignup.GetLocaleUserUseCase
import kotlinx.coroutines.Dispatchers
import org.koin.dsl.module


val useCasesModule = module {

    factory { AskUserToPayOrderUseCase(get()) }
    factory { GetOrderDetails(get()) }
    factory { UpdateProfileDocuments(get<CourierProfileDataRepository>()) }
    factory { GetCourierRewardsUseCase(get<FinanceDataRepository>()) }
    factory { GetCourierRewardProgressUseCase(get<FinanceDataRepository>(), get()) }
    factory { RewardPopupVisibilityUseCase(get<FinanceDataRepository>(), get()) }
    single { GetOrderDetailsUseCase(get()) }
    single { CancelOrderUseCase(get()) }
    single { ShowPartnerConfirmedModeUseCase(get()) }
    single { UpdateOrderStatusUseCase(get()) }
    single { ShowUserConfirmedModeUseCase(get()) }
    single { GetUserReviewsUseCase(get()) }
    single { GetChargeWalletConfiguration(get()) }
    factory { GetOrderHistoryUseCase(get()) }
    factory { GetHistoryOrderDetailsUseCase(get(), get(), Dispatchers.IO) }
    factory { GetUserRatingUseCase(get(), get(), Dispatchers.IO) }

    factory { BankAccountUseCase(get()) }
    factory { SetBankAccountPrimaryUseCase(get()) }
    factory { DeleteBankAccountUseCase(get()) }
    factory { GetWalletTransactionsUseCase(get()) }
    factory { GetCourierProfileUseCase(get(),get(),Dispatchers.IO) }
    factory { GetDriverCityAreaUseCase(get(),Dispatchers.IO) }
    factory { GetMCITCDriverStatus(get(),Dispatchers.IO) }
    factory { GetDriverStatusUseCase(get(),get(),Dispatchers.IO) }
    factory { SetDriverConnectionStatusUseCase(get(),get(),Dispatchers.IO) }
    factory { GetLocaleUserUseCase(get(), Dispatchers.IO) }
    factory { SetOrderIsReadyUseCase(get()) }
    factory { GetMyPointsUseCase(get(), io()) }
    factory { RedeemPointsUseCase(get()) }
    factory { GetPointsSegmentsUseCase(get()) }
    factory { BadgesUseCase(get()) }

}