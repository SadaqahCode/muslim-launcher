package com.sadaqahcode.muslimlauncher.service

object HmacKeyManager {

    init {
        System.loadLibrary("muslim_security")
    }

    external fun isKeyValid(): Boolean

    private external fun nativeSign(
        message: ByteArray,
    ): String?

    fun sign(message: String): String? {
        return nativeSign(
            message.toByteArray(Charsets.UTF_8),
        )
    }
}