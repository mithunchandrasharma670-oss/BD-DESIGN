package com.example.ui.aigenerate

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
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
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.BuildConfig
import com.example.ui.theme.*

// Reusable color parsing utility matching view models
fun parseColorHex(hexStr: String): Color {
    return try {
        val hex = hexStr.trim().replace("#", "")
        if (hex.length == 6) {
            Color(android.graphics.Color.parseColor("#$hex"))
        } else if (hex.length == 8) {
            Color(hex.toLong(16))
        } else if (hex.startsWith("0x") || hex.startsWith("0X")) {
            val raw = hex.substring(2)
            if (raw.length == 8) {
                Color(raw.toLong(16))
            } else {
                Color(raw.toLong(16) or 0xFF000000)
            }
        } else {
            Color(0xFF0D6EFD) // default blue fallback
        }
    } catch (e: Exception) {
        Color(0xFF0D6EFD)
    }
}

@OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class)
@Composable
fun AIGenerateScreen(
    aiGenerateViewModel: AIGenerateViewModel,
    onNavigateBack: () -> Unit,
    onNavigateToDashboard: () -> Unit,
    modifier: Modifier = Modifier
) {
    val generatorState by aiGenerateViewModel.generatorState.collectAsState()
    val promptInput by aiGenerateViewModel.promptInput.collectAsState()

    val editorTitle by aiGenerateViewModel.editorTitle.collectAsState()
    val editorHeadline by aiGenerateViewModel.editorHeadline.collectAsState()
    val editorSubheadline by aiGenerateViewModel.editorSubheadline.collectAsState()
    val editorBgColor by aiGenerateViewModel.editorBgColor.collectAsState()
    val editorFont by aiGenerateViewModel.editorFont.collectAsState()

    val focusManager = LocalFocusManager.current
    val isDark = MaterialTheme.colorScheme.background == BackgroundDark

    var showJsonPanel by remember { mutableStateOf(false) }
    var showSaveSuccessDialog by remember { mutableStateOf(false) }
    var savedProjectLabel by remember { mutableStateOf("") }
    var saveLimitErrorMessage by remember { mutableStateOf<String?>(null) }

    val innerGradient = if (isDark) {
        Brush.verticalGradient(colors = listOf(BackgroundDark, Slate900))
    } else {
        Brush.verticalGradient(colors = listOf(BackgroundLight, Slate100))
    }

    // Suggested shortcut prompts
    val shortcutPrompts = listOf(
        "Create a mobile shop offer poster",
        "Gourmet food promotional flyer",
        "Modern cloud security campaign banner",
        "Gaming tournament notice board specs"
    )

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.AutoAwesome,
                            contentDescription = null,
                            tint = DesignCyan,
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "AI Design Generator",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Black
                        )
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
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
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .background(innerGradient)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Warning note when key is using static mockup presets
                val isDemoKey = remember {
                    val key = try { BuildConfig.GEMINI_API_KEY } catch (e: Exception) { "" }
                    key.isBlank() || key == "MY_GEMINI_API_KEY"
                }

                if (isDemoKey) {
                    Card(
                        colors = CardDefaults.cardColors(
                            containerColor = Color(0xFFFFFBEB),
                            contentColor = Color(0xFFB45309)
                        ),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, Color(0xFFFDE68A), RoundedCornerShape(12.dp))
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            Icon(
                                imageVector = Icons.Default.Info,
                                contentDescription = null,
                                tint = Color(0xFFD97706),
                                modifier = Modifier
                                    .size(20.dp)
                                    .padding(top = 2.dp)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text(
                                    text = "SANDBOX COMPILATION ACTIVE",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Black,
                                    letterSpacing = 1.sp
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = "GEMINI_API_KEY is empty or placeholder in AI Studio. Your prompt engine will run an offline local preset solver. Add an API secret key to unlock streaming model responses!",
                                    fontSize = 11.sp,
                                    lineHeight = 15.sp,
                                    color = Color(0xFF92400E)
                                )
                            }
                        }
                    }
                }

                // AI Formulating Box Card
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    shape = RoundedCornerShape(16.dp),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = "DESCRIBE YOUR CREATIVE VISION",
                            style = MaterialTheme.typography.labelSmall,
                            color = DesignCobalt,
                            fontWeight = FontWeight.Black,
                            letterSpacing = 1.sp,
                            modifier = Modifier.padding(bottom = 8.dp)
                        )

                        OutlinedTextField(
                            value = promptInput,
                            onValueChange = { aiGenerateViewModel.updatePromptInput(it) },
                            placeholder = { Text("Describe poster layout (e.g., 'Create a mobile shop offer poster'...)") },
                            maxLines = 4,
                            minLines = 2,
                            singleLine = false,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("ai_prompt_generating_input"),
                            shape = RoundedCornerShape(12.dp),
                            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = DesignCobalt,
                                focusedLabelColor = DesignCobalt
                            )
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        // Shortcut chips
                        Text(
                            text = "QUICK SUGGESTIONS",
                            style = MaterialTheme.typography.labelSmall,
                            color = Slate500,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(bottom = 6.dp)
                        )

                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp),
                            modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp)
                        ) {
                            shortcutPrompts.forEach { shortcut ->
                                Box(
                                    modifier = Modifier
                                        .background(
                                            color = if (isDark) Slate800 else Slate100,
                                            shape = RoundedCornerShape(16.dp)
                                        )
                                        .clickable {
                                            focusManager.clearFocus()
                                            aiGenerateViewModel.updatePromptInput(shortcut)
                                        }
                                        .padding(horizontal = 10.dp, vertical = 6.dp)
                                ) {
                                    Text(
                                        text = shortcut,
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = if (isDark) Color.White else Slate700
                                    )
                                }
                            }
                        }

                        // Generate Button
                        Button(
                            onClick = {
                                focusManager.clearFocus()
                                aiGenerateViewModel.generateDesign(promptInput)
                            },
                            enabled = generatorState !is AIGeneratorState.Loading && promptInput.isNotBlank(),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = DesignCobalt,
                                disabledContainerColor = Slate500.copy(alpha = 0.3f)
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp)
                                .testTag("ai_generate_synthesize_button")
                        ) {
                            if (generatorState is AIGeneratorState.Loading) {
                                CircularProgressIndicator(
                                    color = Color.White,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Text("Synthesizing creative schemas...", fontWeight = FontWeight.Bold)
                            } else {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Default.AutoAwesome,
                                        contentDescription = null,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text("Synthesize & Compile AI", fontWeight = FontWeight.Black, fontSize = 15.sp)
                                }
                            }
                        }

                        // Error state banner
                        if (generatorState is AIGeneratorState.Error) {
                            Spacer(modifier = Modifier.height(10.dp))
                            Text(
                                text = (generatorState as AIGeneratorState.Error).message,
                                color = MaterialTheme.colorScheme.error,
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                // AI CANVAS LIVE WORKSPACE FRAME
                Column(
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "LIVE ACTIVE EDITOR CANVAS",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (isDark) Slate500 else Slate600,
                        fontWeight = FontWeight.Black,
                        letterSpacing = 1.sp,
                        modifier = Modifier.padding(bottom = 6.dp, start = 4.dp)
                    )

                    // Card rendering representing the fabric canvas
                    Card(
                        colors = CardDefaults.cardColors(containerColor = parseColorHex(editorBgColor)),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .aspectRatio(1.2f)
                            .border(
                                width = 3.dp,
                                brush = Brush.linearGradient(listOf(DesignCobalt, DesignCyan)),
                                shape = RoundedCornerShape(16.dp)
                            )
                            .testTag("ai_editor_visual_canvas"),
                        elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(20.dp)
                        ) {
                            // Background abstract decorative visual glow
                            Box(
                                modifier = Modifier
                                    .size(140.dp)
                                    .background(Color.White.copy(alpha = 0.08f), CircleShape)
                                    .align(Alignment.BottomEnd)
                                    .offset(x = 30.dp, y = 30.dp)
                            )

                            Column(
                                modifier = Modifier.fillMaxSize(),
                                verticalArrangement = Arrangement.SpaceBetween
                            ) {
                                // Title header badge tag
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .background(Color.Black.copy(alpha = 0.25f), RoundedCornerShape(6.dp))
                                            .padding(horizontal = 8.dp, vertical = 4.dp)
                                    ) {
                                        Text(
                                            text = editorTitle.ifEmpty { "POSTER TITLE" }.uppercase(),
                                            color = Color.White,
                                            fontSize = 9.sp,
                                            fontWeight = FontWeight.Bold,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }

                                    Icon(
                                        imageVector = Icons.Default.BrightnessHigh,
                                        contentDescription = null,
                                        tint = Color.White.copy(alpha = 0.4f),
                                        modifier = Modifier.size(18.dp)
                                    )
                                }

                                // Canvas textual content
                                Column(modifier = Modifier.weight(1f).padding(top = 16.dp)) {
                                    Text(
                                        text = editorHeadline.ifEmpty { "Awaiting Custom AI Prompt" },
                                        color = Color.White,
                                        fontSize = 24.sp,
                                        fontWeight = FontWeight.Black,
                                        lineHeight = 28.sp,
                                        fontFamily = if (editorFont == "Hind Siliguri") FontFamily.SansSerif else FontFamily.Default,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )

                                    Spacer(modifier = Modifier.height(6.dp))

                                    Text(
                                        text = editorSubheadline.ifEmpty { "Enter details above and hit compile to synthesize canvas layouts in real time." },
                                        color = Color.White.copy(alpha = 0.8f),
                                        fontSize = 12.sp,
                                        lineHeight = 16.sp,
                                        fontFamily = FontFamily.Default,
                                        maxLines = 3,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }

                                // Bottom canvas footer design reference stamp
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(
                                            imageVector = Icons.Default.AutoAwesomeMosaic,
                                            contentDescription = null,
                                            tint = DesignCyan,
                                            modifier = Modifier.size(12.dp)
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(
                                            text = "DESIGNBD STUDIO",
                                            fontSize = 7.sp,
                                            color = Color.White.copy(alpha = 0.5f),
                                            fontWeight = FontWeight.Bold,
                                            letterSpacing = 0.5.sp
                                        )
                                    }

                                    Text(
                                        text = "FONT: ${editorFont.uppercase()}",
                                        fontSize = 7.sp,
                                        color = Color.White.copy(alpha = 0.4f),
                                        fontWeight = FontWeight.Black
                                    )
                                }
                            }
                        }
                    }
                }

                // COLLAPSIBLE JSON LOGGER PANEL API INTEGRATION REQUIREMENT
                if (generatorState is AIGeneratorState.Success) {
                    val successState = generatorState as AIGeneratorState.Success
                    Card(
                        colors = CardDefaults.cardColors(containerColor = if (isDark) Slate900 else Slate100),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { showJsonPanel = !showJsonPanel },
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Default.Code,
                                        contentDescription = null,
                                        tint = DesignCyan,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "Show Synthesized JSON Package Output",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 12.sp,
                                        color = if (isDark) Color.White else Slate800
                                    )
                                }

                                Icon(
                                    imageVector = if (showJsonPanel) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                                    contentDescription = null,
                                    tint = Slate500,
                                    modifier = Modifier.size(18.dp)
                                )
                            }

                            AnimatedVisibility(visible = showJsonPanel) {
                                Spacer(modifier = Modifier.height(10.dp))
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .background(Color.Black, RoundedCornerShape(8.dp))
                                        .padding(12.dp)
                                ) {
                                    Text(
                                        text = successState.responseJson,
                                        color = Color(0xFF10B981),
                                        fontFamily = FontFamily.Monospace,
                                        fontSize = 11.sp,
                                        lineHeight = 15.sp,
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                }
                            }
                        }
                    }
                }

                // AUTO FILL EDITOR CONTROLS INTERACTIVE FORM PANEL
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    shape = RoundedCornerShape(16.dp),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = "LIVE CANVAS EDITOR INPUT DETAILS",
                            style = MaterialTheme.typography.labelSmall,
                            color = DesignCobalt,
                            fontWeight = FontWeight.Black,
                            letterSpacing = 1.sp,
                            modifier = Modifier.padding(bottom = 12.dp)
                        )

                        // Title field
                        OutlinedTextField(
                            value = editorTitle,
                            onValueChange = { aiGenerateViewModel.editorTitle.value = it },
                            label = { Text("Display Canvas Title") },
                            singleLine = true,
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("canvas_editor_title_input")
                                .padding(bottom = 10.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = DesignCobalt,
                                focusedLabelColor = DesignCobalt
                            )
                        )

                        // Headline field
                        OutlinedTextField(
                            value = editorHeadline,
                            onValueChange = { aiGenerateViewModel.editorHeadline.value = it },
                            label = { Text("Bold Highlight Headline") },
                            singleLine = false,
                            maxLines = 3,
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("canvas_editor_headline_input")
                                .padding(bottom = 10.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = DesignCobalt,
                                focusedLabelColor = DesignCobalt
                            )
                        )

                        // Subheadline field
                        OutlinedTextField(
                            value = editorSubheadline,
                            onValueChange = { aiGenerateViewModel.editorSubheadline.value = it },
                            label = { Text("Secondary Description Sub-headline") },
                            singleLine = false,
                            maxLines = 4,
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("canvas_editor_subheadline_input")
                                .padding(bottom = 10.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = DesignCobalt,
                                focusedLabelColor = DesignCobalt
                            )
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            // Background Hex Field
                            OutlinedTextField(
                                value = editorBgColor,
                                onValueChange = { aiGenerateViewModel.editorBgColor.value = it },
                                label = { Text("Background Hex color") },
                                singleLine = true,
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("canvas_editor_bgcolor_input")
                                    .padding(bottom = 14.dp),
                                leadingIcon = {
                                    Box(
                                        modifier = Modifier
                                            .size(16.dp)
                                            .background(parseColorHex(editorBgColor), CircleShape)
                                            .border(1.dp, Color.White, CircleShape)
                                    )
                                },
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = DesignCobalt,
                                    focusedLabelColor = DesignCobalt
                                )
                            )

                            // Font setting
                            OutlinedTextField(
                                value = editorFont,
                                onValueChange = { aiGenerateViewModel.editorFont.value = it },
                                label = { Text("Selected Font style") },
                                singleLine = true,
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("canvas_editor_font_input")
                                    .padding(bottom = 14.dp),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = DesignCobalt,
                                    focusedLabelColor = DesignCobalt
                                )
                            )
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        // SAVE ACTION BUTTON WITH LOCAL SQL PERSISTENCE
                        Button(
                            onClick = {
                                aiGenerateViewModel.saveSynthesizedDesign(
                                    onComplete = { label ->
                                        savedProjectLabel = label
                                        showSaveSuccessDialog = true
                                    },
                                    onError = { err ->
                                        saveLimitErrorMessage = err
                                    }
                                )
                            },
                            enabled = editorTitle.isNotBlank() && editorHeadline.isNotBlank(),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = DesignCyan,
                                disabledContainerColor = Slate500.copy(alpha = 0.3f)
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("canvas_save_sqlite_action_btn")
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.SaveAlt,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "Auto Fill & Save Project to SQLite",
                                    fontWeight = FontWeight.Black,
                                    fontSize = 14.sp,
                                    color = Color.White
                                )
                            }
                        }

                        saveLimitErrorMessage?.let {
                            Text(
                                text = "Save error: $it",
                                color = MaterialTheme.colorScheme.error,
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(top = 10.dp)
                            )
                        }
                    }
                }
            }

            // Success dialog popup
            if (showSaveSuccessDialog) {
                Dialog(onDismissRequest = {
                    showSaveSuccessDialog = false
                }) {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        shape = RoundedCornerShape(20.dp),
                        elevation = CardDefaults.cardElevation(defaultElevation = 8.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp)
                            .border(1.5.dp, DesignCyan, RoundedCornerShape(20.dp))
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
                                    .background(DesignCyan.copy(alpha = 0.15f), CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.VerifiedUser,
                                    contentDescription = "Success",
                                    tint = DesignCyan,
                                    modifier = Modifier.size(36.dp)
                                )
                            }

                            Spacer(modifier = Modifier.height(16.dp))

                            Text(
                                text = "PROJECT SYNCED COMPLETED",
                                style = MaterialTheme.typography.labelSmall,
                                color = DesignCyan,
                                fontWeight = FontWeight.Black,
                                letterSpacing = 1.sp
                            )

                            Spacer(modifier = Modifier.height(6.dp))

                            Text(
                                text = savedProjectLabel,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Black,
                                textAlign = TextAlign.Center,
                                color = MaterialTheme.colorScheme.onSurface
                            )

                            Spacer(modifier = Modifier.height(10.dp))

                            Text(
                                text = "Your AI specified layout model has been automatically written into Room Database! It is now permanently cached offline in local storage.",
                                style = MaterialTheme.typography.bodySmall,
                                color = Slate500,
                                textAlign = TextAlign.Center
                            )

                            Spacer(modifier = Modifier.height(24.dp))

                            Button(
                                onClick = {
                                    showSaveSuccessDialog = false
                                    aiGenerateViewModel.resetState()
                                    onNavigateToDashboard()
                                },
                                shape = RoundedCornerShape(10.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = DesignCobalt),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(44.dp)
                                    .testTag("on_generation_success_dashboard_nav_btn")
                            ) {
                                Text("Go to Studio Dashboard", fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }
    }
}
