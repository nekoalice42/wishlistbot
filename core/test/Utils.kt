package me.nekoalice.wishlist.core.test

import me.nekoalice.wishlist.core.models.User
import kotlin.test.assertFailsWith

@IgnorableReturnValue
internal inline fun assertFailsRequirement(block: () -> Any?) =
    assertFailsWith<IllegalArgumentException>(block = block)

internal fun newUser() = object : User {}
