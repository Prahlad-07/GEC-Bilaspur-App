/**
 * @author Prahlad Yadav
 * @version 1.0
 * @since 2025-09-09
 */
package com.example.gecbadminapp.domain.model

data class Community(
    val id: String,
    val name: String,
    val tagline: String,
    val category: String,
    val memberCount: String,
    val upcomingEventCount: Int,
    val rating: Float,
    val isActive: Boolean,
    val detailTitle: String,
    val about: String,
    val location: String,
    val events: List<String>
)

data class CommunityStats(
    val totalMembers: Int = 0,
    val activeCommunities: Int = 0,
    val upcomingEvents: Int = 0,
    val totalAchievements: Int = 0
) {
    companion object {
        private const val ACHIEVEMENTS_PER_COMMUNITY = 3
        private const val MEMBER_COUNT_SUFFIX = "+"

        fun from(communities: List<Community>): CommunityStats =
            CommunityStats(
                totalMembers = communities.sumOf {
                    it.memberCount.replace(MEMBER_COUNT_SUFFIX, "").trim().toIntOrNull() ?: 0
                },
                activeCommunities = communities.count { it.isActive },
                upcomingEvents = communities.sumOf { it.upcomingEventCount },
                totalAchievements = communities.size * ACHIEVEMENTS_PER_COMMUNITY
            )
    }
}
