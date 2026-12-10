/**
 * @author Prahlad Yadav
 * @version 1.0
 * @since 2025-10-17
 */
package com.example.gecbadminapp.data.repository

import com.example.gecbadminapp.data.local.CollegeInfoLocalDataSource
import com.example.gecbadminapp.domain.model.CollegeStat
import com.example.gecbadminapp.domain.model.ContactDirectory
import com.example.gecbadminapp.domain.model.DeveloperProfile
import com.example.gecbadminapp.domain.repository.CollegeInfoRepository
import javax.inject.Inject

class CollegeInfoRepositoryImpl @Inject constructor(
    private val localDataSource: CollegeInfoLocalDataSource
) : CollegeInfoRepository {

    override fun getCollegeStats(): List<CollegeStat> = localDataSource.collegeStats

    override fun getContactDirectory(): ContactDirectory = localDataSource.contactDirectory

    override fun getDeveloperProfile(): DeveloperProfile = localDataSource.developerProfile
}
