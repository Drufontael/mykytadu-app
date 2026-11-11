package br.com.mykytadu.core.network

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

enum class ServerEnvironment(val displayName: String) {
    LOCAL("Local (Backend :8081)"),
    MOCK("Mock OpenAPI (Prism :8082)"),
    PRODUCTION("Produção (Remoto)");
}

expect fun getPlatformDefaultApiBaseUrl(environment: ServerEnvironment): String

expect fun getPlatformConfiguredApiUrl(): String?

interface ApiEndpointProvider {
    val currentEnvironment: StateFlow<ServerEnvironment>
    fun getBaseUrl(): String
    fun setEnvironment(environment: ServerEnvironment)
}

class DefaultApiEndpointProvider(
    initialEnvironment: ServerEnvironment = ServerEnvironment.LOCAL,
) : ApiEndpointProvider {

    private val _currentEnvironment = MutableStateFlow(initialEnvironment)
    override val currentEnvironment: StateFlow<ServerEnvironment> = _currentEnvironment.asStateFlow()

    override fun getBaseUrl(): String {
        val configured = getPlatformConfiguredApiUrl()
        if (!configured.isNullOrBlank()) {
            return configured.trimEnd('/')
        }
        return getPlatformDefaultApiBaseUrl(_currentEnvironment.value).trimEnd('/')
    }

    override fun setEnvironment(environment: ServerEnvironment) {
        _currentEnvironment.value = environment
    }
}

