/**
 * @author Prahlad Yadav
 * @version 1.0
 * @since 2025-09-10
 */
package com.example.gecbadminapp.domain.repository

import com.example.gecbadminapp.domain.model.Community
import kotlinx.coroutines.flow.Flow

interface CommunityRepository {

    fun observeCommunities(): Flow<List<Community>>

    fun getCommunity(communityId: String): Community?
}
