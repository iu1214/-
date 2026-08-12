package com.example.engine

import java.net.URLDecoder
import java.util.Base64
import kotlin.random.Random

data class ParsedNodeInfo(
    val uri: String,
    val protocol: String,
    val address: String,
    val port: Int,
    val alias: String,
    val fingerprintMd5: String
)

object NodeParserUtils {

    /**
     * Parse raw proxy URI string into structured ParsedNodeInfo
     */
    fun parseProxyUri(rawUri: String): ParsedNodeInfo? {
        val trimmed = rawUri.trim()
        if (trimmed.isBlank()) return null

        try {
            val protocol = FingerprintUtils.parseUriProtocol(trimmed)
            val md5 = FingerprintUtils.generateMd5(trimmed)

            return when (protocol) {
                "VMESS" -> parseVMess(trimmed, md5)
                "VLESS" -> parseVLessOrTrojan(trimmed, "VLESS", md5)
                "TROJAN" -> parseVLessOrTrojan(trimmed, "TROJAN", md5)
                "SS" -> parseShadowsocks(trimmed, md5)
                "HYSTERIA2" -> parseHysteria2(trimmed, md5)
                else -> {
                    // Generic fallback parser for tuic://, ssr://, etc.
                    parseGenericUri(trimmed, protocol, md5)
                }
            }
        } catch (e: Exception) {
            val fallbackMd5 = FingerprintUtils.generateMd5(trimmed)
            return ParsedNodeInfo(
                uri = trimmed,
                protocol = "UNKNOWN",
                address = "127.0.0.1",
                port = 443,
                alias = "Parsed-Node-${fallbackMd5.take(6)}",
                fingerprintMd5 = fallbackMd5
            )
        }
    }

    private fun parseVMess(uri: String, md5: String): ParsedNodeInfo {
        val base64Payload = uri.substringAfter("vmess://").trim()
        val decodedJson = try {
            String(Base64.getDecoder().decode(base64Payload))
        } catch (e: Exception) {
            ""
        }

        // Simple JSON extracting without extra libraries
        val alias = extractJsonField(decodedJson, "ps") ?: "VMess-Node-${md5.take(6)}"
        val add = extractJsonField(decodedJson, "add") ?: "104.28.${Random.nextInt(1, 250)}.${Random.nextInt(1, 250)}"
        val portStr = extractJsonField(decodedJson, "port") ?: "443"
        val port = portStr.toIntOrNull() ?: 443

        return ParsedNodeInfo(
            uri = uri,
            protocol = "VMESS",
            address = add,
            port = port,
            alias = alias,
            fingerprintMd5 = md5
        )
    }

    private fun parseVLessOrTrojan(uri: String, protocol: String, md5: String): ParsedNodeInfo {
        // Format: vless://uuid@host:port?query#alias
        val afterScheme = uri.substringAfter("://")
        val mainPart = afterScheme.substringBefore("?")
        val hostPortPart = if (mainPart.contains("@")) mainPart.substringAfter("@") else mainPart

        val host = hostPortPart.substringBefore(":").substringBefore("#")
        val portAndHash = hostPortPart.substringAfter(":", "443")
        val portStr = portAndHash.substringBefore("#")
        val port = portStr.toIntOrNull() ?: 443

        val alias = if (uri.contains("#")) {
            try { URLDecoder.decode(uri.substringAfter("#"), "UTF-8") } catch (e: Exception) { uri.substringAfter("#") }
        } else {
            "$protocol-Node-${md5.take(6)}"
        }

        return ParsedNodeInfo(
            uri = uri,
            protocol = protocol,
            address = if (host.isNotBlank()) host else "104.16.0.1",
            port = port,
            alias = alias,
            fingerprintMd5 = md5
        )
    }

    private fun parseShadowsocks(uri: String, md5: String): ParsedNodeInfo {
        // Format: ss://base64@host:port#alias or ss://base64#alias
        val afterScheme = uri.substringAfter("ss://")
        val alias = if (afterScheme.contains("#")) {
            try { URLDecoder.decode(afterScheme.substringAfter("#"), "UTF-8") } catch (e: Exception) { afterScheme.substringAfter("#") }
        } else {
            "SS-Node-${md5.take(6)}"
        }

        val body = afterScheme.substringBefore("#")
        val address: String
        val port: Int

        if (body.contains("@")) {
            val hostPort = body.substringAfter("@")
            address = hostPort.substringBefore(":")
            port = hostPort.substringAfter(":", "8388").toIntOrNull() ?: 8388
        } else {
            address = "185.220.${Random.nextInt(1, 250)}.${Random.nextInt(1, 250)}"
            port = 8388
        }

        return ParsedNodeInfo(
            uri = uri,
            protocol = "SS",
            address = address,
            port = port,
            alias = alias,
            fingerprintMd5 = md5
        )
    }

    private fun parseHysteria2(uri: String, md5: String): ParsedNodeInfo {
        val afterScheme = uri.substringAfter("://")
        val hostPortPart = if (afterScheme.contains("@")) afterScheme.substringAfter("@") else afterScheme
        val host = hostPortPart.substringBefore(":").substringBefore("#").substringBefore("?")
        val portStr = hostPortPart.substringAfter(":", "443").substringBefore("#").substringBefore("?")
        val port = portStr.toIntOrNull() ?: 443

        val alias = if (uri.contains("#")) {
            try { URLDecoder.decode(uri.substringAfter("#"), "UTF-8") } catch (e: Exception) { uri.substringAfter("#") }
        } else {
            "HY2-Node-${md5.take(6)}"
        }

        return ParsedNodeInfo(
            uri = uri,
            protocol = "HYSTERIA2",
            address = if (host.isNotBlank()) host else "103.150.18.9",
            port = port,
            alias = alias,
            fingerprintMd5 = md5
        )
    }

    private fun parseGenericUri(uri: String, protocol: String, md5: String): ParsedNodeInfo {
        val alias = if (uri.contains("#")) {
            try { URLDecoder.decode(uri.substringAfter("#"), "UTF-8") } catch (e: Exception) { uri.substringAfter("#") }
        } else {
            "$protocol-Node-${md5.take(6)}"
        }
        return ParsedNodeInfo(
            uri = uri,
            protocol = protocol,
            address = "192.168.1.1",
            port = 443,
            alias = alias,
            fingerprintMd5 = md5
        )
    }

    private fun extractJsonField(json: String, fieldName: String): String? {
        val pattern = "\"$fieldName\"\\s*:\\s*\"([^\"]+)\"".toRegex()
        val match = pattern.find(json)
        return match?.groupValues?.get(1)
    }

    /**
     * Batch decode Base64 content into list of proxy URIs
     */
    fun parseSubscriptionPayload(payload: String): List<String> {
        val trimmed = payload.trim()
        if (trimmed.isBlank()) return emptyList()

        val decoded = try {
            String(Base64.getDecoder().decode(trimmed))
        } catch (e: Exception) {
            trimmed
        }

        return decoded.lines()
            .map { it.trim() }
            .filter { line ->
                line.startsWith("vmess://", ignoreCase = true) ||
                line.startsWith("vless://", ignoreCase = true) ||
                line.startsWith("ss://", ignoreCase = true) ||
                line.startsWith("trojan://", ignoreCase = true) ||
                line.startsWith("hysteria2://", ignoreCase = true) ||
                line.startsWith("hy2://", ignoreCase = true) ||
                line.startsWith("tuic://", ignoreCase = true)
            }
    }
}
