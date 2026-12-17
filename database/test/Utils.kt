package me.nekoalice.wishlist.database.test

import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withContext
import me.nekoalice.wishlist.database.Database
import me.nekoalice.wishlist.database.PostgresDatabase
import me.nekoalice.wishlist.database.tables.Users
import me.nekoalice.wishlist.database.tables.WishReservations
import me.nekoalice.wishlist.database.tables.Wishes
import me.nekoalice.wishlist.database.utils.OnlyForTests
import me.nekoalice.wishlist.database.utils.envOrNull
import org.jetbrains.exposed.v1.r2dbc.SchemaUtils

private val allTables = arrayOf(
    Users,
    Wishes,
    WishReservations,
)

private val database by lazy {
    PostgresDatabase.ConnectionParams.fromEnv { envOrNull("TEST_$it") }
        .let(PostgresDatabase::connect)
}

@OptIn(OnlyForTests::class)
internal inline fun runTestWithDatabase(
    crossinline block: suspend (Database) -> Unit,
): Unit = runBlocking {
    database.runInTransaction { SchemaUtils.create(*allTables) }
    try {
        block(database)
    } finally {
        withContext(NonCancellable) {
            database.runInTransaction { SchemaUtils.drop(*allTables) }
        }
    }
}
