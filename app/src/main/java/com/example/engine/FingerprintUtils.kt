package com.example.engine

import java.security.MessageDigest

object FingerprintUtils {
    fun generateMd5(uri: String): String {
        return try {
            // Standardize URI features: protocol + host/address + port
            val cleaned = uri.trim().lowercase()
            val md = MessageDigest.getInstance("MD5")
            val digest = md.digest(cleaned.toByteArray())
            digest.joinToString("") { "%02x".format(it) }
        } catch (e: Exception) {
            uri.hashCode().toString()
        }
    }

    fun parseUriProtocol(uri: String): String {
        val trimmed = uri.trim()
        return when {
            trimmed.startsWith("vmess://", ignoreCase = true) -> "VMESS"
            trimmed.startsWith("vless://", ignoreCase = true) -> "VLESS"
            trimmed.startsWith("ss://", ignoreCase = true) -> "SS"
            trimmed.startsWith("trojan://", ignoreCase = true) -> "TROJAN"
            trimmed.startsWith("hysteria2://", ignoreCase = true) || trimmed.startsWith("hy2://", ignoreCase = true) -> "HYSTERIA2"
            else -> "UNKNOWN"
        }
    }
}
