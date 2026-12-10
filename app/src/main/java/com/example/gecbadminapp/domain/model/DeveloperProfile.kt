/**
 * @author Prahlad Yadav
 * @version 1.0
 * @since 2025-11-04
 */
package com.example.gecbadminapp.domain.model

enum class DeveloperLinkType {
    LINKEDIN,
    GITHUB,
    EMAIL,
    PHONE
}

data class DeveloperSkill(
    val name: String,
    val level: Float
)

data class DeveloperLink(
    val type: DeveloperLinkType,
    val label: String,
    val target: String
)

data class DeveloperProfile(
    val name: String,
    val role: String,
    val bio: String,
    val skills: List<DeveloperSkill>,
    val techStack: List<String>,
    val links: List<DeveloperLink>
)
