package com.noctrix.app.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface VaultDao {

    @Query(
        """
        SELECT s.id, s.name, s.icon, s.coverId, s.createdAt, COUNT(i.id) AS ideaCount
        FROM sections s
        LEFT JOIN ideas i ON s.id = i.sectionId
        GROUP BY s.id
        ORDER BY s.createdAt ASC
        """
    )
    fun observeSectionsWithCount(): Flow<List<SectionWithCount>>

    @Query("SELECT * FROM sections ORDER BY createdAt ASC")
    suspend fun getAllSectionsOnce(): List<SectionEntity>

    @Query("SELECT * FROM ideas WHERE sectionId = :sectionId ORDER BY isPinned DESC, createdAt DESC")
    fun observeIdeasForSection(sectionId: Long): Flow<List<IdeaEntity>>

    @Query("SELECT * FROM ideas ORDER BY createdAt DESC")
    fun observeAllIdeas(): Flow<List<IdeaEntity>>

    @Query("SELECT * FROM ideas ORDER BY createdAt ASC")
    suspend fun getAllIdeasOnce(): List<IdeaEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSection(section: SectionEntity): Long

    @Delete
    suspend fun deleteSection(section: SectionEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertIdea(idea: IdeaEntity): Long

    @Update
    suspend fun updateIdea(idea: IdeaEntity)

    @Delete
    suspend fun deleteIdea(idea: IdeaEntity)

    @Query("DELETE FROM ideas")
    suspend fun clearAllIdeas()

    @Query("DELETE FROM sections")
    suspend fun clearAllSections()
}
