package me.nekoalice.wishlist.database.repository.postgresql

import kotlinx.coroutines.flow.singleOrNull
import kotlinx.coroutines.flow.toList
import me.nekoalice.wishlist.database.models.User
import me.nekoalice.wishlist.database.models.UserId
import me.nekoalice.wishlist.database.repository.base.UserRepository
import me.nekoalice.wishlist.database.tables.Users
import org.jetbrains.exposed.v1.core.and
import org.jetbrains.exposed.v1.core.eq
import org.jetbrains.exposed.v1.r2dbc.R2dbcDatabase
import org.jetbrains.exposed.v1.r2dbc.deleteWhere
import org.jetbrains.exposed.v1.r2dbc.insert
import org.jetbrains.exposed.v1.r2dbc.selectAll
import org.jetbrains.exposed.v1.r2dbc.update

public class PostgresUserRepository(
    private val db: R2dbcDatabase,
) : UserRepository {
    override suspend fun create(user: User) {
        tx(db) {
            Users.insert {
                it[platform] = user.platform
                it[externalId] = user.externalId
                it[id] = user.id.value
            }
        }
    }

    override suspend fun getById(id: UserId): User? = readonlyTx(db) {
        Users.selectAll()
            .where { Users.id eq id.value }
            .singleOrNull()
            ?.let(User::fromRow)
    }

    override suspend fun getByExternalId(
        platform: User.Platform,
        externalId: String,
    ): User? = readonlyTx(db) {
        Users.selectAll()
            .where { (Users.platform eq platform) and (Users.externalId eq externalId) }
            .singleOrNull()
            ?.let(User::fromRow)
    }

    override suspend fun list(): List<User> = readonlyTx(db) {
        Users.selectAll()
            .toList()
            .map(User::fromRow)
    }

    override suspend fun edit(user: User) {
        tx(db) {
            Users.update(where = { Users.id eq user.id.value }) {
                it[platform] = user.platform
                it[externalId] = user.externalId
            }
        }
    }

    override suspend fun delete(id: UserId) {
        tx(db) {
            Users.deleteWhere { Users.id eq id.value }
        }
    }
}
