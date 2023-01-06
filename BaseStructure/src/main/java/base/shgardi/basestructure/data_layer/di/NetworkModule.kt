package base.shgardi.basestructure.data_layer.di

import android.content.Context
import base.shgardi.basestructure.App
import base.shgardi.basestructure.app_base.auth.Auth
import base.shgardi.basestructure.app_base.auth.AuthPreference
import base.shgardi.basestructure.app_base.auth.ShgardiAuthenticate
import base.shgardi.basestructure.app_base.data.AppAPIConfig
import base.shgardi.basestructure.app_base.data.BaseApiService
import base.shgardi.basestructure.app_base.data.WalletApiServiceConfig
import base.shgardi.basestructure.app_base.data.identity.IdentityApiConfig
import base.shgardi.basestructure.app_base.data.identity.IdentityApiServices
import base.shgardi.basestructure.data.finance.FinanceServices
import base.shgardi.basestructure.data_layer.ApiServiceFactory
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton


@Module
@InstallIn(SingletonComponent::class)
object NetworkModule {


    @Provides
    @Singleton
    fun provideAuthPreference(@ApplicationContext context: Context) = AuthPreference(context)

    @Provides
    @Singleton
    fun provideAuth(
        @ApplicationContext context: Context,
        authPreference: AuthPreference
    ): ShgardiAuthenticate {
        return Auth(context, authPreference)
    }


    @Provides
    @Singleton
    fun provideHiltApiService(authenticate: ShgardiAuthenticate, app: App): BaseApiService {
        return ApiServiceFactory.getService(AppAPIConfig(app, authenticate))
    }

    @Provides
    @Singleton
    fun provideIdentityApiService(
        authenticate: ShgardiAuthenticate,
        app: App
    ): IdentityApiServices {
        return ApiServiceFactory.getService(IdentityApiConfig(app, authenticate))
    }


    @Provides
    @Singleton
    fun provideFinanceService(authenticate: ShgardiAuthenticate, app: App): FinanceServices {
        return ApiServiceFactory.getService(WalletApiServiceConfig(authenticate, app))
    }

}