package com.kandy.pocketguard.ui

import android.app.Application
import android.content.Context
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.kandy.pocketguard.data.AppDatabase
import com.kandy.pocketguard.data.BudgetCalculator
import com.kandy.pocketguard.data.Bucket
import com.kandy.pocketguard.data.MonthSummary
import com.kandy.pocketguard.data.RuleRatio
import com.kandy.pocketguard.data.Transaction
import com.kandy.pocketguard.data.TxType
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.Calendar

data class UiState(
    val monthStart: Long,
    val summary: MonthSummary,
    val transactions: List<Transaction>,
    val ruleRatio: RuleRatio
)

@OptIn(ExperimentalCoroutinesApi::class)
class BudgetViewModel(app: Application) : AndroidViewModel(app) {

    private val dao = AppDatabase.get(app).transactionDao()
    private val prefs = app.getSharedPreferences("pocketguard_prefs", Context.MODE_PRIVATE)

    /** 0 = this month, -1 = last month, etc. */
    private val monthOffset = MutableStateFlow(0)

    val ruleRatio = MutableStateFlow(loadRatio())

    val state: StateFlow<UiState?> = combine(monthOffset, ruleRatio) { offset, ratio ->
        offset to ratio
    }.flatMapLatest { (offset, ratio) ->
        val (start, end) = monthRange(offset)
        dao.observeBetween(start, end).map { list ->
            UiState(start, BudgetCalculator.summarize(list, ratio), list, ratio)
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    val canGoForward: StateFlow<Boolean> = monthOffset
        .map { it < 0 }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), false)

    fun previousMonth() { monthOffset.value -= 1 }
    fun nextMonth() { if (monthOffset.value < 0) monthOffset.value += 1 }

    fun addIncome(amount: Double, note: String) = insert(
        Transaction(type = TxType.INCOME, amount = amount, note = note, timestamp = timestampFor())
    )

    fun addSpend(bucket: Bucket, amount: Double, note: String) = insert(
        Transaction(type = TxType.SPEND, bucket = bucket, amount = amount, note = note, timestamp = timestampFor())
    )

    fun delete(transaction: Transaction) {
        viewModelScope.launch { dao.delete(transaction) }
    }

    fun updateRuleRatio(needs: Int, wants: Int, savings: Int) {
        val newRatio = RuleRatio(needs, wants, savings)
        if (newRatio.isValid) {
            prefs.edit()
                .putInt("ratio_needs", needs)
                .putInt("ratio_wants", wants)
                .putInt("ratio_savings", savings)
                .apply()
            ruleRatio.value = newRatio
        }
    }

    fun resetRuleRatio() {
        updateRuleRatio(50, 30, 20)
    }

    private fun loadRatio(): RuleRatio {
        val n = prefs.getInt("ratio_needs", 50)
        val w = prefs.getInt("ratio_wants", 30)
        val s = prefs.getInt("ratio_savings", 20)
        val loaded = RuleRatio(n, w, s)
        return if (loaded.isValid) loaded else RuleRatio(50, 30, 20)
    }

    private fun insert(t: Transaction) {
        viewModelScope.launch { dao.insert(t) }
    }

    /** New entries go into the month currently being viewed. */
    private fun timestampFor(): Long {
        val offset = monthOffset.value
        if (offset == 0) return System.currentTimeMillis()
        val (start, end) = monthRange(offset)
        return (start + end) / 2
    }

    private fun monthRange(offset: Int): Pair<Long, Long> {
        val cal = Calendar.getInstance().apply {
            set(Calendar.DAY_OF_MONTH, 1)
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
            add(Calendar.MONTH, offset)
        }
        val start = cal.timeInMillis
        cal.add(Calendar.MONTH, 1)
        return start to cal.timeInMillis
    }
}
