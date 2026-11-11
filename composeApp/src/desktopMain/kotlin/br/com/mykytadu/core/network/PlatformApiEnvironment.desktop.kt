package br.com.mykytadu.core.network

actual fun getPlatformDefaultApiBaseUrl(environment: ServerEnvironment): String = when (environment) {
    ServerEnvironment.LOCAL -> "http://localhost:8081"
    ServerEnvironment.MOCK -> "http://127.0.0.1:8082"
    ServerEnvironment.PRODUCTION -> "https://api.mykytadu.com"
}

actual fun getPlatformConfiguredApiUrl(): String? =
    System.getProperty("mykytadu.api.url") ?: System.getenv("MYKYTADU_API_URL")

