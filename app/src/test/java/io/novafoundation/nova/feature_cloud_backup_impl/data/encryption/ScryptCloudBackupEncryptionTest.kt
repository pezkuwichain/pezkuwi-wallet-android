package io.novafoundation.nova.feature_cloud_backup_impl.data.encryption

import io.novafoundation.nova.feature_cloud_backup_api.domain.model.errors.InvalidBackupPasswordError
import io.novafoundation.nova.feature_cloud_backup_impl.data.UnencryptedPrivateData
import junit.framework.TestCase.assertEquals
import kotlinx.coroutines.runBlocking
import org.bouncycastle.crypto.generators.SCrypt
import org.junit.Test

class ScryptCloudBackupEncryptionTest {

    private val encryption = ScryptCloudBackupEncryption()

    @Test
    fun shouldEncryptAndDecryptToTheSameValue() = runBlocking {
        val plaintext = "Test"
        val password = "12345"

        val encrypted = encryption.encryptBackup(UnencryptedPrivateData(plaintext), password)
        assert(encrypted.isSuccess)
        val decrypted = encryption.decryptBackup(encrypted.getOrThrow(), password)
        assert(decrypted.isSuccess)
        assertEquals(plaintext, decrypted.getOrThrow().unencryptedData)
    }

    /**
     * Known-answer test (RFC 7914 section 12, vector 2). Cloud backups are decrypted with a key
     * derived by BouncyCastle SCrypt, so a dependency bump must still produce the standard output,
     * otherwise backups created by earlier app versions could no longer be opened.
     */
    @Test
    fun scryptMatchesRfc7914Vector() {
        val key = SCrypt.generate("password".toByteArray(), "NaCl".toByteArray(), 1024, 8, 16, 64)
        val expected = "fdbabe1c9d3472007856e7190d01e9fe7c6ad7cbc8237830e77376634b3731622eaf30d92e22a3886ff109279d9830dac727afb94a83ee6d8360cbdfa2cc0640"

        assertEquals(expected, key.joinToString("") { "%02x".format(it) })
    }

    @Test(expected = InvalidBackupPasswordError::class)
    fun shouldFailOnWrongPassword() {
        runBlocking {
            val plaintext = "Test"
            val password = "12345"
            val wrongPassword = "1234"

            val encrypted = encryption.encryptBackup(UnencryptedPrivateData(plaintext), password)
            val decrypted = encryption.decryptBackup(encrypted.getOrThrow(), wrongPassword)

            decrypted.getOrThrow()
        }
    }
}
