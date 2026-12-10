/**
 * @author Prahlad Yadav
 * @version 1.0
 * @since 2025-11-05
 */
package com.example.gecbadminapp.presentation.user.developer

import com.example.gecbadminapp.domain.model.DeveloperLink
import com.example.gecbadminapp.domain.model.DeveloperSkill

data class DeveloperUiState(
    val name: String = "",
    val role: String = "",
    val bio: String = "",
    val skills: List<DeveloperSkill> = emptyList(),
    val techStack: List<String> = emptyList(),
    val links: List<DeveloperLink> = emptyList()
)
