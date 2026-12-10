/**
 * @author Prahlad Yadav
 * @version 1.0
 * @since 2025-09-11
 */
package com.example.gecbadminapp.domain.model

import org.junit.Assert.assertEquals
import org.junit.Test

class CommunityStatsTest {

    @Test
    fun emptyListProducesZeroes() {
        assertEquals(CommunityStats(), CommunityStats.from(emptyList()))
    }

    @Test
    fun statsAreAggregatedAcrossCommunities() {
        val communities = listOf(
            community(id = "a", memberCount = "150+", upcomingEventCount = 3, isActive = true),
            community(id = "b", memberCount = "80", upcomingEventCount = 2, isActive = false),
            community(id = "c", memberCount = " 45+ ", upcomingEventCount = 0, isActive = true)
        )

        val stats = CommunityStats.from(communities)

        assertEquals(275, stats.totalMembers)
        assertEquals(2, stats.activeCommunities)
        assertEquals(5, stats.upcomingEvents)
        assertEquals(9, stats.totalAchievements)
    }

    @Test
    fun unreadableMemberCountCountsAsZero() {
        val stats = CommunityStats.from(listOf(community(id = "a", memberCount = "many")))

        assertEquals(0, stats.totalMembers)
    }

    private fun community(
        id: String,
        memberCount: String,
        upcomingEventCount: Int = 0,
        isActive: Boolean = true
    ) = Community(
        id = id,
        name = "Community $id",
        tagline = "",
        category = "Technical",
        memberCount = memberCount,
        upcomingEventCount = upcomingEventCount,
        rating = 4.5f,
        isActive = isActive,
        detailTitle = "",
        about = "",
        location = "",
        events = emptyList()
    )
}
