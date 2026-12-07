package com.example.almatyplaces.presentation.list

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.almatyplaces.R
import com.example.almatyplaces.presentation.theme.AlmatyPlacesTheme
import com.example.almatyplaces.presentation.theme.Spacing

/**
 * Stateless banner. The permission request itself is started by the caller:
 * [onRequestLocation] asks for the permission, [onOpenAppSettings] opens the system settings.
 */
@Composable
fun NearMeBanner(
    state: NearMeState,
    onRequestLocation: () -> Unit,
    onOpenAppSettings: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.fillMaxWidth()) {
        when (state) {
            NearMeState.Idle -> TextButton(onClick = onRequestLocation) {
                Icon(Icons.Default.LocationOn, contentDescription = null)
                Spacer(Modifier.width(Spacing.s))
                Text(stringResource(R.string.near_me_action))
            }

            NearMeState.Loading -> Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(vertical = Spacing.s)
            ) {
                CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                Spacer(Modifier.width(Spacing.s))
                Text(stringResource(R.string.near_me_loading), style = MaterialTheme.typography.bodyMedium)
            }

            is NearMeState.Success -> Text(
                text = stringResource(R.string.near_me_result, state.city),
                style = MaterialTheme.typography.bodyLarge,
                modifier = Modifier.padding(vertical = Spacing.s)
            )

            NearMeState.PermissionDenied -> {
                Text(
                    text = stringResource(R.string.near_me_rationale),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Row(horizontalArrangement = Arrangement.spacedBy(Spacing.s)) {
                    TextButton(onClick = onRequestLocation) { Text(stringResource(R.string.near_me_allow)) }
                    TextButton(onClick = onOpenAppSettings) {
                        Text(stringResource(R.string.action_open_settings))
                    }
                }
            }

            is NearMeState.Error -> {
                Text(
                    text = stringResource(state.messageRes),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.error
                )
                TextButton(onClick = onRequestLocation) { Text(stringResource(R.string.action_retry)) }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun NearMeBannerDeniedPreview() {
    AlmatyPlacesTheme {
        NearMeBanner(NearMeState.PermissionDenied, onRequestLocation = {}, onOpenAppSettings = {})
    }
}
