package com.vladsch.kotlin.jdbc

import org.junit.Assert.assertFalse
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Test

class HikariCPTest {
    private val url = "jdbc:h2:mem:hikaritest;DB_CLOSE_DELAY=-1"

    @Test
    fun reinitClosesReplacedPool() {
        val first = HikariCP.init("t1", url, "sa", "")
        val second = HikariCP.init("t1", url, "sa", "")
        assertTrue("replaced pool must be closed", first.isClosed)
        assertFalse(second.isClosed)
        assertSame(second, HikariCP.dataSource("t1"))
        second.close()
    }

    @Test
    fun customReplacingSameInstanceStaysOpen() {
        val ds = HikariCP.init("t2", url, "sa", "")
        HikariCP.custom("t2", ds)
        assertFalse(ds.isClosed)
        ds.close()
    }

    @Test
    fun configureLambdaApplied() {
        val ds = HikariCP.init("t3", url, "sa", "") { maximumPoolSize = 3 }
        assertTrue(ds.maximumPoolSize == 3)
        ds.close()
    }

    @Test(expected = IllegalStateException::class)
    fun missingPoolThrows() {
        HikariCP.dataSource("does-not-exist")
    }
}
