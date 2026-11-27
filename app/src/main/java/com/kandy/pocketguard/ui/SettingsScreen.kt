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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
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
import com.kandy.pocketguard.data.RuleRatio

@Composable
fun SettingsScreen(
    currentRatio: RuleRatio,
    onBack: () -> Unit,
    onSaveRatio: (needs: Int, wants: Int, savings: Int) -> Unit,
    onResetRatio: () -> Unit
) {
    var needs by remember(currentRatio) { mutableIntStateOf(currentRatio.needs) }
    var wants by remember(currentRatio) { mutableIntStateOf(currentRatio.wants) }
    var savings by remember(currentRatio) { mutableIntStateOf(currentRatio.savings) }

    val total = needs + wants + savings
    val isValid = total == 100

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(NothingBlack),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Header
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(NothingSurfaceVariant)
                        .border(1.dp, NothingBorder, RoundedCornerShape(12.dp))
                        .clickable(onClick = onBack)
                        .padding(horizontal = 14.dp, vertical = 8.dp)
                ) {
                    Text(
                        text = "← BACK",
                        fontFamily = FontFamily.SansSerif,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        color = NothingWhite
                    )
                }

                Text(
                    text = "SETTINGS",
                    fontFamily = FontFamily.SansSerif,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    letterSpacing = 2.sp,
                    color = NothingWhite
                )

                Box(modifier = Modifier.size(40.dp))
            }
        }

        // Section Title
        item {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = "CUSTOM RULE RATIO",
                    fontFamily = FontFamily.SansSerif,
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp,
                    letterSpacing = 1.sp,
                    color = NothingWhite
                )
                Text(
                    text = "Customize the allocation percentages for your income. The sum of all buckets must equal 100%.",
                    fontFamily = FontFamily.SansSerif,
                    style = MaterialTheme.typography.bodyMedium,
                    color = NothingTextSecondary
                )
            }
        }

        // Visual Ratio Split Bar
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .background(NothingSurface)
                    .border(1.5.dp, NothingBorder, RoundedCornerShape(20.dp))
                    .padding(20.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "RATIO PREVIEW",
                            fontFamily = FontFamily.SansSerif,
                            style = MaterialTheme.typography.labelSmall,
                            color = NothingTextSecondary,
                            letterSpacing = 1.5.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "$needs / $wants / $savings",
                            fontFamily = FontFamily.SansSerif,
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp,
                            color = if (isValid) NothingWhite else NothingRed
                        )
                    }

                    // Proportional Color Bar
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(16.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(NothingSurfaceVariant)
                    ) {
                        if (total > 0) {
                            if (needs > 0) {
                                Box(
                                    modifier = Modifier
                                        .weight(needs.toFloat())
                                        .fillMaxSize()
                                        .background(NeedsColor)
                                )
                            }
                            if (wants > 0) {
                                Box(
                                    modifier = Modifier
                                        .weight(wants.toFloat())
                                        .fillMaxSize()
                                        .background(WantsColor)
                                )
                            }
                            if (savings > 0) {
                                Box(
                                    modifier = Modifier
                                        .weight(savings.toFloat())
                                        .fillMaxSize()
                                        .background(SavingsColor)
                                )
                            }
                        }
                    }

                    // Legend
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        LegendItem("NEEDS", "$needs%", NeedsColor)
                        LegendItem("WANTS", "$wants%", WantsColor)
                        LegendItem("SAVINGS", "$savings%", SavingsColor)
                    }
                }
            }
        }

        // Preset Chips
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "PRESETS",
                    fontFamily = FontFamily.SansSerif,
                    style = MaterialTheme.typography.labelSmall,
                    color = NothingTextSecondary,
                    letterSpacing = 1.5.sp,
                    fontWeight = FontWeight.Bold
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    PresetChip("50/30/20", needs == 50 && wants == 30 && savings == 20) {
                        needs = 50; wants = 30; savings = 20
                    }
                    PresetChip("60/20/20", needs == 60 && wants == 20 && savings == 20) {
                        needs = 60; wants = 20; savings = 20
                    }
                    PresetChip("70/20/10", needs == 70 && wants == 20 && savings == 10) {
                        needs = 70; wants = 20; savings = 10
                    }
                }
            }
        }

        // Needs Slider
        item {
            RatioSliderCard(
                title = "NEEDS",
                value = needs,
                color = NeedsColor,
                onValueChange = { needs = it }
            )
        }

        // Wants Slider
        item {
            RatioSliderCard(
                title = "WANTS",
                value = wants,
                color = WantsColor,
                onValueChange = { wants = it }
            )
        }

        // Savings Slider
        item {
            RatioSliderCard(
                title = "SAVINGS",
                value = savings,
                color = SavingsColor,
                onValueChange = { savings = it }
            )
        }

        // Validation & Action Buttons
        item {
            Column(
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.padding(top = 8.dp)
            ) {
                if (!isValid) {
                    Text(
                        text = "Total ratio is $total% (Must equal 100%)",
                        fontFamily = FontFamily.SansSerif,
                        fontWeight = FontWeight.Bold,
                        color = NothingRed,
                        fontSize = 14.sp
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(16.dp))
                            .background(NothingSurfaceVariant)
                            .border(1.dp, NothingBorder, RoundedCornerShape(16.dp))
                            .clickable {
                                onResetRatio()
                                needs = 50; wants = 30; savings = 20
                            }
                            .padding(vertical = 14.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "RESET DEFAULT",
                            fontFamily = FontFamily.SansSerif,
                            fontWeight = FontWeight.Bold,
                            color = NothingWhite,
                            letterSpacing = 1.sp
                        )
                    }

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(16.dp))
                            .background(if (isValid) NothingWhite else Color(0xFF333338))
                            .clickable(enabled = isValid) {
                                onSaveRatio(needs, wants, savings)
                                onBack()
                            }
                            .padding(vertical = 14.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "SAVE RATIO",
                            fontFamily = FontFamily.SansSerif,
                            fontWeight = FontWeight.Bold,
                            color = if (isValid) NothingBlack else NothingTextSecondary,
                            letterSpacing = 1.sp
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun RatioSliderCard(
    title: String,
    value: Int,
    color: Color,
    onValueChange: (Int) -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(NothingSurface)
            .border(1.5.dp, NothingBorder, RoundedCornerShape(20.dp))
            .padding(16.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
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
                        text = title,
                        fontFamily = FontFamily.SansSerif,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        color = NothingWhite,
                        letterSpacing = 1.sp
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    StepperButton(text = "-", onClick = { onValueChange((value - 5).coerceAtLeast(0)) })
                    Text(
                        text = "$value%",
                        fontFamily = FontFamily.SansSerif,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                        color = NothingWhite
                    )
                    StepperButton(text = "+", onClick = { onValueChange((value + 5).coerceAtMost(100)) })
                }
            }

            Slider(
                value = value.toFloat(),
                onValueChange = { onValueChange((it / 5).toInt() * 5) },
                valueRange = 0f..100f,
                colors = SliderDefaults.colors(
                    thumbColor = NothingWhite,
                    activeTrackColor = color,
                    inactiveTrackColor = NothingSurfaceVariant
                )
            )
        }
    }
}

@Composable
private fun StepperButton(text: String, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .size(32.dp)
            .clip(CircleShape)
            .background(NothingSurfaceVariant)
            .border(1.dp, NothingBorder, CircleShape)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            fontFamily = FontFamily.SansSerif,
            fontWeight = FontWeight.Bold,
            fontSize = 16.sp,
            color = NothingWhite
        )
    }
}

@Composable
private fun PresetChip(label: String, selected: Boolean, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(14.dp))
            .background(if (selected) NothingWhite else NothingSurface)
            .border(1.dp, if (selected) NothingWhite else NothingBorder, RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 8.dp)
    ) {
        Text(
            text = label,
            fontFamily = FontFamily.SansSerif,
            fontWeight = FontWeight.Bold,
            fontSize = 13.sp,
            color = if (selected) NothingBlack else NothingWhite
        )
    }
}

@Composable
private fun LegendItem(label: String, percentStr: String, color: Color) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Box(
            modifier = Modifier
                .size(6.dp)
                .clip(CircleShape)
                .background(color)
        )
        Text(
            text = "$label $percentStr",
            fontFamily = FontFamily.SansSerif,
            style = MaterialTheme.typography.labelSmall,
            color = NothingTextSecondary
        )
    }
}
