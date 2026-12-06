package com.wisekoin.util

/**
 * Client-side credential checks that mirror the backend's validation, so users get
 * immediate, specific feedback instead of a generic server rejection.
 */
object CredentialRules {
    private val EMAIL = Regex("""^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\.[A-Za-z]{2,}$""")

    fun isValidEmail(email: String): Boolean = EMAIL.matches(email.trim())

    /** Same policy as the backend password change and recovery requests. */
    fun isStrongPassword(password: String): Boolean =
        password.length in 8..128 &&
            password.any(Char::isUpperCase) &&
            password.any(Char::isLowerCase) &&
            password.any(Char::isDigit) &&
            password.any { !it.isLetterOrDigit() && !it.isWhitespace() }
}
