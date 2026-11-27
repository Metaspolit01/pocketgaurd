package com.kandy.pocketguard

import com.kandy.pocketguard.data.Bucket
import com.kandy.pocketguard.data.BudgetCalculator
import com.kandy.pocketguard.data.RuleRatio
import com.kandy.pocketguard.data.Transaction
import com.kandy.pocketguard.data.TxType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class BudgetCalculatorTest {

    private fun income(a: Double) = Transaction(type = TxType.INCOME, amount = a)
    private fun spend(b: Bucket, a: Double) = Transaction(type = TxType.SPEND, bucket = b, amount = a)

    @Test
    fun splitsIncome50_30_20() {
        val s = BudgetCalculator.summarize(listOf(income(10_000.0)))
        assertEquals(5_000.0, s.buckets[0].allocated, 0.001)
        assertEquals(3_000.0, s.buckets[1].allocated, 0.001)
        assertEquals(2_000.0, s.buckets[2].allocated, 0.001)
    }

    @Test
    fun splitsIncomeWithCustomRatio() {
        val customRatio = RuleRatio(needs = 60, wants = 20, savings = 20)
        val s = BudgetCalculator.summarize(listOf(income(10_000.0)), customRatio)
        assertEquals(6_000.0, s.buckets[0].allocated, 0.001)
        assertEquals(2_000.0, s.buckets[1].allocated, 0.001)
        assertEquals(2_000.0, s.buckets[2].allocated, 0.001)
        assertEquals(60, s.buckets[0].percent)
        assertEquals(20, s.buckets[1].percent)
        assertEquals(20, s.buckets[2].percent)
    }

    @Test
    fun multipleIncomesAreSummed() {
        val s = BudgetCalculator.summarize(listOf(income(8_000.0), income(2_000.0)))
        assertEquals(10_000.0, s.income, 0.001)
    }

    @Test
    fun spendingReducesTheRightBucketOnly() {
        val s = BudgetCalculator.summarize(
            listOf(income(10_000.0), spend(Bucket.NEEDS, 1_500.0), spend(Bucket.WANTS, 500.0))
        )
        assertEquals(3_500.0, s.buckets[0].remaining, 0.001)
        assertEquals(2_500.0, s.buckets[1].remaining, 0.001)
        assertEquals(2_000.0, s.buckets[2].remaining, 0.001)
        assertEquals(8_000.0, s.balance, 0.001)
    }

    @Test
    fun detectsOverspending() {
        val s = BudgetCalculator.summarize(listOf(income(1_000.0), spend(Bucket.WANTS, 400.0)))
        assertTrue(s.buckets[1].overspent)
        assertFalse(s.buckets[0].overspent)
        assertEquals(1f, s.buckets[1].progress, 0.0001f)
    }

    @Test
    fun noIncomeMeansZeroBudget() {
        val s = BudgetCalculator.summarize(emptyList())
        assertEquals(0.0, s.income, 0.0)
        assertEquals(0f, s.buckets[0].progress, 0f)
    }
}
