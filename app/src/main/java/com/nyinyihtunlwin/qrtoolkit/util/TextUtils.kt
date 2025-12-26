package com.nyinyihtunlwin.qrtoolkit.util

import android.util.Patterns
import java.security.MessageDigest

fun isProbablyUrl(text: String): Boolean {
    val t = text.trim()
    return Patterns.WEB_URL.matcher(t).matches()
}

fun normalizeUrl(text: String): String {
    val t = text.trim()
    // Burmese: scheme မပါရင် https:// ထည့်ပေး
    return if (t.startsWith("http://") || t.startsWith("https://")) t else "https://$t"
}

fun stableId(type: String, raw: String): String {
    val bytes = MessageDigest.getInstance("SHA-256").digest("$type|$raw".toByteArray())
    return bytes.take(16).joinToString("") { "%02x".format(it) }
}