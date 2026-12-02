
package com.example.unisalud_app.view

import android.Manifest
import android.content.pm.PackageManager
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
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.example.unisalud_app.R
import com.example.unisalud_app.model.IncapacidadItem
import com.example.unisalud_app.ui.theme.UniSalud_AppTheme
import com.example.unisalud_app.util.AppSettingsManager
import com.example.unisalud_app.util.LanguageManager
import com.example.unisalud_app.util.ReportExporter

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DoctorDashboardScreen(
    doctorEmail: String,
    incapacidades: List<IncapacidadItem> = emptyList(),
    onSelectIncapacidad: (IncapacidadItem) -> Unit,
    onLogout: () -> Unit
) {
    val context = LocalContext.current

    var selectedTab by remember { mutableIntStateOf(0) }
    var searchQuery by remember { mutableStateOf("") }

    var selectedFilter by remember { mutableStateOf("Todas") }
    var expandedFilter by remember { mutableStateOf(false) }

    var notificationsEnabled by remember {
        mutableStateOf(
            AppSettingsManager.areNotificationsEnabled(context)
        )
    }

    var darkModeEnabled by remember {
        mutableStateOf(
            AppSettingsManager.isDarkModeEnabled(context)
        )
    }

    val notificationPermissionLauncher =
        rememberLauncherForActivityResult(
            contract = ActivityResultContracts.RequestPermission()
        ) { granted ->
            notificationsEnabled = granted
            AppSettingsManager.setNotificationsEnabled(context, granted)
        }

    val filterOptions = listOf(
        "Todas" to R.string.filter_all,
        "Pendientes" to R.string.filter_pending,
        "Aprobadas" to R.string.filter_approved,
        "Rechazadas" to R.string.filter_rejected
    )

    val filteredList = incapacidades.filter { incapacidad ->

        val matchesSearch =
            incapacidad.studentName.contains(searchQuery, ignoreCase = true) ||
                    incapacidad.studentCode.contains(searchQuery, ignoreCase = true) ||
                    incapacidad.status.contains(searchQuery, ignoreCase = true)

        val matchesFilter = when (selectedFilter) {
            "Pendientes" ->
                incapacidad.status.equals("Pendiente", ignoreCase = true)

            "Aprobadas" ->
                incapacidad.status.equals("Aprobada", ignoreCase = true)

            "Rechazadas" ->
                incapacidad.status.equals("Rechazada", ignoreCase = true)

            else -> true
        }

        matchesSearch && matchesFilter
    }

    UniSalud_AppTheme(darkTheme = darkModeEnabled) {

        Scaffold(
            topBar = {
                TopAppBar(
                    title = {
                        Column {
                            Text(
                                text = stringResource(R.string.doctor_panel_title),
                                style = MaterialTheme.typography.titleMedium
                            )
                            Text(
                                text = doctorEmail,
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                    },
                    actions = {
                        IconButton(onClick = onLogout) {
                            Icon(
                                Icons.AutoMirrored.Filled.Logout,
                                contentDescription = stringResource(R.string.logout)
                            )
                        }
                    }
                )
            },
            bottomBar = {
                NavigationBar {

                    NavigationBarItem(
                        selected = selectedTab == 0,
                        onClick = { selectedTab = 0 },
                        icon = {
                            Icon(Icons.Default.Description, contentDescription = null)
                        },
                        label = {
                            Text(stringResource(R.string.doctor_tab_incapacidades))
                        }
                    )

                    NavigationBarItem(
                        selected = selectedTab == 1,
                        onClick = { selectedTab = 1 },
                        icon = {
                            Icon(Icons.Default.PictureAsPdf, contentDescription = null)
                        },
                        label = {
                            Text(stringResource(R.string.doctor_tab_reports))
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
            }
        ) { innerPadding ->

            when (selectedTab) {

                // INCAPACIDADES
                0 -> {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {

                        OutlinedTextField(
                            value = searchQuery,
                            onValueChange = { searchQuery = it },
                            label = {
                                Text(stringResource(R.string.search_placeholder))
                            },
                            leadingIcon = {
                                Icon(Icons.Default.Search, contentDescription = null)
                            },
                            trailingIcon = {
                                if (searchQuery.isNotEmpty()) {
                                    IconButton(onClick = { searchQuery = "" }) {
                                        Icon(
                                            Icons.Default.Clear,
                                            contentDescription = stringResource(
                                                R.string.doctor_clear_search
                                            )
                                        )
                                    }
                                }
                            },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp)
                        )

                        Text(
                            text = stringResource(R.string.doctor_filter_title),
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )

                        ExposedDropdownMenuBox(
                            expanded = expandedFilter,
                            onExpandedChange = {
                                expandedFilter = !expandedFilter
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            OutlinedTextField(
                                value = stringResource(
                                    filterOptions.first { it.first == selectedFilter }.second
                                ),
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
                                    .fillMaxWidth(),
                                shape = RoundedCornerShape(12.dp)
                            )

                            ExposedDropdownMenu(
                                expanded = expandedFilter,
                                onDismissRequest = {
                                    expandedFilter = false
                                }
                            ) {
                                filterOptions.forEach { option ->
                                    DropdownMenuItem(
                                        text = {
                                            Text(stringResource(option.second))
                                        },
                                        onClick = {
                                            selectedFilter = option.first
                                            expandedFilter = false
                                        }
                                    )
                                }
                            }
                        }

                        Text(
                            text = stringResource(
                                R.string.doctor_requests_found,
                                filteredList.size
                            ),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )

                        if (filteredList.isEmpty()) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .weight(1f),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = stringResource(R.string.doctor_no_requests),
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        } else {
                            LazyColumn(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                items(filteredList) { incapacidad ->
                                    DoctorIncapacidadCard(
                                        incapacidad = incapacidad,
                                        onClick = {
                                            onSelectIncapacidad(incapacidad)
                                        }
                                    )
                                }
                            }
                        }
                    }
                }

                // REPORTES PDF
                1 -> {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                            .padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(20.dp)
                    ) {
                        Text(
                            text = stringResource(R.string.doctor_reports_title),
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold
                        )

                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp)
                        ) {
                            Column(
                                modifier = Modifier.padding(20.dp),
                                verticalArrangement = Arrangement.spacedBy(16.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.PictureAsPdf,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(48.dp)
                                )

                                Text(
                                    text = stringResource(R.string.doctor_monthly_report),
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Bold
                                )

                                Text(
                                    text = stringResource(R.string.doctor_report_description),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )

                                Button(
                                    onClick = {
                                        ReportExporter.exportMonthlyDoctorReport(
                                            context,
                                            doctorEmail,
                                            incapacidades
                                        )
                                    },
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Icon(
                                        Icons.Default.Download,
                                        contentDescription = null
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(stringResource(R.string.doctor_generate_pdf))
                                }
                            }
                        }
                    }
                }

                // AJUSTES
                2 -> {
                    val selectedLanguage =
                        LanguageManager.getSelectedLanguage(context)

                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                            .padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        Text(
                            text = stringResource(R.string.settings_title),
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold
                        )

                        // NOTIFICACIONES
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = stringResource(R.string.notifications_title),
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = stringResource(R.string.notifications_description),
                                        style = MaterialTheme.typography.bodySmall
                                    )
                                }

                                Switch(
                                    checked = notificationsEnabled,
                                    onCheckedChange = { enabled ->
                                        if (
                                            enabled &&
                                            Build.VERSION.SDK_INT >= 33 &&
                                            ContextCompat.checkSelfPermission(
                                                context,
                                                Manifest.permission.POST_NOTIFICATIONS
                                            ) != PackageManager.PERMISSION_GRANTED
                                        ) {
                                            notificationPermissionLauncher.launch(
                                                Manifest.permission.POST_NOTIFICATIONS
                                            )
                                        } else {
                                            notificationsEnabled = enabled
                                            AppSettingsManager.setNotificationsEnabled(
                                                context,
                                                enabled
                                            )
                                        }
                                    }
                                )
                            }
                        }

                        // MODO OSCURO
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = stringResource(R.string.dark_mode_title),
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = stringResource(R.string.dark_mode_description),
                                        style = MaterialTheme.typography.bodySmall
                                    )
                                }

                                Switch(
                                    checked = darkModeEnabled,
                                    onCheckedChange = { enabled ->
                                        darkModeEnabled = enabled
                                        AppSettingsManager.setDarkModeEnabled(
                                            context,
                                            enabled
                                        )
                                    }
                                )
                            }
                        }

                        // IDIOMA
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp)
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = stringResource(R.string.language_title),
                                    fontWeight = FontWeight.Bold
                                )

                                Text(
                                    text = stringResource(R.string.language_description),
                                    style = MaterialTheme.typography.bodySmall
                                )

                                Row(
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    RadioButton(
                                        selected = selectedLanguage == "es",
                                        onClick = {
                                            LanguageManager.changeLanguage(
                                                context,
                                                "es"
                                            )
                                        }
                                    )
                                    Text(stringResource(R.string.language_spanish))
                                }

                                Row(
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    RadioButton(
                                        selected = selectedLanguage == "en",
                                        onClick = {
                                            LanguageManager.changeLanguage(
                                                context,
                                                "en"
                                            )
                                        }
                                    )
                                    Text(stringResource(R.string.language_english))
                                }
                            }
                        }

                        Spacer(modifier = Modifier.weight(1f))

                        OutlinedButton(
                            onClick = onLogout,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(
                                Icons.AutoMirrored.Filled.Logout,
                                contentDescription = null
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(stringResource(R.string.logout))
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun DoctorIncapacidadCard(
    incapacidad: IncapacidadItem,
    onClick: () -> Unit
) {
    val statusColor = when (incapacidad.status) {
        "Aprobada" -> Color(0xFF2E7D32)
        "Rechazada" -> Color(0xFFC62828)
        else -> Color(0xFFEF6C00)
    }

    val statusContainer = when (incapacidad.status) {
        "Aprobada" -> Color(0xFFE8F5E9)
        "Rechazada" -> Color(0xFFFFEBEE)
        else -> Color(0xFFFFF3E0)
    }

    val translatedStatus = when (incapacidad.status.lowercase()) {
        "aprobada" -> stringResource(R.string.status_approved)
        "rechazada" -> stringResource(R.string.status_rejected)
        else -> stringResource(R.string.status_pending)
    }

    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        )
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
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = incapacidad.studentName,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )

                    Text(
                        text = stringResource(
                            R.string.doctor_student_code,
                            incapacidad.studentCode,
                            incapacidad.id
                        ),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = statusContainer
                ) {
                    Text(
                        text = translatedStatus,
                        modifier = Modifier.padding(
                            horizontal = 8.dp,
                            vertical = 4.dp
                        ),
                        color = statusColor,
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.DateRange,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp),
                    tint = MaterialTheme.colorScheme.primary
                )

                Spacer(modifier = Modifier.width(4.dp))

                Text(
                    text = stringResource(
                        R.string.doctor_rest_period,
                        incapacidad.startDate,
                        incapacidad.endDate
                    ),
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Medium
                )
            }

            Spacer(modifier = Modifier.height(4.dp))

            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.School,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp),
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Spacer(modifier = Modifier.width(4.dp))

                Text(
                    text = stringResource(
                        R.string.doctor_affected_classes,
                        incapacidad.scheduleItems.size
                    ),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
