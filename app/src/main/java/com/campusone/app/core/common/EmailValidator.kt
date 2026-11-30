package com.campusone.app.core.common

object EmailValidator {
    private val emailPattern = Regex(
        "^[A-Za-z0-9.!#$%&'*+/=?^_`{|}~-]+@[A-Za-z0-9-]+(?:\\.[A-Za-z0-9-]+)*$"
    )

    fun isValid(email: String): Boolean {
        val trimmed = email.trim()
        if (trimmed.isEmpty()) return false
        return trimmed.matches(emailPattern)
    }
}
