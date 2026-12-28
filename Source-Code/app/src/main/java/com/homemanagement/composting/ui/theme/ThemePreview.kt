package com.homemanagement.composting.ui.theme

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.homemanagement.composting.ui.components.buttons.OutlinedActionButton
import com.homemanagement.composting.ui.components.buttons.PrimaryButton
import com.homemanagement.composting.ui.components.buttons.SecondaryButton
import com.homemanagement.composting.ui.components.cards.AppCard
import com.homemanagement.composting.ui.components.icons.AppIcon
import com.homemanagement.composting.ui.components.icons.AppIconButton
import com.homemanagement.composting.ui.components.icons.AppIcons
import com.homemanagement.composting.ui.components.inputs.AppTextField
import com.homemanagement.composting.ui.components.progress.AppCircularProgressIndicator
import com.homemanagement.composting.ui.components.progress.AppLinearProgressIndicator

@Preview(showBackground = true, name = "Eco Theme Components")
@Composable
private fun EcoThemeComponentsPreview() {
    HomeManagementTheme(darkTheme = false, dynamicColor = false) {
        Surface(color = MaterialTheme.colorScheme.background) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(Spacing.md),
                verticalArrangement = Arrangement.spacedBy(Spacing.md)
            ) {
                Text(
                    text = "Home Management",
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    text = "Eco-friendly Material 3 components",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Row(
                    horizontalArrangement = Arrangement.spacedBy(Spacing.sm),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    AppIconButton(
                        icon = AppIcons.Compost,
                        contentDescription = "Compost",
                        onClick = {}
                    )
                    AppIconButton(
                        icon = AppIcons.Notifications,
                        contentDescription = "Reminders",
                        onClick = {},
                        tint = MaterialTheme.colorScheme.secondary
                    )
                    AppCircularProgressIndicator(size = 28.dp)
                }
                AppCard(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier.padding(Spacing.md),
                        verticalArrangement = Arrangement.spacedBy(Spacing.sm)
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(Spacing.sm),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            AppIcon(
                                imageVector = AppIcons.Eco,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = "Compost progress",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                        AppLinearProgressIndicator(progress = 0.65f)
                    }
                }
                AppTextField(
                    value = "",
                    onValueChange = {},
                    label = "Waste weight (kg)",
                    placeholder = "e.g. 0.5",
                    leadingIcon = {
                        AppIcon(imageVector = AppIcons.Recycling, contentDescription = null)
                    },
                    supportingText = "Enter kitchen waste weight"
                )
                Row(horizontalArrangement = Arrangement.spacedBy(Spacing.sm)) {
                    PrimaryButton(text = "Save", onClick = {}, icon = AppIcons.CheckCircle)
                    SecondaryButton(text = "Cancel", onClick = {})
                }
                OutlinedActionButton(text = "View details", onClick = {}, icon = AppIcons.Info)
            }
        }
    }
}
