
package com.example.unisalud_app.view

import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import android.content.pm.PackageManager
import com.example.unisalud_app.R
import com.example.unisalud_app.model.IncapacidadItem
import com.example.unisalud_app.model.ScheduleItem
import com.example.unisalud_app.util.NotificationHelper
import com.example.unisalud_app.util.ScheduleValidator
import com.example.unisalud_app.util.LanguageManager

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StudentDashboardScreen(
    studentEmail: String,
    schedule: List<ScheduleItem> = emptyList(),
    incapacidades: List<IncapacidadItem> = emptyList(),
    onNavigateToUpload: () -> Unit,
    onViewFullSchedule: () -> Unit = {},
    onDeletePending: (String) -> Unit = {},
    onLogout: () -> Unit,
    notificationsEnabled: Boolean,
    onNotificationsEnabledChange: (Boolean) -> Unit,
    darkModeEnabled: Boolean,
    onDarkModeChange: (Boolean) -> Unit
) {
    val context = LocalContext.current

    var selectedTab by remember { mutableIntStateOf(0) }
    var expandedFilter by remember { mutableStateOf(false) }
    var selectedFilter by remember { mutableStateOf("ALL") }

    val notificationPermissionLauncher =
        rememberLauncherForActivityResult(
            contract = ActivityResultContracts.RequestPermission()
        ) { isGranted ->
            onNotificationsEnabledChange(isGranted)
        }

    val dayOfWeekNum = java.util.Calendar.getInstance()
        .get(java.util.Calendar.DAY_OF_WEEK)

    val todayName = when (dayOfWeekNum) {
        java.util.Calendar.MONDAY -> stringResource(R.string.day_monday)
        java.util.Calendar.TUESDAY -> stringResource(R.string.day_tuesday)
        java.util.Calendar.WEDNESDAY -> stringResource(R.string.day_wednesday)
        java.util.Calendar.THURSDAY -> stringResource(R.string.day_thursday)
        java.util.Calendar.FRIDAY -> stringResource(R.string.day_friday)
        java.util.Calendar.SATURDAY -> stringResource(R.string.day_saturday)
        else -> stringResource(R.string.day_sunday)
    }

    val spanishDayName = when (dayOfWeekNum) {
        java.util.Calendar.MONDAY -> "Lunes"
        java.util.Calendar.TUESDAY -> "Martes"
        java.util.Calendar.WEDNESDAY -> "Miércoles"
        java.util.Calendar.THURSDAY -> "Jueves"
        java.util.Calendar.FRIDAY -> "Viernes"
        java.util.Calendar.SATURDAY -> "Sábado"
        else -> "Domingo"
    }

    val todaysSchedule = remember(schedule, spanishDayName, todayName) {
        ScheduleValidator.sortScheduleItems(
            schedule.filter {
                it.dayOfWeek.equals(spanishDayName, ignoreCase = true) ||
                        it.dayOfWeek.equals(todayName, ignoreCase = true)
            }
        )
    }

    val filteredIncapacidades = remember(incapacidades, selectedFilter) {
        when (selectedFilter) {
            "APPROVED" -> incapacidades.filter {
                it.status.trim().equals("Aprobada", ignoreCase = true) ||
                        it.status.trim().equals("Approved", ignoreCase = true)
            }

            "REJECTED" -> incapacidades.filter {
                it.status.trim().equals("Rechazada", ignoreCase = true) ||
                        it.status.trim().equals("Rejected", ignoreCase = true) ||
                        it.status.trim().equals("Denegada", ignoreCase = true)
            }

            "PENDING" -> incapacidades.filter {
                it.status.trim().equals("Pendiente", ignoreCase = true) ||
                        it.status.trim().equals("Pending", ignoreCase = true)
            }

            else -> incapacidades
        }
    }

    val screenTitle = when (selectedTab) {
        0 -> stringResource(R.string.screen_my_schedule)
        1 -> stringResource(R.string.screen_my_incapacidades)
        else -> stringResource(R.string.settings_title)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = screenTitle,
                            style = MaterialTheme.typography.titleMedium
                        )
                        Text(
                            text = studentEmail,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f)
                        )
                    }
                },
                actions = {
                    IconButton(
                        onClick = {
                            NotificationHelper.showIncapacidadNotification(
                                context,
                                context.getString(R.string.test_notification_title),
                                context.getString(R.string.test_notification_message)
                            )
                        }
                    ) {
                        Icon(
                            Icons.Default.NotificationsActive,
                            contentDescription = stringResource(R.string.test_notification)
                        )
                    }

                    IconButton(onClick = onLogout) {
                        Icon(
                            Icons.AutoMirrored.Filled.Logout,
                            contentDescription = stringResource(R.string.logout)
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer
                )
            )
        },
        bottomBar = {
            NavigationBar {
                NavigationBarItem(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    icon = {
                        Icon(Icons.Default.CalendarMonth, contentDescription = null)
                    },
                    label = {
                        Text(stringResource(R.string.tab_schedule))
                    }
                )

                NavigationBarItem(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    icon = {
                        Icon(Icons.Default.Description, contentDescription = null)
                    },
                    label = {
                        Text(stringResource(R.string.tab_incapacidades))
                    }
                )

                NavigationBarItem(
                    selected = selectedTab == 2,
                    onClick = { selectedTab = 2 },
                    icon = {
                        Icon(Icons.Default.Settings, contentDescription = null)
                    },
                    label = {
                        Text(stringResource(R.string.settings_title))
                    }
                )
            }
        },
        floatingActionButton = {
            if (selectedTab == 1) {
                ExtendedFloatingActionButton(
                    onClick = onNavigateToUpload,
                    icon = {
                        Icon(Icons.Default.Add, contentDescription = null)
                    },
                    text = {
                        Text(stringResource(R.string.upload_incapacidad_fab))
                    },
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                )
            }
        }
    ) { innerPadding ->

        when (selectedTab) {

            // VISTA 1: HORARIO
            0 -> {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    item {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.surfaceVariant
                            )
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(
                                            Icons.Default.Today,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.primary
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(
                                            text = stringResource(
                                                R.string.today_schedule_title,
                                                todayName
                                            ),
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.height(12.dp))

                                if (schedule.isEmpty()) {
                                    Text(
                                        stringResource(R.string.no_schedule_config),
                                        color = MaterialTheme.colorScheme.error
                                    )
                                } else if (todaysSchedule.isEmpty()) {
                                    Text(
                                        stringResource(
                                            R.string.no_classes_today,
                                            todayName
                                        )
                                    )
                                } else {
                                    todaysSchedule.forEach { item ->
                                        Surface(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(vertical = 4.dp),
                                            shape = RoundedCornerShape(12.dp),
                                            color = MaterialTheme.colorScheme.surface
                                        ) {
                                            Column(modifier = Modifier.padding(14.dp)) {
                                                Text(
                                                    text = item.subjectName,
                                                    fontWeight = FontWeight.Bold,
                                                    style = MaterialTheme.typography.titleMedium
                                                )

                                                Spacer(modifier = Modifier.height(6.dp))

                                                Row(verticalAlignment = Alignment.CenterVertically) {
                                                    Icon(
                                                        Icons.Default.Schedule,
                                                        contentDescription = null,
                                                        modifier = Modifier.size(16.dp),
                                                        tint = MaterialTheme.colorScheme.primary
                                                    )
                                                    Spacer(modifier = Modifier.width(6.dp))
                                                    Text(
                                                        "${item.startTime} - ${item.endTime}",
                                                        fontWeight = FontWeight.SemiBold
                                                    )
                                                }

                                                if (item.room.isNotBlank()) {
                                                    Spacer(modifier = Modifier.height(4.dp))
                                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                                        Icon(
                                                            Icons.Default.Room,
                                                            contentDescription = null,
                                                            modifier = Modifier.size(16.dp)
                                                        )
                                                        Spacer(modifier = Modifier.width(6.dp))
                                                        Text(
                                                            item.room,
                                                            style = MaterialTheme.typography.bodySmall
                                                        )
                                                    }
                                                }

                                                if (item.professorName.isNotBlank()) {
                                                    Spacer(modifier = Modifier.height(4.dp))
                                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                                        Icon(
                                                            Icons.Default.Person,
                                                            contentDescription = null,
                                                            modifier = Modifier.size(16.dp)
                                                        )
                                                        Spacer(modifier = Modifier.width(6.dp))
                                                        Text(
                                                            item.professorName,
                                                            style = MaterialTheme.typography.bodySmall
                                                        )
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }

                                Spacer(modifier = Modifier.height(12.dp))

                                Button(
                                    onClick = onViewFullSchedule,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Icon(Icons.Default.CalendarMonth, contentDescription = null)
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(stringResource(R.string.view_full_schedule))
                                }
                            }
                        }
                    }
                }
            }

            // VISTA 2: INCAPACIDADES
            1 -> {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item {
                        Text(
                            text = stringResource(R.string.incapacidades_status_title),
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    item {
                        ExposedDropdownMenuBox(
                            expanded = expandedFilter,
                            onExpandedChange = {
                                expandedFilter = !expandedFilter
                            }
                        ) {
                            val selectedFilterLabel = when (selectedFilter) {
                                "APPROVED" -> stringResource(R.string.filter_approved)
                                "REJECTED" -> stringResource(R.string.filter_rejected)
                                "PENDING" -> stringResource(R.string.filter_pending)
                                else -> stringResource(R.string.filter_all)
                            }

                            OutlinedTextField(
                                value = selectedFilterLabel,
                                onValueChange = {},
                                readOnly = true,
                                label = {
                                    Text(stringResource(R.string.filter_by_status))
                                },
                                trailingIcon = {
                                    ExposedDropdownMenuDefaults.TrailingIcon(
                                        expanded = expandedFilter
                                    )
                                },
                                modifier = Modifier
                                    .menuAnchor()
                                    .fillMaxWidth()
                            )

                            ExposedDropdownMenu(
                                expanded = expandedFilter,
                                onDismissRequest = {
                                    expandedFilter = false
                                }
                            ) {
                                listOf(
                                    "ALL" to R.string.filter_all,
                                    "APPROVED" to R.string.filter_approved,
                                    "REJECTED" to R.string.filter_rejected,
                                    "PENDING" to R.string.filter_pending
                                ).forEach { (option, labelRes) ->
                                    DropdownMenuItem(
                                        text = { Text(stringResource(labelRes)) },
                                        onClick = {
                                            selectedFilter = option
                                            expandedFilter = false
                                        }
                                    )
                                }
                            }
                        }
                    }

                    if (filteredIncapacidades.isEmpty()) {
                        item {
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                colors = CardDefaults.cardColors(
                                    containerColor = MaterialTheme.colorScheme.surfaceVariant
                                )
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(24.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Icon(
                                        Icons.Default.Description,
                                        contentDescription = null,
                                        modifier = Modifier.size(40.dp),
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Text(
                                        if (incapacidades.isEmpty()) {
                                            stringResource(R.string.no_incapacidades_yet)
                                        } else {
                                            stringResource(R.string.no_incapacidades_for_status)
                                        },
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    } else {
                        items(filteredIncapacidades) { inc ->
                            IncapacidadCard(
                                incapacidad = inc,
                                onDeletePending = onDeletePending
                            )
                        }
                    }

                    item {
                        Spacer(modifier = Modifier.height(80.dp))
                    }
                }
            }

            // VISTA 3: AJUSTES
            2 -> {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    item {
                        Text(
                            text = stringResource(R.string.settings_title),
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    // NOTIFICACIONES
                    item {
                        Card(modifier = Modifier.fillMaxWidth()) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = stringResource(R.string.notifications_title),
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = stringResource(R.string.notifications_description),
                                        style = MaterialTheme.typography.bodySmall
                                    )
                                }

                                Switch(
                                    checked = notificationsEnabled,
                                    onCheckedChange = { enabled ->
                                        if (!enabled) {
                                            onNotificationsEnabledChange(false)
                                        } else if (
                                            Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU
                                        ) {
                                            val permissionGranted =
                                                ContextCompat.checkSelfPermission(
                                                    context,
                                                    android.Manifest.permission.POST_NOTIFICATIONS
                                                ) == PackageManager.PERMISSION_GRANTED

                                            if (permissionGranted) {
                                                onNotificationsEnabledChange(true)
                                            } else {
                                                notificationPermissionLauncher.launch(
                                                    android.Manifest.permission.POST_NOTIFICATIONS
                                                )
                                            }
                                        } else {
                                            onNotificationsEnabledChange(true)
                                        }
                                    }
                                )
                            }
                        }
                    }

                    // MODO OSCURO
                    item {
                        Card(modifier = Modifier.fillMaxWidth()) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = stringResource(R.string.dark_mode_title),
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = stringResource(R.string.dark_mode_description),
                                        style = MaterialTheme.typography.bodySmall
                                    )
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Text(
                                        text = if (darkModeEnabled) {
                                            stringResource(R.string.dark_mode_label)
                                        } else {
                                            stringResource(R.string.light_mode_label)
                                        },
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }

                                Switch(
                                    checked = darkModeEnabled,
                                    onCheckedChange = onDarkModeChange
                                )
                            }
                        }
                    }

                    // IDIOMA
                    item {
                        Card(modifier = Modifier.fillMaxWidth()) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Text(
                                    text = stringResource(R.string.language_title),
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )

                                Text(
                                    text = stringResource(R.string.language_description),
                                    style = MaterialTheme.typography.bodyMedium
                                )

                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    RadioButton(
                                        selected = LanguageManager.getSelectedLanguage(context) == "es",
                                        onClick = {
                                            LanguageManager.changeLanguage(context, "es")
                                        }
                                    )
                                    Text(stringResource(R.string.language_spanish))
                                }

                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    RadioButton(
                                        selected = LanguageManager.getSelectedLanguage(context) == "en",
                                        onClick = {
                                            LanguageManager.changeLanguage(context, "en")
                                        }
                                    )
                                    Text(stringResource(R.string.language_english))
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun IncapacidadCard(
    incapacidad: IncapacidadItem,
    onDeletePending: (String) -> Unit = {}
) {
    var showDeleteDialog by remember { mutableStateOf(false) }

    val isPending = incapacidad.status.trim().let {
        it.equals("Pendiente", ignoreCase = true) ||
                it.equals("Pending", ignoreCase = true)
    }

    val translatedStatus = when (incapacidad.status.trim().lowercase()) {
        "aprobada", "approved" -> stringResource(R.string.status_approved)
        "rechazada", "rejected", "denegada" -> stringResource(R.string.status_rejected)
        else -> stringResource(R.string.status_pending)
    }

    val statusColor = when (incapacidad.status.trim().lowercase()) {
        "aprobada", "approved" -> Color(0xFF2E7D32)
        "rechazada", "rejected", "denegada" -> Color(0xFFC62828)
        else -> Color(0xFFEF6C00)
    }

    val statusContainer = when (incapacidad.status.trim().lowercase()) {
        "aprobada", "approved" -> Color(0xFFE8F5E9)
        "rechazada", "rejected", "denegada" -> Color(0xFFFFEBEE)
        else -> Color(0xFFFFF3E0)
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = stringResource(R.string.radicado_label, incapacidad.id),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(1f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Spacer(modifier = Modifier.width(8.dp))

                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = statusContainer
                ) {
                    Text(
                        text = translatedStatus,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        color = statusColor,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.DateRange,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp),
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = stringResource(
                        R.string.date_range_label,
                        incapacidad.startDate,
                        incapacidad.endDate
                    ),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Spacer(modifier = Modifier.height(6.dp))

            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.Description,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp),
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = stringResource(
                        R.string.file_label,
                        incapacidad.photoPlaceholder
                    ),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            if (incapacidad.observations.isNotEmpty()) {
                Spacer(modifier = Modifier.height(10.dp))
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(
                        text = stringResource(
                            R.string.medical_observation_label,
                            incapacidad.observations
                        ),
                        modifier = Modifier.padding(10.dp),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            if (isPending) {
                Spacer(modifier = Modifier.height(12.dp))

                OutlinedButton(
                    onClick = { showDeleteDialog = true },
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.outlinedButtonColors(
                        contentColor = MaterialTheme.colorScheme.error
                    )
                ) {
                    Icon(
                        imageVector = Icons.Default.Delete,
                        contentDescription = null
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(stringResource(R.string.delete_request))
                }
            }

            if (showDeleteDialog) {
                AlertDialog(
                    onDismissRequest = {
                        showDeleteDialog = false
                    },
                    title = {
                        Text(stringResource(R.string.delete_request))
                    },
                    text = {
                        Text(stringResource(R.string.delete_request_confirmation))
                    },
                    confirmButton = {
                        TextButton(
                            onClick = {
                                showDeleteDialog = false
                                onDeletePending(incapacidad.id)
                            },
                            colors = ButtonDefaults.textButtonColors(
                                contentColor = MaterialTheme.colorScheme.error
                            )
                        ) {
                            Text(stringResource(R.string.confirm_delete))
                        }
                    },
                    dismissButton = {
                        TextButton(
                            onClick = {
                                showDeleteDialog = false
                            }
                        ) {
                            Text(stringResource(R.string.cancel))
                        }
                    }
                )
            }
        }
    }
}
