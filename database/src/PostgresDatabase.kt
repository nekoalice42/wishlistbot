package me.nekoalice.wishlist.database

import me.nekoalice.wishlist.database.repository.base.UserRepository
import me.nekoalice.wishlist.database.repository.base.WishRepository
import me.nekoalice.wishlist.database.repository.postgresql.PostgresUserRepository
import me.nekoalice.wishlist.database.repository.postgresql.PostgresWishRepository
import me.nekoalice.wishlist.database.utils.OnlyForTests
import me.nekoalice.wishlist.database.utils.SecretString
import me.nekoalice.wishlist.database.utils.envOrNull
import org.jetbrains.exposed.v1.r2dbc.R2dbcDatabase
import org.jetbrains.exposed.v1.r2dbc.R2dbcTransaction
import org.jetbrains.exposed.v1.r2dbc.transactions.suspendTransaction

public class PostgresDatabase internal constructor(private val db: R2dbcDatabase): Database {
    override val users: UserRepository = PostgresUserRepository(db)
    override val wishes: WishRepository = PostgresWishRepository(db)

    @OnlyForTests
    internal suspend fun <T> runInTransaction(
        readOnly: Boolean = false,
        block: suspend R2dbcTransaction.() -> T,
    ) = suspendTransaction(
        db = db,
        readOnly = readOnly,
        statement = block,
    )

    companion {
        public fun connect(params: ConnectionParams): PostgresDatabase =
            R2dbcDatabase.connect(
                url = params.connectionUrl,
                user = params.username,
                password = params.password.value,
            ).let(::PostgresDatabase)
    }

    public data class ConnectionParams(
        val host: String,
        val port: Int? = null,
        val username: String,
        val password: SecretString,
        val database: String,
        val protocol: String? = null,
    ) {
        internal val connectionUrl: String
            get() = buildString {
                append(protocol ?: DEFAULT_PROTOCOL, "://")
                append(host)
                port?.let { append(":", it) }
                append("/", database)
            }

        companion {
            public fun fromEnv(): ConnectionParams = fromEnv(::envOrNull)

            internal fun fromEnv(envProvider: (String) -> String?) = ConnectionParams(
                host = envProvider("POSTGRES_STORAGE_HOST")
                    ?: error("Environment variable POSTGRES_STORAGE_HOST is not set"),
                port = envProvider("POSTGRES_STORAGE_PORT")?.toInt(),
                username = envProvider("POSTGRES_STORAGE_USER")
                    ?: error("Environment variable POSTGRES_STORAGE_USER is not set"),
                password = envProvider("POSTGRES_STORAGE_PASSWORD")?.let(::SecretString)
                    ?: error("Environment variable POSTGRES_STORAGE_PASSWORD is not set"),
                database = envProvider("POSTGRES_STORAGE_DB")
                    ?: error("Environment variable POSTGRES_STORAGE_DB is not set"),
                protocol = envProvider("POSTGRES_STORAGE_PROTOCOL"),
            )

            private const val DEFAULT_PROTOCOL = "r2dbc:postgresql"
        }
    }
}
