package base.shgardi.basestructure.data.identity.datasources.di

import base.shgardi.basestructure.app_base.data.BaseApiService
import base.shgardi.basestructure.app_base.data.identity.IdentityApiServices
import base.shgardi.basestructure.data.identity.datasources.user.UserDataSource
import base.shgardi.basestructure.data.identity.datasources.user.UserDataSourceImpl
import base.shgardi.basestructure.data.identity.datasources.verification.VerificationDataSource
import base.shgardi.basestructure.data.identity.datasources.verification.VerificationDataSourceImpl
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import kotlinx.coroutines.Dispatchers

@Module
@InstallIn(SingletonComponent::class)
object AuthenticationDataSourceDIModule {

    @Provides
    fun VerificationDataSource(
        identityApiServices: IdentityApiServices
    ): VerificationDataSource =
        VerificationDataSourceImpl(identityApiServices, Dispatchers.IO)

    @Provides
    fun UserDataSource(
        identityApiServices: IdentityApiServices
    ): UserDataSource =
        UserDataSourceImpl(identityApiServices,  Dispatchers.IO)

}