/**
 * @author Prahlad Yadav
 * @version 1.0
 * @since 2025-10-14
 */
package com.example.gecbadminapp.domain.model

enum class ContactChannel {
    PHONE,
    EMAIL,
    ADDRESS,
    WEBSITE
}

data class CollegeContact(
    val channel: ContactChannel,
    val title: String,
    val value: String,
    val subtitle: String
)

data class DepartmentContact(
    val name: String,
    val hod: String,
    val phone: String,
    val email: String
)

data class OfficeHours(
    val day: String,
    val time: String,
    val isOpen: Boolean
)

data class ContactDirectory(
    val primaryPhone: String,
    val primaryEmail: String,
    val contacts: List<CollegeContact>,
    val departments: List<DepartmentContact>,
    val officeHours: List<OfficeHours>
)
