package me.nekoalice.wishlist.database.test.postgresql

import me.nekoalice.wishlist.database.models.User
import me.nekoalice.wishlist.database.models.UserId
import me.nekoalice.wishlist.database.test.runTestWithDatabase
import kotlin.test.*

class PostgresUserRepositoryTest {
    @Test
    fun `user round-trip test by id`() = runTestWithDatabase { db ->
        val userId = UserId.new()
        val user = User(
            platform = Telegram,
            externalId = "1234567890",
            id = userId,
        )
        db.users.create(user)
        val retrievedUserById = db.users.getById(userId)

        assertNotNull(retrievedUserById)
        assertEquals(user, retrievedUserById)
    }

    @Test
    fun `user round-trip test by external id`() = runTestWithDatabase { db ->
        val externalId = "1234567890"
        val user = User(
            platform = Telegram,
            externalId = externalId,
            id = UserId.new(),
        )
        db.users.create(user)
        val retrievedUserById = db.users.getByExternalId(Telegram, externalId)

        assertNotNull(retrievedUserById)
        assertEquals(user, retrievedUserById)
    }

    @Test
    fun `unknown user id returns null`() = runTestWithDatabase { db ->
        assertNull(db.users.getById(UserId.new()))
        assertNull(db.users.getByExternalId(Telegram, "1234567890"))
    }

    @Test
    fun `empty database returns empty list`() = runTestWithDatabase { db ->
        assertTrue(db.users.list().isEmpty())
    }

    @Test
    fun `duplicate external ids are rejected`() = runTestWithDatabase { db ->
        val user1 = User(
            platform = Telegram,
            externalId = "1234567890",
            id = UserId.new(),
        )
        val user2 = User(
            platform = user1.platform,
            externalId = user1.externalId,
            id = UserId.new(),
        )
        db.users.create(user1)
        // TODO: specify actual exception
        assertFails {
            db.users.create(user2)
        }
        assertEquals(1, db.users.list().size)
    }

    @Test
    fun `duplicate ids are rejected`() = runTestWithDatabase { db ->
        val user1 = User(
            platform = Telegram,
            externalId = "1234567890",
            id = UserId.new(),
        )
        val user2 = User(
            platform = Telegram,
            externalId = "9876543210",
            id = user1.id,
        )
        db.users.create(user1)
        // TODO: specify actual exception
        assertFails {
            db.users.create(user2)
        }
        assertEquals(1, db.users.list().size)
    }

    // I don't think I really need user editing and deleting for now.
    // TODO: edit, delete
}
