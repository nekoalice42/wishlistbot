package me.nekoalice.wishlist.database.tables

import org.jetbrains.exposed.v1.core.dao.id.UuidTable

internal object Wishes : UuidTable("wishes", uuidVersion = V7) {
    val title = text("title")
    val description = text("description").nullable()
    val requestedQuantity = uinteger("requested_quantity").nullable()
}
