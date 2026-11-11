package br.com.mykytadu.data.remote.api

import br.com.mykytadu.core.network.NetworkFailure
import br.com.mykytadu.core.network.NetworkResult
import br.com.mykytadu.di.configureSharedHttpClient
import br.com.mykytadu.domain.model.translation.LanguageCode
import io.ktor.client.HttpClient
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.respond
import io.ktor.client.plugins.logging.EMPTY
import io.ktor.client.plugins.logging.Logger
import io.ktor.http.ContentType
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.http.headersOf
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertTrue

class KtorTranslationApiTest {

    private val jsonHeaders = headersOf(HttpHeaders.ContentType, ContentType.Application.Json.toString())

    @Test
    fun `translate retorna texto traduzido e decodifica entidades html com sucesso`() = runTest {
        val responseJson = """
            {
              "responseData": {
                "translatedText": "Hist&#39;ria de um jovem pirata &quot;Luffy&quot;",
                "match": 0.85
              },
              "responseStatus": 200
            }
        """.trimIndent()

        var requestedUrl: String? = null
        val engine = MockEngine { request ->
            requestedUrl = request.url.toString()
            respond(responseJson, HttpStatusCode.OK, jsonHeaders)
        }
        val api = KtorTranslationApi(createTestClient(engine))

        val result = api.translate(
            text = "Story of a young pirate 'Luffy'",
            sourceLanguage = LanguageCode.ENGLISH,
            targetLanguage = LanguageCode.PORTUGUESE,
        )

        val success = assertIs<NetworkResult.Success<String>>(result)
        assertEquals("Hist'ria de um jovem pirata \"Luffy\"", success.value)
        assertEquals(true, requestedUrl?.contains("langpair=en%7Cpt") == true || requestedUrl?.contains("langpair=en|pt") == true)
    }

    @Test
    fun `translate retorna texto original imediatamente quando idiomas sao iguais`() = runTest {
        var callCount = 0
        val engine = MockEngine {
            callCount++
            respond("{}", HttpStatusCode.OK, jsonHeaders)
        }
        val api = KtorTranslationApi(createTestClient(engine))

        val result = api.translate(
            text = "Already in english",
            sourceLanguage = LanguageCode.ENGLISH,
            targetLanguage = LanguageCode.ENGLISH,
        )

        val success = assertIs<NetworkResult.Success<String>>(result)
        assertEquals("Already in english", success.value)
        assertEquals(0, callCount)
    }

    @Test
    fun `translate retorna vazio sem chamada de rede para texto em branco`() = runTest {
        var callCount = 0
        val engine = MockEngine {
            callCount++
            respond("{}", HttpStatusCode.OK, jsonHeaders)
        }
        val api = KtorTranslationApi(createTestClient(engine))

        val result = api.translate(
            text = "   ",
            sourceLanguage = LanguageCode.ENGLISH,
            targetLanguage = LanguageCode.PORTUGUESE,
        )

        val success = assertIs<NetworkResult.Success<String>>(result)
        assertEquals("", success.value)
        assertEquals(0, callCount)
    }

    @Test
    fun `translate retorna NetworkResult Failure quando resposta http falha`() = runTest {
        val engine = MockEngine {
            respond("Service unavailable", HttpStatusCode.ServiceUnavailable)
        }
        val api = KtorTranslationApi(createTestClient(engine))

        val result = api.translate(
            text = "Valid text",
            sourceLanguage = LanguageCode.ENGLISH,
            targetLanguage = LanguageCode.PORTUGUESE,
        )

        val failure = assertIs<NetworkResult.Failure>(result)
        val httpFailure = assertIs<NetworkFailure.Http>(failure.error)
        assertEquals(503, httpFailure.statusCode)
    }

    @Test
    fun `translate com texto maior que 1000 caracteres divide em chunks e reune a traducao`() = runTest {
        val paragraph1 = "In a world where magic is everything, Asta and Yuno are found abandoned at a church on the same day. " +
            "While Yuno is gifted with exceptional magical powers, Asta is the only one in this world without any. " +
            "At the age of fifteen, both receive their Grimoires, magic books that amplify their holder's magic."
        val paragraph2 = "Yuno gets a rare Four-Leaf Clover Grimoire, similar to the one held by the original Wizard King, " +
            "while Asta receives a mysterious Five-Leaf Clover Grimoire that contains Anti-Magic swords. " +
            "Now the two rivals embark on an epic quest to become the Wizard King of the Clover Kingdom."
        val paragraph3 = "Together, they face countless trials, fight formidable enemies from neighboring diamond and spade kingdoms, " +
            "uncover deep ancient conspiracies, and inspire camaraderie among their respective magic knight squads. " +
            "Their journey proves that perseverance and determination can triumph over destiny."
        val paragraph4 = "As the threats escalate, the Golden Dawn and the Black Bulls lead the charge to defend the kingdom from annihilation. " +
            "Secrets about the demonic underworld and the true origin of anti-magic are finally revealed, " +
            "pushing every magic knight beyond their absolute limits to forge a new era of peace and equality."

        val fullText = "$paragraph1\n\n$paragraph2\n\n$paragraph3\n\n$paragraph4"
        assertTrue(fullText.length > 1000, "Texto deve ter mais de 1000 caracteres: ${fullText.length}")

        val requestedQueries = mutableListOf<String>()
        val engine = MockEngine { request ->
            val q = request.url.parameters["q"] ?: ""
            requestedQueries.add(q)
            val json = """
                {
                  "responseData": {
                    "translatedText": "Traduzido: $q",
                    "match": 0.95
                  },
                  "responseStatus": 200
                }
            """.trimIndent()
            respond(json, HttpStatusCode.OK, jsonHeaders)
        }

        val api = KtorTranslationApi(createTestClient(engine))

        val result = api.translate(
            text = fullText,
            sourceLanguage = LanguageCode.ENGLISH,
            targetLanguage = LanguageCode.PORTUGUESE,
        )

        val success = assertIs<NetworkResult.Success<String>>(result)
        assertTrue(requestedQueries.size >= 4, "Deveria ter feito pelo menos 4 chamadas HTTP")
        requestedQueries.forEach { query ->
            assertTrue(query.length <= 450, "Nenhuma chamada pode exceder 450 caracteres (MyMemory 500 limit). Tamanho: ${query.length}")
        }
        assertTrue(success.value.contains("Traduzido: In a world where magic is everything"))
        assertTrue(success.value.contains("Traduzido: Yuno gets a rare Four-Leaf Clover Grimoire"))
        assertTrue(success.value.contains("Traduzido: Together, they face countless trials"))
        assertTrue(success.value.contains("Traduzido: As the threats escalate"))
        assertTrue(success.value.contains("\n\n"), "Deve preservar a separação de parágrafos")
    }

    @Test
    fun `translate com falha em chunk intermediario interrompe e propaga falha`() = runTest {
        val paragraph1 = "A".repeat(400)
        val paragraph2 = "B".repeat(400)
        val paragraph3 = "C".repeat(400)
        val fullText = "$paragraph1\n\n$paragraph2\n\n$paragraph3"

        var callCount = 0
        val engine = MockEngine { request ->
            callCount++
            if (callCount == 2) {
                respond("Forbidden", HttpStatusCode.Forbidden)
            } else {
                val q = request.url.parameters["q"] ?: ""
                val json = """{"responseData": {"translatedText": "OK: $q"}, "responseStatus": 200}"""
                respond(json, HttpStatusCode.OK, jsonHeaders)
            }
        }

        val api = KtorTranslationApi(createTestClient(engine))

        val result = api.translate(
            text = fullText,
            sourceLanguage = LanguageCode.ENGLISH,
            targetLanguage = LanguageCode.PORTUGUESE,
        )

        val failure = assertIs<NetworkResult.Failure>(result)
        val httpFailure = assertIs<NetworkFailure.Http>(failure.error)
        assertEquals(403, httpFailure.statusCode)
        assertEquals(2, callCount, "Deveria interromper imediatamente sem disparar o terceiro chunk")
    }

    private fun createTestClient(engine: MockEngine): HttpClient = HttpClient(engine) {
        configureSharedHttpClient(
            networkLogger = Logger.EMPTY,
            loggingEnabled = false,
        )
    }
}
