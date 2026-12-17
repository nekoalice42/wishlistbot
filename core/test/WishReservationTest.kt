package me.nekoalice.wishlist.core.test

import me.nekoalice.wishlist.core.models.WishReservation
import me.nekoalice.wishlist.core.models.WishReservationState
import me.nekoalice.wishlist.core.models.id.WishReservationId
import kotlin.test.*
import kotlin.time.Instant
import kotlin.uuid.Uuid

class WishReservationTest {
    @Test
    fun `manually constructed reservation is valid`() {
        val user = newUser()
        val timestamp = Instant.fromEpochSeconds(1789023456L)
        val quantity = 5u
        val state = WishReservationState.Purchased
        val id = Uuid.parse("01a27bef-9dba-7890-8123-456abcdefedc")
        val reservation = WishReservation(
            user = user,
            timestamp = timestamp,
            initialQuantity = quantity,
            initialState = state,
            id = id.let(::WishReservationId),
        )

        assertSame(user, reservation.user)
        assertEquals(timestamp, reservation.timestamp)
        assertEquals(quantity, reservation.quantity)
        assertEquals(state, reservation.state)
        assertEquals(id, reservation.id.value)
    }
}
