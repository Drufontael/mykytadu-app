package br.com.mykytadu.di

import io.ktor.client.*
import org.koin.core.KoinApplication
import org.koin.core.context.startKoin
import org.koin.core.context.stopKoin
import org.koin.dsl.koinApplication
import org.koin.mp.KoinPlatformTools
import kotlin.test.Test
import kotlin.test.assertNotNull
import kotlin.test.assertSame
import br.com.mykytadu.data.remote.anilist.AniListAnimeApi
import br.com.mykytadu.data.remote.api.AnimeApi
import kotlin.test.assertIs

class NetworkModuleTest {

    @Test
    fun `deve registrar HttpClient no Koin`() {
        startKoin {
            modules(NetworkModule)
        }
        val httpClient = KoinPlatformTools.defaultContext().get().get<HttpClient>()
        assertNotNull(httpClient)
        stopKoin()
    }

    @Test
    fun `deve resolver HttpClient pelo koin`() {
        val koinApplication: KoinApplication = koinApplication {
            modules(NetworkModule)
        }
        val koin = koinApplication.koin
        val httpClient = koin.get<HttpClient>()
        assertNotNull(httpClient)
        koinApplication.close()
    }
    @Test
    fun `deve retornar a mesma instancia de HttpClient`() {
        val koinApplication: KoinApplication = koinApplication {
            modules(NetworkModule)
        }
        val koin = koinApplication.koin
        val httpClient1 = koin.get<HttpClient>()
        val httpClient2 = koin.get<HttpClient>()
        assertSame(httpClient1, httpClient2)
        koinApplication.close()
    }

    @Test
    fun `deve resolver AnimeApi com implementacao AniList`() {
        val koinApplication = koinApplication {
            modules(NetworkModule)
        }

        try {
            val animeApi = koinApplication.koin.get<AnimeApi>()

            assertIs<AniListAnimeApi>(animeApi)
        } finally {
            koinApplication.close()
        }
    }

    @Test
    fun `deve retornar a mesma instancia de AnimeApi`() {
        val koinApplication = koinApplication {
            modules(NetworkModule)
        }

        try {
            val animeApi1 = koinApplication.koin.get<AnimeApi>()
            val animeApi2 = koinApplication.koin.get<AnimeApi>()

            assertSame(animeApi1, animeApi2)
        } finally {
            koinApplication.close()
        }
    }

    @Test
    fun `deve resolver AuthApi com implementacao KtorAuthApi`() {
        val koinApplication = koinApplication {
            modules(NetworkModule)
        }

        try {
            val authApi = koinApplication.koin.get<br.com.mykytadu.data.remote.api.AuthApi>()

            assertIs<br.com.mykytadu.data.remote.api.KtorAuthApi>(authApi)
        } finally {
            koinApplication.close()
        }
    }

    @Test
    fun `deve retornar a mesma instancia de AuthApi`() {
        val koinApplication = koinApplication {
            modules(NetworkModule)
        }

        try {
            val authApi1 = koinApplication.koin.get<br.com.mykytadu.data.remote.api.AuthApi>()
            val authApi2 = koinApplication.koin.get<br.com.mykytadu.data.remote.api.AuthApi>()

            assertSame(authApi1, authApi2)
        } finally {
            koinApplication.close()
        }
    }

    @Test
    fun `deve resolver SyncApi com implementacao KtorSyncApi`() {
        val koinApplication = koinApplication {
            modules(NetworkModule)
        }

        try {
            val syncApi = koinApplication.koin.get<br.com.mykytadu.data.remote.api.SyncApi>()

            assertIs<br.com.mykytadu.data.remote.api.KtorSyncApi>(syncApi)
        } finally {
            koinApplication.close()
        }
    }

    @Test
    fun `deve retornar a mesma instancia de SyncApi`() {
        val koinApplication = koinApplication {
            modules(NetworkModule)
        }

        try {
            val syncApi1 = koinApplication.koin.get<br.com.mykytadu.data.remote.api.SyncApi>()
            val syncApi2 = koinApplication.koin.get<br.com.mykytadu.data.remote.api.SyncApi>()

            assertSame(syncApi1, syncApi2)
        } finally {
            koinApplication.close()
        }
    }

    @Test
    fun `deve resolver ApiEndpointProvider no Koin e retornar mesma instancia`() {
        val koinApplication = koinApplication {
            modules(NetworkModule)
        }

        try {
            val provider1 = koinApplication.koin.get<br.com.mykytadu.core.network.ApiEndpointProvider>()
            val provider2 = koinApplication.koin.get<br.com.mykytadu.core.network.ApiEndpointProvider>()

            assertNotNull(provider1)
            assertSame(provider1, provider2)
        } finally {
            koinApplication.close()
        }
    }
}
