package com.campusone.app.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.campusone.app.ui.theme.CampusOneAppTheme

@Preview(showBackground = true, name = "Light Theme")
@Composable
fun ButtonsPreview() {
    CampusOneAppTheme(darkTheme = false) {
        Surface {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                CampusOnePrimaryButton(text = "Primary Button", onClick = {})
                CampusOnePrimaryButton(text = "Loading Button", onClick = {}, isLoading = true)
                CampusOneSecondaryButton(text = "Secondary Button", onClick = {})
                CampusOneTextButton(text = "Text Button", onClick = {})
                CampusOneIconButton(icon = Icons.Default.Add, onClick = {}, contentDescription = null)
            }
        }
    }
}

@Preview(showBackground = true, name = "Dark Theme")
@Composable
fun ButtonsDarkPreview() {
    CampusOneAppTheme(darkTheme = true) {
        Surface {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                CampusOnePrimaryButton(text = "Primary Button", onClick = {})
                CampusOneSecondaryButton(text = "Secondary Button", onClick = {})
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun BadgesPreview() {
    CampusOneAppTheme {
        Row(
            modifier = Modifier.padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            CampusOneStatusBadge(text = "Success", status = CampusOneStatus.SUCCESS)
            CampusOneStatusBadge(text = "Error", status = CampusOneStatus.ERROR)
            CampusOneStatusBadge(text = "Warning", status = CampusOneStatus.WARNING)
            CampusOneStatusBadge(text = "Info", status = CampusOneStatus.INFO)
        }
    }
}

@Preview(showBackground = true)
@Composable
fun CardsPreview() {
    CampusOneAppTheme {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            CampusOneCard {
                androidx.compose.material3.Text("This is a standard CampusOne card.")
            }
            CampusOneModuleCard(title = "Upcoming Classes") {
                androidx.compose.material3.Text("You have no classes today.")
            }
        }
    }
}
