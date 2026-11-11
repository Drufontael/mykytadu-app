package br.com.mykytadu.features.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import br.com.mykytadu.core.network.ApiEndpointProvider
import br.com.mykytadu.core.network.ServerEnvironment
import br.com.mykytadu.domain.model.AppLanguagePreference
import br.com.mykytadu.domain.model.ThemePreference
import br.com.mykytadu.domain.model.TitleLanguagePreference
import br.com.mykytadu.domain.repository.CatalogCacheManager
import br.com.mykytadu.domain.repository.PreferencesRepository
import br.com.mykytadu.features.settings.model.SettingsUiState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class SettingsViewModel(
    private val preferencesRepository: PreferencesRepository,
    private val cacheManager: CatalogCacheManager? = null,
    private val endpointProvider: ApiEndpointProvider? = null,
) : ViewModel() {

    private val _uiState = MutableStateFlow(
        SettingsUiState(
            serverEnvironment = endpointProvider?.currentEnvironment?.value ?: ServerEnvironment.LOCAL,
            currentBaseUrl = endpointProvider?.getBaseUrl() ?: "",
        ),
    )
    val uiState: StateFlow<SettingsUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            preferencesRepository.observePreferences().collect { prefs ->
                _uiState.update { current ->
                    current.copy(
                        theme = prefs.theme,
                        titleLanguage = prefs.titleLanguage,
                        adultContent = prefs.adultContent,
                        appLanguage = prefs.appLanguage,
                    )
                }
            }
        }

        endpointProvider?.let { provider ->
            viewModelScope.launch {
                provider.currentEnvironment.collect { env ->
                    _uiState.update { current ->
                        current.copy(
                            serverEnvironment = env,
                            currentBaseUrl = provider.getBaseUrl(),
                        )
                    }
                }
            }
        }
    }

    fun setTheme(theme: ThemePreference) {
        viewModelScope.launch {
            preferencesRepository.updateTheme(theme)
        }
    }

    fun setTitleLanguage(language: TitleLanguagePreference) {
        viewModelScope.launch {
            preferencesRepository.updateTitleLanguage(language)
        }
    }

    fun setAdultContent(enabled: Boolean) {
        viewModelScope.launch {
            preferencesRepository.updateAdultContent(enabled)
        }
    }

    fun setAppLanguage(language: AppLanguagePreference) {
        viewModelScope.launch {
            preferencesRepository.updateAppLanguage(language)
        }
    }

    fun setServerEnvironment(environment: ServerEnvironment) {
        endpointProvider?.setEnvironment(environment)
        _uiState.update {
            it.copy(
                serverEnvironment = environment,
                currentBaseUrl = endpointProvider?.getBaseUrl() ?: "",
            )
        }
    }

    fun clearCatalogCache() {
        if (cacheManager == null) return
        viewModelScope.launch {
            _uiState.update { it.copy(isClearingCache = true, cacheClearedMessage = false) }
            cacheManager.clearCatalogCache()
            _uiState.update { it.copy(isClearingCache = false, cacheClearedMessage = true) }
        }
    }

    fun dismissCacheClearedMessage() {
        _uiState.update { it.copy(cacheClearedMessage = false) }
    }
}
