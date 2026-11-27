package com.kandy.pocketguard.data

data class BucketStatus(
    val bucket: Bucket,
    val percent: Int,
    val allocated: Double,
    val spent: Double
) {
    val remaining: Double get() = allocated - spent
    val overspent: Boolean get() = spent > allocated + 0.005
    /** 0f..1f for the progress bar (capped). */
    val progress: Float
        get() = if (allocated <= 0.0) 0f else (spent / allocated).coerceIn(0.0, 1.0).toFloat()
}

data class MonthSummary(
    val income: Double,
    val buckets: List<BucketStatus>
) {
    val totalSpent: Double get() = buckets.sumOf { it.spent }
    val balance: Double get() = income - totalSpent
}

object BudgetCalculator {

    /** Splits the month's income according to the active RuleRatio and tallies bucket usage. */
    fun summarize(
        transactions: List<Transaction>,
        ratio: RuleRatio = RuleRatio()
    ): MonthSummary {
        val income = transactions.filter { it.type == TxType.INCOME }.sumOf { it.amount }
        val buckets = Bucket.entries.map { bucket ->
            val pct = ratio.percentFor(bucket)
            BucketStatus(
                bucket = bucket,
                percent = pct,
                allocated = income * pct / 100.0,
                spent = transactions
                    .filter { it.type == TxType.SPEND && it.bucket == bucket }
                    .sumOf { it.amount }
            )
        }
        return MonthSummary(income, buckets)
    }
}
