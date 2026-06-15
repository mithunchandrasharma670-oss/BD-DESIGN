package com.example.data.repository

import com.example.data.database.TemplateDao
import com.example.data.database.TemplateEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first

class TemplateRepository(private val templateDao: TemplateDao) {

    val allTemplates: Flow<List<TemplateEntity>> = templateDao.getAllTemplatesFlow()

    fun getTemplatesCountFlow(): Flow<Int> {
        return templateDao.getTemplatesCountFlow()
    }

    suspend fun getTemplateById(id: Int): TemplateEntity? {
        return templateDao.getTemplateById(id)
    }

    suspend fun insertTemplates(templates: List<TemplateEntity>) {
        templateDao.insertTemplates(templates)
    }

    suspend fun checkAndSeedTemplates() {
        val count = templateDao.getTemplatesCountFlow().first()
        if (count == 0) {
            val seedData = listOf(
                TemplateEntity(
                    title = "Modern SaaS Launch Post",
                    category = "Facebook Post",
                    thumbnail = "0xFF1877F2",
                    templateJson = """{
                        "backgroundColorHex": "0xFF0F172A",
                        "primaryText": "Unleash AI Productivity",
                        "primaryTextColorHex": "0xFF38BDF8",
                        "primaryTextSize": 22,
                        "secondaryText": "Build beautiful production-grade layouts with DesignBD Engine starting today.",
                        "secondaryTextColorHex": "0xFF94A3B8",
                        "secondaryTextSize": 14,
                        "badgeText": "FREE TRIAL",
                        "badgeBgColorHex": "0xFF3B82F6",
                        "badgeTextColorHex": "0xFFFFFFFF",
                        "accentCircleColorHex": "0xFF1E293B",
                        "accentIconName": "bolt"
                    }""".trimIndent()
                ),
                TemplateEntity(
                    title = "Interactive Product Promo Story",
                    category = "Instagram Story",
                    thumbnail = "0xFFE1306C",
                    templateJson = """{
                        "backgroundColorHex": "0xFF0F0712",
                        "primaryText": "SUMMER CRASH SALE",
                        "primaryTextColorHex": "0xFFF43F5E",
                        "primaryTextSize": 24,
                        "secondaryText": "Swipe up to receive 60% instant platform discount on developer workspaces.",
                        "secondaryTextColorHex": "0xFFFDA4AF",
                        "secondaryTextSize": 13,
                        "badgeText": "LIMITED OFFER",
                        "badgeBgColorHex": "0xFFF43F5E",
                        "badgeTextColorHex": "0xFFFFFFFF",
                        "accentCircleColorHex": "0xFF4C0519",
                        "accentIconName": "trending"
                    }""".trimIndent()
                ),
                TemplateEntity(
                    title = "Learn Jetpack Compose Complete Guide",
                    category = "YouTube Thumbnail",
                    thumbnail = "0xFFFF0000",
                    templateJson = """{
                        "backgroundColorHex": "0xFF1E1B4B",
                        "primaryText": "Master Jetpack Compose",
                        "primaryTextColorHex": "0xFF818CF8",
                        "primaryTextSize": 26,
                        "secondaryText": "Complete 2026 UI Framework Walkthrough",
                        "secondaryTextColorHex": "0xFFC7D2FE",
                        "secondaryTextSize": 15,
                        "badgeText": "4K ULTRA HD",
                        "badgeBgColorHex": "0xFFEF4444",
                        "badgeTextColorHex": "0xFFFFFFFF",
                        "accentCircleColorHex": "0xFF312E81",
                        "accentIconName": "play"
                    }""".trimIndent()
                ),
                TemplateEntity(
                    title = "Corporate Growth Seminar",
                    category = "Business Poster",
                    thumbnail = "0xFF4F46E5",
                    templateJson = """{
                        "backgroundColorHex": "0xFF111827",
                        "primaryText": "Global Economics Summit",
                        "primaryTextColorHex": "0xFF4F46E5",
                        "primaryTextSize": 24,
                        "secondaryText": "Learn modern scalable startup strategies from master developers.",
                        "secondaryTextColorHex": "0xFF9CA3AF",
                        "secondaryTextSize": 13,
                        "badgeText": "VIRTUAL ACCESS",
                        "badgeBgColorHex": "0xFF6366F1",
                        "badgeTextColorHex": "0xFFFFFFFF",
                        "accentCircleColorHex": "0xFF1F2937",
                        "accentIconName": "business"
                    }""".trimIndent()
                ),
                TemplateEntity(
                    title = "Premium Android Developer Certification",
                    category = "Certificate",
                    thumbnail = "0xFFD97706",
                    templateJson = """{
                        "backgroundColorHex": "0xFF064E3B",
                        "primaryText": "Expert Developer Certificate",
                        "primaryTextColorHex": "0xFFFBBF24",
                        "primaryTextSize": 20,
                        "secondaryText": "Awarded for completing multi-process Room Database & Jetpack Compose milestones.",
                        "secondaryTextColorHex": "0xFFA7F3D0",
                        "secondaryTextSize": 12,
                        "badgeText": "VERIFIED CODE",
                        "badgeBgColorHex": "0xFFD97706",
                        "badgeTextColorHex": "0xFF042F1A",
                        "accentCircleColorHex": "0xFF022C22",
                        "accentIconName": "star"
                    }""".trimIndent()
                ),
                TemplateEntity(
                    title = "System Maintenance Notice",
                    category = "Notice",
                    thumbnail = "0xFFDC2626",
                    templateJson = """{
                        "backgroundColorHex": "0xFF450A0A",
                        "primaryText": "SCHEDULED CODE REVIEW",
                        "primaryTextColorHex": "0xFFFCA5A5",
                        "primaryTextSize": 22,
                        "secondaryText": "SQLite database migrations will undergo regression checks tomorrow at 04:00 UTC.",
                        "secondaryTextColorHex": "0xFFFEE2E2",
                        "secondaryTextSize": 13,
                        "badgeText": "ACTION REQUIRED",
                        "badgeBgColorHex": "0xFFDC2626",
                        "badgeTextColorHex": "0xFFFFFFFF",
                        "accentCircleColorHex": "0xFF7F1D1D",
                        "accentIconName": "security"
                    }""".trimIndent()
                ),
                TemplateEntity(
                    title = "Cyberpunk Music Meetup",
                    category = "Banner",
                    thumbnail = "0xFF059669",
                    templateJson = """{
                        "backgroundColorHex": "0xFF030712",
                        "primaryText": "SYNTHWAVE PULSE 2026",
                        "primaryTextColorHex": "0xFF10B981",
                        "primaryTextSize": 22,
                        "secondaryText": "Underground neon audio landscapes streaming 24 hours non-stop.",
                        "secondaryTextColorHex": "0xFFD1FAE5",
                        "secondaryTextSize": 14,
                        "badgeText": "IMMERSIVE VR",
                        "badgeBgColorHex": "0xFF059669",
                        "badgeTextColorHex": "0xFFFFFFFF",
                        "accentCircleColorHex": "0xFF065F46",
                        "accentIconName": "workspace"
                    }""".trimIndent()
                )
            )
            templateDao.insertTemplates(seedData)
        }
    }
}
