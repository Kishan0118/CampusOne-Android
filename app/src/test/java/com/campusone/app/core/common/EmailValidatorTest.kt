package com.campusone.app.core.common

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class EmailValidatorTest {
    @Test
    fun `valid email is accepted`() {
        assertTrue(EmailValidator.isValid("student@example.com"))
    }

    @Test
    fun `invalid email is rejected`() {
        assertFalse(EmailValidator.isValid("student@"))
    }

    @Test
    fun `empty email is rejected`() {
        assertFalse(EmailValidator.isValid(""))
    }

    @Test
    fun `whitespace around email is trimmed and accepted`() {
        assertTrue(EmailValidator.isValid("  student@example.com  "))
    }

    @Test
    fun `clearly malformed email is rejected`() {
        assertFalse(EmailValidator.isValid("student@@example.com"))
    }

    @Test
    fun `normal valid college email is accepted`() {
        assertTrue(EmailValidator.isValid("jane.doe@campusone.edu"))
    }
}
