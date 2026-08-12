package com.example.engine

object LogSanitizer {
    private val ipRegex = Regex("""\b\d{1,3}\.\d{1,3}\.\d{1,3}\.\d{1,3}\b""")
    private val tokenRegex = Regex("""(?i)(token|password|secret|key|uuid)=([a-zA-Z0-9\-_]+)""")

    fun sanitize(message: String): String {
        var result = message
        // Mask IPv4 addresses
        result = ipRegex.replace(result) { match ->
            val parts = match.value.split(".")
            if (parts.size == 4) "${parts[0]}.${parts[1]}.*.*" else "***.***.*.*"
        }
        // Mask token/password values
        result = tokenRegex.replace(result) { match ->
            val key = match.groupValues[1]
            "$key=***MASKED***"
        }
        return result
    }
}
