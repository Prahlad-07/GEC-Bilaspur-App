/**
 * @author Prahlad Yadav
 * @version 1.0
 * @since 2025-06-03
 */
package com.example.gecbadminapp.presentation.user.notice.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.outlined.PriorityHigh
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.gecbadminapp.core.util.DateFormatter
import com.example.gecbadminapp.domain.model.Notice
import com.example.gecbadminapp.presentation.theme.AccentRed
import com.example.gecbadminapp.presentation.theme.TextMuted
import com.example.gecbadminapp.presentation.theme.TextStrong
import com.example.gecbadminapp.presentation.user.notice.NoticeConfig

@Composable
internal fun NoticeList(notices: List<Notice>, onNoticeClick: (Notice) -> Unit) {
    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        items(notices, key = { it.id }) { notice ->
            NoticeCard(notice, onNoticeClick)
        }
    }
}

@Composable
private fun NoticeCard(notice: Notice, onClick: (Notice) -> Unit) {
    val categoryColor = NoticeConfig.getCategoryColor(notice.category)

    Card(
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(Color.White),
        elevation = CardDefaults.cardElevation(2.dp),
        modifier = Modifier.fillMaxWidth().clickable { onClick(notice) }
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(modifier = Modifier.size(8.dp).background(categoryColor, CircleShape))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(notice.category, fontSize = 12.sp, color = categoryColor, fontWeight = FontWeight.Bold)
                }
                if (notice.priority == "High" || notice.category == "Urgent") {
                    Icon(Icons.Outlined.PriorityHigh, null, tint = AccentRed, modifier = Modifier.size(16.dp))
                }
            }

            Spacer(modifier = Modifier.height(8.dp))
            Text(notice.title, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = TextStrong)
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                notice.description,
                fontSize = 14.sp,
                color = TextMuted,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )

            Spacer(modifier = Modifier.height(12.dp))

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(DateFormatter.formatEpochText(notice.publishDate), fontSize = 12.sp, color = Color.Gray)
                if (notice.pdfUrl.isNotEmpty()) {
                    Icon(Icons.Default.PictureAsPdf, null, tint = AccentRed, modifier = Modifier.size(20.dp))
                }
            }
        }
    }
}
