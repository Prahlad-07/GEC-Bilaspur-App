/**
 * @author Prahlad Yadav
 * @version 1.0
 * @since 2025-10-16
 */
package com.example.gecbadminapp.data.local

import com.example.gecbadminapp.domain.model.CollegeContact
import com.example.gecbadminapp.domain.model.CollegeStat
import com.example.gecbadminapp.domain.model.CollegeStatType
import com.example.gecbadminapp.domain.model.ContactChannel
import com.example.gecbadminapp.domain.model.ContactDirectory
import com.example.gecbadminapp.domain.model.DepartmentContact
import com.example.gecbadminapp.domain.model.DeveloperLink
import com.example.gecbadminapp.domain.model.DeveloperLinkType
import com.example.gecbadminapp.domain.model.DeveloperProfile
import com.example.gecbadminapp.domain.model.DeveloperSkill
import com.example.gecbadminapp.domain.model.OfficeHours
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class CollegeInfoLocalDataSource @Inject constructor() {

    val collegeStats: List<CollegeStat> = listOf(
        CollegeStat(CollegeStatType.FACULTY, "100+", "Faculty"),
        CollegeStat(CollegeStatType.STUDENTS, "2000+", "Students"),
        CollegeStat(CollegeStatType.DEPARTMENTS, "8", "Departments"),
        CollegeStat(CollegeStatType.LEGACY, "75+", "Years of Legacy")
    )

    val contactDirectory: ContactDirectory = ContactDirectory(
        primaryPhone = "+917752260066",
        primaryEmail = "info@gecbilaspur.ac.in",
        contacts = listOf(
            CollegeContact(
                channel = ContactChannel.PHONE,
                title = "Main Office",
                value = "+91 7752-260066",
                subtitle = "Mon-Fri: 9:00 AM - 5:00 PM"
            ),
            CollegeContact(
                channel = ContactChannel.EMAIL,
                title = "Official Email",
                value = "info@gecbilaspur.ac.in",
                subtitle = "Primary communication"
            ),
            CollegeContact(
                channel = ContactChannel.ADDRESS,
                title = "College Address",
                value = "Seepat Road, Bilaspur",
                subtitle = "Chhattisgarh - 495009"
            ),
            CollegeContact(
                channel = ContactChannel.WEBSITE,
                title = "Official Website",
                value = "www.gecbilaspur.ac.in",
                subtitle = "Latest updates & notices"
            )
        ),
        departments = listOf(
            DepartmentContact(
                name = "Computer Science",
                hod = "Dr. Rajesh Kumar",
                phone = "+91 7752-260067",
                email = "cse@gecbilaspur.ac.in"
            ),
            DepartmentContact(
                name = "Mechanical",
                hod = "Dr. Priya Sharma",
                phone = "+91 7752-260068",
                email = "mech@gecbilaspur.ac.in"
            ),
            DepartmentContact(
                name = "Electrical",
                hod = "Dr. Amit Verma",
                phone = "+91 7752-260069",
                email = "ee@gecbilaspur.ac.in"
            )
        ),
        officeHours = listOf(
            OfficeHours(day = "Monday - Friday", time = "9:00 AM - 5:00 PM", isOpen = true),
            OfficeHours(day = "Saturday", time = "9:00 AM - 1:00 PM", isOpen = true),
            OfficeHours(day = "Sunday", time = "Closed", isOpen = false)
        )
    )

    val developerProfile: DeveloperProfile = DeveloperProfile(
        name = "Prahlad Yadav",
        role = "Software Engineer (MIDAS)",
        bio = "Hey! I'm an Android and backend-focused Software Engineer who loves building clean, intuitive apps with scalable backends. I'm currently studying IT at GEC Bilaspur, and I'm ranked in the top 1% of competitive programmers.",
        skills = listOf(
            DeveloperSkill("Competitive Programming", 0.95f),
            DeveloperSkill("Android (Jetpack Compose)", 0.90f),
            DeveloperSkill("Backend & System Design", 0.85f),
            DeveloperSkill("Problem Solving (DSA)", 0.92f)
        ),
        techStack = listOf("Kotlin", "Jetpack Compose", "Firebase", "MVVM", "Material 3", "Coroutines"),
        links = listOf(
            DeveloperLink(
                type = DeveloperLinkType.LINKEDIN,
                label = "LinkedIn",
                target = "https://www.linkedin.com/in/prahlad-yadav-478040257/"
            ),
            DeveloperLink(
                type = DeveloperLinkType.GITHUB,
                label = "GitHub",
                target = "https://github.com/Prahlad-07"
            ),
            DeveloperLink(
                type = DeveloperLinkType.EMAIL,
                label = "Email",
                target = "prahlady444@gmail.com"
            ),
            DeveloperLink(
                type = DeveloperLinkType.PHONE,
                label = "Phone",
                target = "+918948572025"
            )
        )
    )
}
