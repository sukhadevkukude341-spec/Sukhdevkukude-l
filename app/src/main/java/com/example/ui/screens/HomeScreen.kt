package com.example.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.AssignmentInd
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.theme.GoldAccent
import com.example.ui.viewmodel.MemberViewModel
import com.example.ui.viewmodel.Screen

@Composable
fun HomeScreen(viewModel: MemberViewModel, modifier: Modifier = Modifier) {
    val members by viewModel.members.collectAsState()
    val scrollState = rememberScrollState()
    var searchDocId by remember { mutableStateOf("") }
    var showFindDialog by remember { mutableStateOf(false) }
    var searchError by remember { mutableStateOf<String?>(null) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(scrollState)
    ) {
        // 1. Hero Image / Banner with bottom overlap
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(240.dp)
        ) {
            Image(
                painter = painterResource(id = R.drawable.img_hero_banner),
                contentDescription = "Mali Samaj Banner",
                modifier = Modifier
                    .fillMaxSize()
                    .testTag("hero_banner"),
                contentScale = ContentScale.Crop
            )
            // Soft overlay gradient on banner
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(Color.Transparent, Color(0x66000000), Color(0xEE11221A))
                        )
                    )
            )

            // Greeting title inside banner bottom
            Text(
                text = "जय ज्योती, जय क्रांती!",
                color = GoldAccent,
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(16.dp)
            )
        }

        // 2. Logo & Greeting Card (Overlapping styling)
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(-40.dp)) // Overlap pull up

            Image(
                painter = painterResource(id = R.drawable.img_mali_samaj_logo),
                contentDescription = "Mali Samaj Logo",
                modifier = Modifier
                    .size(110.dp)
                    .shadow(8.dp, CircleShape)
                    .clip(CircleShape)
                    .border(3.dp, GoldAccent, CircleShape)
                    .background(Color.White)
                    .testTag("app_logo")
            )

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = "माळी समाज सदस्य नोंदणी",
                fontSize = 26.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary,
                textAlign = TextAlign.Center,
                modifier = Modifier.testTag("main_title")
            )

            Text(
                text = "Mali Samaj Member Registration",
                fontSize = 14.sp,
                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f),
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Welcome Text Box
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                PaddingContent {
                    Text(
                        text = "माळी समाज संघामध्ये आपले सहर्ष स्वागत आहे. समाज संघटन, सामाजिक एकता प्रगती आणि लोककल्याणकारी योजनांच्या समन्वयासाठी आपले नाव आजच सदस्य म्हणून नोंदवा.",
                        fontSize = 15.sp,
                        color = MaterialTheme.colorScheme.onSurface,
                        textAlign = TextAlign.Center,
                        lineHeight = 22.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // 3. Stats Block (Counter)
            Card(
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.3f)
                ),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.2f), RoundedCornerShape(16.dp))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text(
                            text = "एकूण नोंदणीकृत सदस्य",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Medium,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = "Total Registered Members",
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.5f)
                        )
                    }

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Group,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(28.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "${members.size}",
                            fontSize = 32.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.testTag("members_counter")
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // 4. Action buttons
            QuickActionRow(
                title = "नवीन सदस्य नोंदणी",
                subtitle = "Register New Member",
                icon = Icons.Default.AssignmentInd,
                color = MaterialTheme.colorScheme.primary,
                testTag = "btn_register_new",
                onClick = {
                    viewModel.clearForm();
                    viewModel.setEditingMember(null)
                    viewModel.navigateTo(Screen.REGISTER)
                }
            )

            Spacer(modifier = Modifier.height(12.dp))

            QuickActionRow(
                title = "माझे ओळखपत्र डाउनलोड करा",
                subtitle = "Search & Download ID Card",
                icon = Icons.Default.Download,
                color = GoldAccent,
                testTag = "btn_find_id",
                onClick = {
                    searchDocId = ""
                    searchError = null
                    showFindDialog = true
                }
            )

            Spacer(modifier = Modifier.height(12.dp))

            QuickActionRow(
                title = "प्रशासक लॉगिन (Admin)",
                subtitle = "Manage Registry & Reports",
                icon = Icons.Default.AdminPanelSettings,
                color = MaterialTheme.colorScheme.secondary,
                testTag = "btn_admin_portal",
                onClick = {
                    if (viewModel.isAdminLoggedIn.value) {
                        viewModel.navigateTo(Screen.ADMIN_DASHBOARD)
                    } else {
                        viewModel.navigateTo(Screen.ADMIN_LOGIN)
                    }
                }
            )

            Spacer(modifier = Modifier.height(30.dp))

            // Savitribai / Jyotiba tribute quote
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(8.dp)
                    .background(Color.White.copy(alpha = 0.05f), RoundedCornerShape(12.dp))
                    .padding(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.Info,
                    contentDescription = null,
                    tint = GoldAccent,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = "क्रांतिसूर्य महात्मा ज्योतिराव फुले आणि क्रांतिज्योती सावित्रीबाई फुले यांच्या विचारांना विनम्र अभिवादन!",
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f),
                    lineHeight = 16.sp
                )
            }

            Spacer(modifier = Modifier.height(40.dp))
        }
    }

    // Modal dialogue to find my card
    if (showFindDialog) {
        AlertDialog(
            onDismissRequest = { showFindDialog = false },
            title = {
                Text(
                    text = "ओळखपत्र शोधा",
                    fontWeight = FontWeight.Bold,
                    fontSize = 20.sp,
                    color = MaterialTheme.colorScheme.primary
                )
            },
            text = {
                Column {
                    Text(
                        text = "तुमचा सदस्य आयडी किंवा नोंदणीकृत मोबाईल नंबर टाका:",
                        fontSize = 14.sp,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.padding(bottom = 8.dp)
                    )

                    OutlinedTextField(
                        value = searchDocId,
                        onValueChange = { newValue ->
                            searchDocId = newValue
                            searchError = null
                        },
                        label = { Text("आयडी किंवा मोबाईल नंबर") },
                        leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("dialog_search_input"),
                        singleLine = true
                    )

                    val errorText = searchError
                    if (errorText != null) {
                        Text(
                            text = errorText,
                            color = MaterialTheme.colorScheme.error,
                            fontSize = 12.sp,
                            modifier = Modifier.padding(top = 8.dp)
                        )
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val query = searchDocId.trim()
                        if (query.isEmpty()) {
                            searchError = "कृपया काहीतरी टाईप करा."
                            return@Button
                        }
                        val matched = members.find {
                            it.memberId.equals(query, ignoreCase = true) || it.mobile == query
                        }
                        if (matched != null) {
                            viewModel.selectMember(matched)
                            showFindDialog = false
                            viewModel.navigateTo(Screen.ID_CARD)
                        } else {
                            searchError = "या क्रमांकाची किंवा आयडीची नोंदणी सापडली नाही!"
                        }
                    },
                    modifier = Modifier.testTag("dialog_search_btn")
                ) {
                    Text("शोधा")
                }
            },
            dismissButton = {
                TextButton(onClick = { showFindDialog = false }) {
                    Text("रद्द करा")
                }
            },
            shape = RoundedCornerShape(16.dp)
        )
    }
}

@Composable
fun PaddingContent(content: @Composable () -> Unit) {
    Box(modifier = Modifier.padding(16.dp)) {
        content()
    }
}

@Composable
fun QuickActionRow(
    title: String,
    subtitle: String,
    icon: ImageVector,
    color: Color,
    testTag: String,
    onClick: () -> Unit
) {
    ElevatedButton(
        onClick = onClick,
        contentPadding = PaddingValues(16.dp),
        shape = RoundedCornerShape(14.dp),
        colors = ButtonDefaults.elevatedButtonColors(
            containerColor = MaterialTheme.colorScheme.surface,
            contentColor = color
        ),
        elevation = ButtonDefaults.elevatedButtonElevation(
            defaultElevation = 2.dp,
            pressedElevation = 6.dp
        ),
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, color.copy(alpha = 0.15f), RoundedCornerShape(14.dp))
            .testTag(testTag)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(46.dp)
                    .background(color.copy(alpha = 0.12f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = color,
                    modifier = Modifier.size(24.dp)
                )
            }

            Spacer(modifier = Modifier.width(16.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = subtitle,
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                )
            }

            Icon(
                imageVector = Icons.Default.KeyboardArrowRight,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.3f),
                modifier = Modifier.size(24.dp)
            )
        }
    }
}
