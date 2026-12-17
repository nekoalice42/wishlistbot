package me.nekoalice.wishlist.database

import me.nekoalice.wishlist.database.repository.base.UserRepository
import me.nekoalice.wishlist.database.repository.base.WishRepository
import me.nekoalice.wishlist.database.repository.postgresql.PostgresUserRepository
import me.nekoalice.wishlist.database.repository.postgresql.PostgresWishRepository
import me.nekoalice.wishlist.database.utils.SecretString
import org.jetbrains.exposed.v1.r2dbc.R2dbcDatabase

public class PostgresDatabase internal constructor(db: R2dbcDatabase): Database {
    override val users: UserRepository = PostgresUserRepository(db)
    override val wishes: WishRepository = PostgresWishRepository(db)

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
        val port: Int = 5432,
        val username: String,
        val password: SecretString,
        val database: String,
    ) {
        internal val connectionUrl: String
            get() = "r2dbc:postgresql://$host:$port/$database"
    }
}
