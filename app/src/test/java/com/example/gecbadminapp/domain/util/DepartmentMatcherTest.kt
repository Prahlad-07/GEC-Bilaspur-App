/**
 * @author Prahlad Yadav
 * @version 1.0
 * @since 2026-03-04
 */
package com.example.gecbadminapp.domain.util

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class DepartmentMatcherTest {

    @Test
    fun allMatchesEveryValue() {
        assertTrue(DepartmentMatcher.matches(DepartmentMatcher.ALL, "Civil"))
        assertTrue(DepartmentMatcher.matches(DepartmentMatcher.ALL, ""))
    }

    @Test
    fun exactNameMatchesIgnoringCaseAndOuterSpaces() {
        assertTrue(DepartmentMatcher.matches("Civil", "civil"))
        assertTrue(DepartmentMatcher.matches("Electrical", "  Electrical "))
    }

    @Test
    fun chipAliasesMatchStoredFullNames() {
        assertTrue(DepartmentMatcher.matches("IT", "Information Technology"))
        assertTrue(DepartmentMatcher.matches("CSE", "Computer Science"))
        assertTrue(DepartmentMatcher.matches("E&C", "Electronics & Communication"))
        assertTrue(DepartmentMatcher.matches("Mech", "Mechanical"))
    }

    @Test
    fun aliasAlsoMatchesTheSameAlias() {
        assertTrue(DepartmentMatcher.matches("IT", "it"))
        assertTrue(DepartmentMatcher.matches("Mechanical", "Mech"))
    }

    @Test
    fun differentDepartmentsDoNotMatch() {
        assertFalse(DepartmentMatcher.matches("Civil", "Mechanical"))
        assertFalse(DepartmentMatcher.matches("IT", "Computer Science"))
        assertFalse(DepartmentMatcher.matches("Civil", ""))
    }
}
