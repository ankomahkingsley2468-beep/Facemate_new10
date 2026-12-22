/*
 * SPDX-FileCopyrightText: 2026 FaceMate contributors
 * SPDX-License-Identifier: Apache-2.0
 */

package com.dot.gallery.app.presentation.facemate

import android.content.Context
import android.graphics.Bitmap
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import android.util.Base64
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.dot.gallery.core.ml.FaceHelper
import com.dot.gallery.core.ml.ModelManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.nio.ByteBuffer
import java.security.KeyStore
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec

/**
 * Explicit, foreground-only owner greeting setup. Camera capture is launched by Android's
 * visible camera UI. Only an encrypted face embedding and the preferred name are retained;
 * the captured bitmap is never written to disk.
 *
 * This is a convenience greeting, not authentication or a way to unlock protected content.
 */
@Composable
fun FaceMateOwnerScreen() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val vault = remember(context) { OwnerProfileVault(context.applicationContext) }
    var ownerName by remember { mutableStateOf(vault.read()?.name.orEmpty()) }
    var hasProfile by remember { mutableStateOf(vault.read() != null) }
    var greetingEnabled by remember { mutableStateOf(vault.isEnabled()) }
    var message by remember { mutableStateOf("Owner checks are off. Enrol yourself, then enable manual checks.") }
    var busy by remember { mutableStateOf(false) }

    val capture = rememberLauncherForActivityResult(ActivityResultContracts.TakePicturePreview()) { bitmap ->
        if (bitmap == null) {
            message = "Camera capture was cancelled. Your gallery is unchanged."
        } else {
            scope.launch {
                busy = true
                message = "Checking the captured image on this device…"
                val result = withContext(Dispatchers.IO) {
                    runCatching {
                        require(ownerName.isNotBlank()) { "Enter the name you want FaceMate to use first." }
                        val manager = ModelManager(context.applicationContext)
                        manager.ensureInitialized()
                        val helper = FaceHelper(manager)
                        try {
                            require(helper.isDetectionAvailable && helper.isRecognitionAvailable) {
                                "Face models are not ready. Install the face models and try again."
                            }
                            val faces = helper.detect(bitmap)
                            require(faces.size == 1) {
                                "Please capture one clear face at a time. Detected ${faces.size}."
                            }
                            val embedding = helper.embed(bitmap, faces).singleOrNull()
                                ?: error("The face could not be processed. Please try again.")
                            OwnerProfileVault(context.applicationContext).write(ownerName.trim(), embedding)
                            "Owner profile saved securely on this device. The captured photo was not saved."
                        } finally {
                            helper.close()
                        }
                    }.getOrElse { it.message ?: "FaceMate could not enrol this face." }
                }
                hasProfile = vault.read() != null
                message = result
                busy = false
            }
        }
    }

    val verify = rememberLauncherForActivityResult(ActivityResultContracts.TakePicturePreview()) { bitmap ->
        if (bitmap == null) {
            message = "Camera check cancelled. No changes were made."
        } else {
            scope.launch {
                busy = true
                val result = withContext(Dispatchers.IO) {
                    runCatching {
                        val saved = OwnerProfileVault(context.applicationContext).read()
                            ?: error("No owner profile is enrolled yet.")
                        val manager = ModelManager(context.applicationContext)
                        manager.ensureInitialized()
                        val helper = FaceHelper(manager)
                        try {
                            require(helper.isDetectionAvailable && helper.isRecognitionAvailable) {
                                "Face models are not ready. Install the face models and try again."
                            }
                            val faces = helper.detect(bitmap)
                            require(faces.size == 1) { "Please capture one clear face at a time." }
                            val live = helper.embed(bitmap, faces).singleOrNull()
                                ?: error("Face processing failed. Try again.")
                            val similarity = FaceHelper.cosine(saved.embedding, live)
                            if (similarity >= OWNER_MATCH_THRESHOLD) {
                                "Welcome back, ${saved.name}! FaceMate matched the enrolled owner."
                            } else {
                                "No confident owner match. Your gallery remains available as usual."
                            }
                        } finally {
                            helper.close()
                        }
                    }.getOrElse { it.message ?: "Owner check could not be completed." }
                }
                message = result
                busy = false
            }
        }
    }

    Column(
        modifier = Modifier.fillMaxSize().padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text("FaceMate owner greeting", style = MaterialTheme.typography.headlineSmall)
        Text(
            "Optional and on-device. Enrol only yourself. The camera opens visibly only when you tap a button. " +
                "Owner checks are manual in this version; this feature is not a security lock.",
            style = MaterialTheme.typography.bodyMedium
        )
        OutlinedTextField(
            value = ownerName,
            onValueChange = { ownerName = it },
            label = { Text("Preferred greeting name") },
            singleLine = true,
            enabled = !busy
        )
        Button(onClick = { capture.launch(null) }, enabled = !busy && ownerName.isNotBlank()) {
            Text(if (hasProfile) "Replace owner profile" else "Enrol owner with camera")
        }
        androidx.compose.foundation.layout.Row(
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Switch(
                checked = greetingEnabled,
                onCheckedChange = {
                    greetingEnabled = it
                    vault.setEnabled(it)
                    message = if (it) "Manual owner checks enabled." else "Manual owner checks disabled."
                },
                enabled = !busy && hasProfile
            )
            Text("Enable manual owner greeting checks")
        }
        Button(onClick = { verify.launch(null) }, enabled = !busy && hasProfile && greetingEnabled) {
            Text("Check owner and preview greeting")
        }
        Button(
            onClick = {
                vault.clear()
                hasProfile = false
                greetingEnabled = false
                ownerName = ""
                message = "Owner profile deleted from this device."
            },
            enabled = !busy && hasProfile
        ) {
            Text("Delete owner profile")
        }
        Text(message, style = MaterialTheme.typography.bodyMedium)
        Text(
            "Privacy: FaceMate stores an encrypted face template and preferred name in app-private storage. " +
                "It does not upload them. No face match is used to unlock the gallery or approve actions.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

private const val OWNER_MATCH_THRESHOLD = 0.62f

private data class StoredOwner(val name: String, val embedding: FloatArray)

/** AES-GCM encrypted owner template backed by an Android Keystore key. */
private class OwnerProfileVault(context: Context) {
    private val preferences = context.getSharedPreferences("facemate_owner_profile", Context.MODE_PRIVATE)

    fun read(): StoredOwner? = runCatching {
        val encoded = preferences.getString("encrypted_profile", null) ?: return null
        val packed = Base64.decode(encoded, Base64.NO_WRAP)
        require(packed.size > 12) { "Stored owner profile is invalid." }
        val iv = packed.copyOfRange(0, 12)
        val ciphertext = packed.copyOfRange(12, packed.size)
        val cipher = Cipher.getInstance("AES/GCM/NoPadding")
        cipher.init(Cipher.DECRYPT_MODE, key(), GCMParameterSpec(128, iv))
        val plain = ByteBuffer.wrap(cipher.doFinal(ciphertext))
        val nameLength = plain.int
        require(nameLength in 1..256 && nameLength <= plain.remaining())
        val nameBytes = ByteArray(nameLength).also(plain::get)
        val count = plain.int
        require(count in 1..1024 && plain.remaining() == count * 4)
        val embedding = FloatArray(count) { plain.float }
        StoredOwner(String(nameBytes, Charsets.UTF_8), embedding)
    }.getOrNull()

    fun write(name: String, embedding: FloatArray) {
        require(name.isNotBlank() && embedding.isNotEmpty())
        val nameBytes = name.toByteArray(Charsets.UTF_8)
        val plain = ByteBuffer.allocate(4 + nameBytes.size + 4 + embedding.size * 4)
            .putInt(nameBytes.size).put(nameBytes).putInt(embedding.size)
        embedding.forEach(plain::putFloat)
        val cipher = Cipher.getInstance("AES/GCM/NoPadding")
        cipher.init(Cipher.ENCRYPT_MODE, key())
        val packed = cipher.iv + cipher.doFinal(plain.array())
        check(preferences.edit().putString("encrypted_profile", Base64.encodeToString(packed, Base64.NO_WRAP)).commit()) {
            "Could not save the encrypted owner profile."
        }
    }

    fun isEnabled(): Boolean = preferences.getBoolean("greeting_enabled", false)

    fun setEnabled(enabled: Boolean) {
        preferences.edit().putBoolean("greeting_enabled", enabled).apply()
    }

    fun clear() {
        preferences.edit().clear().commit()
        runCatching {
            val store = KeyStore.getInstance("AndroidKeyStore").apply { load(null) }
            store.deleteEntry(KEY_ALIAS)
        }
    }

    private fun key(): SecretKey {
        val store = KeyStore.getInstance("AndroidKeyStore").apply { load(null) }
        (store.getKey(KEY_ALIAS, null) as? SecretKey)?.let { return it }
        val generator = KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, "AndroidKeyStore")
        generator.init(
            KeyGenParameterSpec.Builder(
                KEY_ALIAS,
                KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT
            ).setBlockModes(KeyProperties.BLOCK_MODE_GCM)
                .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
                .setRandomizedEncryptionRequired(true)
                .build()
        )
        return generator.generateKey()
    }

    private companion object {
        const val KEY_ALIAS = "facemate.owner.profile.v1"
    }
}
