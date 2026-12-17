package me.nekoalice.wishlist.database.repository.base

import me.nekoalice.wishlist.database.models.User
import me.nekoalice.wishlist.database.models.UserId

public interface UserRepository {
    public suspend fun create(user: User)
    public suspend fun getById(id: UserId): User?
    public suspend fun getByExternalId(platform: User.Platform, externalId: String): User?
    public suspend fun list(): List<User>
    public suspend fun edit(user: User)
    public suspend fun delete(id: UserId)
}
