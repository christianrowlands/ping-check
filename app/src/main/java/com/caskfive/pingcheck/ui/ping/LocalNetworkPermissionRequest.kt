package com.caskfive.pingcheck.ui.ping

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect

/**
 * Shows the Android 17 local network permission prompt when [requested] becomes true.
 * [onRequestLaunched] lets the caller clear the request so it is shown once per attempt.
 */
@Composable
internal fun LocalNetworkPermissionRequest(
    requested: Boolean,
    onRequestLaunched: () -> Unit,
    onResult: (Boolean) -> Unit,
) {
    val launcher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission(),
        onResult,
    )
    LaunchedEffect(requested) {
        if (!requested) return@LaunchedEffect
        onRequestLaunched()
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.CINNAMON_BUN) {
            launcher.launch(Manifest.permission.ACCESS_LOCAL_NETWORK)
        } else {
            onResult(true)
        }
    }
}
