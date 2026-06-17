package com.example.ui.screens

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.Member
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.AmberAccent
import com.example.ui.viewmodel.MemberViewModel
import com.example.util.IDCardGenerator

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun IDCardScreen(viewModel: MemberViewModel, modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val memberState by viewModel.selectedMember.collectAsState()
    val newlyRegisteredId by viewModel.newlyRegisteredId.collectAsState()

    val member = memberState ?: return

    val scaffoldState = rememberBottomSheetScaffoldState()
    val scope = rememberCoroutineScope()

    // Flag to show congratulatory message
    var showSuccessMessage by remember { mutableStateOf(newlyRegisteredId == member.memberId) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("डिजिटल ओळखपत्र", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(
                        onClick = {
                            viewModel.navigateBack()
                            if (newlyRegisteredId == member.memberId) {
                                // Clear newly registered state
                                viewModel.navigateTo(com.example.ui.viewmodel.Screen.HOME)
                            }
                        },
                        modifier = Modifier.testTag("btn_id_back")
                    ) {
                        Icon(imageVector = Icons.Default.ArrowBack, contentDescription = "मागे")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = Color.White,
                    navigationIconContentColor = Color.White
                )
            )
        }
    ) { innerPadding ->
        Column(
            modifier = modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(MaterialTheme.colorScheme.background)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Congratulatory success banner for new registration
            AnimatedVisibility(visible = showSuccessMessage) {
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 16.dp),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.CheckCircle, contentDescription = null, tint = GoldAccent, modifier = Modifier.size(28.dp))
                            Spacer(modifier = Modifier.width(10.dp))
                            Text("साठवणूक यशस्वी!", fontWeight = FontWeight.Bold, fontSize = 18.sp, color = MaterialTheme.colorScheme.primary)
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            "तुमची माळी समाज सदस्य नोंदणी यशस्वीरित्या पूर्ण झाली आहे! खाली तुमचे डिजिटल सदस्य ओळखपत्र जनरेट झाले आहे.",
                            fontSize = 13.sp,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                }
            }

            // 1. Digital ID Card Preview Rendering
            Box(
                modifier = Modifier
                    .width(340.dp)
                    .aspectRatio(1000f / 1500f)
                    .clip(RoundedCornerShape(18.dp))
                    .shadow(8.dp)
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(Color(0xFF1B4D3E), Color(0xFF0F2D24))
                        )
                    )
                    .border(5.dp, GoldAccent, RoundedCornerShape(18.dp))
                    .testTag("id_card_preview")
            ) {
                // Gold inner margin line
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(8.dp)
                        .border(1.2.dp, GoldAccent.copy(alpha = 0.5f), RoundedCornerShape(14.dp))
                ) {
                    Column(modifier = Modifier.fillMaxSize()) {
                        // Header Box details
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(64.dp)
                                .background(Color(0xFF113329))
                                .padding(horizontal = 8.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxSize(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                // Logo
                                Image(
                                    painter = painterResource(id = R.drawable.img_mali_samaj_logo),
                                    contentDescription = null,
                                    modifier = Modifier
                                        .size(46.dp)
                                        .clip(CircleShape)
                                        .border(1.dp, GoldAccent, CircleShape)
                                        .background(Color.White)
                                )

                                Spacer(modifier = Modifier.width(8.dp))

                                Column {
                                    Text(
                                        text = "माळी समाज सदस्य ओळखपत्र",
                                        color = Color.White,
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = "MEMBER ID CARD • 2026",
                                        color = Color(0xFFB0C4DE),
                                        fontSize = 8.sp,
                                        fontWeight = FontWeight.Medium
                                    )
                                }
                            }

                            // Gold Underline
                            Box(
                                modifier = Modifier
                                    .align(Alignment.BottomCenter)
                                    .fillMaxWidth()
                                    .height(2.dp)
                                    .background(GoldAccent)
                            )
                        }

                        // Avatar Circle
                        Spacer(modifier = Modifier.height(18.dp))
                        Box(
                            modifier = Modifier
                                .size(100.dp)
                                .align(Alignment.CenterHorizontally)
                                .shadow(4.dp, CircleShape)
                                .clip(CircleShape)
                                .border(3.dp, GoldAccent, CircleShape)
                                .background(Color(0xFF2E8B57)),
                            contentAlignment = Alignment.Center
                        ) {
                            if (!member.photoPath.isNullOrEmpty()) {
                                if (member.photoPath.startsWith("http") || member.photoPath.startsWith("content") || member.photoPath.startsWith("file")) {
                                    AsyncImage(
                                        model = member.photoPath,
                                        contentDescription = "Photo",
                                        modifier = Modifier.fillMaxSize(),
                                        contentScale = ContentScale.Crop
                                    )
                                } else {
                                    // Preset (emoji)
                                    Text(text = member.photoPath, fontSize = 54.sp)
                                }
                            } else {
                                Icon(Icons.Default.Person, contentDescription = null, tint = Color.White, modifier = Modifier.size(50.dp))
                            }
                        }

                        // Member Type Badge
                        Spacer(modifier = Modifier.height(8.dp))
                        Box(
                            modifier = Modifier
                                .wrapContentWidth()
                                .height(26.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(
                                    when (member.memberType) {
                                        "महिला सदस्य" -> Color(0xFFE75480)
                                        "युवा सदस्य" -> Color(0xFF007FFF)
                                        else -> GoldAccent
                                    }
                                )
                                .padding(horizontal = 14.dp, vertical = 2.dp)
                                .align(Alignment.CenterHorizontally)
                        ) {
                            Text(
                                text = member.memberType,
                                color = Color.White,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.align(Alignment.Center)
                            )
                        }

                        // Member Details rows
                        Spacer(modifier = Modifier.height(12.dp))
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            IDCardRow("आयडी :", member.memberId, isHighlight = true)
                            IDCardRow("नाव :", member.fullName)
                            IDCardRow("वडिलांचे नाव :", member.fatherName)
                            IDCardRow("मोबाईल :", member.mobile)
                            IDCardRow("रक्तगट :", member.bloodGroup)
                            IDCardRow("गाव व तालुका :", "${member.village}, ${member.taluka}")
                            IDCardRow("जिल्हा :", member.district)
                        }

                        // Footer Block (QR and Sign Stamp)
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(76.dp)
                                .padding(start = 14.dp, end = 14.dp, bottom = 12.dp)
                        ) {
                            // Simulated QR Code
                            Box(
                                modifier = Modifier
                                    .size(54.dp)
                                    .align(Alignment.CenterStart)
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(Color.White)
                                    .padding(4.dp)
                            ) {
                                Image(
                                    painter = painterResource(id = R.drawable.ic_launcher_background), // Fallback background
                                    contentDescription = null,
                                    modifier = Modifier.fillMaxSize()
                                )
                                // Drawing tiny qr block simulation on top of background
                                Canvas(modifier = Modifier.fillMaxSize()) {
                                    val rowBlocks = 12
                                    val sizeX = size.width / rowBlocks
                                    val sizeY = size.height / rowBlocks
                                    for (r in 0 until rowBlocks) {
                                        for (c in 0 until rowBlocks) {
                                            if ((r + c + member.memberId.hashCode()) % 3 == 0) {
                                                drawRect(
                                                    color = Color.Black,
                                                    topLeft = androidx.compose.ui.geometry.Offset(c * sizeX, r * sizeY),
                                                    size = androidx.compose.ui.geometry.Size(sizeX, sizeY)
                                                )
                                            }
                                        }
                                    }
                                }
                            }

                            // Instruction text below
                            Text(
                                text = "पडताळणीसाठी स्कॅन करा",
                                color = Color(0xFF8FBC8F),
                                fontSize = 7.sp,
                                fontStyle = FontStyle.Italic,
                                modifier = Modifier
                                    .align(Alignment.CenterStart)
                                    .padding(start = 62.dp)
                            )

                            // Round Signatory stamp
                            Box(
                                modifier = Modifier
                                    .size(50.dp)
                                    .align(Alignment.BottomEnd)
                                    .border(1.dp, GoldAccent, CircleShape)
                                    .background(Color.White.copy(alpha = 0.05f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text(text = "माळी समाज", fontSize = 6.sp, color = GoldAccent, fontWeight = FontWeight.Bold)
                                    Text(text = "सादरकृत", fontSize = 5.sp, color = GoldAccent)
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(28.dp))

            // Action Card
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(16.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "ओळखपत्र कृती दालन (Actions)",
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(bottom = 12.dp)
                    )

                    // Download options row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Button(
                            onClick = {
                                IDCardGenerator.downloadIDCardAsPDF(context, member, null)
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("btn_download_pdf")
                        ) {
                            Icon(Icons.Default.Description, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("PDF डाऊनलोड", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }

                        Button(
                            onClick = {
                                IDCardGenerator.downloadIDCardAsPNG(context, member, null)
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("btn_download_png")
                        ) {
                            Icon(Icons.Default.Photo, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("इमेज डाऊनलोड", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // WhatsApp and Print options row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Button(
                            onClick = {
                                IDCardGenerator.shareIDCard(context, member, null)
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF25D366)), // WhatsApp Green
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("btn_whatsapp_share")
                        ) {
                            Icon(Icons.Default.Share, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("व्हाट्सॲप शेअर", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }

                        Button(
                            onClick = {
                                // Simulate Print
                                IDCardGenerator.downloadIDCardAsPDF(context, member, null)
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = AmberAccent),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("btn_print_card")
                        ) {
                            Icon(Icons.Default.Share, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("प्रिंट ओळखपत्र", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Done/Back Button
            OutlinedButton(
                onClick = {
                    viewModel.navigateTo(com.example.ui.viewmodel.Screen.HOME)
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("btn_id_done")
            ) {
                Icon(Icons.Default.Home, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text("मुख्यपृष्ठावर जा")
            }

            Spacer(modifier = Modifier.height(40.dp))
        }
    }
}

@Composable
fun IDCardRow(label: String, value: String, isHighlight: Boolean = false) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            color = Color(0xFFA8E4B1),
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = value,
            color = if (isHighlight) GoldAccent else Color.White,
            fontSize = if (isHighlight) 13.sp else 11.sp,
            fontWeight = if (isHighlight) FontWeight.Black else FontWeight.Normal,
            textAlign = TextAlign.End,
            modifier = Modifier.weight(1f).padding(start = 20.dp)
        )
    }
}
