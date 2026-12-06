package com.wisekoin.util

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class CredentialRulesTest {

    @Test
    fun `accepts well formed email addresses`() {
        assertTrue(CredentialRules.isValidEmail("user@wisekoin.com"))
        assertTrue(CredentialRules.isValidEmail("  first.last+tag@mail.example.vn  "))
    }

    @Test
    fun `rejects malformed email addresses`() {
        assertFalse(CredentialRules.isValidEmail("bad-email"))
        assertFalse(CredentialRules.isValidEmail("user@"))
        assertFalse(CredentialRules.isValidEmail("user@domain"))
        assertFalse(CredentialRules.isValidEmail("@domain.com"))
    }

    @Test
    fun `strong password requires length and every character class`() {
        assertTrue(CredentialRules.isStrongPassword("Wise#Koin2026"))
        assertFalse(CredentialRules.isStrongPassword("Sh0rt!"))
        assertFalse(CredentialRules.isStrongPassword("alllowercase1!"))
        assertFalse(CredentialRules.isStrongPassword("ALLUPPERCASE1!"))
        assertFalse(CredentialRules.isStrongPassword("NoDigits!!"))
        assertFalse(CredentialRules.isStrongPassword("NoSymbol123"))
        assertFalse(CredentialRules.isStrongPassword("Aa1!" + "x".repeat(125)))
    }
}
