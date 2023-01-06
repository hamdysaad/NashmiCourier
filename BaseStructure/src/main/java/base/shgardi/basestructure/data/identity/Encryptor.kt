package base.shgardi.basestructure.data.identity

import android.util.Base64
import base.shgardi.basestructure.app_base.data.identity.IdentityApiServices
import org.cryptonode.jncryptor.AES256JNCryptor
import org.cryptonode.jncryptor.JNCryptor


object Encryptor {

    private const val IDENTITY_ENCRYPTION_KEY = "c11a72b85b814bd1856cc658aa447ae8"

    private fun encrypt(valueToEncrypt: String, encryptionKey: String): String {
        val cryptor: JNCryptor = AES256JNCryptor()
        val plaintext = valueToEncrypt.toByteArray()
        val ciphertext = cryptor.encryptData(plaintext, encryptionKey.toCharArray())
        return Base64.encodeToString(ciphertext, Base64.NO_WRAP).trim()
    }

    fun getEncryptedIdentityApiKey(): String {
        return encrypt(IdentityApiServices.SHGARDI_KEY_VALUE, IDENTITY_ENCRYPTION_KEY)
    }

    fun encryptPhoneNumber(phone: String): String {
        return encrypt(phone, IDENTITY_ENCRYPTION_KEY)
    }
}