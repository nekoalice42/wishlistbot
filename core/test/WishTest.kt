package me.nekoalice.wishlist.core.test

import me.nekoalice.wishlist.core.models.User
import me.nekoalice.wishlist.core.models.Wish
import me.nekoalice.wishlist.core.models.WishReservation
import me.nekoalice.wishlist.core.models.WishReservationState
import me.nekoalice.wishlist.core.models.id.WishId
import me.nekoalice.wishlist.core.models.id.WishReservationId
import kotlin.test.*
import kotlin.time.Instant
import kotlin.uuid.Uuid

@IgnorableReturnValue
private inline fun assertFailsRequirement(block: () -> Any?) =
    assertFailsWith<IllegalArgumentException>(block = block)

private fun newUser() = object : User {}

class WishTest {
    @Test
    fun `reservation can be created`() {
        val wish = Wish(
            title = "test",
            description = "test",
            initialRequestedQuantity = 1u,
        )
        assertEquals(0, wish.reservations.size)
        val _ = wish.reserve(newUser())
        assertEquals(1, wish.reservations.size)
    }

    @Test
    fun `cannot create a wish with zero requested quantity`() {
        assertFailsRequirement {
            Wish(
                title = "test",
                description = "test",
                initialRequestedQuantity = 0u,
            )
        }
    }

    @Test
    fun `cannot reserve zero units`() {
        val wish = Wish(
            title = "test",
            description = "test",
            initialRequestedQuantity = 1u,
        )
        assertFailsRequirement {
            wish.reserve(newUser(), 0u)
        }
        assertEquals(0, wish.reservations.size)
    }

    @Test
    fun `cannot reserve more units than available`() {
        val wish = Wish(
            title = "test",
            description = "test",
            initialRequestedQuantity = 1u,
        )
        assertFailsRequirement {
            wish.reserve(newUser(), 2u)
        }
        assertEquals(0, wish.reservations.size)
    }

    @Test
    fun `cannot exceed requested quantity`() {
        val wish = Wish(
            title = "test",
            description = "test",
            initialRequestedQuantity = 1u,
        )
        val _ = wish.reserve(newUser())
        assertFailsRequirement {
            wish.reserve(newUser())
        }
        assertEquals(1, wish.reservations.size)
        assertEquals(1u, wish.requestedQuantity)
    }

    @Test
    fun `unlimited wishes accept multiple reservations`() {
        val wish = Wish(
            title = "test",
            description = "test",
            initialRequestedQuantity = null,
        )
        repeat(3) { val _ = wish.reserve(newUser(), 1u) }
        assertEquals(3, wish.reservations.size)
    }

    @Test
    fun `cannot reduce requested quantity below allocated quantity`() {
        val wish = Wish(
            title = "test",
            description = "test",
            initialRequestedQuantity = 3u,
        )
        val _ = wish.reserve(newUser(), 2u)
        assertFailsRequirement {
            wish.requestedQuantity = 1u
        }
        assertEquals(3u, wish.requestedQuantity)
    }

    @Test
    fun `cannot set requested quantity to zero`() {
        val wish = Wish(
            title = "test",
            description = "test",
            initialRequestedQuantity = 3u,
        )
        assertFailsRequirement {
            wish.requestedQuantity = 0u
        }
        assertEquals(3u, wish.requestedQuantity)
    }

    @Test
    fun `can switch between limited and unlimited quantities`() {
        val wish = Wish(
            title = "test",
            description = "test",
        )
        wish.requestedQuantity = null
        assertNull(wish.requestedQuantity)

        wish.requestedQuantity = 1u
        assertEquals(1u, wish.requestedQuantity)
    }

    @Test
    fun `same user can create multiple reservations`() {
        val wish = Wish(
            title = "test",
            description = "test",
            initialRequestedQuantity = 3u,
        )
        val user = newUser()
        repeat(3) { val _ = wish.reserve(user, 1u) }
        assertEquals(3, wish.reservations.size)
    }

    @Test
    fun `reservation starts in Reserved state`() {
        val wish = Wish(
            title = "test",
            description = "test",
        )
        val reservation = wish.reserve(newUser(), 1u)
        assertEquals(Reserved, reservation.state)
    }

    @Test
    fun `transitioning to the same state is silently ignored`() {
        val wish = Wish(
            title = "test",
            description = "test",
        )
        val reservation = wish.reserve(newUser(), 1u)
        wish.markReservation(reservation.id, Reserved)
        assertEquals(Reserved, reservation.state)
    }

    @Test
    fun `can transition between valid reservation states`() {
        val wish = Wish(
            title = "test",
            description = "test",
        )
        val reservation = wish.reserve(newUser(), 1u)
        val reservationStates = listOf<WishReservationState>(
            Purchased, // Reserved -> Purchased
            Received,  // Purchased -> Received
            Reserved,  // Received -> Reserved
            Purchased, Reserved, // Reserved -> Purchased -> Reserved
            Received,  // Reserved -> Received
        )
        for (mark in reservationStates) {
            wish.markReservation(reservation.id, mark)
            assertEquals(mark, reservation.state)
        }
    }

    @Test
    fun `cannot transition between invalid reservation states`() {
        val wish = Wish(
            title = "test",
            description = "test",
        )
        val reservation = wish.reserve(newUser(), 1u)
        wish.markReservation(reservation.id, Received)
        assertFailsRequirement {
            wish.markReservation(reservation.id, Purchased)
        }
        assertEquals(Received, reservation.state)
    }

    @Test
    fun `removing a reservation releases its quantity`() {
        val wish = Wish(
            title = "test",
            description = "test",
        )
        assertEquals(0u, wish.allocatedQuantity)
        val reservation = wish.reserve(newUser())
        assertEquals(1u, wish.allocatedQuantity)
        wish.removeReservation(reservation.id)
        assertEquals(0u, wish.allocatedQuantity)
    }

    @Test
    fun `reservations in any state occupy allocated quantity`() {
        val wish = Wish(
            title = "test",
            description = "test",
            initialRequestedQuantity = 3u,
        )
        val _ = wish.reserve(newUser())
        assertEquals(1u, wish.allocatedQuantity)

        val r1 = wish.reserve(newUser())
        wish.markReservation(r1.id, Purchased)
        assertEquals(2u, wish.allocatedQuantity)

        val r2 = wish.reserve(newUser())
        wish.markReservation(r2.id, Received)
        assertEquals(3u, wish.allocatedQuantity)
    }

    @Test
    fun `can delete reservation in any state except Purchased`() {
        val wish = Wish(
            title = "test",
            description = "test",
            initialRequestedQuantity = null,
        )
        val r1 = wish.reserve(newUser())
        wish.removeReservation(r1.id)
        assertEquals(0, wish.reservations.size)

        val r2 = wish.reserve(newUser())
        wish.markReservation(r2.id, Received)
        wish.removeReservation(r2.id)
        assertEquals(0, wish.reservations.size)
    }

    @Test
    fun `cannot delete reservation in Purchased state`() {
        val wish = Wish(
            title = "test",
            description = "test",
        )
        val user = newUser()
        val reservation = wish.reserve(user)
        wish.markReservation(reservation.id, Purchased)
        assertFailsRequirement {
            wish.removeReservation(reservation.id)
        }
        assertEquals(1, wish.reservations.size)
    }

    @Test
    fun `marking unknown reservation fails`() {
        val wish = Wish(
            title = "test",
            description = "test",
        )
        assertFailsRequirement {
            wish.markReservation(WishReservationId.new(), Received)
        }
        assertEquals(0, wish.reservations.size)
    }

    @Test
    fun `removing unknown reservation does nothing`() {
        val wish = Wish(
            title = "test",
            description = "test",
        )
        wish.removeReservation(WishReservationId.new())
        assertEquals(0, wish.reservations.size)
    }

    @Test
    fun `reservations are managed independently`() {
        val wish = Wish(
            title = "test",
            description = "test",
            initialRequestedQuantity = 10u,
        )
        val user = newUser()
        val r1 = wish.reserve(user, 2u)
        val r2 = wish.reserve(user, 3u)
        wish.markReservation(r1.id, Received)
        assertEquals(Received, r1.state)
        assertEquals(Reserved, r2.state)
    }

    @Test
    fun `wish and reservations can be reconstructed entirely`() {
        val alice = newUser()
        val eva = newUser()
        val aliceReservationId = Uuid.parse("01a27bef-9dbb-7000-8000-000000000000")
        val evaReservationId = Uuid.parse("01a27bef-9dbc-7fff-bfff-ffffffffffff")
        val wishId = Uuid.parse("01a27bef-9dbd-7123-8456-7890abcdefed")
        val reservations = listOf(
            WishReservation(
                user = alice,
                timestamp = Instant.fromEpochSeconds(1789023456L),
                initialQuantity = 2u,
                initialState = Purchased,
                id = WishReservationId(aliceReservationId),
            ),
            WishReservation(
                user = eva,
                timestamp = Instant.fromEpochSeconds(1890234567L),
                initialQuantity = 3u,
                initialState = Received,
                id = WishReservationId(evaReservationId),
            ),
        )
        val wish = Wish(
            title = "test",
            description = "test123",
            initialRequestedQuantity = 10u,
            initialReservations = reservations,
            id = WishId(wishId),
        )

        assertEquals("test", wish.title)
        assertEquals("test123", wish.description)
        assertEquals(10u, wish.requestedQuantity)
        assertEquals(wishId, wish.id.value)
        assertEquals(reservations.size, wish.reservations.size)
        assertSame(reservations[0].user, wish.reservations[0].user)
        assertSame(reservations[1].user, wish.reservations[1].user)
        assertEquals(1789023456L, wish.reservations[0].timestamp.epochSeconds)
        assertEquals(1890234567L, wish.reservations[1].timestamp.epochSeconds)
        assertEquals(2u, wish.reservations[0].quantity)
        assertEquals(3u, wish.reservations[1].quantity)
        assertEquals(Purchased, wish.reservations[0].state)
        assertEquals(Received, wish.reservations[1].state)
        assertEquals(aliceReservationId, wish.reservations[0].id.value)
        assertEquals(evaReservationId, wish.reservations[1].id.value)
    }

    @Test
    fun `cannot reconstruct a wish with initial reservations exceeding requested quantity`() {
        val reservations = listOf(
            WishReservation(
                user = newUser(),
                timestamp = Instant.fromEpochSeconds(1234567890L),
                initialQuantity = 2u,
            ),
        )
        assertFailsRequirement {
            Wish(
                title = "test",
                description = "test123",
                initialRequestedQuantity = 1u,
                initialReservations = reservations,
            )
        }
    }

    @Test
    fun `cannot reconstruct a wish with duplicate reservation ids`() {
        val reservationId = WishReservationId.new()
        val reservations = listOf(
            WishReservation(
                user = newUser(),
                timestamp = Instant.fromEpochSeconds(1234567890L),
                initialQuantity = 1u,
                id = reservationId,
            ),
            WishReservation(
                user = newUser(),
                timestamp = Instant.fromEpochSeconds(1234567891L),
                initialQuantity = 1u,
                id = reservationId,
            ),
        )
        assertFailsRequirement {
            Wish(
                title = "test",
                description = "test123",
                initialRequestedQuantity = 2u,
                initialReservations = reservations,
            )
        }
    }
}
