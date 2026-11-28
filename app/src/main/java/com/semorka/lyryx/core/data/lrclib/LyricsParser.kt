package com.semorka.lyryx.core.data.lrclib

import java.util.regex.Pattern
import kotlin.math.abs

object LyricsParser {
    private val lrcPattern = Pattern.compile("^\\[(\\d{2}):(\\d{2})\\.(\\d{2,3})]\\s*(.*)$")
    private val wordTagRegex = Regex("<\\d{2}:\\d{2}\\.\\d{2,3}>")

    fun stripTimecodes(syncedLyrics: String): String {
        return syncedLyrics.lines().map { line ->
            val trimmed = line.trim()
            val matcher = lrcPattern.matcher(trimmed)
            val rawText = if (matcher.matches()) {
                matcher.group(4)?.trim() ?: ""
            } else {
                trimmed
            }
            rawText.replace(wordTagRegex, " ").replace(Regex("\\s+"), " ").trim()
        }.filter { it.isNotEmpty() }.joinToString("\n")
    }

    fun parseAndSplitLyrics(rawLyrics: String, maxCharsPerLine: Int = 28): List<LineLyricsSegment> {
        if (rawLyrics.isBlank()) return emptyList()

        val lines = rawLyrics.lines()
        val result = mutableListOf<LineLyricsSegment>()

        for (line in lines) {
            val trimmedLine = line.trim()
            if (trimmedLine.isEmpty()) continue

            val matcher = lrcPattern.matcher(trimmedLine)

            if (matcher.matches()) {
                val minutes = matcher.group(1)?.toLong() ?: 0L
                val seconds = matcher.group(2)?.toLong() ?: 0L
                val factionGroup = matcher.group(3) ?: "00"
                val textContent = matcher.group(4)?.trim() ?: ""

                val msMultiplier = if (factionGroup.length == 2) 10 else 1
                val milliseconds = factionGroup.toLong() * msMultiplier

                val totalTimeMillis = (minutes * 60 + seconds) * 1000 + milliseconds
                val cleanText = textContent.replace(wordTagRegex, " ").replace(Regex("\\s+"), " ").trim()

                val formattedText = splitLyricIntoLines(cleanText, maxCharsPerLine)
                result.add(LineLyricsSegment(timeMillis = totalTimeMillis, text = formattedText))
            } else {
                val formattedText = splitLyricIntoLines(trimmedLine, maxCharsPerLine)
                result.add(LineLyricsSegment(timeMillis = 0L, text = formattedText))
            }
        }
        return result
    }

    private fun splitLyricIntoLines(lyrics: String, maxCharsPerLine: Int): String {
        if (lyrics.length <= maxCharsPerLine) return lyrics

        val naturalBreaks = listOf(",", " - ", "…", " – ", ";", "|", ":")

        for (breakChar in naturalBreaks) {
            if (lyrics.contains(breakChar)) {
                val parts = lyrics.split(breakChar)
                if (parts.size == 2) {
                    val firstPart = parts[0].trim()
                    val secondPart = parts[1].trim()
                    val lengthDiff = abs(firstPart.length - secondPart.length)

                    if (firstPart.length <= maxCharsPerLine + 5 &&
                        secondPart.length <= maxCharsPerLine + 5 &&
                        lengthDiff <= 10) {
                        return "$firstPart\n$secondPart"
                    }
                }
            }
        }

        val words = lyrics.split(" ")
        if (words.size <= 1) return lyrics

        val lines = mutableListOf<String>()
        var currentLine = ""

        for (i in words.indices) {
            val word = words[i]
            val testLine = if (currentLine.isEmpty()) word else "$currentLine $word"

            if (testLine.length <= maxCharsPerLine) {
                currentLine = testLine
            } else {
                if (i < words.size - 1) {
                    val nextWord = words[i + 1]
                    val lineWithNext = "$testLine $nextWord"
                    val currentLineLength = currentLine.length
                    val nextLineLength = if (i + 2 < words.size) words[i + 2].length else 0

                    if (lineWithNext.length <= maxCharsPerLine + 3 &&
                        abs(currentLineLength - nextLineLength) <= 8) {
                        currentLine = testLine
                        continue
                    }
                }

                if (currentLine.isNotEmpty()) {
                    lines.add(currentLine)
                }
                currentLine = word
            }
        }

        if (currentLine.isNotEmpty()) {
            lines.add(currentLine)
        }

        if (lines.size > 2) {
            return balanceLines(lines, maxCharsPerLine)
        }

        return lines.joinToString("\n")
    }

    private fun balanceLines(lines: List<String>, maxCharsPerLine: Int): String {
        return lines.joinToString("\n")
    }
}