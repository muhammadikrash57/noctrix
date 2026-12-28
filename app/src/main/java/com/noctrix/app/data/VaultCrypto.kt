package com.noctrix.app.data

import android.util.Base64
import org.json.JSONArray
import org.json.JSONObject
import java.security.SecureRandom
import javax.crypto.Cipher
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.GCMParameterSpec
import javax.crypto.spec.PBEKeySpec
import javax.crypto.spec.SecretKeySpec

object VaultCrypto {

    private const val MAGIC_PREFIX = "NCTX1:"
    private const val DEFAULT_APP_PEPPER = "CrimsonBloodMoon#Noctrix2026"
    private const val SALT_LEN = 16
    private const val IV_LEN = 12
    private const val ITERATIONS = 65_536
    private const val KEY_BITS = 256

    data class DecryptedVault(
        val sections: List<SectionEntity>,
        val ideasBySectionIndex: Map<Int, List<IdeaEntity>>
    )

    fun exportEncrypted(
        sections: List<SectionEntity>,
        ideas: List<IdeaEntity>,
        passphrase: String = ""
    ): String {
        val root = JSONObject()
        root.put("version", 2)
        root.put("exportedAt", System.currentTimeMillis())

        val sectionIdToIndex = HashMap<Long, Int>()
        val sectionsArr = JSONArray()
        sections.forEachIndexed { idx, s ->
            sectionIdToIndex[s.id] = idx
            val obj = JSONObject()
            obj.put("name", s.name)
            obj.put("icon", s.icon)
            obj.put("coverId", s.coverId)
            obj.put("createdAt", s.createdAt)
            sectionsArr.put(obj)
        }
        root.put("sections", sectionsArr)

        val ideasArr = JSONArray()
        ideas.forEach { idea ->
            val secIdx = sectionIdToIndex[idea.sectionId] ?: 0
            val obj = JSONObject()
            obj.put("sectionIndex", secIdx)
            obj.put("title", idea.title)
            obj.put("details", idea.details)
            obj.put("isPinned", idea.isPinned)
            obj.put("createdAt", idea.createdAt)
            ideasArr.put(obj)
        }
        root.put("ideas", ideasArr)

        val plainBytes = root.toString().toByteArray(Charsets.UTF_8)
        val rng = SecureRandom()
        val salt = ByteArray(SALT_LEN).also { rng.nextBytes(it) }
        val iv = ByteArray(IV_LEN).also { rng.nextBytes(it) }

        val key = deriveKey(passphrase, salt)
        val cipher = Cipher.getInstance("AES/GCM/NoPadding")
        cipher.init(Cipher.ENCRYPT_MODE, key, GCMParameterSpec(128, iv))
        val cipherBytes = cipher.doFinal(plainBytes)

        val combined = ByteArray(salt.size + iv.size + cipherBytes.size)
        System.arraycopy(salt, 0, combined, 0, salt.size)
        System.arraycopy(iv, 0, combined, salt.size, iv.size)
        System.arraycopy(cipherBytes, 0, combined, salt.size + iv.size, cipherBytes.size)

        return MAGIC_PREFIX + Base64.encodeToString(combined, Base64.NO_WRAP)
    }

    fun importEncrypted(payload: String, passphrase: String = ""): DecryptedVault {
        val trimmed = payload.trim()
        require(trimmed.startsWith(MAGIC_PREFIX)) { "Invalid .noctrix backup file." }

        val combined = Base64.decode(trimmed.removePrefix(MAGIC_PREFIX), Base64.NO_WRAP)
        require(combined.size > SALT_LEN + IV_LEN + 16) { "Corrupted .noctrix file." }

        val salt = combined.copyOfRange(0, SALT_LEN)
        val iv = combined.copyOfRange(SALT_LEN, SALT_LEN + IV_LEN)
        val cipherBytes = combined.copyOfRange(SALT_LEN + IV_LEN, combined.size)

        val key = deriveKey(passphrase, salt)
        val cipher = Cipher.getInstance("AES/GCM/NoPadding")
        cipher.init(Cipher.DECRYPT_MODE, key, GCMParameterSpec(128, iv))
        val plainBytes = cipher.doFinal(cipherBytes)

        val root = JSONObject(String(plainBytes, Charsets.UTF_8))
        val sectionsArr = root.getJSONArray("sections")
        val sections = mutableListOf<SectionEntity>()
        for (i in 0 until sectionsArr.length()) {
            val obj = sectionsArr.getJSONObject(i)
            sections.add(
                SectionEntity(
                    name = obj.getString("name"),
                    icon = obj.optString("icon", "🌙"),
                    coverId = obj.optInt("coverId", i % 7),
                    createdAt = obj.optLong("createdAt", System.currentTimeMillis())
                )
            )
        }

        val ideasArr = root.getJSONArray("ideas")
        val ideasBySec = mutableMapOf<Int, MutableList<IdeaEntity>>()
        for (i in 0 until ideasArr.length()) {
            val obj = ideasArr.getJSONObject(i)
            val secIdx = obj.getInt("sectionIndex")
            val list = ideasBySec.getOrPut(secIdx) { mutableListOf() }
            list.add(
                IdeaEntity(
                    sectionId = 0,
                    title = obj.getString("title"),
                    details = obj.optString("details", ""),
                    isPinned = obj.optBoolean("isPinned", false),
                    createdAt = obj.optLong("createdAt", System.currentTimeMillis())
                )
            )
        }

        return DecryptedVault(sections, ideasBySec)
    }

    private fun deriveKey(passphrase: String, salt: ByteArray): SecretKeySpec {
        val secret = (passphrase.ifBlank { "" } + DEFAULT_APP_PEPPER).toCharArray()
        val factory = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256")
        val spec = PBEKeySpec(secret, salt, ITERATIONS, KEY_BITS)
        val keyBytes = factory.generateSecret(spec).encoded
        return SecretKeySpec(keyBytes, "AES")
    }
}
