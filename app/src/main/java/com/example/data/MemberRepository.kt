package com.example.data

import kotlinx.coroutines.flow.Flow
import java.util.Calendar

class MemberRepository(private val memberDao: MemberDao) {

    val allMembers: Flow<List<Member>> = memberDao.getAllMembers()

    suspend fun getMemberById(id: Int): Member? {
        return memberDao.getMemberById(id)
    }

    suspend fun getMemberByMemberId(memberId: String): Member? {
        return memberDao.getMemberByMemberId(memberId)
    }

    suspend fun isMobileDuplicate(mobile: String): Boolean {
        if (mobile.trim().isEmpty()) return false
        return memberDao.getMemberByMobile(mobile.trim()) != null
    }

    suspend fun isAadhaarDuplicate(aadhaarLast4: String): Boolean {
        if (aadhaarLast4.trim().isEmpty()) return false
        return memberDao.getMemberByAadhaar(aadhaarLast4.trim()) != null
    }

    suspend fun generateNextMemberId(): String {
        val currentYear = Calendar.getInstance().get(Calendar.YEAR)
        val count = memberDao.getMembersCount()
        val nextSeq = count + 1
        return String.format("MSM-%d-%04d", currentYear, nextSeq)
    }

    suspend fun insertMember(member: Member): Long {
        return memberDao.insertMember(member)
    }

    suspend fun updateMember(member: Member) {
        memberDao.updateMember(member)
    }

    suspend fun deleteMember(member: Member) {
        memberDao.deleteMember(member)
    }
}
