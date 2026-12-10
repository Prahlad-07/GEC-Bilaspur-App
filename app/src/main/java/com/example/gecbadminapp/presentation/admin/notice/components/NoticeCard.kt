/**
 * @author Prahlad Yadav
 * @version 1.0
 * @since 2025-06-19
 */
package com.example.gecbadminapp.presentation.admin.notice.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.gecbadminapp.core.util.DateFormatter
import com.example.gecbadminapp.domain.model.Notice
import com.example.gecbadminapp.presentation.theme.AccentAmber
import com.example.gecbadminapp.presentation.theme.AccentGreen
import com.example.gecbadminapp.presentation.theme.AccentRed
import com.example.gecbadminapp.presentation.theme.AccentRedDark
import com.example.gecbadminapp.presentation.theme.BrandIndigo
import com.example.gecbadminapp.presentation.theme.TextMuted
import com.example.gecbadminapp.presentation.theme.TextStrong

@Composable
internal fun NoticeCard(notice: Notice, onEdit: () -> Unit, onDelete: () -> Unit) {
    val dateStr = remember(notice.publishDate) {
        DateFormatter.formatEpochText(notice.publishDate)
    }

    Card(
        modifier = Modifier.fillMaxWidth().clickable { onEdit() },
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.weight(1f)) {
                    Box(
                        modifier = Modifier
                            .background(
                                when (notice.priority) {
                                    "High" -> AccentRed.copy(0.1f)
                                    "Medium" -> AccentAmber.copy(0.1f)
                                    else -> AccentGreen.copy(0.1f)
                                }, RoundedCornerShape(4.dp)
                            )
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Text(notice.priority, fontSize = 10.sp, color = Color.Black)
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        notice.title,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextStrong,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(notice.category, fontSize = 12.sp, color = BrandIndigo, fontWeight = FontWeight.Medium)
                }
                Column {
                    IconButton(onClick = onEdit) { Icon(Icons.Default.Edit, null, tint = AccentGreen) }
                    IconButton(onClick = onDelete) { Icon(Icons.Default.Delete, null, tint = AccentRed) }
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                notice.description,
                fontSize = 14.sp,
                color = TextMuted,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(dateStr, fontSize = 12.sp, color = TextMuted)
                if (notice.pdfUrl.isNotEmpty()) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.PictureAsPdf, null, modifier = Modifier.size(16.dp), tint = AccentRedDark)
                        Text(" PDF", fontSize = 12.sp, color = AccentRedDark)
                    }
                }
            }
        }
    }
}
