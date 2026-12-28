package com.example.ui.theme

import androidx.compose.foundation.BorderStroke
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBarItemColors
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRailItemColors
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.SegmentedButtonColors
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SelectableChipColors
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

/**
 * Centralized high-contrast selection styling for FilterChips, SegmentedButtons, and Navigation
 * controls across both Light and Dark themes so active selections are unmistakably distinct.
 */
object AppSelectionStyles {
  @Composable
  fun filterChipColors(): SelectableChipColors =
    FilterChipDefaults.filterChipColors(
      containerColor = MaterialTheme.colorScheme.surface,
      labelColor = MaterialTheme.colorScheme.onSurface,
      iconColor = MaterialTheme.colorScheme.onSurfaceVariant,
      selectedContainerColor = MaterialTheme.colorScheme.primary,
      selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
      selectedLeadingIconColor = MaterialTheme.colorScheme.onPrimary,
      selectedTrailingIconColor = MaterialTheme.colorScheme.onPrimary,
    )

  @Composable
  fun filterChipBorder(selected: Boolean, enabled: Boolean = true): BorderStroke =
    FilterChipDefaults.filterChipBorder(
      enabled = enabled,
      selected = selected,
      borderColor = MaterialTheme.colorScheme.outlineVariant,
      selectedBorderColor = MaterialTheme.colorScheme.primary,
      borderWidth = 1.dp,
      selectedBorderWidth = 1.5.dp,
    )

  @Composable
  fun inputChipColors(): SelectableChipColors =
    androidx.compose.material3.InputChipDefaults.inputChipColors(
      containerColor = MaterialTheme.colorScheme.surface,
      labelColor = MaterialTheme.colorScheme.onSurface,
      leadingIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
      trailingIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
      selectedContainerColor = MaterialTheme.colorScheme.primary,
      selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
      selectedLeadingIconColor = MaterialTheme.colorScheme.onPrimary,
      selectedTrailingIconColor = MaterialTheme.colorScheme.onPrimary,
    )

  @Composable
  fun inputChipBorder(selected: Boolean, enabled: Boolean = true): BorderStroke =
    androidx.compose.material3.InputChipDefaults.inputChipBorder(
      enabled = enabled,
      selected = selected,
      borderColor = MaterialTheme.colorScheme.outlineVariant,
      selectedBorderColor = MaterialTheme.colorScheme.primary,
      borderWidth = 1.dp,
      selectedBorderWidth = 1.5.dp,
    )

  @Composable
  fun segmentedButtonColors(): SegmentedButtonColors =
    SegmentedButtonDefaults.colors(
      activeContainerColor = MaterialTheme.colorScheme.primary,
      activeContentColor = MaterialTheme.colorScheme.onPrimary,
      activeBorderColor = MaterialTheme.colorScheme.primary,
      inactiveContainerColor = MaterialTheme.colorScheme.surface,
      inactiveContentColor = MaterialTheme.colorScheme.onSurface,
      inactiveBorderColor = MaterialTheme.colorScheme.outline,
    )

  @Composable
  fun navigationBarItemColors(): NavigationBarItemColors =
    NavigationBarItemDefaults.colors(
      selectedIconColor = MaterialTheme.colorScheme.onPrimary,
      selectedTextColor = MaterialTheme.colorScheme.primary,
      indicatorColor = MaterialTheme.colorScheme.primary,
      unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
      unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
    )

  @Composable
  fun navigationRailItemColors(): NavigationRailItemColors =
    NavigationRailItemDefaults.colors(
      selectedIconColor = MaterialTheme.colorScheme.onPrimary,
      selectedTextColor = MaterialTheme.colorScheme.primary,
      indicatorColor = MaterialTheme.colorScheme.primary,
      unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
      unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
    )
}
