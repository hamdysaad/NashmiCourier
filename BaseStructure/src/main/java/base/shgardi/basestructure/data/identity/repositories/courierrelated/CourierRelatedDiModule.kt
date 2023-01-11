package base.shgardi.basestructure.data.identity.repositories.courierrelated

import android.content.Context
import base.shgardi.basestructure.app_base.data.BaseApiService
import base.shgardi.basestructure.base.authentication.ProfilePref
import base.shgardi.basestructure.base_di.IoDispatcher
import base.shgardi.basestructure.data.identity.datasources.courierrelated.completeprofile.CourierCompleteProfileStepsDataSource
import base.shgardi.basestructure.data.identity.datasources.courierrelated.completeprofile.CourierCompleteProfileStepsDataSourceImpl
import base.shgardi.basestructure.data.identity.datasources.courierrelated.location.LocationDataSource
import base.shgardi.basestructure.data.identity.datasources.courierrelated.location.LocationDataSourceImpl
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import kotlinx.coroutines.CoroutineDispatcher
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object CourierRelatedDiModule {

    @Provides
    @Singleton
    fun provideLocationDataSource(
        api: BaseApiService,
        @IoDispatcher dispatcher: CoroutineDispatcher
    ): LocationDataSource {
        return LocationDataSourceImpl(
            api,
            dispatcher
        )
    }


    @Provides
    @Singleton
    fun provideLocationRepo(
        ds: LocationDataSource,
        @IoDispatcher dispatcher: CoroutineDispatcher
    ): LocationRepository {
        return LocationRepositoryImpl(
            ds,
            dispatcher
        )
    }


    @Provides
    @Singleton
    fun provideCourierCompleteProfileDS(
        @ApplicationContext context: Context,
        profilePref: ProfilePref,
        @IoDispatcher dispatcher: CoroutineDispatcher
    ): CourierCompleteProfileStepsDataSource {
        return CourierCompleteProfileStepsDataSourceImpl(
            context,
            profilePref,
            dispatcher
        )
    }

}