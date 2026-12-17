package me.nekoalice.wishlist.core.models

import me.nekoalice.wishlist.core.models.id.WishId
import me.nekoalice.wishlist.core.models.id.WishReservationId
import kotlin.time.Clock
import kotlin.time.Instant

public class Wish(
    /** Wish title. */
    public var title: String,

    /** Wish description. `null` on empty one (default). */
    public var description: String? = null,

    initialRequestedQuantity: UInt? = 1u,

    initialReservations: Collection<WishReservation> = emptyList(),

    /** Unique wish identifier. */
    public val id: WishId = WishId.new(),
) {
    init {
        initialRequestedQuantity?.let {
            require(it > 0u) { "Requested quantity must be greater than 0" }
            require(initialReservations.sumOf { r -> r.quantity } <= it) {
                "Reservations quantity exceed requested quantity"
            }
        }
        require(initialReservations.map { it.id }.toSet().size == initialReservations.size) {
            "Reservations cannot have duplicate ids"
        }
    }

    /** Max requested quantity of the wish. `null` when unlimited. Defaults to 1. */
    public var requestedQuantity: UInt? = initialRequestedQuantity
        set(value) {
            if (value == null) {
                field = null
                return
            }

            require(value > 0u) { "Requested quantity must be greater than 0" }
            // capture the value so it isn't recalculated
            allocatedQuantity.let {
                require(value >= it) {
                    "Requested quantity ($value) must be greater than or equal" +
                            " to total quantity of reservations ($it)"
                }
            }
            field = value
        }

    /** List of reservations. */
    public val reservations: List<WishReservation>
        field: MutableList<WishReservation> = initialReservations.toMutableList()

    /** Total allocated quantity of reservations. */
    public val allocatedQuantity: UInt
        get() = reservations.sumOf { it.quantity }

    /** Reserves the wish for the [user]. */
    public fun reserve(
        user: User,
        quantity: UInt = 1u,
        timestamp: Instant = Clock.System.now(),
    ): WishReservation {
        requestedQuantity?.let {
            val newTotalReservations = allocatedQuantity + quantity
            require(newTotalReservations <= it) {
                "Too much quantity requested to reserve, exceeded by ${newTotalReservations - it}"
            }
        }
        return WishReservation(
            user = user,
            timestamp = timestamp,
            initialQuantity = quantity,
        ).also { reservations.add(it) }
    }

    /** Marks the reservation with the given [id] as [mark]. */
    public fun markReservation(id: WishReservationId, mark: WishReservationState) {
        /*
         * Valid transitions:
         *   Reserved <------|
         *      /\           |
         *      \/          \|/
         *   Purchased -> Received
         */
        val reservation = reservations.find { it.id == id }
        requireNotNull(reservation) { "Reservation with id='$id' not found" }
        if (mark == Purchased) {
            require(reservation.state != Received) {
                "Cannot mark reservation as Purchased if it is already Received"
            }
        }
        reservation.state = mark
    }

    /** Changes the quantity of the reservation with the given [id] to [quantity]. */
    public fun changeReservationQuantity(id: WishReservationId, quantity: UInt) {
        val reservation = reservations.find { it.id == id }
        requireNotNull(reservation) { "Reservation with id='$id' not found" }
        requestedQuantity?.let {
            val newTotalReservations = allocatedQuantity + quantity
            require(newTotalReservations <= it) {
                "Too much quantity requested to reserve, exceeded by ${newTotalReservations - it}"
            }
        }
        reservation.quantity = quantity
    }

    /** Removes the reservation with the given [id]. */
    public fun removeReservation(id: WishReservationId) {
        val reservation = reservations.find { it.id == id } ?: return
        require(reservation.state in setOf<WishReservationState>(Reserved, Received)) {
            "Only reserved or received reservations can be removed"
        }
        reservations.remove(reservation)
    }
}
