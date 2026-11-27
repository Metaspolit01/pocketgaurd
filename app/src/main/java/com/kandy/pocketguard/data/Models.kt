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

/**
 * One money movement.
 * - INCOME: money coming in (bucket is null). The month's income is split according to the active RuleRatio.
 * - SPEND: money going out of a bucket. For the SAVINGS bucket this means "money saved".
 */
@Entity(tableName = "transactions")
data class Transaction(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val type: TxType,
    val bucket: Bucket? = null,
    val amount: Double,
    val note: String = "",
    val timestamp: Long = System.currentTimeMillis()
)
