package com.example.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface MemberDao {
    @Query("SELECT * FROM members ORDER BY id DESC")
    fun getAllMembers(): Flow<List<Member>>

    @Query("SELECT * FROM members WHERE id = :id LIMIT 1")
    suspend fun getMemberById(id: Int): Member?

    @Query("SELECT * FROM members WHERE memberId = :memberId LIMIT 1")
    suspend fun getMemberByMemberId(memberId: String): Member?

    @Query("SELECT COUNT(*) FROM members")
    suspend fun getMembersCount(): Int

    @Query("SELECT * FROM members WHERE mobile = :mobile LIMIT 1")
    suspend fun getMemberByMobile(mobile: String): Member?

    @Query("SELECT * FROM members WHERE aadhaarLast4 = :aadhaarLast4 LIMIT 1")
    suspend fun getMemberByAadhaar(aadhaarLast4: String): Member?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMember(member: Member): Long

    @Update
    suspend fun updateMember(member: Member)

    @Delete
    suspend fun deleteMember(member: Member)
}
