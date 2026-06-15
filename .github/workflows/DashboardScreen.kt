package com.example.ui.dashboard

import androidx.compose.animation.*
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.automirrored.filled.*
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.database.DesignProjectEntity
import com.example.data.database.UserEntity
import com.example.ui.auth.AuthViewModel
import com.example.ui.theme.*
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

enum class DashboardTab {
    STUDIO,
    ANALYTICS,
    SETTINGS
}

@OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(
    dashboardViewModel: DashboardViewModel,
    authViewModel: AuthViewModel,
    onNavigateToTemplates: () -> Unit,
    onNavigateToAIGenerate: () -> Unit,
    modifier: Modifier = Modifier
) {
    val currentUser by dashboardViewModel.currentUser.collectAsState()
    val projects by dashboardViewModel.userProjects.collectAsState()
    val generateState by dashboardViewModel.generateState.collectAsState()
    val totalCount by dashboardViewModel.totalCount.collectAsState()

    var currentTab by remember { mutableStateOf(DashboardTab.STUDIO) }
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val scope = rememberCoroutineScope()
    val focusManager = LocalFocusManager.current

    var designPrompt by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf("Logo") }
    var selectedStyle by remember { mutableStateOf("Neo-brutalist") }

    val categories = listOf("Logo", "Web UI", "Poster", "Illustration")
    val styles = listOf("Neo-brutalist", "Minimalist", "Cyberpunk", "Premium Dark")

    val isDark = MaterialTheme.colorScheme.background == BackgroundDark
    val innerGradient = if (isDark) {
        Brush.verticalGradient(colors = listOf(BackgroundDark, Slate900))
    } else {
        Brush.verticalGradient(colors = listOf(BackgroundLight, Slate100))
    }

    // Step state for simulation loading progress
    var simulationStepText by remember { mutableStateOf("") }

    LaunchedEffect(generateState) {
        if (generateState is GenerateState.Generating) {
            val steps = listOf(
                "Analyzing prompt taxonomy...",
                "Synthesizing vector paths...",
                "Injecting structural color pallets...",
                "Caching assets to local Room DB...",
                "Deployment finalized!"
            )
            for (step in steps) {
                simulationStepText = step
                delay(300)
            }
        } else if (generateState is GenerateState.Success) {
            designPrompt = "" // Reset prompt upon successful asset synthesis
            dashboardViewModel.resetGenerateState()
        }
    }

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            ModalDrawerSheet(
                drawerContainerColor = MaterialTheme.colorScheme.surface,
                modifier = Modifier.width(310.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(24.dp)
                ) {
                    // Drawer Header / branding block
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(bottom = 24.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.AutoAwesome,
                            contentDescription = "DesignBD Signet",
                            tint = DesignCobalt,
                            modifier = Modifier.size(32.dp)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = "DesignBD AI",
                                fontWeight = FontWeight.Black,
                                fontSize = 20.sp,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "Enterprise Sandbox",
                                style = MaterialTheme.typography.labelSmall,
                                color = Slate500,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    // Mini active employee profile snapshot card
                    Card(
                        colors = CardDefaults.cardColors(
                            containerColor = if (isDark) Slate850 else Slate50
                        ),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth().padding(bottom = 24.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(CircleShape)
                                    .background(
                                        brush = Brush.horizontalGradient(
                                            colors = listOf(DesignCobalt, DesignCyan)
                                        )
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = (currentUser?.fullName?.take(2) ?: "US").uppercase(),
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp
                                )
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = currentUser?.fullName ?: "Active Designer",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = currentUser?.email ?: "local@designbd.ai",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Slate500,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }

                    HorizontalDivider(color = if (isDark) Slate800 else Slate100, modifier = Modifier.padding(bottom = 20.dp))

                    Text(
                        text = "WORKSPACE SERVICES",
                        style = MaterialTheme.typography.labelSmall,
                        color = Slate500,
                        fontWeight = FontWeight.Black,
                        letterSpacing = 1.sp,
                        modifier = Modifier.padding(bottom = 8.dp)
                    )

                    // Tab Navigation Items
                    NavigationDrawerItem(
                        icon = { Icon(Icons.Default.Dashboard, contentDescription = null) },
                        label = { Text("Design Studio", fontWeight = FontWeight.Bold) },
                        selected = currentTab == DashboardTab.STUDIO,
                        onClick = {
                            currentTab = DashboardTab.STUDIO
                            scope.launch { drawerState.close() }
                        },
                        colors = NavigationDrawerItemDefaults.colors(
                            selectedContainerColor = DesignCobalt.copy(alpha = 0.12f),
                            selectedIconColor = DesignCobalt,
                            selectedTextColor = DesignCobalt
                        ),
                        modifier = Modifier.padding(vertical = 4.dp)
                    )

                    NavigationDrawerItem(
                        icon = { Icon(Icons.Default.BarChart, contentDescription = null) },
                        label = { Text("Database Analytics", fontWeight = FontWeight.Bold) },
                        selected = currentTab == DashboardTab.ANALYTICS,
                        onClick = {
                            currentTab = DashboardTab.ANALYTICS
                            scope.launch { drawerState.close() }
                        },
                        colors = NavigationDrawerItemDefaults.colors(
                            selectedContainerColor = DesignCobalt.copy(alpha = 0.12f),
                            selectedIconColor = DesignCobalt,
                            selectedTextColor = DesignCobalt
                        ),
                        modifier = Modifier.padding(vertical = 4.dp)
                    )

                    NavigationDrawerItem(
                        icon = { Icon(Icons.Default.Settings, contentDescription = null) },
                        label = { Text("Account & Security", fontWeight = FontWeight.Bold) },
                        selected = currentTab == DashboardTab.SETTINGS,
                        onClick = {
                            currentTab = DashboardTab.SETTINGS
                            scope.launch { drawerState.close() }
                        },
                        colors = NavigationDrawerItemDefaults.colors(
                            selectedContainerColor = DesignCobalt.copy(alpha = 0.12f),
                            selectedIconColor = DesignCobalt,
                            selectedTextColor = DesignCobalt
                        ),
                        modifier = Modifier.padding(vertical = 4.dp)
                    )

                    NavigationDrawerItem(
                        icon = { Icon(Icons.Default.AutoAwesomeMosaic, contentDescription = null) },
                        label = { Text("Studio Templates", fontWeight = FontWeight.Bold) },
                        selected = false,
                        onClick = {
                            scope.launch { drawerState.close() }
                            onNavigateToTemplates()
                        },
                        colors = NavigationDrawerItemDefaults.colors(
                            unselectedIconColor = Slate500,
                            unselectedTextColor = Slate700
                        ),
                        modifier = Modifier.padding(vertical = 4.dp).testTag("sidebar_templates_button")
                    )

                    NavigationDrawerItem(
                        icon = { Icon(Icons.Default.AutoAwesome, contentDescription = null) },
                        label = { Text("AI Design Generator", fontWeight = FontWeight.Bold) },
                        selected = false,
                        onClick = {
                            scope.launch { drawerState.close() }
                            onNavigateToAIGenerate()
                        },
                        colors = NavigationDrawerItemDefaults.colors(
                            unselectedIconColor = Slate500,
                            unselectedTextColor = Slate700
                        ),
                        modifier = Modifier.padding(vertical = 4.dp).testTag("sidebar_ai_generate_button")
                    )

                    Spacer(modifier = Modifier.weight(1f))

                    HorizontalDivider(color = if (isDark) Slate800 else Slate100, modifier = Modifier.padding(bottom = 16.dp))

                    // Logout block at bottom of list
                    Button(
                        onClick = {
                            scope.launch { drawerState.close() }
                            authViewModel.logout()
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.15f),
                            contentColor = MaterialTheme.colorScheme.onErrorContainer
                        ),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .border(
                                1.dp,
                                MaterialTheme.colorScheme.error.copy(alpha = 0.25f),
                                RoundedCornerShape(10.dp)
                            )
                            .testTag("logout_button")
                    ) {
                        Icon(imageVector = Icons.Default.Logout, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Secure Logout Session", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    }
                }
            }
        },
        modifier = modifier
    ) {
        val titleText = when (currentTab) {
            DashboardTab.STUDIO -> "Design Studio"
            DashboardTab.ANALYTICS -> "Database Diagnostics"
            DashboardTab.SETTINGS -> "System Settings"
        }

        Scaffold(
            topBar = {
                TopAppBar(
                    title = {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.AutoAwesome,
                                contentDescription = "Active Hub Badge",
                                tint = DesignCobalt,
                                modifier = Modifier.size(24.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = titleText,
                                fontWeight = FontWeight.Black,
                                fontSize = 18.sp,
                                color = MaterialTheme.colorScheme.onBackground
                            )
                        }
                    },
                    navigationIcon = {
                        IconButton(
                            onClick = { scope.launch { drawerState.open() } }
                        ) {
                            Icon(
                                imageVector = Icons.Default.Menu,
                                contentDescription = "Open Sidebar Navigation menu",
                                tint = MaterialTheme.colorScheme.onBackground
                            )
                        }
                    },
                    actions = {
                        IconButton(
                            onClick = {
                                scope.launch {
                                    currentTab = DashboardTab.SETTINGS
                                }
                            }
                        ) {
                            Icon(
                                imageVector = Icons.Default.Person,
                                contentDescription = "Quick view profile particulars",
                                tint = Slate500
                            )
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.surface,
                        titleContentColor = MaterialTheme.colorScheme.onSurface
                    )
                )
            }
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .background(innerGradient)
            ) {
                Crossfade(targetState = currentTab, animationSpec = tween(300)) { tab ->
                    when (tab) {
                        DashboardTab.STUDIO -> {
                            LazyColumn(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(horizontal = 20.dp),
                                verticalArrangement = Arrangement.spacedBy(16.dp),
                                contentPadding = PaddingValues(top = 16.dp, bottom = 32.dp)
                            ) {
                                // Dynamic premium welcome card
                                item {
                                    EnhancedWelcomeCard(currentUser)
                                }

                                // Canva Templates Visual Route Link Card
                                item {
                                    Card(
                                        onClick = onNavigateToTemplates,
                                        colors = CardDefaults.cardColors(
                                            containerColor = MaterialTheme.colorScheme.surface
                                        ),
                                        shape = RoundedCornerShape(16.dp),
                                        border = androidx.compose.foundation.BorderStroke(1.5.dp, Brush.horizontalGradient(listOf(DesignCobalt, DesignCyan))),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .testTag("dashboard_templates_banner_card")
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(16.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .size(44.dp)
                                                    .clip(RoundedCornerShape(10.dp))
                                                    .background(DesignCobalt.copy(alpha = 0.1f)),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Default.AutoAwesomeMosaic,
                                                    contentDescription = null,
                                                    tint = DesignCobalt,
                                                    modifier = Modifier.size(24.dp)
                                                )
                                            }
                                            Spacer(modifier = Modifier.width(14.dp))
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(
                                                    text = "Studio Template Library",
                                                    fontWeight = FontWeight.Black,
                                                    fontSize = 15.sp,
                                                    color = MaterialTheme.colorScheme.onSurface
                                                )
                                                Text(
                                                     text = "Access 7 elite Canva-style layout formats.",
                                                     style = MaterialTheme.typography.bodySmall,
                                                     color = Slate500
                                                )
                                            }
                                            Icon(
                                                imageVector = Icons.Default.ArrowForward,
                                                contentDescription = null,
                                                tint = DesignCyan,
                                                modifier = Modifier.size(18.dp)
                                            )
                                        }
                                    }
                                }

                                // Premium Gemini AI Generator Visual Route Link Card
                                item {
                                    Card(
                                        onClick = onNavigateToAIGenerate,
                                        colors = CardDefaults.cardColors(
                                            containerColor = MaterialTheme.colorScheme.surface
                                        ),
                                        shape = RoundedCornerShape(16.dp),
                                        border = androidx.compose.foundation.BorderStroke(1.5.dp, Brush.horizontalGradient(listOf(DesignCobalt, DesignCyan))),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .testTag("dashboard_ai_generator_banner_card")
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(16.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .size(44.dp)
                                                    .clip(RoundedCornerShape(10.dp))
                                                    .background(DesignCyan.copy(alpha = 0.1f)),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Default.AutoAwesome,
                                                    contentDescription = null,
                                                    tint = DesignCyan,
                                                    modifier = Modifier.size(24.dp)
                                                )
                                            }
                                            Spacer(modifier = Modifier.width(14.dp))
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(
                                                    text = "AI Design Generator",
                                                    fontWeight = FontWeight.Black,
                                                    fontSize = 15.sp,
                                                    color = MaterialTheme.colorScheme.onSurface
                                                )
                                                Text(
                                                     text = "Synthesize editable custom posters using Gemini API.",
                                                     style = MaterialTheme.typography.bodySmall,
                                                     color = Slate500
                                                )
                                            }
                                            Icon(
                                                imageVector = Icons.Default.ArrowForward,
                                                contentDescription = null,
                                                tint = DesignCobalt,
                                                modifier = Modifier.size(18.dp)
                                            )
                                        }
                                    }
                                }

                                // Creation Prompt Engine Block
                                item {
                                    Card(
                                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                        shape = RoundedCornerShape(16.dp),
                                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                                    ) {
                                        Column(modifier = Modifier.padding(20.dp)) {
                                            Text(
                                                text = "AI DESIGN ENGINE",
                                                style = MaterialTheme.typography.labelSmall,
                                                fontWeight = FontWeight.Black,
                                                color = DesignCobalt,
                                                letterSpacing = 1.sp
                                            )
                                            Spacer(modifier = Modifier.height(4.dp))
                                            Text(
                                                text = "Formulate creative specs below to synthesize and auto-save mock graphic designs to SQLite.",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = if (isDark) Slate500 else Slate600,
                                                modifier = Modifier.padding(bottom = 16.dp)
                                            )

                                            // Prompt Input text
                                            OutlinedTextField(
                                                value = designPrompt,
                                                onValueChange = {
                                                    designPrompt = it
                                                    if (generateState is GenerateState.Error) {
                                                        dashboardViewModel.resetGenerateState()
                                                    }
                                                },
                                                label = { Text("Design Prompt specs (e.g. Minimal mountain travel emblem...)") },
                                                leadingIcon = {
                                                    Icon(
                                                        imageVector = Icons.Default.Create,
                                                        contentDescription = null,
                                                        tint = DesignCobalt
                                                    )
                                                },
                                                minLines = 2,
                                                shape = RoundedCornerShape(12.dp),
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .padding(bottom = 16.dp)
                                                    .testTag("ai_prompt_input"),
                                                colors = OutlinedTextFieldDefaults.colors(
                                                    focusedBorderColor = DesignCobalt,
                                                    focusedLabelColor = DesignCobalt
                                                )
                                            )

                                            if (generateState is GenerateState.Error) {
                                                Text(
                                                    text = (generateState as GenerateState.Error).message,
                                                    color = MaterialTheme.colorScheme.error,
                                                    style = MaterialTheme.typography.bodySmall,
                                                    fontWeight = FontWeight.Bold,
                                                    modifier = Modifier.padding(bottom = 12.dp)
                                                )
                                            }

                                            // Category Choices Row
                                            Text(
                                                text = "CHOOSE STYLE CATEGORY",
                                                style = MaterialTheme.typography.labelSmall,
                                                fontWeight = FontWeight.Bold,
                                                color = if (isDark) Slate500 else Slate700,
                                                modifier = Modifier.padding(bottom = 8.dp)
                                            )
                                            FlowRow(
                                                modifier = Modifier.fillMaxWidth().padding(bottom = 14.dp),
                                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                                            ) {
                                                categories.forEach { cat ->
                                                    val isSelected = selectedCategory == cat
                                                    FilterChip(
                                                        selected = isSelected,
                                                        onClick = { selectedCategory = cat },
                                                        label = { Text(cat, fontWeight = FontWeight.Bold) },
                                                        colors = FilterChipDefaults.filterChipColors(
                                                            selectedContainerColor = DesignCobalt.copy(alpha = 0.15f),
                                                            selectedLabelColor = DesignCobalt
                                                        ),
                                                        border = FilterChipDefaults.filterChipBorder(
                                                            enabled = true,
                                                            selected = isSelected,
                                                            selectedBorderColor = DesignCobalt,
                                                            selectedBorderWidth = 1.5.dp,
                                                            borderColor = if (isDark) Slate700 else Slate100
                                                        )
                                                    )
                                                }
                                            }

                                            // Preset Artistic Styles Choosing
                                            Text(
                                                text = "ARTISTIC STYLE STYLEPRESET",
                                                style = MaterialTheme.typography.labelSmall,
                                                fontWeight = FontWeight.Bold,
                                                color = if (isDark) Slate500 else Slate700,
                                                modifier = Modifier.padding(bottom = 8.dp)
                                            )
                                            FlowRow(
                                                modifier = Modifier.fillMaxWidth().padding(bottom = 20.dp),
                                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                                            ) {
                                                styles.forEach { style ->
                                                    val isSelected = selectedStyle == style
                                                    FilterChip(
                                                        selected = isSelected,
                                                        onClick = { selectedStyle = style },
                                                        label = { Text(style, fontWeight = FontWeight.Bold) },
                                                        colors = FilterChipDefaults.filterChipColors(
                                                            selectedContainerColor = DesignCyan.copy(alpha = 0.15f),
                                                            selectedLabelColor = DesignCyan
                                                        ),
                                                        border = FilterChipDefaults.filterChipBorder(
                                                            enabled = true,
                                                            selected = isSelected,
                                                            selectedBorderColor = DesignCyan,
                                                            selectedBorderWidth = 1.5.dp,
                                                            borderColor = if (isDark) Slate700 else Slate100
                                                        )
                                                    )
                                                }
                                            }

                                            // Synthesis Button
                                            Button(
                                                onClick = {
                                                    focusManager.clearFocus()
                                                    dashboardViewModel.createDesign(designPrompt, selectedCategory, selectedStyle)
                                                },
                                                enabled = generateState !is GenerateState.Generating,
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .height(48.dp)
                                                    .testTag("submit_generation_button"),
                                                shape = RoundedCornerShape(12.dp),
                                                colors = ButtonDefaults.buttonColors(containerColor = DesignCobalt)
                                            ) {
                                                if (generateState is GenerateState.Generating) {
                                                    CircularProgressIndicator(
                                                        color = Color.White,
                                                        modifier = Modifier.size(20.dp),
                                                        strokeWidth = 2.5.dp
                                                    )
                                                    Spacer(modifier = Modifier.width(10.dp))
                                                    Text(
                                                        text = "Synthesizing Layout Paths...",
                                                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold)
                                                    )
                                                } else {
                                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                                        Icon(
                                                            imageVector = Icons.Default.Cyclone,
                                                            contentDescription = null,
                                                            modifier = Modifier.size(20.dp)
                                                        )
                                                        Spacer(modifier = Modifier.width(8.dp))
                                                        Text(
                                                            text = "Synthesize Design Concept",
                                                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                                                        )
                                                    }
                                                }
                                            }

                                            // Loading Simulation Status Bar
                                            AnimatedVisibility(
                                                visible = generateState is GenerateState.Generating,
                                                enter = expandVertically() + fadeIn(),
                                                exit = shrinkVertically() + fadeOut()
                                            ) {
                                                Column(
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .padding(top = 16.dp)
                                                        .background(DesignCobalt.copy(alpha = 0.05f), RoundedCornerShape(8.dp))
                                                        .border(
                                                            BorderStroke(1.dp, DesignCobalt.copy(alpha = 0.15f)),
                                                            RoundedCornerShape(8.dp)
                                                        )
                                                        .padding(12.dp),
                                                    horizontalAlignment = Alignment.CenterHorizontally
                                                ) {
                                                    LinearProgressIndicator(
                                                        color = DesignCobalt,
                                                        trackColor = DesignCobalt.copy(alpha = 0.15f),
                                                        modifier = Modifier
                                                            .fillMaxWidth()
                                                            .clip(RoundedCornerShape(4.dp))
                                                    )
                                                    Spacer(modifier = Modifier.height(8.dp))
                                                    Text(
                                                        text = simulationStepText,
                                                        style = MaterialTheme.typography.bodySmall,
                                                        fontWeight = FontWeight.Bold,
                                                        color = DesignCobalt
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }

                                // Quick snapshot metrics
                                item {
                                    DatabaseMetricsSection(totalCount)
                                }

                                // Recent projects title
                                item {
                                    Text(
                                        text = "RECENT PROJECTS",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Black,
                                        color = DesignCyan,
                                        letterSpacing = 1.sp,
                                        modifier = Modifier.padding(top = 8.dp)
                                    )
                                }

                                // Render item list or empty state placeholder
                                if (projects.isEmpty()) {
                                    item {
                                        EmptyStatePanel()
                                    }
                                } else {
                                    items(items = projects, key = { it.id }) { design ->
                                        DesignRecordRowCard(
                                            design = design,
                                            onDelete = { dashboardViewModel.deleteProject(design) }
                                        )
                                    }
                                }
                            }
                        }

                        DashboardTab.ANALYTICS -> {
                            LazyColumn(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(horizontal = 20.dp),
                                verticalArrangement = Arrangement.spacedBy(16.dp),
                                contentPadding = PaddingValues(top = 16.dp, bottom = 32.dp)
                            ) {
                                item {
                                    DetailedAnalyticsGridHeader(projects, totalCount)
                                }

                                item {
                                    CategoryDistributionCard(projects)
                                }

                                item {
                                    DatabaseTechnicalInformationCard()
                                }
                            }
                        }

                        DashboardTab.SETTINGS -> {
                            LazyColumn(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(horizontal = 20.dp),
                                verticalArrangement = Arrangement.spacedBy(16.dp),
                                contentPadding = PaddingValues(top = 16.dp, bottom = 32.dp)
                            ) {
                                item {
                                    EditProfileFormCard(currentUser, dashboardViewModel)
                                }

                                item {
                                    DiagnosticsSessionInfoCard(currentUser)
                                }

                                item {
                                    DangerEraseHistoryCard(dashboardViewModel)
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
fun EnhancedWelcomeCard(user: UserEntity?) {
    val isDark = MaterialTheme.colorScheme.background == BackgroundDark
    val currentHour = remember { Calendar.getInstance().get(Calendar.HOUR_OF_DAY) }
    val dynamicGreeting = remember(currentHour) {
        when {
            currentHour < 12 -> "Good morning"
            currentHour < 17 -> "Good afternoon"
            else -> "Good evening"
        }
    }

    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Elegant glowing avatar frame
            Box(
                modifier = Modifier
                    .size(60.dp)
                    .clip(CircleShape)
                    .background(
                        brush = Brush.radialGradient(
                            colors = listOf(DesignCobalt, DesignCyan)
                        )
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = (user?.fullName?.take(2) ?: "AI").uppercase(),
                    color = Color.White,
                    fontWeight = FontWeight.Black,
                    fontSize = 22.sp,
                    letterSpacing = 1.sp
                )
            }

            Spacer(modifier = Modifier.width(16.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "$dynamicGreeting,",
                    style = MaterialTheme.typography.bodySmall,
                    color = Slate500,
                    fontWeight = FontWeight.Medium
                )
                Text(
                    text = user?.fullName ?: "DesignBD Innovator",
                    fontWeight = FontWeight.Black,
                    fontSize = 20.sp,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "Welcome back to your local Workspace.",
                    style = MaterialTheme.typography.labelSmall,
                    color = if (isDark) SecondaryDark else SecondaryLight,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
fun DetailedAnalyticsGridHeader(projects: List<DesignProjectEntity>, total: Int) {
    val isDark = MaterialTheme.colorScheme.background == BackgroundDark
    val uniqueStylesCount = remember(projects) {
        projects.map { it.stylePreset }.distinct().size
    }

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.weight(1f)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("TOTAL RECORDS", style = MaterialTheme.typography.labelSmall, color = Slate500, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(4.dp))
                Text(total.toString(), fontSize = 28.sp, fontWeight = FontWeight.Black, color = DesignCobalt)
                Text("Saved to SQLite", style = MaterialTheme.typography.labelSmall, color = Slate500)
            }
        }

        Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.weight(1f)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("STYLES USED", style = MaterialTheme.typography.labelSmall, color = Slate500, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(4.dp))
                Text(uniqueStylesCount.toString(), fontSize = 28.sp, fontWeight = FontWeight.Black, color = DesignCyan)
                Text("Distinct arts", style = MaterialTheme.typography.labelSmall, color = Slate500)
            }
        }
    }
}

@Composable
fun CategoryDistributionCard(projects: List<DesignProjectEntity>) {
    val isDark = MaterialTheme.colorScheme.background == BackgroundDark
    
    // Group metrics
    val totalNum = projects.size.coerceAtLeast(1)
    val logos = remember(projects) { projects.count { it.category == "Logo" } }
    val webs = remember(projects) { projects.count { it.category == "Web UI" } }
    val posters = remember(projects) { projects.count { it.category == "Poster" } }
    val illusts = remember(projects) { projects.count { it.category == "Illustration" } }

    val logoFraction = logos.toFloat() / totalNum.toFloat()
    val webFraction = webs.toFloat() / totalNum.toFloat()
    val posterFraction = posters.toFloat() / totalNum.toFloat()
    val illustFraction = illusts.toFloat() / totalNum.toFloat()

    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Text(
                text = "CATEGORY RATIO ANALYSIS",
                style = MaterialTheme.typography.labelSmall,
                color = DesignViolet,
                fontWeight = FontWeight.Black,
                letterSpacing = 1.sp,
                modifier = Modifier.padding(bottom = 12.dp)
            )

            if (projects.isEmpty()) {
                Text(
                    text = "No analytics available. Synthesize some design projects to compile real distribution statistics.",
                    style = MaterialTheme.typography.bodySmall,
                    color = Slate500,
                    modifier = Modifier.padding(vertical = 12.dp)
                )
            } else {
                CategoryProgressBarRow("Logos & Icons", logos, logoFraction, DesignCobalt)
                Spacer(modifier = Modifier.height(12.dp))
                CategoryProgressBarRow("Web/App Interfaces", webs, webFraction, DesignCyan)
                Spacer(modifier = Modifier.height(12.dp))
                CategoryProgressBarRow("Posters & Advertisements", posters, posterFraction, DesignPink)
                Spacer(modifier = Modifier.height(12.dp))
                CategoryProgressBarRow("Illustrative Artwork", illusts, illustFraction, DesignAmber)
            }
        }
    }
}

@Composable
fun CategoryProgressBarRow(label: String, count: Int, fraction: Float, color: Color) {
    Column {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(label, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
            Text("$count tags (${(fraction * 100).toInt()}%)", style = MaterialTheme.typography.bodySmall, color = Slate500, fontWeight = FontWeight.SemiBold)
        }
        Spacer(modifier = Modifier.height(4.dp))
        LinearProgressIndicator(
            progress = { fraction },
            color = color,
            trackColor = color.copy(alpha = 0.15f),
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
                .clip(RoundedCornerShape(3.dp))
        )
    }
}

@Composable
fun DatabaseTechnicalInformationCard() {
    val isDark = MaterialTheme.colorScheme.background == BackgroundDark
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Text(
                text = "SQL DATABASE STATUS",
                style = MaterialTheme.typography.labelSmall,
                color = Slate500,
                fontWeight = FontWeight.Black,
                letterSpacing = 1.sp,
                modifier = Modifier.padding(bottom = 14.dp)
            )

            DatabaseTechnicalParamRow("ORM Library", "Room Android Architecture Components")
            DatabaseTechnicalParamRow("Database Engine", "SQLite v3.x Binary")
            DatabaseTechnicalParamRow("Transactional State", "ACID Compliant Sandbox")
            DatabaseTechnicalParamRow("Connection Node", "Active Local Node thread")
            DatabaseTechnicalParamRow("Index Schemas", "users_index, design_projects_index")
        }
    }
}

@Composable
fun DatabaseTechnicalParamRow(title: String, devValue: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 5.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(title, style = MaterialTheme.typography.bodySmall, color = Slate500, fontWeight = FontWeight.Medium)
        Text(devValue, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
    }
}

@Composable
fun EditProfileFormCard(user: UserEntity?, viewModel: DashboardViewModel) {
    var editName by remember(user) { mutableStateOf(user?.fullName ?: "") }
    var editAvatarUrl by remember(user) { mutableStateOf(user?.avatarUrl ?: "") }
    var operationSavedFeedback by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    val focusManager = LocalFocusManager.current

    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Text(
                text = "EDIT PROFILE PARTICULARS",
                style = MaterialTheme.typography.labelSmall,
                color = DesignCobalt,
                fontWeight = FontWeight.Black,
                letterSpacing = 1.sp,
                modifier = Modifier.padding(bottom = 14.dp)
            )

            // Name form field
            OutlinedTextField(
                value = editName,
                onValueChange = { editName = it },
                label = { Text("Display Full Name") },
                leadingIcon = { Icon(Icons.Default.Person, contentDescription = null) },
                singleLine = true,
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 14.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = DesignCobalt,
                    focusedLabelColor = DesignCobalt
                )
            )

            // Custom Avatar image URL form field
            OutlinedTextField(
                value = editAvatarUrl,
                onValueChange = { editAvatarUrl = it },
                label = { Text("Custom Avatar Image URL (Optional)") },
                leadingIcon = { Icon(Icons.Default.Link, contentDescription = null) },
                singleLine = true,
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = DesignCobalt,
                    focusedLabelColor = DesignCobalt
                )
            )

            AnimatedVisibility(visible = operationSavedFeedback) {
                Text(
                    text = "Profile variations successfully updated inside local database node!",
                    color = DesignCyan,
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp,
                    modifier = Modifier.padding(bottom = 12.dp)
                )
            }

            Button(
                onClick = {
                    focusManager.clearFocus()
                    viewModel.updateProfile(editName, editAvatarUrl)
                    operationSavedFeedback = true
                    scope.launch {
                        delay(2000)
                        operationSavedFeedback = false
                    }
                },
                enabled = editName.trim().isNotEmpty(),
                colors = ButtonDefaults.buttonColors(containerColor = DesignCobalt),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(46.dp)
            ) {
                Icon(Icons.Default.Save, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("Save Changes", fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
fun DiagnosticsSessionInfoCard(user: UserEntity?) {
    val isDark = MaterialTheme.colorScheme.background == BackgroundDark
    val sdf = remember { SimpleDateFormat("MMMM dd, yyyy HH:mm", Locale.getDefault()) }
    val memberSince = remember(user?.joinedAt) { sdf.format(Date(user?.joinedAt ?: System.currentTimeMillis())) }
    val lastActive = remember(user?.lastLoginAt) { sdf.format(Date(user?.lastLoginAt ?: System.currentTimeMillis())) }

    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Text(
                text = "ACCOUNT REGISTRATION DIAGNOSTICS",
                style = MaterialTheme.typography.labelSmall,
                color = Slate500,
                fontWeight = FontWeight.Black,
                letterSpacing = 1.sp,
                modifier = Modifier.padding(bottom = 14.dp)
            )

            DatabaseTechnicalParamRow("Registered Email Node", user?.email ?: "local@designbd.ai")
            DatabaseTechnicalParamRow("Registration Timestamp", memberSince)
            DatabaseTechnicalParamRow("Last Logged In Timestamp", lastActive)
            DatabaseTechnicalParamRow("Authentication Protocol", if (user?.isGoogleUser == true) "OpenID Connect" else "Crypto Hash SHA-256")
        }
    }
}

@Composable
fun DangerEraseHistoryCard(viewModel: DashboardViewModel) {
    var showConfirmDialog by remember { mutableStateOf(false) }

    Card(
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.08f)
        ),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.25f)),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Text(
                text = "DANGER ZONE",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.error,
                fontWeight = FontWeight.Black,
                letterSpacing = 1.sp,
                modifier = Modifier.padding(bottom = 4.dp)
            )
            Text(
                text = "These actions represent destructive operations and will irreversibly erase records from your device's sqlite table.",
                style = MaterialTheme.typography.bodySmall,
                color = Slate500,
                modifier = Modifier.padding(bottom = 16.dp)
            )

            Button(
                onClick = { showConfirmDialog = true },
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(46.dp)
            ) {
                Icon(Icons.Default.DeleteForever, contentDescription = null, modifier = Modifier.size(20.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("Erase Design History", fontWeight = FontWeight.Bold)
            }
        }
    }

    if (showConfirmDialog) {
        AlertDialog(
            onDismissRequest = { showConfirmDialog = false },
            title = { Text("Erase Project Ledger?") },
            text = { Text("Are you absolutely sure you wish to delete all local synthesized designs permanently? This cannot be undone.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        viewModel.clearAllProjects()
                        showConfirmDialog = false
                    },
                    colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error)
                ) {
                    Text("Delete Everything", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showConfirmDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }
}

@Composable
fun DatabaseMetricsSection(count: Int) {
    val isDark = MaterialTheme.colorScheme.background == BackgroundDark
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.weight(1.5f)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "DESIGNS REGISTERED",
                    style = MaterialTheme.typography.labelSmall,
                    color = Slate500,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(4.dp))
                Row(verticalAlignment = Alignment.Bottom) {
                    Text(
                        text = count.toString(),
                        fontSize = 32.sp,
                        fontWeight = FontWeight.Black,
                        color = DesignCobalt
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "units",
                        color = Slate500,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(bottom = 6.dp)
                    )
                }
            }
        }

        Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.weight(1f)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "DB ENGINE",
                    style = MaterialTheme.typography.labelSmall,
                    color = Slate500,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "SQLite",
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Black,
                    color = DesignCyan
                )
                Text(
                    text = "via Room ORM",
                    style = MaterialTheme.typography.labelSmall,
                    color = Slate500,
                    fontWeight = FontWeight.Medium
                )
            }
        }
    }
}

@Composable
fun EmptyStatePanel() {
    val isDark = MaterialTheme.colorScheme.background == BackgroundDark
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.5f)),
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.5.dp, if (isDark) Slate800 else Slate100),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = Icons.Default.Inbox,
                contentDescription = "Empty box logo",
                tint = Slate500,
                modifier = Modifier.size(54.dp)
            )
            Spacer(modifier = Modifier.height(14.dp))
            Text(
                text = "No designs logged yet",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = "Formulate a design prompt above to generate custom digital art and store it instantly in your safe local SQL database node.",
                style = MaterialTheme.typography.bodySmall,
                color = Slate500,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(top = 4.dp, start = 12.dp, end = 12.dp)
            )
        }
    }
}

@Composable
fun DesignRecordRowCard(
    design: DesignProjectEntity,
    onDelete: () -> Unit
) {
    val isDark = MaterialTheme.colorScheme.background == BackgroundDark
    val sdf = remember { SimpleDateFormat("MMM dd, yyyy HH:mm", Locale.getDefault()) }
    val formattedDate = remember(design.createdAt) { sdf.format(Date(design.createdAt)) }
    val accentColor = Color(design.thumbnailColorHex)

    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(50.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(accentColor.copy(alpha = 0.15f))
                    .border(1.5.dp, accentColor, RoundedCornerShape(10.dp)),
                contentAlignment = Alignment.Center
            ) {
                val icon = when (design.category) {
                    "Logo" -> Icons.Default.Hexagon
                    "Web UI" -> Icons.Default.Web
                    "Poster" -> Icons.Default.Collections
                    "Illustration" -> Icons.Default.Palette
                    else -> Icons.Default.Gesture
                }
                Icon(
                    imageVector = icon,
                    contentDescription = design.category,
                    tint = accentColor,
                    modifier = Modifier.size(24.dp)
                )
            }

            Spacer(modifier = Modifier.width(14.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = design.title,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 16.sp,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Text(
                    text = design.prompt,
                    style = MaterialTheme.typography.bodySmall,
                    color = if (isDark) Slate500 else Slate600,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    fontWeight = FontWeight.Normal,
                    modifier = Modifier.padding(vertical = 2.dp)
                )

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .background(Slate700.copy(alpha = 0.12f), RoundedCornerShape(4.dp))
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = design.stylePreset,
                            style = MaterialTheme.typography.labelSmall,
                            color = if (isDark) Slate100 else Slate700,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Text(
                        text = "•  $formattedDate",
                        style = MaterialTheme.typography.labelSmall,
                        color = Slate500,
                        fontWeight = FontWeight.Medium
                    )
                }
            }

            Spacer(modifier = Modifier.width(6.dp))

            IconButton(
                onClick = onDelete,
                modifier = Modifier.size(36.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Delete,
                    contentDescription = "Delete record",
                    tint = Slate500,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}

