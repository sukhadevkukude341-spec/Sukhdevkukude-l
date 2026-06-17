package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AppDatabase
import com.example.data.Member
import com.example.data.MemberRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class Screen {
    HOME,
    REGISTER,
    ID_CARD,
    ADMIN_LOGIN,
    ADMIN_DASHBOARD,
    REPORTS
}

class MemberViewModel(application: Application) : AndroidViewModel(application) {

    private val db = AppDatabase.getDatabase(application)
    private val repository = MemberRepository(db.memberDao())

    // All Members List (Reactive flow)
    val members: StateFlow<List<Member>> = repository.allMembers
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    // Current Screen
    private val _currentScreen = MutableStateFlow(Screen.HOME)
    val currentScreen: StateFlow<Screen> = _currentScreen.asStateFlow()

    // Navigation Back Stack
    private val backStack = mutableListOf<Screen>()

    // Selected Member for Viewing ID Card
    private val _selectedMember = MutableStateFlow<Member?>(null)
    val selectedMember: StateFlow<Member?> = _selectedMember.asStateFlow()

    // Flag for newly registered member to autofocus/congratulate
    private val _newlyRegisteredId = MutableStateFlow<String?>(null)
    val newlyRegisteredId: StateFlow<String?> = _newlyRegisteredId.asStateFlow()

    // Selected Member for Edit (in Admin Dashboard)
    private val _editingMember = MutableStateFlow<Member?>(null)
    val editingMember: StateFlow<Member?> = _editingMember.asStateFlow()

    // Admin Authentication state
    private val _isAdminLoggedIn = MutableStateFlow(false)
    val isAdminLoggedIn: StateFlow<Boolean> = _isAdminLoggedIn.asStateFlow()

    // Form inputs
    val fullName = MutableStateFlow("")
    val fatherName = MutableStateFlow("")
    val dob = MutableStateFlow("")
    val mobile = MutableStateFlow("")
    val email = MutableStateFlow("")
    val gender = MutableStateFlow("पुरुष") // Default
    val occupation = MutableStateFlow("")
    val education = MutableStateFlow("")
    val village = MutableStateFlow("")
    val taluka = MutableStateFlow("")
    val district = MutableStateFlow("")
    val state = MutableStateFlow("महाराष्ट्र") // Default
    val address = MutableStateFlow("")
    val pincode = MutableStateFlow("")
    val photoPath = MutableStateFlow<String?>(null)
    val aadhaarLast4 = MutableStateFlow("")
    val bloodGroup = MutableStateFlow("A+") // Default
    val memberType = MutableStateFlow("सामान्य सदस्य") // Default

    // Error states
    val formError = MutableStateFlow<String?>(null)
    val registrationSuccess = MutableStateFlow<String?>(null)

    // Search query for dashboard
    val searchQuery = MutableStateFlow("")

    fun navigateTo(screen: Screen) {
        if (_currentScreen.value != screen) {
            backStack.add(_currentScreen.value)
            _currentScreen.value = screen
        }
    }

    fun navigateBack() {
        if (backStack.isNotEmpty()) {
            _currentScreen.value = backStack.removeAt(backStack.size - 1)
        } else {
            _currentScreen.value = Screen.HOME
        }
    }

    fun selectMember(member: Member) {
        _selectedMember.value = member
    }

    fun setEditingMember(member: Member?) {
        _editingMember.value = member
        if (member != null) {
            // Populate form fields for edit
            fullName.value = member.fullName
            fatherName.value = member.fatherName
            dob.value = member.dob
            mobile.value = member.mobile
            email.value = member.email
            gender.value = member.gender
            occupation.value = member.occupation
            education.value = member.education
            village.value = member.village
            taluka.value = member.taluka
            district.value = member.district
            state.value = member.state
            address.value = member.address
            pincode.value = member.pincode
            photoPath.value = member.photoPath
            aadhaarLast4.value = member.aadhaarLast4
            bloodGroup.value = member.bloodGroup
            memberType.value = member.memberType
        } else {
            clearForm()
        }
    }

    fun loginAdmin(username: String, password: String): Boolean {
        // Simple secure admin authentication (can be customized)
        if (username.trim() == "admin" && password == "admin123") {
            _isAdminLoggedIn.value = true
            formError.value = null
            navigateTo(Screen.ADMIN_DASHBOARD)
            return true
        } else {
            formError.value = "चुकीचे युझरनाव किंवा पासवर्ड!"
            return false
        }
    }

    fun logoutAdmin() {
        _isAdminLoggedIn.value = false
        navigateTo(Screen.HOME)
    }

    fun clearForm() {
        fullName.value = ""
        fatherName.value = ""
        dob.value = ""
        mobile.value = ""
        email.value = ""
        gender.value = "पुरुष"
        occupation.value = ""
        education.value = ""
        village.value = ""
        taluka.value = ""
        district.value = ""
        state.value = "महाराष्ट्र"
        address.value = ""
        pincode.value = ""
        photoPath.value = null
        aadhaarLast4.value = ""
        bloodGroup.value = "A+"
        memberType.value = "सामान्य सदस्य"
        formError.value = null
        registrationSuccess.value = null
    }

    fun registerOrUpdateMember(onSuccess: (Member) -> Unit) {
        viewModelScope.launch {
            formError.value = null
            
            // Basic validation
            if (fullName.value.trim().isEmpty() ||
                fatherName.value.trim().isEmpty() ||
                dob.value.trim().isEmpty() ||
                mobile.value.trim().size() < 10 ||
                village.value.trim().isEmpty() ||
                taluka.value.trim().isEmpty() ||
                district.value.trim().isEmpty() ||
                aadhaarLast4.value.trim().length != 4
            ) {
                formError.value = "कृपया सर्व आवश्यक माहिती अचूक भरा (मोबाईल १० अंकी आणि आधार शेवटचे ४ अंक आवश्यक)."
                return@launch
            }

            // Mobile number check
            val trimMobile = mobile.value.trim()
            val trimAadhaar = aadhaarLast4.value.trim()
            val editMember = _editingMember.value

            if (editMember == null || editMember.mobile != trimMobile) {
                if (repository.isMobileDuplicate(trimMobile)) {
                    formError.value = "या मोबाईल क्रमांकावर आधीच नोंदणी झालेली आहे!"
                    return@launch
                }
            }

            if (editMember == null || editMember.aadhaarLast4 != trimAadhaar) {
                if (repository.isAadhaarDuplicate(trimAadhaar)) {
                    formError.value = "या आधार क्रमांकावर आधीच नोंदणी झालेली आहे!"
                    return@launch
                }
            }

            if (editMember != null) {
                // Update
                val updatedMember = editMember.copy(
                    fullName = fullName.value.trim(),
                    fatherName = fatherName.value.trim(),
                    dob = dob.value.trim(),
                    mobile = trimMobile,
                    email = email.value.trim(),
                    gender = gender.value,
                    occupation = occupation.value.trim(),
                    education = education.value.trim(),
                    village = village.value.trim(),
                    taluka = taluka.value.trim(),
                    district = district.value.trim(),
                    state = state.value.trim(),
                    address = address.value.trim(),
                    pincode = pincode.value.trim(),
                    photoPath = photoPath.value,
                    aadhaarLast4 = trimAadhaar,
                    bloodGroup = bloodGroup.value,
                    memberType = memberType.value
                )
                repository.updateMember(updatedMember)
                _selectedMember.value = updatedMember
                _editingMember.value = null
                clearForm()
                onSuccess(updatedMember)
            } else {
                // Register new
                val generatedId = repository.generateNextMemberId()
                val newMember = Member(
                    memberId = generatedId,
                    fullName = fullName.value.trim(),
                    fatherName = fatherName.value.trim(),
                    dob = dob.value.trim(),
                    mobile = trimMobile,
                    email = email.value.trim(),
                    gender = gender.value,
                    occupation = occupation.value.trim(),
                    education = education.value.trim(),
                    village = village.value.trim(),
                    taluka = taluka.value.trim(),
                    district = district.value.trim(),
                    state = state.value.trim(),
                    address = address.value.trim(),
                    pincode = pincode.value.trim(),
                    photoPath = photoPath.value,
                    aadhaarLast4 = trimAadhaar,
                    bloodGroup = bloodGroup.value,
                    memberType = memberType.value
                )
                repository.insertMember(newMember)
                _selectedMember.value = newMember
                _newlyRegisteredId.value = generatedId
                clearForm()
                onSuccess(newMember)
            }
        }
    }

    fun deleteMember(member: Member) {
        viewModelScope.launch {
            repository.deleteMember(member)
        }
    }

    private fun String.size() = this.length
}
