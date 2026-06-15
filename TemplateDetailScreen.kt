package com.example.ui.templates

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TemplateDetailScreen(
    templateId: Int,
    templateViewModel: TemplateViewModel,
    onNavigateBack: () -> Unit,
    onNavigateToDashboard: () -> Unit,
    modifier: Modifier = Modifier
) {
    val templateDetail by templateViewModel.selectedTemplateDetail.collectAsState()
    val useState by templateViewModel.useTemplateState.collectAsState()

    val focusManager = LocalFocusManager.current
    val isDark = MaterialTheme.colorScheme.background == BackgroundDark

    var customTitle by remember { mutableStateOf("") }
    var customSubtitle by remember { mutableStateOf("") }

    // Fetch details on enter
    LaunchedEffect(templateId) {
        templateViewModel.fetchTemplateDetail(templateId)
    }

    // Set initial values once detail is loaded
    LaunchedEffect(templateDetail) {
        templateDetail?.let {
            if (customTitle.isEmpty()) {
                try {
                    val json = org.json.JSONObject(it.templateJson)
                    customTitle = json.optString("primaryText", "")
                    customSubtitle = json.optString("secondaryText", "")
                } catch (e: Exception) {
                    customTitle = it.title
                }
            }
        }
    }

    val innerGradient = if (isDark) {
        Brush.verticalGradient(colors = listOf(BackgroundDark, Slate900))
    } else {
        Brush.verticalGradient(colors = listOf(BackgroundLight, Slate100))
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Customize Template",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Black
                    )
                },
                navigationIcon = {
                    IconButton(onClick = {
                        templateViewModel.resetTemplateDetail()
                        onNavigateBack()
                    }) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Navigate back"
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface,
                    titleContentColor = MaterialTheme.colorScheme.onSurface
                )
            )
        }
    ) { padding ->
        if (templateDetail == null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .background(innerGradient),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(color = DesignCobalt)
            }
        } else {
            val template = templateDetail!!

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .background(innerGradient)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    // Title info breadcrumbs
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .background(DesignCobalt.copy(alpha = 0.15f), RoundedCornerShape(6.dp))
                                .padding(horizontal = 10.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = template.category,
                                style = MaterialTheme.typography.labelSmall,
                                color = DesignCobalt,
                                fontWeight = FontWeight.Black
                            )
                        }
                    }

                    // Large rendered visual preview canvas
                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        shape = RoundedCornerShape(16.dp),
                        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .aspectRatio(1.2f)
                            .border(1.5.dp, if (isDark) Slate800 else Slate100, RoundedCornerShape(16.dp))
                    ) {
                        TemplateCanvasPreview(
                            templateJson = template.templateJson,
                            modifier = Modifier.fillMaxSize(),
                            customTitle = customTitle,
                            customSubtitle = customSubtitle
                        )
                    }

                    // Editing Controls Panel Card
                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        shape = RoundedCornerShape(16.dp),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(20.dp)) {
                            Text(
                                text = "LIVE CANVAS TEXT PLACEHOLDERS",
                                style = MaterialTheme.typography.labelSmall,
                                color = DesignCobalt,
                                fontWeight = FontWeight.Black,
                                letterSpacing = 1.sp,
                                modifier = Modifier.padding(bottom = 12.dp)
                            )

                            // Title placeholder custom field
                            OutlinedTextField(
                                value = customTitle,
                                onValueChange = { customTitle = it },
                                label = { Text("Display Header Title") },
                                singleLine = false,
                                maxLines = 3,
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(bottom = 14.dp)
                                    .testTag("template_custom_title"),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = DesignCobalt,
                                    focusedLabelColor = DesignCobalt
                                )
                            )

                            // Subtitle details custom field
                            OutlinedTextField(
                                value = customSubtitle,
                                onValueChange = { customSubtitle = it },
                                label = { Text("Promotional Description Subtitle") },
                                singleLine = false,
                                maxLines = 4,
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(bottom = 20.dp)
                                    .testTag("template_custom_subtitle"),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = DesignCobalt,
                                    focusedLabelColor = DesignCobalt
                                )
                            )

                            // Use Template Button
                            Button(
                                onClick = {
                                    focusManager.clearFocus()
                                    templateViewModel.useTemplate(template, customTitle)
                                },
                                enabled = useState !is UseTemplateState.Processing && customTitle.trim().isNotEmpty(),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .testTag("use_template_action_button"),
                                colors = ButtonDefaults.buttonColors(containerColor = DesignCobalt)
                            ) {
                                if (useState is UseTemplateState.Processing) {
                                    CircularProgressIndicator(
                                        color = Color.White,
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text("Synthesizing template...")
                                } else {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(
                                            imageVector = Icons.Default.SendToMobile,
                                            contentDescription = null,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(
                                            text = "Use Template & Save",
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 15.sp
                                        )
                                    }
                                }
                            }

                            if (useState is UseTemplateState.Error) {
                                Text(
                                    text = (useState as UseTemplateState.Error).error,
                                    color = MaterialTheme.colorScheme.error,
                                    style = MaterialTheme.typography.bodySmall,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(top = 10.dp)
                                )
                            }
                        }
                    }
                }

                // Success Modal Dialog popup
                if (useState is UseTemplateState.Success) {
                    Dialog(onDismissRequest = {
                        templateViewModel.resetUseState()
                    }) {
                        Card(
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            shape = RoundedCornerShape(20.dp),
                            elevation = CardDefaults.cardElevation(defaultElevation = 8.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp)
                                .border(1.5.dp, DesignCyan.copy(alpha = 0.5f), RoundedCornerShape(20.dp))
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(24.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(60.dp)
                                        .background(DesignCyan.copy(alpha = 0.15f), androidx.compose.foundation.shape.CircleShape),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.CheckCircle,
                                        contentDescription = "Success",
                                        tint = DesignCyan,
                                        modifier = Modifier.size(36.dp)
                                    )
                                }

                                Spacer(modifier = Modifier.height(16.dp))

                                Text(
                                    text = "DESIGN SYNTHESIZED!",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = DesignCyan,
                                    fontWeight = FontWeight.Black,
                                    letterSpacing = 1.sp
                                )

                                Spacer(modifier = Modifier.height(4.dp))

                                Text(
                                    text = (useState as UseTemplateState.Success).title,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Black,
                                    textAlign = TextAlign.Center,
                                    color = MaterialTheme.colorScheme.onSurface
                                )

                                Spacer(modifier = Modifier.height(8.dp))

                                Text(
                                    text = "This layout specification has been duplicated, compiled, and written directly into your local offline SQLite sandbox! Navigate to the studio dashboard to preview it inside recent projects.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Slate500,
                                    textAlign = TextAlign.Center
                                )

                                Spacer(modifier = Modifier.height(24.dp))

                                Button(
                                    onClick = {
                                        templateViewModel.resetUseState()
                                        templateViewModel.resetTemplateDetail()
                                        onNavigateToDashboard()
                                    },
                                    shape = RoundedCornerShape(10.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = DesignCobalt),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(44.dp)
                                        .testTag("view_recent_projects_success_btn")
                                ) {
                                    Text("Preview in Studio Dashboard", fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
