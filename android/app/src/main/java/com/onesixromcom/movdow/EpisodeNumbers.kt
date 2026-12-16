package com.onesixromcom.movdow

/**
 * Leading zeros for episode numbers, so files sort in order: "Серія 1" -> "Серія 01" when the season has 10–99
 * episodes, "Серія 001" for 100–999. The episode number is the last number in the title ("Сезон 1 Серія 9").
 * Titles that differ only in that number are one season; the width comes from the season's largest number,
 * so every download of the season gets the same width, whichever episodes are picked.
 */
object EpisodeNumbers {

    private val LAST_NUMBER = Regex("""\d+(?!.*\d)""")

    /** Padded titles, in the same order as [titles]. */
    fun pad(titles: List<String>): List<String> {
        val seasonOf = { title: String -> LAST_NUMBER.replace(title, "#") }
        val widths = titles
            .mapNotNull { title -> LAST_NUMBER.find(title)?.let { seasonOf(title) to it.value.trimStart('0').length } }
            .groupBy({ it.first }, { it.second })
            .mapValues { (_, lengths) -> lengths.max() }
        return titles.map { title ->
            val width = widths[seasonOf(title)] ?: return@map title
            LAST_NUMBER.replace(title) { it.value.trimStart('0').ifEmpty { "0" }.padStart(width, '0') }
        }
    }
}
