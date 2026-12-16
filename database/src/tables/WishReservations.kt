package me.nekoalice.wishlist.database.tables

import me.nekoalice.wishlist.core.models.WishReservationState
import org.jetbrains.exposed.v1.core.dao.id.UuidTable

internal object WishReservations : UuidTable("wish_reservations", uuidVersion = V7) {
    val wishId = reference("wish_id", Wishes)
    val userId = reference("user_id", Users)
    val timestamp = timestampWithTimeZoneAsInstant("timestamp")
    val quantity = uinteger("quantity")
    val state = enumerationByName<WishReservationState>("state")
}
