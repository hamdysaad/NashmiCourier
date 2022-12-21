package base.shgardi.basestructure.data_layer.repositories.reviews

import base.shgardi.basestructure.app_base.data.BaseApiService
import base.shgardi.basestructure.base_di.IoDispatcher
import base.shgardi.basestructure.data_layer.datasource.reviews.RemoteReviewsDataSource
import base.shgardi.basestructure.data_layer.datasource.reviews.ReviewsDataSource
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import kotlinx.coroutines.CoroutineDispatcher
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object ReviewsDiModule {

    @Provides
    @Singleton
    fun provideReviewsRepository(
        reviewsDataSource: ReviewsDataSource,
        @IoDispatcher dispatcher: CoroutineDispatcher
    ): ReviewsRepository {
        return ReviewsRepositoryImpl(
            reviewsDataSource,
            dispatcher
        )
    }

    @Provides
    @Singleton
    fun provideReviewsDataSource(
        api: BaseApiService,
        @IoDispatcher dispatcher: CoroutineDispatcher
    ): ReviewsDataSource {
        return RemoteReviewsDataSource(
            api,
            dispatcher
        )
    }

}