package com.example.ui.legal

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ContactSupport
import androidx.compose.material.icons.automirrored.filled.Rule
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.PrimaryGradient

const val OFFICIAL_TERMS_URL = "https://ais-pre-tqmugrvk3uia5w232x4zb7-369122264294.asia-southeast1.run.app/terms.html"
const val GITHUB_TERMS_URL = "https://worldevent196.github.io/math-made-easy/terms.html"

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TermsOfServiceScreen(
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val clipboardManager = LocalClipboardManager.current

    BackHandler { onNavigateBack() }

    fun copyToClipboard(url: String, label: String) {
        clipboardManager.setText(AnnotatedString(url))
        Toast.makeText(context, "$label link copied to clipboard!", Toast.LENGTH_SHORT).show()
    }

    fun shareLink(url: String) {
        val shareIntent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, "Math Made Easy - Terms and Conditions Link")
            putExtra(
                Intent.EXTRA_TEXT,
                "Official Terms and Conditions & Privacy Policy for Math Made Easy (Google Play Console URL):\n$url"
            )
        }
        context.startActivity(Intent.createChooser(shareIntent, "Share Terms and Conditions Link"))
    }

    fun openInBrowser(url: String) {
        try {
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
            context.startActivity(intent)
        } catch (e: Exception) {
            copyToClipboard(url, "Terms and Conditions")
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Terms & Conditions",
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.titleLarge
                    )
                },
                navigationIcon = {
                    IconButton(
                        onClick = onNavigateBack,
                        modifier = Modifier.testTag("terms_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back"
                        )
                    }
                },
                actions = {
                    IconButton(
                        onClick = { copyToClipboard(OFFICIAL_TERMS_URL, "Terms & Conditions") }
                    ) {
                        Icon(Icons.Default.ContentCopy, contentDescription = "Copy Terms Link")
                    }
                    IconButton(
                        onClick = { shareLink(OFFICIAL_TERMS_URL) }
                    ) {
                        Icon(Icons.Default.Share, contentDescription = "Share Terms Link")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            )
        },
        modifier = modifier.fillMaxSize()
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 12.dp)
        ) {
            // GOOGLE PLAY CONSOLE LINK CARD
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.55f),
                border = androidx.compose.foundation.BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(36.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        Icons.Default.Link,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.onPrimary,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text(
                                    text = "Google Play Console Link",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "Paste this URL in Play Console > App Content",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.primary,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // Link Box
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = OFFICIAL_TERMS_URL,
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.Medium,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // Action Buttons (Copy, Share, Open)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = { copyToClipboard(OFFICIAL_TERMS_URL, "Google Play Terms") },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(46.dp)
                                .testTag("btn_copy_play_link")
                        ) {
                            Icon(Icons.Default.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Copy Link", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                        }

                        OutlinedButton(
                            onClick = { shareLink(OFFICIAL_TERMS_URL) },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(46.dp)
                        ) {
                            Icon(Icons.Default.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Share Link", fontSize = 13.sp)
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Hero Header Card
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f))
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp)
                ) {
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Surface(
                                color = MaterialTheme.colorScheme.primary,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.size(40.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Default.Gavel,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.onPrimary,
                                        modifier = Modifier.size(22.dp)
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(
                                    text = "Terms & Conditions of Service",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "Math Made Easy • AI Math Solver & Learning",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.primary,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))
                        Text(
                            text = "Last updated: December 2026. Please read these terms carefully before using our free mathematics educational application and AI problem-solving services.",
                            style = MaterialTheme.typography.bodySmall,
                            lineHeight = 20.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Section 1: Acceptance of Terms
            TermsSectionCard(
                sectionNumber = "1",
                icon = Icons.Default.CheckCircle,
                title = "Acceptance of Terms & Conditions",
                content = "By downloading, installing, accessing, or using Math Made Easy (\"the Application\"), you agree to be bound by these Terms and Conditions. If you do not agree to these terms, please do not use the application. These terms apply to all learners, students, teachers, parents, and casual users worldwide."
            )

            Spacer(modifier = Modifier.height(14.dp))

            // Section 2: Free Educational Access
            TermsSectionCard(
                sectionNumber = "2",
                icon = Icons.Default.School,
                title = "100% Free Educational Service",
                content = "Math Made Easy is committed to educational equity. The entire curriculum (Basic School, High School, Advanced, and Olympiad/Competitive mathematics), formula library, offline smart calculators, speed math tricks, and AI math solver features are provided free of charge.\n\nThere are no mandatory subscriptions, no locked lessons, and no paywalls. The application is supported by non-intrusive advertisements provided via Google Mobile Ads compliant with Google Play Families policy requirements."
            )

            Spacer(modifier = Modifier.height(14.dp))

            // Section 3: Educational Use & AI Math Solver
            TermsSectionCard(
                sectionNumber = "3",
                icon = Icons.Default.AutoAwesome,
                title = "AI Math Solver & Academic Integrity",
                content = "• Educational Purpose: The AI Math Solver is intended as a learning and homework assistance companion to help students understand mathematical logic, theorems, and multi-step derivations. It should not be used in violation of academic integrity policies or examination rules.\n\n• Mathematical Verification: While our hybrid symbolic engine and AI multimodal vision model strive for high mathematical accuracy, solutions and derivations are provided for educational study. Users are encouraged to verify steps against their school curriculum or instructor guidelines."
            )

            Spacer(modifier = Modifier.height(14.dp))

            // Section 4: Privacy & Zero Personal Data Tracking
            TermsSectionCard(
                sectionNumber = "4",
                icon = Icons.Default.Shield,
                title = "Privacy, Security & Children's Safety",
                content = "• No Account Required: You are not required to create an account, provide your full name, or supply an email address to use any part of the app.\n\n• Local Storage: All your bookmarked formulas, practice quiz records, notes, and saved solutions are stored strictly on your local Android device via an offline Room SQLite database.\n\n• Photo Processing: When you capture or upload photos of math problems, the image is transmitted securely over encrypted HTTPS solely to extract mathematical symbols and generate step-by-step explanations. Images are never used to track or identify individuals."
            )

            Spacer(modifier = Modifier.height(14.dp))

            // Section 5: Intellectual Property & Content
            TermsSectionCard(
                sectionNumber = "5",
                icon = Icons.Default.Copyright,
                title = "Intellectual Property Rights",
                content = "All original mathematics curricula, tutorials, trick explanations, design elements, visual artwork, and software code within Math Made Easy are protected under international copyright and intellectual property laws. You may use this content for personal, non-commercial educational study. Redistribution or commercial resale without written authorization is prohibited."
            )

            Spacer(modifier = Modifier.height(14.dp))

            // Section 6: User Conduct & Permissible Use
            TermsSectionCard(
                sectionNumber = "6",
                icon = Icons.AutoMirrored.Filled.Rule,
                title = "User Conduct & Acceptable Use",
                content = "You agree not to:\n• Attempt to reverse engineer, decompile, or disassemble any part of the application or its underlying symbolic solver algorithms.\n• Upload non-mathematical, harmful, obscene, or infringing imagery through the camera or photo upload features.\n• Interfere with or disrupt the operation of the application or connected cloud endpoints."
            )

            Spacer(modifier = Modifier.height(14.dp))

            // Section 7: Limitation of Liability & Disclaimer
            TermsSectionCard(
                sectionNumber = "7",
                icon = Icons.Default.Info,
                title = "Disclaimer & Limitation of Liability",
                content = "Math Made Easy is provided on an \"AS IS\" and \"AS AVAILABLE\" basis without warranties of any kind, either express or implied. To the maximum extent permitted by applicable law, the creators and contributors shall not be liable for any indirect, incidental, special, consequential, or punitive damages resulting from your use of or inability to use the application."
            )

            Spacer(modifier = Modifier.height(14.dp))

            // Section 8: Changes to Terms & Developer Contact
            TermsSectionCard(
                sectionNumber = "8",
                icon = Icons.AutoMirrored.Filled.ContactSupport,
                title = "Changes to Terms & Developer Contact",
                content = "We may update these Terms and Conditions periodically to reflect platform updates, educational enhancements, or regulatory requirements. Continued use of the application following any changes constitutes your acceptance of the revised terms.\n\nFor questions, support, or privacy inquiries:\n• Developer Support Email: worldevent196@gmail.com\n• Application Package: com.aistudio.mathmadeeasy.solv"
            )

            Spacer(modifier = Modifier.height(20.dp))

            // Bottom Confirmation Button
            Button(
                onClick = onNavigateBack,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("terms_agree_button"),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
            ) {
                Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "I Understand & Accept Terms",
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp
                )
            }

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

@Composable
private fun TermsSectionCard(
    sectionNumber: String,
    icon: ImageVector,
    title: String,
    content: String,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Surface(
                    color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.6f),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.size(32.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = sectionNumber,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSecondaryContainer
                        )
                    }
                }
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.weight(1f)
                )
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(20.dp)
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = content,
                style = MaterialTheme.typography.bodyMedium,
                lineHeight = 22.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
