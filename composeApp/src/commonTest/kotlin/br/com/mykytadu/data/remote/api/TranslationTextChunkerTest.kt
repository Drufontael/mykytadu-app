package br.com.mykytadu.data.remote.api

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class TranslationTextChunkerTest {

    @Test
    fun `splitIntoChunks com texto vazio ou em branco retorna lista vazia`() {
        assertTrue(TranslationTextChunker.splitIntoChunks("").isEmpty())
        assertTrue(TranslationTextChunker.splitIntoChunks("   \n\t  ").isEmpty())
    }

    @Test
    fun `splitIntoChunks com texto menor que maxChunkSize retorna chunk unico`() {
        val text = "Texto curto de sinopse."
        val chunks = TranslationTextChunker.splitIntoChunks(text, maxChunkSize = 450)

        assertEquals(1, chunks.size)
        assertEquals(text, chunks[0].text)
        assertEquals("", chunks[0].trailingSeparator)
    }

    @Test
    fun `splitIntoChunks com multiplos paragrafos preserva quebras duplas`() {
        val p1 = "Primeiro paragrafo da sinopse."
        val p2 = "Segundo paragrafo da sinopse."
        val p3 = "Terceiro paragrafo da sinopse."
        val fullText = "$p1\n\n$p2\n\n$p3"

        val chunks = TranslationTextChunker.splitIntoChunks(fullText, maxChunkSize = 50)

        assertEquals(3, chunks.size)
        assertEquals(p1, chunks[0].text)
        assertEquals("\n\n", chunks[0].trailingSeparator)
        assertEquals(p2, chunks[1].text)
        assertEquals("\n\n", chunks[1].trailingSeparator)
        assertEquals(p3, chunks[2].text)
        assertEquals("", chunks[2].trailingSeparator)
    }

    @Test
    fun `splitIntoChunks com paragrafo longo divide em sentencas`() {
        val s1 = "Primeira frase da sinopse longa."
        val s2 = "Segunda frase com detalhes importantes."
        val s3 = "Terceira frase que conclui o texto."
        val fullText = "$s1 $s2 $s3"

        // maxChunkSize = 45 permite s1 (32 chars), mas não s1 + s2 (> 70 chars)
        val chunks = TranslationTextChunker.splitIntoChunks(fullText, maxChunkSize = 45)

        assertEquals(3, chunks.size)
        assertEquals(s1, chunks[0].text)
        assertEquals(" ", chunks[0].trailingSeparator)
        assertEquals(s2, chunks[1].text)
        assertEquals(" ", chunks[1].trailingSeparator)
        assertEquals(s3, chunks[2].text)
        assertEquals("", chunks[2].trailingSeparator)

        val reconstructed = chunks.joinToString("") { it.text + it.trailingSeparator }
        assertEquals(fullText, reconstructed)
    }

    @Test
    fun `splitIntoChunks com sentenca longa sem pontuacao divide por palavras`() {
        val text = "palavra1 palavra2 palavra3 palavra4 palavra5"
        val chunks = TranslationTextChunker.splitIntoChunks(text, maxChunkSize = 20)

        assertTrue(chunks.size > 1)
        chunks.forEach { chunk ->
            assertTrue(chunk.text.length <= 20, "Chunk '${chunk.text}' excedeu tamanho 20")
        }

        val reconstructed = chunks.joinToString("") { it.text + it.trailingSeparator }
        assertEquals(text, reconstructed)
    }

    @Test
    fun `splitIntoChunks com palavra gigante divide por fatias`() {
        val hugeWord = "a".repeat(100)
        val chunks = TranslationTextChunker.splitIntoChunks(hugeWord, maxChunkSize = 30)

        assertEquals(4, chunks.size)
        assertEquals(30, chunks[0].text.length)
        assertEquals(30, chunks[1].text.length)
        assertEquals(30, chunks[2].text.length)
        assertEquals(10, chunks[3].text.length)

        val reconstructed = chunks.joinToString("") { it.text + it.trailingSeparator }
        assertEquals(hugeWord, reconstructed)
    }

    @Test
    fun `splitIntoChunks com texto real de mais de 1000 caracteres respeita limites`() {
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

        val fullSynopsis = "$paragraph1\n\n$paragraph2\n\n$paragraph3\n\n$paragraph4"
        assertTrue(fullSynopsis.length > 1000, "Texto de teste deve ter mais de 1000 caracteres (atual: ${fullSynopsis.length})")

        val chunks = TranslationTextChunker.splitIntoChunks(fullSynopsis, maxChunkSize = 450)

        assertTrue(chunks.size >= 4)
        chunks.forEach { chunk ->
            assertTrue(chunk.text.length <= 450, "Chunk '${chunk.text.take(30)}...' excedeu 450 caracteres")
            assertTrue(chunk.text.isNotBlank())
        }

        val reconstructed = chunks.joinToString("") { it.text + it.trailingSeparator }
        assertEquals(fullSynopsis, reconstructed)
    }
}
