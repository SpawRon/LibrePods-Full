package me.kavishdevar.librepods.presentation.screens.onboarding

import android.content.ActivityNotFoundException
import android.content.Intent
import android.widget.Toast
import android.provider.Settings
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.toShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import me.kavishdevar.librepods.R
import androidx.core.net.toUri
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.google.accompanist.permissions.ExperimentalPermissionsApi
import com.google.accompanist.permissions.isGranted
import com.google.accompanist.permissions.rememberMultiplePermissionsState
import com.google.accompanist.permissions.rememberPermissionState
import me.kavishdevar.librepods.presentation.MaterialIcons
import me.kavishdevar.librepods.presentation.components.ListItemOrientation
import me.kavishdevar.librepods.presentation.components.StyledList
import me.kavishdevar.librepods.presentation.components.StyledListItem

@OptIn(ExperimentalPermissionsApi::class)
@Composable
fun PermissionsPage(
    onBackward: () -> Unit,
    onForward: () -> Unit
) {

    val context = LocalContext.current
    val canDrawOverlays = remember { mutableStateOf(Settings.canDrawOverlays(context)) }

    val phonePermissionState = rememberMultiplePermissionsState(
        listOf("android.permission.READ_PHONE_STATE", "android.permission.ANSWER_PHONE_CALLS")
    )
    val notificationPermissionState = rememberPermissionState("android.permission.POST_NOTIFICATIONS")
    val bluetoothPermissionsState = rememberMultiplePermissionsState(
        listOf("android.permission.BLUETOOTH_CONNECT", "android.permission.BLUETOOTH_SCAN")
    )

    val lifecycleOwner = LocalLifecycleOwner.current

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                canDrawOverlays.value = Settings.canDrawOverlays(context)
            }
        }

        lifecycleOwner.lifecycle.addObserver(observer)

        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    val scrollState = rememberScrollState()

    Box(
        modifier = Modifier.background(
            color = MaterialTheme.colorScheme.surfaceContainer,
            shape = RoundedCornerShape(42.dp)
        )
    ) {
        Column(
            modifier = Modifier
                .padding(16.dp)
                .fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Column(
                modifier = Modifier.weight(1f).verticalScroll(scrollState),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                StyledList(title = stringResource(R.string.setup_required)) {
                    val animatedBluetoothIconColor by animateColorAsState(if (bluetoothPermissionsState.allPermissionsGranted) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface)
                    val animatedBluetoothContainerColor by animateColorAsState(
                        if (bluetoothPermissionsState.allPermissionsGranted) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainerHighest
                    )

                    StyledListItem(
                        name = stringResource(R.string.setup_bluetooth),
                        onClick = if (!bluetoothPermissionsState.allPermissionsGranted) {
                            {
                                bluetoothPermissionsState.launchMultiplePermissionRequest()
                            }
                        } else null,
                        description = stringResource(R.string.setup_bluetooth_hint),
                        orientation = ListItemOrientation.Vertical,
                        leadingContent = {
                            Box(
                                modifier = Modifier
                                    .size(48.dp)
                                    .background(
                                        animatedBluetoothContainerColor,
                                        MaterialShapes.SoftBurst.normalized()
                                            .toShape()
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = MaterialIcons.bluetooth,
                                    contentDescription = null,
                                    modifier = Modifier.size(24.dp),
                                    tint = animatedBluetoothIconColor
                                )
                            }
                        },
                    )
                }
                StyledList(title = stringResource(R.string.setup_optional)) {
                    val animatedNotificationsIconColor by animateColorAsState(
                        if (notificationPermissionState.status.isGranted) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface
                    )
                    val animatedNotificationsContainerColor by animateColorAsState(
                        if (notificationPermissionState.status.isGranted) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainerHighest
                    )
                    val animatedPhoneIconColor by animateColorAsState(if (phonePermissionState.allPermissionsGranted) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface)
                    val animatedPhoneContainerColor by animateColorAsState(
                        if (phonePermissionState.allPermissionsGranted) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainerHighest
                    )

                    StyledListItem(
                        name = stringResource(R.string.setup_notifications),
                        onClick = if (!notificationPermissionState.status.isGranted) {
                            {
                                notificationPermissionState.launchPermissionRequest()
                            }
                        } else null,
                        description = stringResource(R.string.setup_notifications_hint),
                        orientation = ListItemOrientation.Vertical,
                        leadingContent = {
                            Box(
                                modifier = Modifier
                                    .size(48.dp)
                                    .background(
                                        animatedNotificationsContainerColor,
                                        MaterialShapes.SoftBurst.normalized()
                                            .toShape()
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = MaterialIcons.notifications,
                                    contentDescription = null,
                                    modifier = Modifier.size(24.dp),
                                    tint = animatedNotificationsIconColor
                                )
                            }
                        },
                    )
                    StyledListItem(
                        name = stringResource(R.string.phone),
                        onClick = if (!phonePermissionState.allPermissionsGranted) {
                            {
                                phonePermissionState.launchMultiplePermissionRequest()
                            }
                        } else null,
                        description = stringResource(R.string.setup_phone_hint),
                        orientation = ListItemOrientation.Vertical,
                        leadingContent = {
                            Box(
                                modifier = Modifier
                                    .size(48.dp)
                                    .background(
                                        animatedPhoneContainerColor,
                                        MaterialShapes.SoftBurst.normalized()
                                            .toShape()
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = MaterialIcons.call,
                                    contentDescription = null,
                                    modifier = Modifier.size(24.dp),
                                    tint = animatedPhoneIconColor
                                )
                            }
                        },
                    )
                }

                val animatedOverlayIconColor by animateColorAsState(if (canDrawOverlays.value) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface)
                val animatedOverlayContainerColor by animateColorAsState(if (canDrawOverlays.value) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainerHighest)

                StyledListItem(
                    name = stringResource(R.string.setup_overlay),
                    onClick = if (!canDrawOverlays.value) {
                        {
                            val intent = Intent(
                                Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                                "package:${context.packageName}".toUri()
                            )
                            try {
                                context.startActivity(intent)
                            } catch (_: ActivityNotFoundException) {
                                Toast.makeText(context, R.string.setup_overlay_unavailable, Toast.LENGTH_LONG).show()
                            } catch (_: SecurityException) {
                                Toast.makeText(context, R.string.setup_overlay_unavailable, Toast.LENGTH_LONG).show()
                            }
                        }
                    } else null,
                    description = stringResource(R.string.setup_overlay_hint),
                    orientation = ListItemOrientation.Vertical,
                    leadingContent = {
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .background(
                                    animatedOverlayContainerColor,
                                    MaterialShapes.SoftBurst.normalized()
                                        .toShape()
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = MaterialIcons.stack,
                                contentDescription = null,
                                modifier = Modifier.size(24.dp),
                                tint = animatedOverlayIconColor
                            )
                        }
                    },
                )

            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilledIconButton(
                    onClick = onBackward,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .size(IconButtonDefaults.mediumContainerSize(IconButtonDefaults.IconButtonWidthOption.Narrow)),
                    shape = IconButtonDefaults.mediumRoundShape
                ) {
                    Icon(
                        Icons.AutoMirrored.Default.ArrowBack,
                        contentDescription = stringResource(R.string.setup_back),
                        modifier = Modifier.size(IconButtonDefaults.mediumIconSize),
                    )
                }
                Button(
                    onClick = {
                        if (bluetoothPermissionsState.allPermissionsGranted) onForward()
                        else bluetoothPermissionsState.launchMultiplePermissionRequest()
                    },
                    modifier = Modifier
                        .height(IconButtonDefaults.mediumContainerSize(IconButtonDefaults.IconButtonWidthOption.Narrow).height)
                        .weight(1f)
                ) {
                    Text(
                        text = stringResource(
                            if (bluetoothPermissionsState.allPermissionsGranted) R.string.setup_next
                            else R.string.setup_allow_bluetooth
                        ),
                        style = MaterialTheme.typography.labelMedium
                    )
                }
            }
        }
    }
}
