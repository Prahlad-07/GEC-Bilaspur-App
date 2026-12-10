/**
 * @author Prahlad Yadav
 * @version 1.0
 * @since 2025-10-20
 */
package com.example.gecbadminapp.presentation.user.contact

import com.example.gecbadminapp.domain.model.CollegeContact
import com.example.gecbadminapp.domain.model.DepartmentContact
import com.example.gecbadminapp.domain.model.OfficeHours

data class ContactUiState(
    val primaryPhone: String = "",
    val primaryEmail: String = "",
    val contacts: List<CollegeContact> = emptyList(),
    val departments: List<DepartmentContact> = emptyList(),
    val officeHours: List<OfficeHours> = emptyList()
)
