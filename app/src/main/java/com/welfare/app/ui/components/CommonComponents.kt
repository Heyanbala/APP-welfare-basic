package com.welfare.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.welfare.app.domain.model.Priority
import com.welfare.app.domain.model.RequestStatus
import com.welfare.app.util.DeadlineFormatter

/** Coloured pill showing the request status. */
@Composable
fun StatusBadge(status: RequestStatus) {
    val color = when (status) {
        RequestStatus.DRAFT -> Color(0xFF6E6E6E)
        RequestStatus.SUBMITTED -> Color(0xFF1976D2)
        RequestStatus.UNDER_REVIEW -> Color(0xFF7B1FA2)
        RequestStatus.ASSIGNED -> Color(0xFFEF6C00)
        RequestStatus.VISIT_COMPLETED -> Color(0xFF2E7D32)
        RequestStatus.VERIFIED -> Color(0xFF1B5E20)
        RequestStatus.ESCALATED -> Color(0xFFC62828)
    }
    Box(
        Modifier.background(color, RoundedCornerShape(50)).padding(horizontal = 10.dp, vertical = 4.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(status.display, color = Color.White, style = MaterialTheme.typography.labelSmall)
    }
}

@Composable
fun PriorityPill(priority: Priority) {
    val color = when (priority) {
        Priority.LOW -> Color(0xFF607D8B)
        Priority.MEDIUM -> Color(0xFFFFB300)
        Priority.HIGH -> Color(0xFFD32F2F)
    }
    Box(Modifier.background(color, RoundedCornerShape(50)).padding(horizontal = 8.dp, vertical = 2.dp)) {
        Text(priority.display, color = Color.White, style = MaterialTheme.typography.labelSmall)
    }
}

/** Shows "Due in 2d" or "Overdue" in a colour matching urgency. */
@Composable
fun DeadlineChip(deadlineMs: Long?) {
    if (deadlineMs == null) return
    val now = System.currentTimeMillis()
    val overdue = deadlineMs < now
    val soon = deadlineMs - now < 24 * 3600_000
    val color = when {
        overdue -> Color(0xFFC62828)
        soon -> Color(0xFFEF6C00)
        else -> Color(0xFF455A64)
    }
    Box(Modifier.background(color, RoundedCornerShape(50)).padding(horizontal = 8.dp, vertical = 2.dp)) {
        Text(DeadlineFormatter.shortLabel(deadlineMs, now),
            color = Color.White, style = MaterialTheme.typography.labelSmall)
    }
}

@Composable
fun RowChips(content: @Composable () -> Unit) {
    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) { content() }
}
