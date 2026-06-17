package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "members")
data class Member(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val memberId: String,
    val fullName: String,
    val fatherName: String,
    val dob: String,
    val mobile: String,
    val email: String,
    val gender: String,
    val occupation: String,
    val education: String,
    val village: String,
    val taluka: String,
    val district: String,
    val state: String,
    val address: String,
    val pincode: String,
    val photoPath: String?, // Stores local image Uri or captured file path
    val aadhaarLast4: String,
    val bloodGroup: String,
    val memberType: String, // "सामान्य सदस्य" / "युवा सदस्य" / "महिला सदस्य"
    val registrationDate: Long = System.currentTimeMillis()
)
