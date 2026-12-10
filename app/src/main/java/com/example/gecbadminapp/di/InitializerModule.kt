/**
 * @author Prahlad Yadav
 * @version 1.0
 * @since 2026-01-28
 */
package com.example.gecbadminapp.di

import com.example.gecbadminapp.core.initializer.AppInitializer
import com.example.gecbadminapp.data.remote.cloudinary.CloudinaryInitializer
import com.example.gecbadminapp.data.remote.firebase.AppCheckInitializer
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import dagger.multibindings.IntoSet

@Module
@InstallIn(SingletonComponent::class)
abstract class InitializerModule {

    @Binds
    @IntoSet
    abstract fun bindAppCheckInitializer(initializer: AppCheckInitializer): AppInitializer

    @Binds
    @IntoSet
    abstract fun bindCloudinaryInitializer(initializer: CloudinaryInitializer): AppInitializer
}
