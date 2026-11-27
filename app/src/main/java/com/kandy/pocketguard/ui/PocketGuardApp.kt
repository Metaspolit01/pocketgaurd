package com.kandy.pocketguard.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kandy.pocketguard.data.Account
import com.kandy.pocketguard.data.Bucket
import com.kandy.pocketguard.data.BucketStatus
import com.kandy.pocketguard.data.RuleRatio
import com.kandy.pocketguard.data.Transaction
import com.kandy.pocketguard.data.TxType
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private val inr: NumberFormat = NumberFormat.getCurrencyInstance(Locale("en", "IN")).apply {
    maximumFractionDigits = 0
}

private fun money(v: Double): String = inr.format(v)

@Composable
fun PocketGuardApp(vm: BudgetViewModel) {
    val state by vm.state.collectAsState()
    val canGoForward by vm.canGoForward.collectAsState()
    val ratio by vm.ruleRatio.collectAsState()
    var showSettings by remember { mutableStateOf(false) }
    var showWallet by remember { mutableStateOf(false) }
    var showAdd by remember { mutableStateOf(false) }

    if (showSettings) {
        SettingsScreen(
            currentRatio = ratio,
            onBack = { showSettings = false },
            onSaveRatio = { needs, wants, savings ->
                vm.updateRuleRatio(needs, wants, savings)
            },
            onResetRatio = {
                vm.resetRuleRatio()
            }
        )
        return
    }

    Scaffold(
        containerColor = NothingBlack,
        floatingActionButton = {
            NothingFab(onClick = { showAdd = true })
        }
    ) { padding ->
        val s = state
        if (s == null) return@Scaffold

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // App Branding Header with Wallet and Settings Buttons
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .clip(CircleShape)
                                .background(NothingRed)
                        )
                        Text(
                            text = "POCKETGUARD",
                            fontFamily = FontFamily.SansSerif,
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp,
                            letterSpacing = 1.5.sp,
                            color = NothingWhite
                        )
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        // Customizable Wallet Button
                        val activeAccount = s.accounts.firstOrNull { it.id == s.selectedAccountId }
                        val activeAccountName = activeAccount?.name?.uppercase() ?: "ALL WALLETS"

                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .background(NothingSurfaceVariant)
                                .border(1.dp, NothingBorder, RoundedCornerShape(12.dp))
                                .clickable { showWallet = true }
                                .padding(horizontal = 10.dp, vertical = 6.dp)
                        ) {
                            Text(
                                text = "👛 $activeAccountName",
                                fontFamily = FontFamily.SansSerif,
                                fontWeight = FontWeight.Bold,
                                style = MaterialTheme.typography.labelSmall,
                                color = NothingWhite,
                                letterSpacing = 0.5.sp
                            )
                        }

                        // Rule Settings Button
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .background(NothingSurfaceVariant)
                                .border(1.dp, NothingBorder, RoundedCornerShape(12.dp))
                                .clickable { showSettings = true }
                                .padding(horizontal = 10.dp, vertical = 6.dp)
                        ) {
                            Text(
                                text = "${ratio.needs}/${ratio.wants}/${ratio.savings} ⚙",
                                fontFamily = FontFamily.SansSerif,
                                fontWeight = FontWeight.Bold,
                                style = MaterialTheme.typography.labelSmall,
                                color = NothingWhite,
                                letterSpacing = 0.5.sp
                            )
                        }
                    }
                }
            }

            // Month Header
            item {
                MonthHeader(
                    monthStart = s.monthStart,
                    canGoForward = canGoForward,
                    onPrev = vm::previousMonth,
                    onNext = vm::nextMonth
                )
            }

            // Income Summary Bento Card
            item {
                IncomeBentoCard(
                    income = s.summary.income,
                    balance = s.summary.balance,
                    accountName = s.accounts.firstOrNull { it.id == s.selectedAccountId }?.name?.uppercase() ?: "ALL BANK ACCOUNTS"
                )
            }

            // Buckets (Needs, Wants, Savings)
            items(s.summary.buckets) { bucketStatus ->
                BucketBentoCard(bucketStatus)
            }

            // Transactions Header
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "TRANSACTIONS",
                        fontFamily = FontFamily.SansSerif,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        letterSpacing = 1.5.sp,
                        color = NothingWhite
                    )
                    Text(
                        text = "${s.transactions.size} ITEMS",
                        fontFamily = FontFamily.SansSerif,
                        fontWeight = FontWeight.SemiBold,
                        style = MaterialTheme.typography.labelSmall,
                        color = NothingTextSecondary,
                        letterSpacing = 1.sp
                    )
                }
            }

            // Empty State
            if (s.transactions.isEmpty()) {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(20.dp))
                            .background(NothingSurface)
                            .border(1.5.dp, NothingBorder, RoundedCornerShape(20.dp))
                            .padding(24.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = "NO TRANSACTIONS YET",
                                fontFamily = FontFamily.SansSerif,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp,
                                letterSpacing = 1.sp,
                                color = NothingTextSecondary
                            )
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = "Tap + ADD to enter income or expenses for your selected bank account.",
                                fontFamily = FontFamily.SansSerif,
                                style = MaterialTheme.typography.bodyMedium,
                                color = NothingTextSecondary
                            )
                        }
                    }
                }
            }

            // Transaction Rows
            items(s.transactions, key = { it.id }) { tx ->
                val accName = s.accounts.firstOrNull { it.id == tx.accountId }?.name?.uppercase()
                TransactionBentoRow(tx, accountName = accName, onDelete = { vm.delete(tx) })
            }

            item { Spacer(Modifier.height(72.dp)) }
        }
    }

    if (showWallet) {
        state?.let { s ->
            WalletDialog(
                accounts = s.accounts,
                selectedAccountId = s.selectedAccountId,
                onSelectAccount = { id ->
                    vm.selectAccount(id)
                    showWallet = false
                },
                onAddAccount = { name ->
                    vm.addAccount(name)
                },
                onDeleteAccount = { acc ->
                    vm.deleteAccount(acc)
                },
                onDismiss = { showWallet = false }
            )
        }
    }

    if (showAdd) {
        state?.let { s ->
            NothingAddDialog(
                ratio = ratio,
                accounts = s.accounts,
                selectedAccountId = s.selectedAccountId,
                onDismiss = { showAdd = false },
                onIncome = { amount, note, accountId ->
                    vm.addIncome(amount, note, accountId)
                    showAdd = false
                },
                onSpend = { bucket, amount, note, accountId ->
                    vm.addSpend(bucket, amount, note, accountId)
                    showAdd = false
                }
            )
        }
    }
}

@Composable
private fun MonthHeader(
    monthStart: Long,
    canGoForward: Boolean,
    onPrev: () -> Unit,
    onNext: () -> Unit
) {
    val monthText = SimpleDateFormat("MMMM yyyy", Locale.getDefault())
        .format(Date(monthStart))
        .uppercase()

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(NothingSurface)
            .border(1.5.dp, NothingBorder, RoundedCornerShape(20.dp))
            .padding(horizontal = 12.dp, vertical = 10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            NothingPillButton(text = "‹ PREV", onClick = onPrev)

            Text(
                text = monthText,
                fontFamily = FontFamily.SansSerif,
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp,
                letterSpacing = 1.5.sp,
                color = NothingWhite
            )

            NothingPillButton(
                text = "NEXT ›",
                onClick = onNext,
                enabled = canGoForward
            )
        }
    }
}

@Composable
private fun NothingPillButton(
    text: String,
    onClick: () -> Unit,
    enabled: Boolean = true
) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(12.dp))
            .background(if (enabled) NothingSurfaceVariant else NothingBlack)
            .border(1.dp, if (enabled) NothingBorder else Color(0xFF18181B), RoundedCornerShape(12.dp))
            .clickable(enabled = enabled, onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 8.dp)
    ) {
        Text(
            text = text,
            fontFamily = FontFamily.SansSerif,
            style = MaterialTheme.typography.labelMedium,
            color = if (enabled) NothingWhite else NothingTextSecondary,
            fontWeight = FontWeight.Bold,
            letterSpacing = 1.sp
        )
    }
}

@Composable
private fun IncomeBentoCard(income: Double, balance: Double, accountName: String) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .background(NothingSurface)
            .border(1.5.dp, NothingBorder, RoundedCornerShape(24.dp))
            .padding(20.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "INCOME · $accountName",
                    fontFamily = FontFamily.SansSerif,
                    style = MaterialTheme.typography.labelMedium,
                    color = NothingTextSecondary,
                    letterSpacing = 1.2.sp,
                    fontWeight = FontWeight.Bold
                )
                Box(
                    modifier = Modifier
                        .size(6.dp)
                        .clip(CircleShape)
                        .background(NothingWhite)
                )
            }

            Text(
                text = money(income),
                fontFamily = FontFamily.SansSerif,
                fontWeight = FontWeight.Bold,
                fontSize = 32.sp,
                letterSpacing = (-0.5).sp,
                color = NothingWhite
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(NothingSurfaceVariant)
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "REMAINING UNALLOCATED",
                    fontFamily = FontFamily.SansSerif,
                    style = MaterialTheme.typography.labelSmall,
                    color = NothingTextSecondary,
                    letterSpacing = 1.sp,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = money(balance),
                    fontFamily = FontFamily.SansSerif,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    color = if (balance < 0) NothingRed else NothingWhite
                )
            }
        }
    }
}

@Composable
private fun BucketBentoCard(status: BucketStatus) {
    val isOverspent = status.overspent
    val color = if (isOverspent) OverColor else status.bucket.color()
    val verb = if (status.bucket == Bucket.SAVINGS) "SAVED" else "SPENT"

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .background(NothingSurface)
            .border(
                1.5.dp,
                if (isOverspent) NothingRed.copy(alpha = 0.6f) else NothingBorder,
                RoundedCornerShape(24.dp)
            )
            .padding(20.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .clip(CircleShape)
                            .background(color)
                    )
                    Text(
                        text = "${status.bucket.label.uppercase()} · ${status.percent}%",
                        fontFamily = FontFamily.SansSerif,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = NothingWhite,
                        letterSpacing = 1.sp
                    )
                }

                Text(
                    text = money(status.allocated),
                    fontFamily = FontFamily.SansSerif,
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp,
                    color = NothingWhite
                )
            }

            // Nothing OS Segmented Block Progress Bar
            NDotProgressBar(
                progress = status.progress,
                color = color,
                barHeight = 12.dp,
                totalBlocks = 20,
                blockSpacing = 3.dp
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "$verb ${money(status.spent)}",
                    fontFamily = FontFamily.SansSerif,
                    style = MaterialTheme.typography.bodySmall,
                    color = NothingTextSecondary,
                    letterSpacing = 0.5.sp
                )

                val remainingText = if (isOverspent) {
                    "${money(-status.remaining)} OVER"
                } else {
                    "${money(status.remaining)} LEFT"
                }

                Text(
                    text = remainingText,
                    fontFamily = FontFamily.SansSerif,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    letterSpacing = 0.5.sp,
                    color = if (isOverspent) NothingRed else color
                )
            }
        }
    }
}

@Composable
private fun TransactionBentoRow(
    tx: Transaction,
    accountName: String?,
    onDelete: () -> Unit
) {
    val isIncome = tx.type == TxType.INCOME
    val title = if (isIncome) "INCOME" else tx.bucket?.label?.uppercase() ?: "SPEND"
    val dateStr = SimpleDateFormat("dd MMM", Locale.getDefault()).format(Date(tx.timestamp)).uppercase()
    val subtitle = if (accountName != null) "$dateStr · 👛 $accountName" else dateStr

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(NothingSurface)
            .border(1.5.dp, NothingBorder, RoundedCornerShape(16.dp))
            .padding(horizontal = 16.dp, vertical = 12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.weight(1f)
            ) {
                Box(
                    modifier = Modifier
                        .size(10.dp)
                        .clip(CircleShape)
                        .background(if (isIncome) SavingsColor else tx.bucket?.color() ?: NothingWhite)
                )

                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = if (tx.note.isBlank()) title else "$title · ${tx.note.uppercase()}",
                        fontFamily = FontFamily.SansSerif,
                        style = MaterialTheme.typography.bodyLarge,
                        fontWeight = FontWeight.SemiBold,
                        color = NothingWhite
                    )
                    Text(
                        text = subtitle,
                        fontFamily = FontFamily.SansSerif,
                        style = MaterialTheme.typography.labelSmall,
                        color = NothingTextSecondary,
                        letterSpacing = 0.5.sp
                    )
                }
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                val prefix = if (isIncome) "+" else "-"
                Text(
                    text = "$prefix${money(tx.amount)}",
                    fontFamily = FontFamily.SansSerif,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    color = if (isIncome) SavingsColor else NothingWhite
                )

                // Delete Button
                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(NothingSurfaceVariant)
                        .border(1.dp, NothingBorder, CircleShape)
                        .clickable(onClick = onDelete)
                        .padding(horizontal = 10.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = "DEL",
                        fontFamily = FontFamily.SansSerif,
                        style = MaterialTheme.typography.labelSmall,
                        color = NothingRed,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.sp
                    )
                }
            }
        }
    }
}

@Composable
private fun NothingFab(onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(28.dp))
            .background(NothingWhite)
            .border(1.5.dp, NothingWhite, RoundedCornerShape(28.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 20.dp, vertical = 14.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(8.dp)
                    .clip(CircleShape)
                    .background(NothingRed)
            )
            Text(
                text = "+ ADD",
                fontFamily = FontFamily.SansSerif,
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp,
                letterSpacing = 1.sp,
                color = NothingBlack
            )
        }
    }
}

private sealed interface Kind {
    data object Income : Kind
    data class Spend(val bucket: Bucket) : Kind
}

@Composable
private fun NothingAddDialog(
    ratio: RuleRatio,
    accounts: List<Account>,
    selectedAccountId: Long?,
    onDismiss: () -> Unit,
    onIncome: (Double, String, Long?) -> Unit,
    onSpend: (Bucket, Double, String, Long?) -> Unit
) {
    var kind: Kind by remember { mutableStateOf(Kind.Income) }
    var chosenAccountId by remember { mutableStateOf(selectedAccountId ?: accounts.firstOrNull()?.id) }
    var amountText by remember { mutableStateOf("") }
    var note by remember { mutableStateOf("") }
    val amount = amountText.toDoubleOrNull()

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = NothingBlack,
        shape = RoundedCornerShape(28.dp),
        modifier = Modifier.border(1.5.dp, NothingBorder, RoundedCornerShape(28.dp)),
        title = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "ADD ENTRY",
                    fontFamily = FontFamily.SansSerif,
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp,
                    letterSpacing = 1.5.sp,
                    color = NothingWhite
                )
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(NothingRed)
                )
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                // Bank Wallet Selector Chip
                if (accounts.isNotEmpty()) {
                    Text(
                        text = "BANK ACCOUNT / WALLET",
                        fontFamily = FontFamily.SansSerif,
                        style = MaterialTheme.typography.labelSmall,
                        color = NothingTextSecondary,
                        letterSpacing = 1.2.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        accounts.forEach { acc ->
                            val isSel = chosenAccountId == acc.id
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(if (isSel) NothingWhite else NothingSurface)
                                    .border(1.dp, if (isSel) NothingWhite else NothingBorder, RoundedCornerShape(12.dp))
                                    .clickable { chosenAccountId = acc.id }
                                    .padding(horizontal = 10.dp, vertical = 6.dp)
                            ) {
                                Text(
                                    text = acc.name.uppercase(),
                                    fontFamily = FontFamily.SansSerif,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 11.sp,
                                    color = if (isSel) NothingBlack else NothingWhite
                                )
                            }
                        }
                    }
                }

                Text(
                    text = "SELECT CATEGORY",
                    fontFamily = FontFamily.SansSerif,
                    style = MaterialTheme.typography.labelSmall,
                    color = NothingTextSecondary,
                    letterSpacing = 1.2.sp,
                    fontWeight = FontWeight.Bold
                )

                // Category Selectors
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    NothingChip(
                        selected = kind == Kind.Income,
                        label = "INCOME",
                        onClick = { kind = Kind.Income }
                    )
                    NothingChip(
                        selected = kind == Kind.Spend(Bucket.NEEDS),
                        label = "NEEDS (${ratio.needs}%)",
                        color = NeedsColor,
                        onClick = { kind = Kind.Spend(Bucket.NEEDS) }
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    NothingChip(
                        selected = kind == Kind.Spend(Bucket.WANTS),
                        label = "WANTS (${ratio.wants}%)",
                        color = WantsColor,
                        onClick = { kind = Kind.Spend(Bucket.WANTS) }
                    )
                    NothingChip(
                        selected = kind == Kind.Spend(Bucket.SAVINGS),
                        label = "SAVINGS (${ratio.savings}%)",
                        color = SavingsColor,
                        onClick = { kind = Kind.Spend(Bucket.SAVINGS) }
                    )
                }

                OutlinedTextField(
                    value = amountText,
                    onValueChange = { amountText = it.filter { c -> c.isDigit() || c == '.' } },
                    label = {
                        Text(
                            "AMOUNT (₹)",
                            fontFamily = FontFamily.SansSerif,
                            color = NothingTextSecondary
                        )
                    },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = NothingSurface,
                        unfocusedContainerColor = NothingSurface,
                        focusedBorderColor = NothingWhite,
                        unfocusedBorderColor = NothingBorder,
                        focusedTextColor = NothingWhite,
                        unfocusedTextColor = NothingWhite
                    ),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = note,
                    onValueChange = { note = it },
                    label = {
                        Text(
                            "NOTE (OPTIONAL)",
                            fontFamily = FontFamily.SansSerif,
                            color = NothingTextSecondary
                        )
                    },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = NothingSurface,
                        unfocusedContainerColor = NothingSurface,
                        focusedBorderColor = NothingBorder,
                        unfocusedBorderColor = NothingBorder,
                        focusedTextColor = NothingWhite,
                        unfocusedTextColor = NothingWhite
                    ),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            val enabled = amount != null && amount > 0
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(16.dp))
                    .background(if (enabled) NothingWhite else NothingSurfaceVariant)
                    .clickable(enabled = enabled) {
                        val a = amount ?: return@clickable
                        when (val k = kind) {
                            Kind.Income -> onIncome(a, note.trim(), chosenAccountId)
                            is Kind.Spend -> onSpend(k.bucket, a, note.trim(), chosenAccountId)
                        }
                    }
                    .padding(horizontal = 20.dp, vertical = 10.dp)
            ) {
                Text(
                    text = "SAVE",
                    fontFamily = FontFamily.SansSerif,
                    color = if (enabled) NothingBlack else NothingTextSecondary,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp
                )
            }
        },
        dismissButton = {
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(16.dp))
                    .background(NothingSurfaceVariant)
                    .clickable(onClick = onDismiss)
                    .padding(horizontal = 16.dp, vertical = 10.dp)
            ) {
                Text(
                    text = "CANCEL",
                    fontFamily = FontFamily.SansSerif,
                    color = NothingWhite,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp
                )
            }
        }
    )
}

@Composable
private fun NothingChip(
    selected: Boolean,
    label: String,
    color: Color = NothingWhite,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(16.dp))
            .background(if (selected) NothingWhite else NothingSurface)
            .border(
                1.5.dp,
                if (selected) NothingWhite else NothingBorder,
                RoundedCornerShape(16.dp)
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 10.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(6.dp)
                    .clip(CircleShape)
                    .background(if (selected) NothingRed else color)
            )
            Text(
                text = label,
                fontFamily = FontFamily.SansSerif,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = if (selected) NothingBlack else NothingWhite,
                letterSpacing = 0.5.sp
            )
        }
    }
}
