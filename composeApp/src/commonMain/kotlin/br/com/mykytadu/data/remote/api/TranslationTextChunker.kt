package br.com.mykytadu.data.remote.api

internal object TranslationTextChunker {

    const val DEFAULT_MAX_CHUNK_SIZE = 450

    data class TextChunk(
        val text: String,
        val trailingSeparator: String = "",
    )

    fun splitIntoChunks(
        text: String,
        maxChunkSize: Int = DEFAULT_MAX_CHUNK_SIZE,
    ): List<TextChunk> {
        val trimmed = text.trim()
        if (trimmed.isEmpty()) return emptyList()
        if (trimmed.length <= maxChunkSize) {
            return listOf(TextChunk(text = trimmed, trailingSeparator = ""))
        }

        val result = mutableListOf<TextChunk>()
        val paragraphs = trimmed.split(Regex("\\n{2,}"))

        for (pIndex in paragraphs.indices) {
            val paragraph = paragraphs[pIndex].trim()
            if (paragraph.isEmpty()) continue

            val isLastParagraph = pIndex == paragraphs.lastIndex
            val paragraphSeparator = if (isLastParagraph) "" else "\n\n"

            if (paragraph.length <= maxChunkSize) {
                result.add(TextChunk(text = paragraph, trailingSeparator = paragraphSeparator))
            } else {
                val chunks = splitParagraph(paragraph, maxChunkSize, paragraphSeparator)
                result.addAll(chunks)
            }
        }

        return result
    }

    private fun splitParagraph(
        paragraph: String,
        maxChunkSize: Int,
        paragraphTrailingSeparator: String,
    ): List<TextChunk> {
        val lines = paragraph.split('\n')
        val result = mutableListOf<TextChunk>()

        var currentLineGroup = StringBuilder()

        fun flushLineGroup(separator: String) {
            if (currentLineGroup.isNotEmpty()) {
                result.add(TextChunk(text = currentLineGroup.toString().trim(), trailingSeparator = separator))
                currentLineGroup = StringBuilder()
            }
        }

        for (lIndex in lines.indices) {
            val line = lines[lIndex].trim()
            if (line.isEmpty()) continue

            val isLastLine = lIndex == lines.lastIndex
            val lineSeparator = if (isLastLine) paragraphTrailingSeparator else "\n"

            if (line.length > maxChunkSize) {
                flushLineGroup("\n")
                val sentenceChunks = splitLineIntoSentences(line, maxChunkSize, lineSeparator)
                result.addAll(sentenceChunks)
            } else {
                if (currentLineGroup.isEmpty()) {
                    currentLineGroup.append(line)
                } else if (currentLineGroup.length + 1 + line.length <= maxChunkSize) {
                    currentLineGroup.append("\n").append(line)
                } else {
                    flushLineGroup("\n")
                    currentLineGroup.append(line)
                }
            }
        }

        if (currentLineGroup.isNotEmpty()) {
            flushLineGroup(paragraphTrailingSeparator)
        }

        return result
    }

    private fun splitLineIntoSentences(
        line: String,
        maxChunkSize: Int,
        lineTrailingSeparator: String,
    ): List<TextChunk> {
        val sentences = line.split(Regex("(?<=[.!?])\\s+"))
            .map { it.trim() }
            .filter { it.isNotEmpty() }

        val result = mutableListOf<TextChunk>()
        var currentSentenceGroup = StringBuilder()

        fun flushSentenceGroup(separator: String) {
            if (currentSentenceGroup.isNotEmpty()) {
                result.add(TextChunk(text = currentSentenceGroup.toString().trim(), trailingSeparator = separator))
                currentSentenceGroup = StringBuilder()
            }
        }

        for (sIndex in sentences.indices) {
            val sentence = sentences[sIndex]
            val isLastSentence = sIndex == sentences.lastIndex
            val sentenceSeparator = if (isLastSentence) lineTrailingSeparator else " "

            if (sentence.length > maxChunkSize) {
                flushSentenceGroup(" ")
                val wordChunks = splitSentenceIntoWords(sentence, maxChunkSize, sentenceSeparator)
                result.addAll(wordChunks)
            } else {
                if (currentSentenceGroup.isEmpty()) {
                    currentSentenceGroup.append(sentence)
                } else if (currentSentenceGroup.length + 1 + sentence.length <= maxChunkSize) {
                    currentSentenceGroup.append(" ").append(sentence)
                } else {
                    flushSentenceGroup(" ")
                    currentSentenceGroup.append(sentence)
                }
            }
        }

        if (currentSentenceGroup.isNotEmpty()) {
            flushSentenceGroup(lineTrailingSeparator)
        }

        return result
    }

    private fun splitSentenceIntoWords(
        sentence: String,
        maxChunkSize: Int,
        sentenceTrailingSeparator: String,
    ): List<TextChunk> {
        val words = sentence.split(Regex("\\s+")).filter { it.isNotEmpty() }
        val result = mutableListOf<TextChunk>()
        var currentWordGroup = StringBuilder()

        fun flushWordGroup(separator: String) {
            if (currentWordGroup.isNotEmpty()) {
                result.add(TextChunk(text = currentWordGroup.toString().trim(), trailingSeparator = separator))
                currentWordGroup = StringBuilder()
            }
        }

        for (wIndex in words.indices) {
            val word = words[wIndex]
            val isLastWord = wIndex == words.lastIndex
            val wordSeparator = if (isLastWord) sentenceTrailingSeparator else " "

            if (word.length > maxChunkSize) {
                flushWordGroup(" ")
                val slices = word.chunked(maxChunkSize)
                for (sliceIndex in slices.indices) {
                    val isLastSlice = sliceIndex == slices.lastIndex
                    val sliceSeparator = if (isLastSlice) wordSeparator else ""
                    result.add(TextChunk(text = slices[sliceIndex], trailingSeparator = sliceSeparator))
                }
            } else {
                if (currentWordGroup.isEmpty()) {
                    currentWordGroup.append(word)
                } else if (currentWordGroup.length + 1 + word.length <= maxChunkSize) {
                    currentWordGroup.append(" ").append(word)
                } else {
                    flushWordGroup(" ")
                    currentWordGroup.append(word)
                }
            }
        }

        if (currentWordGroup.isNotEmpty()) {
            flushWordGroup(sentenceTrailingSeparator)
        }

        return result
    }
}

