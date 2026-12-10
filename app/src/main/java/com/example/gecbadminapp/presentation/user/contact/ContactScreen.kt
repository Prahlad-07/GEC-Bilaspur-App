/**
 * @author Prahlad Yadav
 * @version 1.0
 * @since 2025-10-31
 */
package com.example.gecbadminapp.presentation.user.contact

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.ContactMail
import androidx.compose.material.icons.filled.ContactPhone
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.gecbadminapp.domain.model.CollegeContact
import com.example.gecbadminapp.domain.model.DepartmentContact
import com.example.gecbadminapp.presentation.theme.AccentAmber
import com.example.gecbadminapp.presentation.theme.AccentBlue
import com.example.gecbadminapp.presentation.theme.AccentGreen
import com.example.gecbadminapp.presentation.theme.AccentViolet
import com.example.gecbadminapp.presentation.theme.AppGradients
import com.example.gecbadminapp.presentation.theme.SurfaceSoft
import com.example.gecbadminapp.presentation.user.contact.components.ContactInfoCard
import com.example.gecbadminapp.presentation.user.contact.components.ContactSectionCard
import com.example.gecbadminapp.presentation.user.contact.components.DepartmentContactCard
import com.example.gecbadminapp.presentation.user.contact.components.OfficeHourRow
import com.example.gecbadminapp.presentation.user.contact.components.QuickActionButton

@Composable
internal fun ContactScreen(
    uiState: ContactUiState,
    onContactClick: (CollegeContact) -> Unit,
    onCallNowClick: () -> Unit,
    onSendEmailClick: () -> Unit,
    onDepartmentPhoneClick: (DepartmentContact) -> Unit,
    onDepartmentEmailClick: (DepartmentContact) -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(AppGradients.Screen)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "Get in Touch",
                            fontSize = 16.sp,
                            color = Color.White.copy(alpha = 0.8f),
                            fontWeight = FontWeight.Medium
                        )
                        Text(
                            text = "Contact Us",
                            fontSize = 32.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }

                    Card(
                        shape = CircleShape,
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        elevation = CardDefaults.cardElevation(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.School,
                            contentDescription = "College Logo",
                            tint = AccentViolet,
                            modifier = Modifier
                                .size(60.dp)
                                .padding(8.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = Color.White.copy(alpha = 0.15f)
                    )
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            Icons.Default.ContactMail,
                            contentDescription = "Contact",
                            modifier = Modifier.size(40.dp),
                            tint = Color.White
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        Text(
                            text = "We're Here to Help",
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                            textAlign = TextAlign.Center
                        )

                        Text(
                            text = "Reach out to us for any queries or assistance",
                            fontSize = 14.sp,
                            color = Color.White.copy(alpha = 0.9f),
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }

            Card(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp),
                shape = RoundedCornerShape(topStart = 30.dp, topEnd = 30.dp),
                colors = CardDefaults.cardColors(containerColor = SurfaceSoft)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(20.dp)
                ) {
                    ContactSectionCard(
                        title = "Contact Information",
                        icon = Icons.Default.ContactPhone,
                        iconColor = AccentGreen
                    ) {
                        Column(
                            verticalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            uiState.contacts.forEach { contact ->
                                ContactInfoCard(
                                    contact = contact,
                                    icon = ContactVisuals.channelIcon(contact.channel),
                                    color = ContactVisuals.channelColor(contact.channel),
                                    onClick = { onContactClick(contact) }
                                )
                            }
                        }
                    }

                    ContactSectionCard(
                        title = "Quick Actions",
                        icon = Icons.Default.Speed,
                        iconColor = AccentBlue
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            QuickActionButton(
                                icon = Icons.Default.Call,
                                text = "Call Now",
                                color = AccentGreen,
                                modifier = Modifier.weight(1f),
                                onClick = onCallNowClick
                            )
                            QuickActionButton(
                                icon = Icons.Default.Email,
                                text = "Send Email",
                                color = AccentBlue,
                                modifier = Modifier.weight(1f),
                                onClick = onSendEmailClick
                            )
                        }
                    }

                    ContactSectionCard(
                        title = "Office Hours",
                        icon = Icons.Default.Schedule,
                        iconColor = AccentAmber
                    ) {
                        Column(
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            uiState.officeHours.forEach { officeHours ->
                                OfficeHourRow(officeHours.day, officeHours.time, officeHours.isOpen)
                            }
                        }
                    }

                    ContactSectionCard(
                        title = "Department Contacts",
                        icon = Icons.Default.School,
                        iconColor = AccentViolet
                    ) {
                        Column(
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            uiState.departments.forEachIndexed { index, dept ->
                                DepartmentContactCard(
                                    department = dept,
                                    color = ContactVisuals.departmentColor(index),
                                    onPhoneClick = { onDepartmentPhoneClick(dept) },
                                    onEmailClick = { onDepartmentEmailClick(dept) }
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(20.dp))
                }
            }
        }
    }
}
