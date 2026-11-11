package br.com.mykytadu.core.network

actual fun getPlatformDefaultApiBaseUrl(environment: ServerEnvironment): String = when (environment) {
    ServerEnvironment.LOCAL -> "http://10.0.2.2:8081"
    ServerEnvironment.MOCK -> "http://10.0.2.2:8082"
    ServerEnvironment.PRODUCTION -> "https://api.mykytadu.com"
}

actual fun getPlatformConfiguredApiUrl(): String? = null

