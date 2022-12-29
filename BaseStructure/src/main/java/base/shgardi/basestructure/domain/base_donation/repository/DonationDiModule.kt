package base.shgardi.basestructure.domain.base_donation.repository

import base.shgardi.basestructure.data.finance.base_donation.data_source.DonationRemoteDataSource
import base.shgardi.basestructure.data.finance.base_donation.repository.DonationRepositoryImpl
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DonationDiModule {

    @Provides
    @Singleton
    fun provideDonationRepo(
        dataSource: DonationRemoteDataSource
    ): DonationRepository {
        return DonationRepositoryImpl(
            dataSource
        )
    }
}