package me.nekoalice.wishlist.database.repository.postgresql

import kotlinx.coroutines.flow.groupBy
import kotlinx.coroutines.flow.singleOrNull
import kotlinx.coroutines.flow.toList
import me.nekoalice.wishlist.core.models.Wish
import me.nekoalice.wishlist.core.models.WishReservation
import me.nekoalice.wishlist.core.models.id.WishId
import me.nekoalice.wishlist.database.repository.base.WishRepository
import me.nekoalice.wishlist.database.tables.WishReservations
import me.nekoalice.wishlist.database.tables.Wishes
import org.jetbrains.exposed.v1.core.and
import org.jetbrains.exposed.v1.core.eq
import org.jetbrains.exposed.v1.core.inList
import org.jetbrains.exposed.v1.core.notInList
import org.jetbrains.exposed.v1.r2dbc.*

public class PostgresWishRepository(
    private val db: R2dbcDatabase,
) : WishRepository {
    override suspend fun create(wish: Wish) {
        tx(db) {
            Wishes.insert {
                it[id] = wish.id.value
                it[title] = wish.title
                it[description] = wish.description
                it[requestedQuantity] = wish.requestedQuantity
            }
            WishReservations.batchInsert(wish.reservations) {
                this[WishReservations.id] = it.id.value
                this[WishReservations.wishId] = wish.id.value
                this[WishReservations.userId] = requireIsUserId(it.user).value
                this[WishReservations.timestamp] = it.timestamp
                this[WishReservations.quantity] = it.quantity
                this[WishReservations.state] = it.state
            }
        }
    }

    override suspend fun getById(id: WishId): Wish? = readonlyTx(db) {
        Wishes.selectAll()
            .where { Wishes.id eq id.value }
            .singleOrNull()
            ?.let { wish ->
                val reservations = WishReservations.selectAll()
                    .where { WishReservations.wishId eq wish[Wishes.id].value }
                    .toList()
                    .map(WishReservation::fromRow)

                Wish.fromRow(wish, reservations)
            }
    }

    override suspend fun list(): List<Wish> = readonlyTx(db) {
        val wishes = Wishes.selectAll().toList()
        if (wishes.isEmpty()) return@readonlyTx emptyList()
        val wishIds = wishes.map { it[Wishes.id].value }
        val reservations = WishReservations.selectAll()
            .where { WishReservations.wishId inList wishIds }
            .groupBy(
                keySelector = { it[WishReservations.wishId].value },
                valueTransform = WishReservation::fromRow,
            )

        wishes.map { Wish.fromRow(it, reservations[it[Wishes.id].value].orEmpty()) }
    }

    override suspend fun edit(wish: Wish) {
        tx(db) {
            WishReservations.deleteWhere {
                (WishReservations.wishId eq wish.id.value) and
                        (WishReservations.id notInList wish.reservations.map { it.id.value })
            }
            WishReservations.batchUpsert(wish.reservations) {
                this[WishReservations.id] = it.id.value
                this[WishReservations.wishId] = wish.id.value
                this[WishReservations.userId] = requireIsUserId(it.user).value
                this[WishReservations.timestamp] = it.timestamp
                this[WishReservations.quantity] = it.quantity
                this[WishReservations.state] = it.state
            }
            Wishes.update(where = { Wishes.id eq wish.id.value }) {
                it[title] = wish.title
                it[description] = wish.description
                it[requestedQuantity] = wish.requestedQuantity
            }
        }
    }

    override suspend fun delete(id: WishId) {
        tx(db) {
            WishReservations.deleteWhere { WishReservations.wishId eq id.value }
            Wishes.deleteWhere { Wishes.id eq id.value }
        }
    }
}
