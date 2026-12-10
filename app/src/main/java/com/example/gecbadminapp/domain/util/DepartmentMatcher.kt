/**
 * @author Prahlad Yadav
 * @version 1.0
 * @since 2026-03-03
 */
package com.example.gecbadminapp.domain.util

import java.util.Locale

object DepartmentMatcher {

    const val ALL = "All"

    private val aliases = mapOf(
        "it" to "information technology",
        "cse" to "computer science",
        "e&c" to "electronics & communication",
        "mech" to "mechanical"
    )

    fun matches(filter: String, value: String): Boolean {
        if (filter == ALL) return true
        return canonical(filter) == canonical(value)
    }

    private fun canonical(name: String): String {
        val normalized = name.trim().lowercase(Locale.ROOT)
        return aliases[normalized] ?: normalized
    }
}
