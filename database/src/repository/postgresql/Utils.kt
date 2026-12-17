package me.nekoalice.wishlist.database.repository.postgresql

import me.nekoalice.wishlist.core.models.User as CoreUser
import me.nekoalice.wishlist.core.models.Wish
import me.nekoalice.wishlist.core.models.WishReservation
import me.nekoalice.wishlist.core.models.id.WishId
import me.nekoalice.wishlist.core.models.id.WishReservationId
import me.nekoalice.wishlist.database.models.User
import me.nekoalice.wishlist.database.models.UserId
import me.nekoalice.wishlist.database.tables.Users
import me.nekoalice.wishlist.database.tables.WishReservations
import me.nekoalice.wishlist.database.tables.Wishes
import org.jetbrains.exposed.v1.core.ResultRow
import org.jetbrains.exposed.v1.r2dbc.R2dbcDatabase
import org.jetbrains.exposed.v1.r2dbc.R2dbcTransaction
import org.jetbrains.exposed.v1.r2dbc.transactions.suspendTransaction
import kotlin.contracts.ExperimentalContracts
import kotlin.contracts.contract

@IgnorableReturnValue
internal suspend fun <T> tx(db: R2dbcDatabase, block: suspend R2dbcTransaction.() -> T) =
    suspendTransaction(
        db = db,
        readOnly = false,
        statement = block,
    )

internal suspend fun <T> readonlyTx(db: R2dbcDatabase, block: suspend R2dbcTransaction.() -> T) =
    suspendTransaction(
        db = db,
        readOnly = true,
        statement = block,
    )

@OptIn(ExperimentalContracts::class)
internal fun requireIsUserId(user: CoreUser): UserId {
    contract {
        returns() implies (user is UserId)
    }
    require(user is UserId) { "Unexpected user type" }
    return user
}

internal companion fun User.fromRow(row: ResultRow) =
    User(
        platform = row[Users.platform],
        externalId = row[Users.externalId],
        id = row[Users.id].value.let(::UserId),
    )


internal companion fun WishReservation.fromRow(row: ResultRow) =
    WishReservation(
        user = UserId(row[WishReservations.userId].value),
        timestamp = row[WishReservations.timestamp],
        initialQuantity = row[WishReservations.quantity],
        initialState = row[WishReservations.state],
        id = row[WishReservations.id].value.let(::WishReservationId),
    )

internal companion fun Wish.fromRow(row: ResultRow, reservations: Collection<WishReservation>) =
    Wish(
        id = row[Wishes.id].value.let(::WishId),
        title = row[Wishes.title],
        description = row[Wishes.description],
        initialRequestedQuantity = row[Wishes.requestedQuantity],
        initialReservations = reservations,
    )
