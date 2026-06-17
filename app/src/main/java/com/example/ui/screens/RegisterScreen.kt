package com.example.ui.screens

import android.app.DatePickerDialog
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.ui.theme.GoldAccent
import com.example.ui.viewmodel.MemberViewModel
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RegisterScreen(viewModel: MemberViewModel, modifier: Modifier = Modifier) {
    val scrollState = rememberScrollState()
    val context = LocalContext.current

    // Observe form inputs
    val fullName by viewModel.fullName.collectAsState()
    val fatherName by viewModel.fatherName.collectAsState()
    val dob by viewModel.dob.collectAsState()
    val mobile by viewModel.mobile.collectAsState()
    val email by viewModel.email.collectAsState()
    val gender by viewModel.gender.collectAsState()
    val occupation by viewModel.occupation.collectAsState()
    val education by viewModel.education.collectAsState()
    val village by viewModel.village.collectAsState()
    val taluka by viewModel.taluka.collectAsState()
    val district by viewModel.district.collectAsState()
    val state by viewModel.state.collectAsState()
    val address by viewModel.address.collectAsState()
    val pincode by viewModel.pincode.collectAsState()
    val photoPath by viewModel.photoPath.collectAsState()
    val aadhaarLast4 by viewModel.aadhaarLast4.collectAsState()
    val bloodGroup by viewModel.bloodGroup.collectAsState()
    val memberType by viewModel.memberType.collectAsState()
    val formError by viewModel.formError.collectAsState()

    val isEditMode = viewModel.editingMember.collectAsState().value != null

    // Photo picker launcher
    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        if (uri != null) {
            viewModel.photoPath.value = uri.toString()
        }
    }

    // List of pre-configured avatar images that the user can choose in lieu of uploading a photo
    // We will save representative emoji or custom avatar drawings.
    val avatarOptions = listOf(
         "👨‍💼" to "Elder/Professional",
         "🧑‍💻" to "Youth Leader",
         "👩‍💼" to "Active Woman Leader",
         "👵" to "Experienced Leader",
         "👨‍🌾" to "Farmer / Organic Mali",
         "👩‍🌾" to "Organic Female Farmer"
    )

    // Calendar for date of birth picker
    val calendar = Calendar.getInstance()
    val datePickerDialog = DatePickerDialog(
        context,
        { _, year, month, dayOfMonth ->
            viewModel.dob.value = String.format("%02d/%02d/%d", dayOfMonth, month + 1, year)
        },
        calendar.get(Calendar.YEAR) - 25,
        calendar.get(Calendar.MONTH),
        calendar.get(Calendar.DAY_OF_MONTH)
    )

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (isEditMode) "सदस्य दुरुस्ती" else "नवीन सदस्य नोंदणी", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(
                        onClick = { viewModel.navigateBack() },
                        modifier = Modifier.testTag("btn_register_back")
                    ) {
                        Icon(imageVector = Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "मागे")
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
                .verticalScroll(scrollState)
                .padding(16.dp)
        ) {
            Text(
                text = "कृपया खालील अर्जामध्ये आवश्यक असणारी योग्य माहिती अचूक भरा. * चिन्हांकित रकाने भरणे बंधनकारक आहे.",
                fontSize = 13.sp,
                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f),
                modifier = Modifier.padding(bottom = 16.dp)
            )

            if (formError != null) {
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 16.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Warning,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.error
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = formError!!,
                            color = MaterialTheme.colorScheme.onErrorContainer,
                            fontSize = 14.sp
                        )
                    }
                }
            }

            // 1. Photo Upload Block
            FormCard(title = "१. फोटो अपलोड (Profile Photo)") {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        modifier = Modifier
                            .size(120.dp)
                            .shadow(4.dp, CircleShape)
                            .clip(CircleShape)
                            .border(3.dp, MaterialTheme.colorScheme.primary, CircleShape)
                            .background(MaterialTheme.colorScheme.surfaceVariant),
                        contentAlignment = Alignment.Center
                    ) {
                        if (!photoPath.isNullOrEmpty()) {
                            if (photoPath!!.startsWith("http") || photoPath!!.startsWith("content") || photoPath!!.startsWith("file")) {
                                AsyncImage(
                                    model = photoPath,
                                    contentDescription = "Selected Photo",
                                    modifier = Modifier.fillMaxSize(),
                                    contentScale = ContentScale.Crop
                                )
                            } else {
                                // Presets (Emoji text)
                                Text(text = photoPath!!, fontSize = 60.sp)
                            }
                        } else {
                            Icon(
                                imageVector = Icons.Default.Person,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(60.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        OutlinedButton(
                            onClick = { photoPickerLauncher.launch("image/*") },
                            modifier = Modifier.testTag("btn_select_gallery")
                        ) {
                            Icon(Icons.Default.Photo, contentDescription = null)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("गॅलरीमधून निवडा")
                        }

                        if (!photoPath.isNullOrEmpty()) {
                            TextButton(onClick = { viewModel.photoPath.value = null }) {
                                Icon(Icons.Default.Delete, contentDescription = null, tint = MaterialTheme.colorScheme.error)
                                Text("फोटो काढा", color = MaterialTheme.colorScheme.error)
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "किंवा खालीलपैकी प्रतिनिधी चिन्ह (Avatar) निवडा:",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f),
                        modifier = Modifier.padding(vertical = 4.dp)
                    )

                    // Horizontal Avatar Row
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState())
                            .padding(vertical = 8.dp),
                        horizontalArrangement = Arrangement.Center
                    ) {
                        avatarOptions.forEach { (emoji, label) ->
                            Box(
                                modifier = Modifier
                                    .padding(horizontal = 6.dp)
                                    .size(54.dp)
                                    .clip(CircleShape)
                                    .background(
                                        if (photoPath == emoji) MaterialTheme.colorScheme.primary.copy(alpha = 0.2f)
                                        else MaterialTheme.colorScheme.surfaceVariant
                                    )
                                    .border(
                                        2.dp,
                                        if (photoPath == emoji) MaterialTheme.colorScheme.primary
                                        else Color.Transparent,
                                        CircleShape
                                    )
                                    .clickable {
                                        viewModel.photoPath.value = emoji
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                Text(text = emoji, fontSize = 28.sp)
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // 2. Personal Information Card
            FormCard(title = "२. वैयक्तिक माहिती (Personal Details)") {
                Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    FormTextField(
                        value = fullName,
                        onValueChange = { viewModel.fullName.value = it },
                        label = "पूर्ण नाव (आडनाव-नाव-वडिलांचे नाव) *",
                        icon = Icons.Default.Person,
                        testTag = "input_fullname"
                    )

                    FormTextField(
                        value = fatherName,
                        onValueChange = { viewModel.fatherName.value = it },
                        label = "वडिलांचे / पतीचे नाव *",
                        icon = Icons.Default.Person,
                        testTag = "input_fathername"
                    )

                    // Birth date picker
                    OutlinedTextField(
                        value = dob,
                        onValueChange = { },
                        readOnly = true,
                        label = { Text("जन्मतारीख (दि/म/वर्ष)*") },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Default.DateRange,
                                contentDescription = null,
                                modifier = Modifier.clickable { datePickerDialog.show() }
                            )
                        },
                        trailingIcon = {
                            IconButton(onClick = { datePickerDialog.show() }) {
                                Icon(Icons.Default.ArrowDropDown, contentDescription = null)
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { datePickerDialog.show() }
                            .testTag("input_dob")
                    )

                    // Gender Selection
                    Column {
                        Text(
                            text = "लिंग (Gender) *",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(16.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            listOf("पुरुष", "स्त्री", "इतर").forEach { selection ->
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.clickable { viewModel.gender.value = selection }
                                ) {
                                    RadioButton(
                                        selected = gender == selection,
                                        onClick = { viewModel.gender.value = selection }
                                    )
                                    Text(text = selection, fontSize = 15.sp)
                                }
                            }
                        }
                    }

                    // Blood Group selection
                    DropdownField(
                        label = "रक्तगट (Blood Group)",
                        selectedOption = bloodGroup,
                        options = listOf("A+", "A-", "B+", "B-", "AB+", "AB-", "O+", "O-"),
                        onOptionSelected = { viewModel.bloodGroup.value = it }
                    )

                    // Member Type Selection
                    DropdownField(
                        label = "सदस्य प्रकार (Membership Type) *",
                        selectedOption = memberType,
                        options = listOf("सामान्य सदस्य", "युवा सदस्य", "महिला सदस्य"),
                        onOptionSelected = { viewModel.memberType.value = it }
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // 3. Contact & Address Card
            FormCard(title = "३. संपर्क आणि पत्ता (Contact & Address)") {
                Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    FormTextField(
                        value = mobile,
                        onValueChange = {
                            if (it.length <= 10) viewModel.mobile.value = it
                        },
                        label = "मोबाईल नंबर (१० अंकी) *",
                        icon = Icons.Default.Phone,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        testTag = "input_mobile"
                    )

                    FormTextField(
                        value = email,
                        onValueChange = { viewModel.email.value = it },
                        label = "ई-मेल आयडी (Optional)",
                        icon = Icons.Default.Email,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                        testTag = "input_email"
                    )

                    FormTextField(
                        value = village,
                        onValueChange = { viewModel.village.value = it },
                        label = "गाव *",
                        icon = Icons.Default.Home,
                        testTag = "input_village"
                    )

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Box(modifier = Modifier.weight(1f)) {
                            FormTextField(
                                value = taluka,
                                onValueChange = { viewModel.taluka.value = it },
                                label = "तालुका *",
                                icon = Icons.Default.LocationOn,
                                testTag = "input_taluka"
                            )
                        }
                        Box(modifier = Modifier.weight(1f)) {
                            FormTextField(
                                value = district,
                                onValueChange = { viewModel.district.value = it },
                                label = "जिल्हा *",
                                icon = Icons.Default.LocationOn,
                                testTag = "input_district"
                            )
                        }
                    }

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Box(modifier = Modifier.weight(1.2f)) {
                            FormTextField(
                                value = state,
                                onValueChange = { viewModel.state.value = it },
                                label = "राज्य *",
                                icon = Icons.Default.LocationOn,
                                testTag = "input_state"
                            )
                        }
                        Box(modifier = Modifier.weight(0.8f)) {
                            FormTextField(
                                value = pincode,
                                onValueChange = {
                                    if (it.length <= 6) viewModel.pincode.value = it
                                },
                                label = "पिनकोड *",
                                icon = Icons.Default.LocationOn,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                testTag = "input_pincode"
                            )
                        }
                    }

                    FormTextField(
                        value = address,
                        onValueChange = { viewModel.address.value = it },
                        label = "पूर्ण पत्ता (गल्ली, गल्ली क्र., इ.)",
                        icon = Icons.Default.LocationOn,
                        singleLine = false,
                        testTag = "input_address"
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // 4. Other occupation details
            FormCard(title = "४. इतर आवश्यक माहिती (Occupation & Credentials)") {
                Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    FormTextField(
                        value = occupation,
                        onValueChange = { viewModel.occupation.value = it },
                        label = "व्यवसाय / नोकरी",
                        icon = Icons.Default.Home,
                        testTag = "input_occupation"
                    )

                    FormTextField(
                        value = education,
                        onValueChange = { viewModel.education.value = it },
                        label = "शैक्षणिक पात्रता (Education)",
                        icon = Icons.Default.Book,
                        testTag = "input_education"
                    )

                    FormTextField(
                        value = aadhaarLast4,
                        onValueChange = {
                            if (it.length <= 4) viewModel.aadhaarLast4.value = it
                        },
                        label = "आधार कार्ड (शेवटचे ४ अंक) *",
                        icon = Icons.Default.Info,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        testTag = "input_aadhaar"
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Submit Registration / Update button
            Button(
                onClick = {
                    viewModel.registerOrUpdateMember { registered ->
                        viewModel.navigateTo(viewModel.currentScreen.value) // Simple trigger
                        viewModel.navigateTo(com.example.ui.viewmodel.Screen.ID_CARD)
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
                    .testTag("btn_submit_registration")
            ) {
                Icon(
                    imageVector = if (isEditMode) Icons.Default.Check else Icons.Default.CheckCircle,
                    contentDescription = null
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = if (isEditMode) "बदल साठवा (Save Changes)" else "नोंदणी पूर्ण करा (Register Now)",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(modifier = Modifier.height(48.dp))
        }
    }
}

@Composable
fun FormCard(
    title: String,
    content: @Composable () -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Text(
                text = title,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(bottom = 12.dp)
            )
            content()
        }
    }
}

@Composable
fun FormTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    icon: ImageVector,
    singleLine: Boolean = true,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    testTag: String
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label) },
        leadingIcon = { Icon(imageVector = icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary) },
        singleLine = singleLine,
        maxLines = if (singleLine) 1 else 3,
        keyboardOptions = keyboardOptions,
        modifier = Modifier
            .fillMaxWidth()
            .testTag(testTag)
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DropdownField(
    label: String,
    selectedOption: String,
    options: List<String>,
    onOptionSelected: (String) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }

    ExposedDropdownMenuBox(
        expanded = expanded,
        onExpandedChange = { expanded = !expanded }
    ) {
        OutlinedTextField(
            readOnly = true,
            value = selectedOption,
            onValueChange = {},
            label = { Text(label) },
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
            colors = ExposedDropdownMenuDefaults.outlinedTextFieldColors(),
            modifier = Modifier
                .fillMaxWidth()
                .menuAnchor()
        )
        ExposedDropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
            modifier = Modifier.background(MaterialTheme.colorScheme.surface)
        ) {
            options.forEach { selectionOption ->
                DropdownMenuItem(
                    text = { Text(selectionOption) },
                    onClick = {
                        onOptionSelected(selectionOption)
                        expanded = false
                    }
                )
            }
        }
    }
}
