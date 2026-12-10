/**
 * @author Prahlad Yadav
 * @version 1.0
 * @since 2025-02-11
 */
package com.example.gecbadminapp.domain.model

enum class CollegeStatType {
    FACULTY,
    STUDENTS,
    DEPARTMENTS,
    LEGACY
}

data class CollegeStat(
    val type: CollegeStatType,
    val count: String,
    val title: String
)
