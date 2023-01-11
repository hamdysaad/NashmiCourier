package base.shgardi.basestructure.base_di

import android.content.Context
import base.shgardi.basestructure.App
import base.shgardi.basestructure.base.authentication.ProfilePref
import base.shgardi.basestructure.base.authentication.ShgardiProfilePref
import base.shgardi.basestructure.data_layer.wrappers.contextwrapper.ShgardiContextWrapper
import base.shgardi.basestructure.data_layer.wrappers.contextwrapper.ShgardiContextWrapperImpl
import base.shgardi.basestructure.data_layer.wrappers.resourceswrapper.ResourcesWrapper
import base.shgardi.basestructure.data_layer.wrappers.resourceswrapper.ResourcesWrapperImpl
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object BaseDIModule {


    @Provides
    @Singleton
    fun provideApp(@ApplicationContext applicationContext: Context): App = applicationContext as App

    @Provides
    @Singleton
    fun shgardiProfilePref(@ApplicationContext context: Context): ShgardiProfilePref =
        ProfilePref(context)

    @Provides
    @Singleton
    fun profilePref(@ApplicationContext context: Context): ProfilePref = ProfilePref(context)

    @Provides
    fun provideResourceWrapper(
        @ApplicationContext context: Context
    ): ResourcesWrapper {
        return ResourcesWrapperImpl(context)
    }

    @Provides
    fun provideContextWrapper(
        @ApplicationContext context: Context
    ): ShgardiContextWrapper {
        return ShgardiContextWrapperImpl(context)
    }

}

