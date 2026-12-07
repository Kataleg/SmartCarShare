package kz.smartcarshare.app.data.model

import kz.smartcarshare.app.data.Lang

data class LocalUser(
    val email: String,
    val passwordHash: String,
    val name: String,
    val phone: String,
    val avatarUrl: String = "",
    val lang: Lang = Lang.KZ
)
