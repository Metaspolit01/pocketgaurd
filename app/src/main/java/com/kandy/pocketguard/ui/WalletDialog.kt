package com.kandy.pocketguard.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kandy.pocketguard.data.Account

@Composable
fun WalletDialog(
    accounts: List<Account>,
    selectedAccountId: Long?,
    onSelectAccount: (Long?) -> Unit,
    onAddAccount: (String) -> Unit,
    onDeleteAccount: (Account) -> Unit,
    onDismiss: () -> Unit
) {
    var newBankName by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Color(0xEC121214), // Semi-transparent dark rectangle popup
        shape = RoundedCornerShape(24.dp),
        modifier = Modifier.border(1.5.dp, Color(0xFF38383D), RoundedCornerShape(24.dp)),
        title = {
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
                        text = "BANK ACCOUNTS",
                        fontFamily = FontFamily.SansSerif,
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp,
                        letterSpacing = 1.5.sp,
                        color = NothingWhite
                    )
                }

                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(NothingSurfaceVariant)
                        .border(1.dp, NothingBorder, CircleShape)
                        .clickable(onClick = onDismiss)
                        .padding(horizontal = 10.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = "✕",
                        fontFamily = FontFamily.SansSerif,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp,
                        color = NothingWhite
                    )
                }
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                Text(
                    text = "SELECT OR SWITCH WALLET",
                    fontFamily = FontFamily.SansSerif,
                    style = MaterialTheme.typography.labelSmall,
                    color = NothingTextSecondary,
                    letterSpacing = 1.5.sp,
                    fontWeight = FontWeight.Bold
                )

                // List of Wallets
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(180.dp)
                ) {
                    // All Accounts option
                    item {
                        AccountOptionRow(
                            name = "ALL BANK ACCOUNTS",
                            isSelected = selectedAccountId == null,
                            onClick = { onSelectAccount(null) }
                        )
                    }

                    items(accounts, key = { it.id }) { acc ->
                        AccountOptionRow(
                            name = acc.name.uppercase(),
                            isSelected = selectedAccountId == acc.id,
                            onClick = { onSelectAccount(acc.id) },
                            onDelete = if (accounts.size > 1) {
                                { onDeleteAccount(acc) }
                            } else null
                        )
                    }
                }

                Spacer(Modifier.height(4.dp))

                // Add New Bank Account Section
                Text(
                    text = "ADD NEW BANK ACCOUNT",
                    fontFamily = FontFamily.SansSerif,
                    style = MaterialTheme.typography.labelSmall,
                    color = NothingTextSecondary,
                    letterSpacing = 1.5.sp,
                    fontWeight = FontWeight.Bold
                )

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    OutlinedTextField(
                        value = newBankName,
                        onValueChange = { newBankName = it },
                        placeholder = {
                            Text(
                                "e.g. HDFC, SBI, CASH",
                                fontFamily = FontFamily.SansSerif,
                                fontSize = 13.sp,
                                color = NothingTextSecondary
                            )
                        },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = NothingSurface,
                            unfocusedContainerColor = NothingSurface,
                            focusedBorderColor = NothingWhite,
                            unfocusedBorderColor = NothingBorder,
                            focusedTextColor = NothingWhite,
                            unfocusedTextColor = NothingWhite
                        ),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.weight(1f)
                    )

                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(14.dp))
                            .background(if (newBankName.isNotBlank()) NothingWhite else NothingSurfaceVariant)
                            .clickable(enabled = newBankName.isNotBlank()) {
                                onAddAccount(newBankName.trim())
                                newBankName = ""
                            }
                            .padding(horizontal = 14.dp, vertical = 16.dp)
                    ) {
                        Text(
                            text = "ADD",
                            fontFamily = FontFamily.SansSerif,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                            color = if (newBankName.isNotBlank()) NothingBlack else NothingTextSecondary,
                            letterSpacing = 1.sp
                        )
                    }
                }
            }
        },
        confirmButton = {
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(16.dp))
                    .background(NothingWhite)
                    .clickable(onClick = onDismiss)
                    .padding(horizontal = 20.dp, vertical = 10.dp)
            ) {
                Text(
                    text = "DONE",
                    fontFamily = FontFamily.SansSerif,
                    color = NothingBlack,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp
                )
            }
        }
    )
}

@Composable
private fun AccountOptionRow(
    name: String,
    isSelected: Boolean,
    onClick: () -> Unit,
    onDelete: (() -> Unit)? = null
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(if (isSelected) NothingSurfaceVariant else NothingSurface)
            .border(
                1.dp,
                if (isSelected) NothingWhite else NothingBorder,
                RoundedCornerShape(14.dp)
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(if (isSelected) NothingRed else NothingTextSecondary)
                )
                Text(
                    text = name,
                    fontFamily = FontFamily.SansSerif,
                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.SemiBold,
                    fontSize = 14.sp,
                    color = NothingWhite
                )
            }

            if (onDelete != null) {
                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .clickable(onClick = onDelete)
                        .padding(horizontal = 6.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = "DEL",
                        fontFamily = FontFamily.SansSerif,
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.sp,
                        color = NothingRed
                    )
                }
            }
        }
    }
}
