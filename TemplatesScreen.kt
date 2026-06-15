package com.example.ui.templates

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.database.TemplateEntity
import com.example.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TemplatesScreen(
    templateViewModel: TemplateViewModel,
    onNavigateBack: () -> Unit,
    onNavigateToDetail: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val templates by templateViewModel.templates.collectAsState()
    val searchQuery by templateViewModel.searchQuery.collectAsState()
    val selectedCategory by templateViewModel.selectedCategory.collectAsState()

    val focusManager = LocalFocusManager.current
    val isDark = MaterialTheme.colorScheme.background == BackgroundDark

    val categories = listOf(
        "All Templates",
        "Facebook Post",
        "Instagram Story",
        "YouTube Thumbnail",
        "Business Poster",
        "Certificate",
        "Notice",
        "Banner"
    )

    val innerGradient = if (isDark) {
        Brush.verticalGradient(colors = listOf(BackgroundDark, Slate900))
    } else {
        Brush.verticalGradient(colors = listOf(BackgroundLight, Slate100))
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Palette,
                            contentDescription = null,
                            tint = DesignCobalt,
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Canva Template Library",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Black,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Navigate back to Dashboard"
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
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(innerGradient)
        ) {
            // Interactive Search & Filtering Box
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(bottomStart = 20.dp, bottomEnd = 20.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 20.dp)
                ) {
                    Text(
                        text = "EXPLORE PREMIUM RENDERS",
                        style = MaterialTheme.typography.labelSmall,
                        color = DesignCobalt,
                        fontWeight = FontWeight.Black,
                        letterSpacing = 1.sp,
                        modifier = Modifier.padding(bottom = 8.dp)
                    )

                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { templateViewModel.updateSearchQuery(it) },
                        label = { Text("Search templates (e.g. Masterclass, Sale, Android...)") },
                        leadingIcon = {
                            Icon(Icons.Default.Search, contentDescription = null, tint = Slate500)
                        },
                        trailingIcon = {
                            if (searchQuery.isNotEmpty()) {
                                IconButton(onClick = { templateViewModel.updateSearchQuery("") }) {
                                    Icon(Icons.Default.Clear, contentDescription = null, tint = Slate500)
                                }
                            }
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("template_search_input"),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = DesignCobalt,
                            focusedLabelColor = DesignCobalt
                        )
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    // Horizontal scrolling filters
                    Text(
                        text = "FILTER BY CATEGORY",
                        style = MaterialTheme.typography.labelSmall,
                        color = Slate500,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(bottom = 8.dp)
                    )

                    ScrollableTabRow(
                        selectedTabIndex = categories.indexOf(selectedCategory ?: "All Templates").coerceAtLeast(0),
                        edgePadding = 0.dp,
                        containerColor = Color.Transparent,
                        divider = {},
                        indicator = {}
                    ) {
                        categories.forEach { cat ->
                            val isSelected = if (cat == "All Templates") selectedCategory == null else selectedCategory == cat
                            Tab(
                                selected = isSelected,
                                onClick = {
                                    focusManager.clearFocus()
                                    if (cat == "All Templates") {
                                        templateViewModel.selectCategory(null)
                                    } else {
                                        templateViewModel.selectCategory(cat)
                                    }
                                },
                                modifier = Modifier.padding(end = 8.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .background(
                                            color = if (isSelected) DesignCobalt.copy(alpha = 0.15f) else Color.Transparent,
                                            shape = RoundedCornerShape(20.dp)
                                        )
                                        .border(
                                            width = 1.5.dp,
                                            color = if (isSelected) DesignCobalt else if (isDark) Slate800 else Slate100,
                                            shape = RoundedCornerShape(20.dp)
                                        )
                                        .padding(horizontal = 14.dp, vertical = 6.dp)
                                ) {
                                    Text(
                                        text = cat,
                                        style = MaterialTheme.typography.bodySmall,
                                        fontWeight = FontWeight.Bold,
                                        color = if (isSelected) DesignCobalt else MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Template browser list
            if (templates.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(32.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            imageVector = Icons.Default.FilterFrames,
                            contentDescription = null,
                            tint = Slate500,
                            modifier = Modifier.size(54.dp)
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = "No templates matched search",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "Try refining or changing your filtering parameters to display active Canva-style components.",
                            style = MaterialTheme.typography.bodySmall,
                            color = Slate500,
                            modifier = Modifier.padding(top = 4.dp),
                            textAlign = androidx.compose.ui.text.style.TextAlign.Center
                        )
                    }
                }
            } else {
                LazyVerticalGrid(
                    columns = GridCells.Adaptive(minSize = 160.dp),
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 16.dp),
                    contentPadding = PaddingValues(top = 16.dp, bottom = 32.dp),
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    items(items = templates, key = { it.id }) { template ->
                        TemplateBrowserItemCard(
                            template = template,
                            onClick = { onNavigateToDetail(template.id) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun TemplateBrowserItemCard(
    template: TemplateEntity,
    onClick: () -> Unit
) {
    val isDark = MaterialTheme.colorScheme.background == BackgroundDark
    val categoryColor = remember(template.category) {
        when (template.category) {
            "Facebook Post" -> Color(0xFF1877F2)
            "Instagram Story" -> Color(0xFFE1306C)
            "YouTube Thumbnail" -> Color(0xFFFF0000)
            "Business Poster" -> Color(0xFF4F46E5)
            "Certificate" -> Color(0xFFD97706)
            "Notice" -> Color(0xFFDC2626)
            "Banner" -> Color(0xFF059669)
            else -> DesignCyan
        }
    }

    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .testTag("template_card_${template.id}"),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column {
            // Live Preview Canvas component scaled down to act as thumbnail header
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(130.dp)
                    .clip(RoundedCornerShape(topStart = 14.dp, topEnd = 14.dp))
                    .clickable(onClick = onClick)
            ) {
                TemplateCanvasPreview(
                    templateJson = template.templateJson,
                    modifier = Modifier.fillMaxSize()
                )
                
                // Overlay category tag
                Box(
                    modifier = Modifier
                        .padding(8.dp)
                        .background(categoryColor, RoundedCornerShape(4.dp))
                        .align(Alignment.TopStart)
                        .padding(horizontal = 6.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = template.category.uppercase(),
                        color = Color.White,
                        fontSize = 8.sp,
                        fontWeight = FontWeight.Black
                    )
                }
            }

            // Info row
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp)
            ) {
                Text(
                    text = template.title,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 14.sp,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Spacer(modifier = Modifier.height(4.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "Customize format",
                        style = MaterialTheme.typography.labelSmall,
                        color = Slate500,
                        fontWeight = FontWeight.Bold
                    )
                    Icon(
                        imageVector = Icons.Default.ArrowForward,
                        contentDescription = null,
                        tint = DesignCobalt,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }
    }
}

// Global reusable Canvas layout renderer
@Composable
fun TemplateCanvasPreview(
    templateJson: String,
    modifier: Modifier = Modifier,
    customTitle: String? = null,
    customSubtitle: String? = null
) {
    val json = remember(templateJson) {
        try {
            org.json.JSONObject(templateJson)
        } catch (e: Exception) {
            null
        }
    }

    if (json == null) {
        Box(modifier = modifier.background(Slate900), contentAlignment = Alignment.Center) {
            Text("Format Error", color = Color.White, style = MaterialTheme.typography.bodySmall)
        }
        return
    }

    val bgColor = remember(json) {
        Color(json.optString("backgroundColorHex", "0xFF0F172A").substring(2).toLong(16) or 0xFF000000)
    }
    val primaryText = customTitle ?: json.optString("primaryText", "Title")
    val primaryTextColor = remember(json) {
        Color(json.optString("primaryTextColorHex", "0xFFFFFFFF").substring(2).toLong(16) or 0xFF000000)
    }
    val primaryTextSize = json.optInt("primaryTextSize", 20).sp

    val secondaryText = customSubtitle ?: json.optString("secondaryText", "Details")
    val secondaryTextColor = remember(json) {
        Color(json.optString("secondaryTextColorHex", "0xFF94A3B8").substring(2).toLong(16) or 0xFF000000)
    }
    val secondaryTextSize = json.optInt("secondaryTextSize", 12).sp

    val badgeText = json.optString("badgeText", "")
    val badgeBgColor = remember(json) {
        Color(json.optString("badgeBgColorHex", "0xFF3B82F6").substring(2).toLong(16) or 0xFF000000)
    }
    val badgeTextColor = remember(json) {
        Color(json.optString("badgeTextColorHex", "0xFFFFFFFF").substring(2).toLong(16) or 0xFF000000)
    }

    val accentCircleColor = remember(json) {
        Color(json.optString("accentCircleColorHex", "0xFF1E293B").substring(2).toLong(16) or 0xFF000000)
    }
    val accentIconName = json.optString("accentIconName", "star")

    Box(
        modifier = modifier
            .background(bgColor)
            .padding(12.dp)
    ) {
        // Decorative details (accent circle in background)
        Box(
            modifier = Modifier
                .size(100.dp)
                .align(Alignment.BottomEnd)
                .offset(x = 24.dp, y = 24.dp)
                .background(accentCircleColor, CircleShape)
        )

        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (badgeText.isNotEmpty()) {
                    Box(
                        modifier = Modifier
                            .background(badgeBgColor, RoundedCornerShape(4.dp))
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = badgeText,
                            color = badgeTextColor,
                            fontSize = 8.sp,
                            fontWeight = FontWeight.Black
                        )
                    }
                } else {
                    Spacer(modifier = Modifier.width(4.dp))
                }

                val icon = when (accentIconName) {
                    "bolt" -> Icons.Default.Bolt
                    "trending" -> Icons.Default.TrendingUp
                    "play" -> Icons.Default.PlayArrow
                    "business" -> Icons.Default.Business
                    "star" -> Icons.Default.Star
                    "security" -> Icons.Default.Security
                    "workspace" -> Icons.Default.Casino
                    else -> Icons.Default.AutoAwesome
                }
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = primaryTextColor.copy(alpha = 0.25f),
                    modifier = Modifier.size(20.dp)
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = primaryText,
                    color = primaryTextColor,
                    fontSize = primaryTextSize,
                    fontWeight = FontWeight.Black,
                    lineHeight = (primaryTextSize.value * 1.15f).sp,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = secondaryText,
                    color = secondaryTextColor,
                    fontSize = secondaryTextSize,
                    lineHeight = (secondaryTextSize.value * 1.2f).sp,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 4.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.AutoAwesome,
                    contentDescription = null,
                    tint = DesignCyan.copy(alpha = 0.6f),
                    modifier = Modifier.size(10.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = "DESIGNBD STUDIO",
                    fontSize = 7.sp,
                    fontWeight = FontWeight.Bold,
                    color = Slate500,
                    letterSpacing = 0.5.sp
                )
            }
        }
    }
}
