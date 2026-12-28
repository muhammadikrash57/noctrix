package com.noctrix.app.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.noctrix.app.data.IdeaEntity
import com.noctrix.app.data.SectionEntity
import com.noctrix.app.data.SectionWithCount
import com.noctrix.app.data.VaultCrypto
import com.noctrix.app.data.VaultDatabase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class VaultViewModel(application: Application) : AndroidViewModel(application) {

    private val dao = VaultDatabase.getInstance(application).vaultDao()

    val sections: StateFlow<List<SectionWithCount>> = dao.observeSectionsWithCount()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val allIdeas: StateFlow<List<IdeaEntity>> = dao.observeAllIdeas()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    private val _statusMessage = MutableStateFlow<String?>(null)
    val statusMessage: StateFlow<String?> = _statusMessage.asStateFlow()

    fun clearStatus() {
        _statusMessage.value = null
    }

    fun observeIdeasForSection(sectionId: Long): Flow<List<IdeaEntity>> =
        dao.observeIdeasForSection(sectionId)

    fun addSection(name: String, coverId: Int) {
        val clean = name.trim()
        if (clean.isEmpty()) return
        viewModelScope.launch(Dispatchers.IO) {
            dao.insertSection(SectionEntity(name = clean, icon = "🌙", coverId = coverId))
        }
    }

    fun deleteSection(section: SectionWithCount) {
        viewModelScope.launch(Dispatchers.IO) {
            dao.deleteSection(
                SectionEntity(
                    id = section.id,
                    name = section.name,
                    icon = section.icon,
                    coverId = section.coverId,
                    createdAt = section.createdAt
                )
            )
        }
    }

    fun addIdea(sectionId: Long, title: String, details: String) {
        val cleanTitle = title.trim()
        if (cleanTitle.isEmpty()) return
        viewModelScope.launch(Dispatchers.IO) {
            dao.insertIdea(
                IdeaEntity(
                    sectionId = sectionId,
                    title = cleanTitle,
                    details = details.trim()
                )
            )
        }
    }

    fun togglePin(idea: IdeaEntity) {
        viewModelScope.launch(Dispatchers.IO) {
            dao.updateIdea(idea.copy(isPinned = !idea.isPinned))
        }
    }

    fun deleteIdea(idea: IdeaEntity) {
        viewModelScope.launch(Dispatchers.IO) {
            dao.deleteIdea(idea)
        }
    }

    suspend fun buildEncryptedBackup(passphrase: String): String = withContext(Dispatchers.IO) {
        val secs = dao.getAllSectionsOnce()
        val ideas = dao.getAllIdeasOnce()
        VaultCrypto.exportEncrypted(secs, ideas, passphrase)
    }

    fun restoreEncryptedBackup(payload: String, passphrase: String, replaceExisting: Boolean) {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                val decoded = VaultCrypto.importEncrypted(payload, passphrase)
                if (replaceExisting) {
                    dao.clearAllIdeas()
                    dao.clearAllSections()
                }
                val newSectionIds = mutableMapOf<Int, Long>()
                decoded.sections.forEachIndexed { idx, sec ->
                    val insertedId = dao.insertSection(sec.copy(id = 0))
                    newSectionIds[idx] = insertedId
                }
                decoded.ideasBySectionIndex.forEach { (secIdx, ideaList) ->
                    val targetSecId = newSectionIds[secIdx] ?: return@forEach
                    ideaList.forEach { idea ->
                        dao.insertIdea(idea.copy(id = 0, sectionId = targetSecId))
                    }
                }
                _statusMessage.value =
                    "Restored ${decoded.sections.size} sections successfully!"
            } catch (e: Exception) {
                _statusMessage.value =
                    "Import failed: Wrong PIN or invalid .noctrix file."
            }
        }
    }
}
