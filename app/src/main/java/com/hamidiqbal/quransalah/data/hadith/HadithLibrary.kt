package com.hamidiqbal.quransalah.data.hadith

import android.content.Context
import android.util.JsonReader
import android.util.JsonToken
import android.util.JsonWriter
import android.util.Log
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream
import java.io.InputStreamReader
import java.io.OutputStreamWriter
import java.net.HttpURLConnection
import java.net.URL

/**
 * The six major hadith collections (Kutub al-Sittah).
 *
 * Texts come from the open "hadith-api" dataset by Fawaz Ahmed
 * (https://github.com/fawazahmed0/hadith-api), which mirrors sunnah.com numbering:
 * Arabic with diacritics, English, and Urdu translations, plus scholars' authenticity
 * grades (e.g. Al-Albani, Zubair Ali Zai) for the Sunan collections.
 */
enum class HadithCollection(
    val key: String,
    val englishName: String,
    val shortName: String,
    val arabicName: String,
    val approxDownloadMb: Int,
    /** Sahihayn: every hadith in the collection is authentic by consensus. */
    val isSahih: Boolean
) {
    BUKHARI("bukhari", "Sahih al-Bukhari", "Al-Bukhari", "صحيح البخاري", 23, true),
    MUSLIM("muslim", "Sahih Muslim", "Muslim", "صحيح مسلم", 19, true),
    TIRMIDHI("tirmidhi", "Jami' at-Tirmidhi", "At-Tirmidhi", "جامع الترمذي", 14, false),
    ABU_DAWUD("abudawud", "Sunan Abi Dawud", "Abu Dawud", "سنن أبي داود", 15, false),
    NASAI("nasai", "Sunan an-Nasa'i", "An-Nasa'i", "سنن النسائي", 13, false),
    IBN_MAJAH("ibnmajah", "Sunan Ibn Majah", "Ibn Majah", "سنن ابن ماجه", 11, false)
}

/** One chapter ("book") of a collection, e.g. "Prayer (Kitab Al-Salat)". */
data class HadithSection(
    val number: Int,
    val name: String,
    val firstHadith: Int,
    val lastHadith: Int,
    val count: Int
)

data class HadithGrade(val scholar: String, val grade: String)

data class HadithEntry(
    val collection: HadithCollection,
    val sectionNumber: Int,
    val number: Int,
    val arabic: String,
    val english: String,
    val urdu: String,
    val grades: List<HadithGrade>,
    /** Standard reference number as used by sunnah.com and printed editions, e.g. "2564" or "8a". */
    val referenceNumber: String
)

/** 8.0 -> "8", 8.01 -> "8a", 8.02 -> "8b" (sunnah.com style sub-numbering). */
internal fun formatReferenceNumber(value: Double): String {
    if (value <= 0.0) return ""
    val whole = value.toInt()
    val sub = Math.round((value - whole) * 100).toInt()
    return if (sub <= 0) whole.toString() else "$whole${'a' + (sub - 1).coerceIn(0, 25)}"
}

class HadithLibrary(context: Context) {

    private val root = File(context.applicationContext.filesDir, "hadith_library")

    private fun dir(c: HadithCollection) = File(root, c.key)
    private fun completeMarker(c: HadithCollection) = File(dir(c), ".complete")
    private fun sectionIndexFile(c: HadithCollection) = File(dir(c), "sections.json")
    private fun sectionFile(c: HadithCollection, lang: String, section: Int) = File(dir(c), "${lang}_$section.json")

    fun isDownloaded(c: HadithCollection): Boolean = completeMarker(c).exists()

    fun downloadedSizeMb(c: HadithCollection): Int =
        ((dir(c).listFiles()?.sumOf { it.length() } ?: 0L) / (1024 * 1024)).toInt()

    fun remove(c: HadithCollection) {
        dir(c).deleteRecursively()
    }

    /**
     * Downloads Arabic, English and Urdu editions of a collection and splits them into
     * small per-chapter files so reading a chapter never loads the whole book into memory.
     * [onProgress] receives 0f..1f.
     */
    suspend fun download(c: HadithCollection, onProgress: (Float) -> Unit) = withContext(Dispatchers.IO) {
        val target = dir(c)
        target.deleteRecursively()
        target.mkdirs()
        val langs = LANGS
        langs.forEachIndexed { i, lang ->
            val tmp = File(target, "$lang.download")
            downloadEdition("$lang-${c.key}", tmp) { p -> onProgress((i + p * 0.85f) / langs.size) }
            splitEdition(c, lang, tmp, writeSectionIndex = lang == "eng")
            tmp.delete()
            onProgress((i + 1f) / langs.size)
        }
        completeMarker(c).writeText("ok")
    }

    private fun downloadEdition(edition: String, out: File, onProgress: (Float) -> Unit) {
        var lastError: Exception? = null
        for (base in MIRRORS) {
            try {
                val conn = (URL("$base/$edition.min.json").openConnection() as HttpURLConnection).apply {
                    connectTimeout = 20_000
                    readTimeout = 60_000
                }
                try {
                    if (conn.responseCode != HttpURLConnection.HTTP_OK) {
                        throw IllegalStateException("HTTP ${conn.responseCode}")
                    }
                    val total = conn.contentLengthLong.takeIf { it > 0 }
                    conn.inputStream.use { input ->
                        FileOutputStream(out).use { output ->
                            val buf = ByteArray(64 * 1024)
                            var read: Int
                            var done = 0L
                            while (input.read(buf).also { read = it } != -1) {
                                output.write(buf, 0, read)
                                done += read
                                if (total != null) onProgress((done.toFloat() / total).coerceIn(0f, 1f))
                            }
                        }
                    }
                    return
                } finally {
                    conn.disconnect()
                }
            } catch (e: Exception) {
                Log.w(TAG, "Mirror failed for $edition at $base: ${e.message}")
                lastError = e
            }
        }
        throw lastError ?: IllegalStateException("Download failed")
    }

    private data class RawHadith(val number: Double, val refNumber: Double, val text: String, val grades: List<HadithGrade>)

    /** Stream-parses one edition file and writes one small JSON file per chapter. */
    private fun splitEdition(c: HadithCollection, lang: String, file: File, writeSectionIndex: Boolean) {
        val sectionNames = linkedMapOf<Int, String>()
        val sectionRanges = mutableMapOf<Int, Pair<Double, Double>>()
        val bySection = sortedMapOf<Int, MutableList<RawHadith>>()

        JsonReader(InputStreamReader(FileInputStream(file), Charsets.UTF_8)).use { r ->
            r.beginObject()
            while (r.hasNext()) {
                when (r.nextName()) {
                    "metadata" -> {
                        r.beginObject()
                        while (r.hasNext()) {
                            when (r.nextName()) {
                                "sections" -> {
                                    r.beginObject()
                                    while (r.hasNext()) {
                                        val key = r.nextName().toIntOrNull()
                                        val name = r.nextStringOrEmpty()
                                        if (key != null && key > 0 && name.isNotBlank()) sectionNames[key] = name
                                    }
                                    r.endObject()
                                }
                                "section_details" -> {
                                    r.beginObject()
                                    while (r.hasNext()) {
                                        val key = r.nextName().toIntOrNull()
                                        var first = 0.0
                                        var last = 0.0
                                        r.beginObject()
                                        while (r.hasNext()) {
                                            when (r.nextName()) {
                                                "hadithnumber_first" -> first = r.nextNumberOrZero()
                                                "hadithnumber_last" -> last = r.nextNumberOrZero()
                                                else -> r.skipValue()
                                            }
                                        }
                                        r.endObject()
                                        if (key != null && key > 0) sectionRanges[key] = first to last
                                    }
                                    r.endObject()
                                }
                                else -> r.skipValue()
                            }
                        }
                        r.endObject()
                    }
                    "hadiths" -> {
                        r.beginArray()
                        while (r.hasNext()) {
                            var number = 0.0
                            var refNumber = 0.0
                            var text = ""
                            var section = 0
                            val grades = mutableListOf<HadithGrade>()
                            r.beginObject()
                            while (r.hasNext()) {
                                when (r.nextName()) {
                                    "hadithnumber" -> number = r.nextNumberOrZero()
                                    "arabicnumber" -> refNumber = r.nextNumberOrZero()
                                    "text" -> text = r.nextStringOrEmpty()
                                    "grades" -> {
                                        if (r.peek() == JsonToken.NULL) { r.nextNull(); continue }
                                        r.beginArray()
                                        while (r.hasNext()) {
                                            var scholar = ""
                                            var grade = ""
                                            r.beginObject()
                                            while (r.hasNext()) {
                                                when (r.nextName()) {
                                                    "name" -> scholar = r.nextStringOrEmpty()
                                                    "grade" -> grade = r.nextStringOrEmpty()
                                                    else -> r.skipValue()
                                                }
                                            }
                                            r.endObject()
                                            if (grade.isNotBlank()) grades += HadithGrade(scholar, grade)
                                        }
                                        r.endArray()
                                    }
                                    "reference" -> {
                                        if (r.peek() == JsonToken.NULL) { r.nextNull(); continue }
                                        r.beginObject()
                                        while (r.hasNext()) {
                                            if (r.nextName() == "book") section = r.nextNumberOrZero().toInt() else r.skipValue()
                                        }
                                        r.endObject()
                                    }
                                    else -> r.skipValue()
                                }
                            }
                            r.endObject()
                            if (section <= 0) {
                                section = sectionRanges.entries.firstOrNull { number >= it.value.first && number <= it.value.second }?.key ?: 0
                            }
                            if (section > 0) {
                                bySection.getOrPut(section) { mutableListOf() } += RawHadith(number, refNumber, text, grades)
                            }
                        }
                        r.endArray()
                    }
                    else -> r.skipValue()
                }
            }
            r.endObject()
        }

        for ((section, list) in bySection) {
            JsonWriter(OutputStreamWriter(FileOutputStream(sectionFile(c, lang, section)), Charsets.UTF_8)).use { w ->
                w.beginArray()
                for (h in list) {
                    w.beginObject()
                    w.name("n").value(h.number)
                    if (h.refNumber > 0) w.name("a").value(h.refNumber)
                    w.name("t").value(h.text)
                    if (lang == "eng" && h.grades.isNotEmpty()) {
                        w.name("g").beginArray()
                        h.grades.forEach { g ->
                            w.beginObject().name("s").value(g.scholar).name("v").value(g.grade).endObject()
                        }
                        w.endArray()
                    }
                    w.endObject()
                }
                w.endArray()
            }
        }

        if (writeSectionIndex) {
            JsonWriter(OutputStreamWriter(FileOutputStream(sectionIndexFile(c)), Charsets.UTF_8)).use { w ->
                w.beginArray()
                for ((section, list) in bySection) {
                    val numbers = list.map { it.number }
                    w.beginObject()
                    w.name("n").value(section.toLong())
                    w.name("name").value(sectionNames[section] ?: "Chapter $section")
                    w.name("first").value(numbers.minOrNull()?.toLong() ?: 0L)
                    w.name("last").value(numbers.maxOrNull()?.toLong() ?: 0L)
                    w.name("count").value(list.size.toLong())
                    w.endObject()
                }
                w.endArray()
            }
        }
    }

    suspend fun loadSections(c: HadithCollection): List<HadithSection> = withContext(Dispatchers.IO) {
        val file = sectionIndexFile(c)
        if (!file.exists()) return@withContext emptyList()
        val out = mutableListOf<HadithSection>()
        JsonReader(InputStreamReader(FileInputStream(file), Charsets.UTF_8)).use { r ->
            r.beginArray()
            while (r.hasNext()) {
                var n = 0
                var name = ""
                var first = 0
                var last = 0
                var count = 0
                r.beginObject()
                while (r.hasNext()) {
                    when (r.nextName()) {
                        "n" -> n = r.nextInt()
                        "name" -> name = r.nextStringOrEmpty()
                        "first" -> first = r.nextInt()
                        "last" -> last = r.nextInt()
                        "count" -> count = r.nextInt()
                        else -> r.skipValue()
                    }
                }
                r.endObject()
                out += HadithSection(n, name, first, last, count)
            }
            r.endArray()
        }
        out
    }

    private data class LangEntry(val text: String, val grades: List<HadithGrade>, val refNumber: Double)

    private fun readSectionFile(file: File): LinkedHashMap<Double, LangEntry> {
        val map = LinkedHashMap<Double, LangEntry>()
        if (!file.exists()) return map
        JsonReader(InputStreamReader(FileInputStream(file), Charsets.UTF_8)).use { r ->
            r.beginArray()
            while (r.hasNext()) {
                var n = 0.0
                var a = 0.0
                var t = ""
                val grades = mutableListOf<HadithGrade>()
                r.beginObject()
                while (r.hasNext()) {
                    when (r.nextName()) {
                        "n" -> n = r.nextDouble()
                        "a" -> a = r.nextDouble()
                        "t" -> t = r.nextStringOrEmpty()
                        "g" -> {
                            r.beginArray()
                            while (r.hasNext()) {
                                var s = ""
                                var v = ""
                                r.beginObject()
                                while (r.hasNext()) {
                                    when (r.nextName()) {
                                        "s" -> s = r.nextStringOrEmpty()
                                        "v" -> v = r.nextStringOrEmpty()
                                        else -> r.skipValue()
                                    }
                                }
                                r.endObject()
                                grades += HadithGrade(s, v)
                            }
                            r.endArray()
                        }
                        else -> r.skipValue()
                    }
                }
                r.endObject()
                map[n] = LangEntry(t, grades, a)
            }
            r.endArray()
        }
        return map
    }

    /** All hadiths of one chapter with Arabic, English and Urdu merged by hadith number. */
    suspend fun loadSection(c: HadithCollection, section: Int): List<HadithEntry> = withContext(Dispatchers.IO) {
        val ara = readSectionFile(sectionFile(c, "ara", section))
        val eng = readSectionFile(sectionFile(c, "eng", section))
        val urd = readSectionFile(sectionFile(c, "urd", section))
        val numbers = (eng.keys + ara.keys + urd.keys).distinct().sorted()
        numbers.mapNotNull { n ->
            val ar = ara[n]?.text.orEmpty()
            val en = eng[n]?.text.orEmpty()
            val ur = urd[n]?.text.orEmpty()
            if (ar.isBlank() && en.isBlank() && ur.isBlank()) return@mapNotNull null
            HadithEntry(
                collection = c,
                sectionNumber = section,
                number = n.toInt(),
                arabic = ar.replace("‏", "").trim(),
                english = en.trim(),
                urdu = ur.trim(),
                grades = eng[n]?.grades.orEmpty(),
                referenceNumber = formatReferenceNumber(eng[n]?.refNumber ?: ara[n]?.refNumber ?: 0.0)
                    .ifBlank { n.toInt().toString() }
            )
        }
    }

    /** Searches English and Urdu text (and hadith numbers) in every downloaded collection. */
    suspend fun search(query: String, limit: Int = 60): List<HadithEntry> = withContext(Dispatchers.IO) {
        val q = query.trim()
        if (q.length < 2) return@withContext emptyList()
        val numberQuery = q.toIntOrNull()
        val results = mutableListOf<HadithEntry>()
        for (c in HadithCollection.values()) {
            if (!isDownloaded(c)) continue
            for (section in loadSections(c)) {
                val entries = loadSection(c, section.number)
                for (e in entries) {
                    val match = if (numberQuery != null) e.number == numberQuery || e.referenceNumber == q
                    else e.english.contains(q, ignoreCase = true) || e.urdu.contains(q) || e.arabic.contains(q)
                    if (match) {
                        results += e
                        if (results.size >= limit) return@withContext results
                    }
                }
            }
        }
        results
    }

    /** Numbers appear as 8, "8.01" or null depending on the collection. */
    private fun JsonReader.nextNumberOrZero(): Double = when (peek()) {
        JsonToken.NUMBER -> nextDouble()
        JsonToken.STRING -> nextString().toDoubleOrNull() ?: 0.0
        else -> {
            skipValue()
            0.0
        }
    }

    private fun JsonReader.nextStringOrEmpty(): String =
        if (peek() == JsonToken.NULL) {
            nextNull()
            ""
        } else {
            nextString()
        }

    companion object {
        private const val TAG = "HadithLibrary"
        private val LANGS = listOf("ara", "eng", "urd")
        private val MIRRORS = listOf(
            "https://cdn.jsdelivr.net/gh/fawazahmed0/hadith-api@1/editions",
            "https://raw.githubusercontent.com/fawazahmed0/hadith-api/1/editions"
        )
    }
}
