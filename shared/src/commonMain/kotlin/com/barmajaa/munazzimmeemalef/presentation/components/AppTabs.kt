package com.barmajaa.munazzimmeemalef.presentation.components

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Tab
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.barmajaa.munazzimmeemalef.presentation.components.AppText as Text

@Composable
fun AppTabs(
    tabs: List<String>,
    selectedIndex: Int,
    onTabSelected: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    if (tabs.isEmpty()) return

    val validSelectedIndex = selectedIndex.takeIf { it in tabs.indices } ?: 0
    PrimaryTabRow(
        selectedTabIndex = validSelectedIndex,
        modifier = modifier,
        containerColor = MaterialTheme.colorScheme.surface,
        contentColor = MaterialTheme.colorScheme.primary,
    ) {
        tabs.forEachIndexed { index, title ->
            Tab(
                selected = index == validSelectedIndex,
                onClick = { onTabSelected(index) },
                text = { Text(text = title) },
                selectedContentColor = MaterialTheme.colorScheme.primary,
                unselectedContentColor = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}