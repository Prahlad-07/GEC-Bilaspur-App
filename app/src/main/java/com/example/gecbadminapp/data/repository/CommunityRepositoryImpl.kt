/**
 * @author Prahlad Yadav
 * @version 1.0
 * @since 2025-09-16
 */
package com.example.gecbadminapp.data.repository

import com.example.gecbadminapp.data.local.CommunityLocalDataSource
import com.example.gecbadminapp.domain.model.Community
import com.example.gecbadminapp.domain.repository.CommunityRepository
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf

class CommunityRepositoryImpl @Inject constructor(
    private val localDataSource: CommunityLocalDataSource
) : CommunityRepository {

    override fun observeCommunities(): Flow<List<Community>> = flowOf(localDataSource.communities)

    override fun getCommunity(communityId: String): Community? = localDataSource.findById(communityId)
}
