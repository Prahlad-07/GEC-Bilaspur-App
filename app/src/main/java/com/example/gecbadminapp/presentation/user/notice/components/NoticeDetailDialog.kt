/**
 * @author Prahlad Yadav
 * @version 1.0
 * @since 2025-06-05
 */
package com.example.gecbadminapp.presentation.user.notice.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.OpenInBrowser
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.gecbadminapp.core.util.DateFormatter
import com.example.gecbadminapp.domain.model.Notice
import com.example.gecbadminapp.presentation.theme.AppGradients
import com.example.gecbadminapp.presentation.theme.BrandIndigo
import com.example.gecbadminapp.presentation.theme.TextMuted
import com.example.gecbadminapp.presentation.theme.TextStrong

@Composable
internal fun NoticeDetailDialog(
    notice: Notice,
    onDismiss: () -> Unit,
    onOpenPdf: () -> Unit,
    onDownload: () -> Unit,
    onShare: () -> Unit
) {
    Dialog(onDismissRequest = onDismiss, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        Card(
            modifier = Modifier.fillMaxWidth(0.9f).fillMaxHeight(0.8f),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(Color.White)
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(AppGradients.BrandHorizontal)
                        .padding(20.dp)
                ) {
                    Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(notice.title, fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Color.White)
                            Text(
                                "${notice.category} • ${notice.priority}",
                                fontSize = 12.sp,
                                color = Color.White.copy(0.8f)
                            )
                        }
                        IconButton(onClick = onDismiss) { Icon(Icons.Default.Close, null, tint = Color.White) }
                    }
                }

                Column(modifier = Modifier.padding(20.dp).weight(1f).verticalScroll(rememberScrollState())) {
                    Text("Description", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = TextStrong)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(notice.description, fontSize = 14.sp, color = TextMuted, lineHeight = 20.sp)

                    Spacer(modifier = Modifier.height(24.dp))

                    DetailRow("Date", DateFormatter.formatEpochText(notice.publishDate))
                    DetailRow("Published By", notice.publishedBy)
                    if (notice.department.isNotEmpty()) DetailRow("Department", notice.department)
                }

                if (notice.pdfUrl.isNotEmpty()) {
                    Column(modifier = Modifier.padding(20.dp)) {
                        Button(
                            onClick = onOpenPdf,
                            modifier = Modifier.fillMaxWidth(),
                            colors = ButtonDefaults.buttonColors(containerColor = BrandIndigo)
                        ) {
                            Icon(Icons.Default.OpenInBrowser, null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Open PDF")
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedButton(
                                onClick = onDownload,
                                modifier = Modifier.weight(1f)
                            ) { Text("Download") }
                            OutlinedButton(
                                onClick = onShare,
                                modifier = Modifier.weight(1f)
                            ) { Text("Share") }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DetailRow(label: String, value: String) {
    Row(modifier = Modifier.padding(vertical = 4.dp)) {
        Text("$label: ", fontWeight = FontWeight.SemiBold, fontSize = 14.sp, color = TextStrong)
        Text(value, fontSize = 14.sp, color = TextMuted)
    }
}
