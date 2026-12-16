package me.nekoalice.wishlist.database.repository.base

import me.nekoalice.wishlist.core.models.id.WishId
import me.nekoalice.wishlist.core.models.Wish

public interface WishRepository {
    public suspend fun create(wish: Wish)
    public suspend fun getById(id: WishId): Wish?
    public suspend fun list(): List<Wish>
    public suspend fun edit(wish: Wish)
    public suspend fun delete(id: WishId)
}
