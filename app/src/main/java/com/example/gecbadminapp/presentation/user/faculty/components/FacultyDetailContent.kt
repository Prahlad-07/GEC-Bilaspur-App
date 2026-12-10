/**
 * @author Prahlad Yadav
 * @version 1.0
 * @since 2025-04-18
 */
package com.example.gecbadminapp.presentation.user.faculty.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.gecbadminapp.domain.model.Faculty
import com.example.gecbadminapp.presentation.theme.AccentBlue
import com.example.gecbadminapp.presentation.theme.AccentGreen
import com.example.gecbadminapp.presentation.theme.BrandIndigo
import com.example.gecbadminapp.presentation.theme.SurfaceSoft
import com.example.gecbadminapp.presentation.theme.TextStrong

@Composable
internal fun FacultyDetailContent(
    faculty: Faculty,
    onEmailClick: () -> Unit,
    onPhoneClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(24.dp)
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        AsyncImage(
            model = faculty.imageUrl.ifEmpty { "https://via.placeholder.com/150" },
            contentDescription = null,
            modifier = Modifier.size(120.dp).clip(CircleShape).background(Color.Gray.copy(0.1f)),
            contentScale = ContentScale.Crop
        )
        Spacer(modifier = Modifier.height(16.dp))
        Text(faculty.name, fontSize = 22.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
        Text(faculty.designation, color = BrandIndigo, fontSize = 16.sp, fontWeight = FontWeight.Medium)
        Text(faculty.department, color = Color.Gray, fontSize = 14.sp)

        Spacer(modifier = Modifier.height(24.dp))

        if (faculty.email.isNotEmpty()) {
            ContactRow(
                icon = Icons.Default.Email,
                text = faculty.email,
                color = AccentGreen,
                onClick = onEmailClick
            )
        }

        if (faculty.phone.isNotEmpty()) {
            ContactRow(
                icon = Icons.Default.Phone,
                text = faculty.phone,
                color = AccentBlue,
                onClick = onPhoneClick
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = SurfaceSoft),
            elevation = CardDefaults.cardElevation(0.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    "Professional Details",
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(bottom = 12.dp)
                )
                if (faculty.qualification.isNotEmpty()) DetailText("Qualification", faculty.qualification)
                if (faculty.experience.isNotEmpty()) DetailText("Experience", "${faculty.experience} Years")
                if (faculty.specialization.isNotEmpty()) DetailText("Specialization", faculty.specialization)
            }
        }
    }
}

@Composable
private fun ContactRow(icon: ImageVector, text: String, color: Color, onClick: () -> Unit) {
    Card(
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = color.copy(alpha = 0.1f)),
        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp).clickable(onClick = onClick),
        elevation = CardDefaults.cardElevation(0.dp)
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(icon, null, tint = color, modifier = Modifier.size(20.dp))
            Spacer(modifier = Modifier.width(12.dp))
            Text(text, fontSize = 14.sp, color = TextStrong, fontWeight = FontWeight.Medium)
        }
    }
}

@Composable
private fun DetailText(label: String, value: String) {
    Row(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
        Text(
            "$label: ",
            fontWeight = FontWeight.SemiBold,
            fontSize = 14.sp,
            color = Color.Gray,
            modifier = Modifier.width(110.dp)
        )
        Text(value, fontSize = 14.sp, color = TextStrong)
    }
}
