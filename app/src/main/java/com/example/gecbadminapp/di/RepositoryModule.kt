/**
 * @author Prahlad Yadav
 * @version 1.0
 * @since 2026-01-27
 */
package com.example.gecbadminapp.di

import com.example.gecbadminapp.data.repository.AuthRepositoryImpl
import com.example.gecbadminapp.data.repository.BannerRepositoryImpl
import com.example.gecbadminapp.data.repository.CollegeInfoRepositoryImpl
import com.example.gecbadminapp.data.repository.CommunityRepositoryImpl
import com.example.gecbadminapp.data.repository.FacultyRepositoryImpl
import com.example.gecbadminapp.data.repository.FileDownloadRepositoryImpl
import com.example.gecbadminapp.data.repository.MediaRepositoryImpl
import com.example.gecbadminapp.data.repository.NoticeRepositoryImpl
import com.example.gecbadminapp.data.repository.TimetableRepositoryImpl
import com.example.gecbadminapp.domain.repository.AuthRepository
import com.example.gecbadminapp.domain.repository.BannerRepository
import com.example.gecbadminapp.domain.repository.CollegeInfoRepository
import com.example.gecbadminapp.domain.repository.CommunityRepository
import com.example.gecbadminapp.domain.repository.FacultyRepository
import com.example.gecbadminapp.domain.repository.FileDownloadRepository
import com.example.gecbadminapp.domain.repository.MediaRepository
import com.example.gecbadminapp.domain.repository.NoticeRepository
import com.example.gecbadminapp.domain.repository.TimetableRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds
    @Singleton
    abstract fun bindAuthRepository(implementation: AuthRepositoryImpl): AuthRepository

    @Binds
    @Singleton
    abstract fun bindBannerRepository(implementation: BannerRepositoryImpl): BannerRepository

    @Binds
    @Singleton
    abstract fun bindFacultyRepository(implementation: FacultyRepositoryImpl): FacultyRepository

    @Binds
    @Singleton
    abstract fun bindNoticeRepository(implementation: NoticeRepositoryImpl): NoticeRepository

    @Binds
    @Singleton
    abstract fun bindTimetableRepository(implementation: TimetableRepositoryImpl): TimetableRepository

    @Binds
    @Singleton
    abstract fun bindCommunityRepository(implementation: CommunityRepositoryImpl): CommunityRepository

    @Binds
    @Singleton
    abstract fun bindCollegeInfoRepository(implementation: CollegeInfoRepositoryImpl): CollegeInfoRepository

    @Binds
    @Singleton
    abstract fun bindMediaRepository(implementation: MediaRepositoryImpl): MediaRepository

    @Binds
    @Singleton
    abstract fun bindFileDownloadRepository(implementation: FileDownloadRepositoryImpl): FileDownloadRepository
}
