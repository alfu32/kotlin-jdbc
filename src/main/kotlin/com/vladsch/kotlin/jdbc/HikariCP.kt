package com.vladsch.kotlin.jdbc

import com.zaxxer.hikari.HikariConfig
import com.zaxxer.hikari.HikariDataSource
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.ConcurrentMap

object HikariCP {
    private val pools: ConcurrentMap<String, HikariDataSource> = ConcurrentHashMap()

    fun default(url: String, username: String, password: String): HikariDataSource {
        return init("default", url, username, password)
    }

    fun custom(name: String, custom: HikariDataSource) {
        // atomic swap, then close the pool that was replaced (unless it is the same instance)
        val existing: HikariDataSource? = pools.put(name, custom)
        closeReplaced(existing, custom)
    }

    fun defaultCustom(custom: HikariDataSource) = custom("default", custom)

    fun init(name: String, url: String, username: String, password: String): HikariDataSource {
        return init(name, url, username, password) {}
    }

    /**
     * Create and register a pool, `configure` can set pool size, timeouts, driverClassName, schema, etc.
     */
    fun init(name: String, url: String, username: String, password: String, configure: HikariConfig.() -> Unit): HikariDataSource {
        val config = HikariConfig()
        config.jdbcUrl = url
        config.username = username
        config.password = password
        // statement cache properties are MySQL/MariaDB Connector/J specific, other drivers do not understand them
        if (url.startsWith("jdbc:mysql:") || url.startsWith("jdbc:mariadb:")) {
            config.addDataSourceProperty("cachePrepStmts", "true")
            config.addDataSourceProperty("prepStmtCacheSize", "250")
            config.addDataSourceProperty("prepStmtCacheSqlLimit", "2048")
        }
        config.configure()
        val ds = HikariDataSource(config)
        val existing: HikariDataSource? = pools.put(name, ds)
        closeReplaced(existing, ds)
        return ds
    }

    private fun closeReplaced(existing: HikariDataSource?, replacement: HikariDataSource) {
        if (existing != null && existing !== replacement && !existing.isClosed) {
            existing.close()
        }
    }

    fun dataSource(name: String = "default"): HikariDataSource {
        val ds: HikariDataSource? = pools[name]
        if (ds != null && !ds.isClosed) {
            return ds
        } else {
            throw IllegalStateException("DataSource ($name) is absent.")
        }
    }
}
