package me.nekoalice.wishlist.core.models

import me.nekoalice.wishlist.core.models.id.WishReservationId
import kotlin.time.Instant

public class WishReservation(
    /** User who reserved the wish. */
    public val user: User,

    /** Timestamp of the reservation. */
    public val timestamp: Instant,

    /** Quantity of the wish reserved. Defaults to 1. */
    public val quantity: UInt = 1u,

    initialState: WishReservationState = Reserved,

    /** Unique reservation identifier. */
    public val id: WishReservationId = WishReservationId.new(),
) {
    /** State of the reservation. */
    public var state: WishReservationState = initialState
        internal set

    init {
        require(quantity > 0u) { "Quantity must be greater than 0" }
    }
}
