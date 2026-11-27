package com.kandy.pocketguard.data

import androidx.room.Entity
import androidx.room.PrimaryKey

/** The three buckets of the budget rule. */
enum class Bucket(val label: String, val defaultPercent: Int) {
    NEEDS("Needs", 50),
    WANTS("Wants", 30),
    SAVINGS("Savings", 20)
}

/** Customizable ratio rule (e.g. 50/30/20, 60/20/20). */
data class RuleRatio(
    val needs: Int = 50,
    val wants: Int = 30,
    val savings: Int = 20
) {
    val total: Int get() = needs + wants + savings
    val isValid: Boolean get() = total == 100

    fun percentFor(bucket: Bucket): Int = when (bucket) {
        Bucket.NEEDS -> needs
        Bucket.WANTS -> wants
        Bucket.SAVINGS -> savings
    }
}

enum class TxType { INCOME, SPEND }

/** Bank account / Wallet entity */
@Entity(tableName = "accounts")
data class Account(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val initialBalance: Double = 0.0,
    val isDefault: Boolean = false
)

/**
 * One money movement.
 * - INCOME: money coming in (bucket is null).
 * - SPEND: money going out of a bucket.
 */
@Entity(tableName = "transactions")
data class Transaction(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val type: TxType,
    val bucket: Bucket? = null,
    val amount: Double,
    val note: String = "",
    val accountId: Long? = null,
    val timestamp: Long = System.currentTimeMillis()
)
