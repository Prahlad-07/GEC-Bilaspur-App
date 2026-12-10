/**
 * @author Prahlad Yadav
 * @version 1.0
 * @since 2026-01-21
 */
package com.example.gecbadminapp.di

import android.content.ContentResolver
import android.content.Context
import android.content.SharedPreferences
import com.example.gecbadminapp.core.coroutines.ApplicationScope
import com.example.gecbadminapp.core.coroutines.DefaultDispatcher
import com.example.gecbadminapp.core.coroutines.IoDispatcher
import com.example.gecbadminapp.core.coroutines.MainDispatcher
import com.example.gecbadminapp.data.local.SessionLocalDataSource
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob

@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    @Provides
    @IoDispatcher
    fun provideIoDispatcher(): CoroutineDispatcher = Dispatchers.IO

    @Provides
    @DefaultDispatcher
    fun provideDefaultDispatcher(): CoroutineDispatcher = Dispatchers.Default

    @Provides
    @MainDispatcher
    fun provideMainDispatcher(): CoroutineDispatcher = Dispatchers.Main.immediate

    @Provides
    @Singleton
    @ApplicationScope
    fun provideApplicationScope(
        @DefaultDispatcher dispatcher: CoroutineDispatcher
    ): CoroutineScope = CoroutineScope(SupervisorJob() + dispatcher)

    @Provides
    @Singleton
    fun provideSessionPreferences(
        @ApplicationContext context: Context
    ): SharedPreferences =
        context.getSharedPreferences(SessionLocalDataSource.PREFERENCES_NAME, Context.MODE_PRIVATE)

    @Provides
    fun provideContentResolver(
        @ApplicationContext context: Context
    ): ContentResolver = context.contentResolver
}
