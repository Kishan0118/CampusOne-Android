package com.campusone.app.ui.components

import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.campusone.app.ui.theme.*

@Composable
fun CampusOneStatusBadge(
    text: String,
    status: CampusOneStatus,
    modifier: Modifier = Modifier
) {
    val backgroundColor = when (status) {
        CampusOneStatus.SUCCESS -> CampusOneSuccess.copy(alpha = 0.1f)
        CampusOneStatus.ERROR -> CampusOneError.copy(alpha = 0.1f)
        CampusOneStatus.WARNING -> CampusOneWarning.copy(alpha = 0.1f)
        CampusOneStatus.INFO -> CampusOnePrimary.copy(alpha = 0.1f)
    }

    val contentColor = when (status) {
        CampusOneStatus.SUCCESS -> CampusOneSuccess
        CampusOneStatus.ERROR -> CampusOneError
        CampusOneStatus.WARNING -> CampusOneWarning
        CampusOneStatus.INFO -> CampusOnePrimary
    }

    Surface(
        color = backgroundColor,
        contentColor = contentColor,
        shape = CircleShape,
        modifier = modifier
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
        )
    }
}

enum class CampusOneStatus {
    SUCCESS, ERROR, WARNING, INFO
}
