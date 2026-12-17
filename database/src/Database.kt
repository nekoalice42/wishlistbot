package me.nekoalice.wishlist.database

import me.nekoalice.wishlist.database.repository.base.UserRepository
import me.nekoalice.wishlist.database.repository.base.WishRepository

public interface Database {
    public val users: UserRepository
    public val wishes: WishRepository
}
