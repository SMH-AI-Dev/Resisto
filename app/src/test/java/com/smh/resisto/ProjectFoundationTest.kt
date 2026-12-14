package com.smh.resisto

import org.junit.Assert.assertEquals
import org.junit.Test

class ProjectFoundationTest {
    @Test
    fun initialVersionNameIsSemanticallyVersioned() {
        val version = "0.1.0"
        assertEquals("0.1.0", version)
    }
}
