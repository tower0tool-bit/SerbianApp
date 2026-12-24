package com.serbianapp.data

import android.content.Context

data class PhraseEntry(val serbian: String, val latin: String, val russian: String)
data class PhraseTopic(val title: String, val entries: List<PhraseEntry>)

object PhrasebookRepository {
    fun load(context: Context): List<PhraseTopic> {
        val lines = context.assets.open("serbian_phrasebook.txt").bufferedReader(Charsets.UTF_8).readLines()
        val topics = mutableListOf<Pair<String, MutableList<PhraseEntry>>>()
        var current: MutableList<PhraseEntry>? = null
        val heading = Regex("^\\s*(\\d{1,2})\\.\\s+([^/]+)\\s*/\\s*(.+)$")
        val dialogue = Regex("^\\s*—\\s*(.+?)\\s*\\[(.+?)]\\s*$")
        var pending: Pair<String, String>? = null
        for (line in lines) {
            val h = heading.find(line)
            if (h != null && !line.trim().matches(Regex("^\\d+\\.\\d+\\..*"))) {
                current = mutableListOf()
                topics += h.groupValues[3].trim() to current
                pending = null
                continue
            }
            val d = dialogue.find(line)
            if (d != null) {
                pending = d.groupValues[1].trim() to d.groupValues[2].trim()
                continue
            }
            val trimmed = line.trim()
            if (pending != null && trimmed.startsWith("—")) {
                val russian = trimmed.removePrefix("—").trim()
                if (russian.isNotBlank()) current?.add(PhraseEntry(pending!!.first, pending!!.second, russian))
                pending = null
            } else if (trimmed.isNotEmpty() && !trimmed.startsWith("—")) {
                pending = null
            }
        }
        return topics.map { PhraseTopic(it.first, it.second.toList()) }
    }
}