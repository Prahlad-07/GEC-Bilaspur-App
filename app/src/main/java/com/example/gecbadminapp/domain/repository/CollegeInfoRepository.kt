/**
 * @author Prahlad Yadav
 * @version 1.0
 * @since 2025-10-15
 */
package com.example.gecbadminapp.domain.repository

import com.example.gecbadminapp.domain.model.CollegeStat
import com.example.gecbadminapp.domain.model.ContactDirectory
import com.example.gecbadminapp.domain.model.DeveloperProfile

interface CollegeInfoRepository {

    fun getCollegeStats(): List<CollegeStat>

    fun getContactDirectory(): ContactDirectory

    fun getDeveloperProfile(): DeveloperProfile
}
