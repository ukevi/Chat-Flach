package com.example.data.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface MemoryDao {
    @Query("SELECT * FROM ai_memories WHERE userEmail = :userEmail OR (:userEmail != '' AND userEmail = '') OR (:userEmail = '' AND (userEmail = '' OR userEmail IS NULL)) ORDER BY timestamp DESC")
    fun getMemoriesForUser(userEmail: String): Flow<List<MemoryEntity>>

    @Query("SELECT * FROM ai_memories WHERE isEnabled = 1 AND (userEmail = :userEmail OR (:userEmail != '' AND userEmail = '') OR (:userEmail = '' AND (userEmail = '' OR userEmail IS NULL))) ORDER BY timestamp DESC")
    fun getActiveMemoriesForUser(userEmail: String): Flow<List<MemoryEntity>>

    @Query("SELECT * FROM ai_memories WHERE isEnabled = 1 AND (userEmail = :userEmail OR (:userEmail != '' AND userEmail = '') OR (:userEmail = '' AND (userEmail = '' OR userEmail IS NULL))) ORDER BY timestamp DESC")
    suspend fun getActiveMemoriesForUserSync(userEmail: String): List<MemoryEntity>

    @Query("UPDATE ai_memories SET userEmail = :userEmail WHERE userEmail = '' OR userEmail IS NULL")
    suspend fun claimUnassignedMemories(userEmail: String)

    @Query("UPDATE ai_memories SET userEmail = :userEmail WHERE userEmail = 'guest@chatflash.local'")
    suspend fun claimGuestMemories(userEmail: String)

    @Query("SELECT * FROM ai_memories ORDER BY timestamp DESC")
    fun getAllMemories(): Flow<List<MemoryEntity>>

    @Query("SELECT * FROM ai_memories WHERE isEnabled = 1 ORDER BY timestamp DESC")
    fun getActiveMemories(): Flow<List<MemoryEntity>>

    @Query("SELECT * FROM ai_memories WHERE isEnabled = 1 ORDER BY timestamp DESC")
    suspend fun getActiveMemoriesSync(): List<MemoryEntity>

    @Query("SELECT * FROM ai_memories WHERE id = :id LIMIT 1")
    suspend fun getMemoryById(id: Long): MemoryEntity?

    @Query("SELECT * FROM ai_memories WHERE LOWER(content) = LOWER(:content) LIMIT 1")
    suspend fun findMemoryByContent(content: String): MemoryEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMemory(memory: MemoryEntity): Long

    @Update
    suspend fun updateMemory(memory: MemoryEntity)

    @Query("UPDATE ai_memories SET isEnabled = :isEnabled WHERE id = :id")
    suspend fun toggleMemory(id: Long, isEnabled: Boolean)

    @Query("DELETE FROM ai_memories WHERE id = :id")
    suspend fun deleteMemoryById(id: Long)

    @Query("DELETE FROM ai_memories")
    suspend fun deleteAllMemories()

    @Query("DELETE FROM ai_memories WHERE userEmail = :userEmail")
    suspend fun deleteMemoriesForUser(userEmail: String)
}
