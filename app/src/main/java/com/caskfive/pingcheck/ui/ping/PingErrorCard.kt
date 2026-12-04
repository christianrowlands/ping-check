package com.caskfive.pingcheck.ui.ping

import android.content.Intent
import android.net.Uri
import android.provider.Settings
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp

@Composable
internal fun PingErrorCard(error: PingError, onRetry: () -> Unit) {
    val context = LocalContext.current
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.errorContainer,
        ),
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(
                text = error.message,
                color = MaterialTheme.colorScheme.onErrorContainer,
                style = MaterialTheme.typography.bodyMedium,
            )

            // Error-specific guidance
            when (error) {
                PingError.NoNetwork -> {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Check your Wi-Fi or mobile data connection.",
                        color = MaterialTheme.colorScheme.onErrorContainer,
                        style = MaterialTheme.typography.bodySmall,
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    TextButton(onClick = {
                        val intent = Intent(Settings.ACTION_WIRELESS_SETTINGS)
                        context.startActivity(intent)
                    }) {
                        Text("Open Network Settings")
                    }
                }

                is PingError.DnsFailure -> {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Please verify the hostname is spelled correctly and try again.",
                        color = MaterialTheme.colorScheme.onErrorContainer,
                        style = MaterialTheme.typography.bodySmall,
                    )
                }

                PingError.NoPingBinary -> {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "The ping binary is not available on this device. This can happen on some manufacturer-customized Android builds. Try restarting the app or device.",
                        color = MaterialTheme.colorScheme.onErrorContainer,
                        style = MaterialTheme.typography.bodySmall,
                    )
                }

                PingError.LocalNetworkPermissionDenied -> {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Android needs your permission before PingCheck can reach devices on your local network, such as your router. In App Settings, open Permissions, allow Nearby devices, then retry.",
                        color = MaterialTheme.colorScheme.onErrorContainer,
                        style = MaterialTheme.typography.bodySmall,
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    TextButton(onClick = {
                        val intent = Intent(
                            Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                            Uri.fromParts("package", context.packageName, null),
                        )
                        context.startActivity(intent)
                    }) {
                        Text("Open App Settings")
                    }
                }

                is PingError.General -> {
                    // No additional guidance for general errors
                }
            }

            Spacer(modifier = Modifier.height(4.dp))
            TextButton(onClick = onRetry) {
                Text("Retry")
            }
        }
    }
}
