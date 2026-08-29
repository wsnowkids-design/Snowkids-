package com.example.ui.dialogs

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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Headphones
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.StatusScheduledAmber

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AttachOptionsSheet(
    onDismiss: () -> Unit,
    onScheduleSelected: () -> Unit,
    onSendPhotoDemo: () -> Unit,
    onSendVoiceNoteDemo: () -> Unit,
    onSendDocDemo: () -> Unit,
    onSendLocationDemo: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState()

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        shape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 16.dp)
                .testTag("attach_options_bottom_sheet")
        ) {
            Text(
                text = "Share & Schedule",
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp,
                modifier = Modifier.padding(bottom = 16.dp)
            )

            // Row 1
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceAround
            ) {
                AttachItem(
                    title = "Schedule",
                    icon = Icons.Default.Schedule,
                    bgColor = Color(0xFFF59E0B),
                    tag = "attach_schedule_btn",
                    onClick = {
                        onDismiss()
                        onScheduleSelected()
                    }
                )

                AttachItem(
                    title = "Photo / Media",
                    icon = Icons.Default.Image,
                    bgColor = Color(0xFF9333EA),
                    tag = "attach_photo_btn",
                    onClick = {
                        onDismiss()
                        onSendPhotoDemo()
                    }
                )

                AttachItem(
                    title = "Voice Note",
                    icon = Icons.Default.Mic,
                    bgColor = Color(0xFFE11D48),
                    tag = "attach_voice_btn",
                    onClick = {
                        onDismiss()
                        onSendVoiceNoteDemo()
                    }
                )
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Row 2
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceAround
            ) {
                AttachItem(
                    title = "Document",
                    icon = Icons.Default.Description,
                    bgColor = Color(0xFF5B21B6),
                    tag = "attach_doc_btn",
                    onClick = {
                        onDismiss()
                        onSendDocDemo()
                    }
                )

                AttachItem(
                    title = "Location",
                    icon = Icons.Default.LocationOn,
                    bgColor = Color(0xFF16A34A),
                    tag = "attach_loc_btn",
                    onClick = {
                        onDismiss()
                        onSendLocationDemo()
                    }
                )

                AttachItem(
                    title = "Contact",
                    icon = Icons.Default.Person,
                    bgColor = Color(0xFF0284C7),
                    tag = "attach_contact_btn",
                    onClick = {
                        onDismiss()
                    }
                )
            }

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

@Composable
private fun AttachItem(
    title: String,
    icon: ImageVector,
    bgColor: Color,
    tag: String,
    onClick: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .clickable(onClick = onClick)
            .testTag(tag)
    ) {
        Box(
            modifier = Modifier
                .size(54.dp)
                .clip(CircleShape)
                .background(bgColor),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = title,
                tint = Color.White,
                modifier = Modifier.size(26.dp)
            )
        }
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = title,
            fontSize = 12.sp,
            fontWeight = FontWeight.Medium
        )
    }
}
