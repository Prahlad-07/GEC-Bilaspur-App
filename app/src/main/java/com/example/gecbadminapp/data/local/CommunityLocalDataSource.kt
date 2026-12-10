/**
 * @author Prahlad Yadav
 * @version 1.0
 * @since 2025-09-12
 */
package com.example.gecbadminapp.data.local

import com.example.gecbadminapp.domain.model.Community
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class CommunityLocalDataSource @Inject constructor() {

    val communities: List<Community> = listOf(
        Community(
            id = "nss",
            name = "NSS",
            tagline = "National Service Scheme - Community service",
            category = "Service",
            memberCount = "150+",
            upcomingEventCount = 3,
            rating = 4.8f,
            isActive = true,
            detailTitle = "NSS Unit",
            about = "The National Service Scheme (NSS) provides hands-on experience to young students in delivering community service. We organize blood donation camps, tree plantation drives, and village adoption programs.",
            location = "Room 101, Admin Block",
            events = listOf(
                "Blood Donation Camp - 25th Nov",
                "Tree Plantation Drive - 1st Dec",
                "Village Survey - 10th Dec"
            )
        ),
        Community(
            id = "sports",
            name = "Sports Club",
            tagline = "Promoting fitness and athletics",
            category = "Sports",
            memberCount = "200+",
            upcomingEventCount = 5,
            rating = 4.7f,
            isActive = true,
            detailTitle = "Sports Club",
            about = "Promoting physical fitness, sportsmanship, and athletic excellence among students. We organize inter-departmental tournaments, train college teams, and maintain sports facilities.",
            location = "College Playground",
            events = listOf(
                "Cricket Tournament - 5th Dec",
                "Annual Sports Meet - Jan 2024",
                "Football League - Feb 2024"
            )
        ),
        Community(
            id = "cultural",
            name = "Cultural Club",
            tagline = "Celebrating arts and creativity",
            category = "Arts",
            memberCount = "180+",
            upcomingEventCount = 4,
            rating = 4.9f,
            isActive = true,
            detailTitle = "Cultural Club",
            about = "The heart of artistic expression in our college. We celebrate music, dance, drama, and fine arts, providing a platform for students to showcase their talents during festivals like 'Utsav' and independence day celebrations.",
            location = "Auditorium",
            events = listOf(
                "Diwali Celebration - 12th Nov",
                "Talent Hunt 2023 - 15th Dec",
                "Annual Fest 'Utsav' - March 2024"
            )
        ),
        Community(
            id = "int64t",
            name = "int_64t",
            tagline = "Programming and innovation hub",
            category = "Technology",
            memberCount = "120+",
            upcomingEventCount = 2,
            rating = 4.6f,
            isActive = true,
            detailTitle = "int_64t",
            about = "The official coding club of GECB. We are a community of passionate programmers, developers, and tech enthusiasts dedicated to mastering Data Structures, Algorithms, and Competitive Programming.",
            location = "Computer Lab 2",
            events = listOf(
                "Hackathon 2023 - 20th Nov",
                "DSA Bootcamp - Every Weekend",
                "Web Dev Workshop - 5th Dec"
            )
        ),
        Community(
            id = "tpo",
            name = "TPO Cell",
            tagline = "Career guidance and placement",
            category = "Career",
            memberCount = "50+",
            upcomingEventCount = 6,
            rating = 4.5f,
            isActive = true,
            detailTitle = "TPO Cell",
            about = "The Training and Placement Office bridges the gap between students and industry. We provide career guidance, resume building workshops, soft skills training, and facilitate campus placements.",
            location = "Placement Cell Office",
            events = listOf(
                "Resume Building Session - 18th Nov",
                "Mock Interviews - 2nd Dec",
                "TCS Recruitment Drive - 15th Dec"
            )
        ),
        Community(
            id = "gdsc",
            name = "GDSC",
            tagline = "Google Developer Student Club",
            category = "Technology",
            memberCount = "80+",
            upcomingEventCount = 3,
            rating = 4.7f,
            isActive = true,
            detailTitle = "GDSC",
            about = "Google Developer Student Clubs are university-based community groups for students interested in Google developer technologies. We learn, build, and grow together by solving real-world problems.",
            location = "Innovation Lab",
            events = listOf(
                "Android Study Jams - Dec 2023",
                "Cloud Computing Workshop - Jan 2024",
                "Solution Challenge - Feb 2024"
            )
        )
    )

    fun findById(communityId: String): Community? = communities.firstOrNull { it.id == communityId }
}
