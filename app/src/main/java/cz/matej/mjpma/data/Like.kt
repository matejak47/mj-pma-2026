package cz.matej.mjpma.data

import androidx.room3.Entity

// Tabulka "lajků". Kdo (fromUserId) ohodnotil koho (toUserId) a jestli ❤️ nebo ❌.
// Primární klíč je dvojice (od koho, komu) – jeden člověk může druhého ohodnotit jen jednou.
// Match se nikam neukládá – match je, když existuje like oběma směry (viz TulderDao).
@Entity(tableName = "likes", primaryKeys = ["fromUserId", "toUserId"])
data class Like(
    val fromUserId: Int,
    val toUserId: Int,
    val isLike: Boolean  // true = ❤️, false = ❌
)
