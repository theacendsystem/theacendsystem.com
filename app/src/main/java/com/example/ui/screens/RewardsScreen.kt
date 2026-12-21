package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Fastfood
import androidx.compose.material.icons.rounded.LocalGroceryStore
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.Restaurant
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.CatalogData
import com.example.data.FoodCatalogItem
import com.example.ui.MainUiState
import com.example.ui.components.ObsidianCard
import com.example.ui.components.PointsPill
import com.example.ui.components.TagBadge
import com.example.ui.theme.AccentAmber
import com.example.ui.theme.AccentAmberDim
import com.example.ui.theme.AccentCoral
import com.example.ui.theme.AccentCyan
import com.example.ui.theme.AccentCyanDim
import com.example.ui.theme.AccentVolt
import com.example.ui.theme.AccentVoltDim
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.OnAccentVolt
import com.example.ui.theme.OutlineSubtle
import com.example.ui.theme.SurfaceCard
import com.example.ui.theme.SurfaceHigh
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun RewardsScreen(
    uiState: MainUiState,
    onPurchaseFood: (FoodCatalogItem) -> Unit,
    modifier: Modifier = Modifier
) {
    val profile = uiState.profile ?: return
    val currency = profile.currencySymbol
    var selectedCategory by remember { mutableStateOf("All") }
    var onlyFitsBudget by remember { mutableStateOf(true) }
    var pendingPurchase by remember { mutableStateOf<FoodCatalogItem?>(null) }

    val remaining = uiState.remainingBudget
    val spent = uiState.budgetSpentInCurrentPeriod
    val budgetRatio = if (profile.budgetAmount > 0) {
        (spent.toFloat() / profile.budgetAmount.toFloat()).coerceIn(0f, 1f)
    } else 0f

    val filteredFoods = remember(selectedCategory, onlyFitsBudget, remaining, currency) {
        CatalogData.foodCatalog.filter { item ->
            val catOk = selectedCategory == "All" || item.category == selectedCategory
            val budgetOk = !onlyFitsBudget || item.priceFor(currency) <= remaining || profile.budgetAmount == 0
            catOk && budgetOk
        }
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(ObsidianBg),
        contentPadding = PaddingValues(bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Food hero banner (Momos, Fries, Masala Noodles, Chips)
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(175.dp)
            ) {
                Image(
                    painter = painterResource(R.drawable.img_food_rewards),
                    contentDescription = stringResource(R.string.cd_foods_hero),
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                listOf(
                                    ObsidianBg.copy(alpha = 0.2f),
                                    ObsidianBg.copy(alpha = 0.72f),
                                    ObsidianBg
                                )
                            )
                        )
                )
                Column(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(horizontal = 16.dp, vertical = 12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            TagBadge(
                                text = "EARN YOUR TREATS",
                                color = AccentAmber,
                                background = AccentAmberDim
                            )
                            Spacer(Modifier.height(6.dp))
                            Text(
                                text = "Food Shop",
                                style = MaterialTheme.typography.displaySmall,
                                color = MaterialTheme.colorScheme.onBackground
                            )
                        }
                        PointsPill(
                            points = profile.totalPoints,
                            accentColor = AccentAmber,
                            backgroundColor = AccentAmberDim
                        )
                    }
                }
            }
        }

        // Allowance / Budget Tracker Card
        item {
            ObsidianCard(
                modifier = Modifier.padding(horizontal = 16.dp),
                borderColor = AccentAmber.copy(alpha = 0.45f)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            Icons.Rounded.AccountBalanceWallet,
                            contentDescription = null,
                            tint = AccentAmber,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = if (profile.isAllowanceUnder18) "${profile.budgetPeriod} Allowance"
                            else "${profile.budgetPeriod} Food Budget",
                            style = MaterialTheme.typography.titleSmall
                        )
                    }
                    Text(
                        text = "$currency$remaining left",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = if (remaining > 0) AccentVolt else AccentCoral
                    )
                }
                Spacer(Modifier.height(8.dp))
                LinearProgressIndicator(
                    progress = { budgetRatio },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(RoundedCornerShape(50)),
                    color = AccentAmber,
                    trackColor = SurfaceHigh
                )
                Spacer(Modifier.height(6.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "Spent $currency$spent of $currency${profile.budgetAmount}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = "Fits budget",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(Modifier.width(6.dp))
                        Switch(
                            checked = onlyFitsBudget,
                            onCheckedChange = { onlyFitsBudget = it },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = ObsidianBg,
                                checkedTrackColor = AccentAmber
                            ),
                            modifier = Modifier.testTag("budget_filter_switch")
                        )
                    }
                }
            }
        }

        // Category Filter Chips
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf("All", "Packaged", "Street & Café").forEach { cat ->
                    val selected = selectedCategory == cat
                    FilterChip(
                        selected = selected,
                        onClick = { selectedCategory = cat },
                        label = { Text(cat) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = AccentAmberDim,
                            selectedLabelColor = AccentAmber,
                            containerColor = SurfaceCard
                        ),
                        border = FilterChipDefaults.filterChipBorder(
                            enabled = true,
                            selected = selected,
                            selectedBorderColor = AccentAmber,
                            borderColor = OutlineSubtle
                        )
                    )
                }
            }
        }

        if (filteredFoods.isEmpty()) {
            item {
                ObsidianCard(modifier = Modifier.padding(horizontal = 16.dp)) {
                    Text(
                        text = "No snacks fit the remaining $currency$remaining budget.",
                        style = MaterialTheme.typography.titleSmall
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "Toggle off \"Fits budget\" to preview all treats, or update your allowance in Profile.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        } else {
            items(filteredFoods, key = { it.key }) { item ->
                val price = item.priceFor(currency)
                val fitsBudget = price <= remaining
                val canAffordPts = profile.totalPoints >= item.pointsCost
                FoodItemCard(
                    item = item,
                    currency = currency,
                    price = price,
                    fitsBudget = fitsBudget,
                    canAffordPts = canAffordPts,
                    onBuyClick = { pendingPurchase = item },
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
            }
        }

        // Recent Reward Vouchers History
        if (uiState.foodPurchases.isNotEmpty()) {
            item {
                Spacer(Modifier.height(6.dp))
                Row(
                    modifier = Modifier.padding(horizontal = 16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        Icons.Rounded.ReceiptLong,
                        contentDescription = null,
                        tint = AccentCyan,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = "Unlocked Vouchers (${uiState.foodPurchases.size})",
                        style = MaterialTheme.typography.titleMedium
                    )
                }
            }
            val fmt = SimpleDateFormat("MMM d · h:mm a", Locale.getDefault())
            items(uiState.foodPurchases.take(10), key = { "voucher_${it.id}" }) { voucher ->
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = SurfaceCard,
                    border = BorderStroke(1.dp, OutlineSubtle),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(voucher.name, style = MaterialTheme.typography.titleSmall)
                            Text(
                                text = fmt.format(Date(voucher.timestampMillis)),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text(
                                text = "-${voucher.pointsSpent} pts",
                                style = MaterialTheme.typography.labelMedium,
                                color = AccentAmber
                            )
                            Text(
                                text = "Est. ${voucher.currencySymbol}${voucher.moneyPrice}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }
    }

    pendingPurchase?.let { item ->
        val price = item.priceFor(currency)
        AlertDialog(
            onDismissRequest = { pendingPurchase = null },
            containerColor = SurfaceCard,
            title = { Text("Unlock ${item.name}?") },
            text = {
                Text(
                    "Spend ${item.pointsCost} pts to unlock a guilt-free reward voucher for ${item.name} (${item.servingHint}). " +
                        "Estimated real cost: $currency$price from your ${profile.budgetPeriod.lowercase()} ${if (profile.isAllowanceUnder18) "allowance" else "budget"}.",
                    style = MaterialTheme.typography.bodyMedium
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        onPurchaseFood(item)
                        pendingPurchase = null
                    },
                    enabled = profile.totalPoints >= item.pointsCost,
                    colors = ButtonDefaults.buttonColors(containerColor = AccentAmber, contentColor = ObsidianBg),
                    modifier = Modifier.testTag("confirm_buy_food_button")
                ) {
                    Text("Redeem ${item.pointsCost} pts")
                }
            },
            dismissButton = {
                TextButton(onClick = { pendingPurchase = null }) { Text("Cancel") }
            }
        )
    }
}

@Composable
private fun FoodItemCard(
    item: FoodCatalogItem,
    currency: String,
    price: Int,
    fitsBudget: Boolean,
    canAffordPts: Boolean,
    onBuyClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = SurfaceCard,
        border = BorderStroke(
            1.dp,
            if (canAffordPts && fitsBudget) AccentAmber.copy(alpha = 0.35f) else OutlineSubtle
        ),
        modifier = modifier
            .fillMaxWidth()
            .testTag("food_card_${item.key}")
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(46.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(if (item.category == "Packaged") AccentCyanDim else AccentAmberDim),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (item.category == "Packaged") Icons.Rounded.LocalGroceryStore
                    else Icons.Rounded.Fastfood,
                    contentDescription = null,
                    tint = if (item.category == "Packaged") AccentCyan else AccentAmber,
                    modifier = Modifier.size(22.dp)
                )
            }
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    TagBadge(
                        text = item.category,
                        color = if (item.category == "Packaged") AccentCyan else AccentAmber,
                        background = if (item.category == "Packaged") AccentCyanDim else AccentAmberDim
                    )
                    TagBadge(
                        text = "$currency$price",
                        color = if (fitsBudget) AccentVolt else AccentCoral,
                        background = if (fitsBudget) AccentVoltDim else AccentCoral.copy(alpha = 0.14f)
                    )
                }
                Spacer(Modifier.height(5.dp))
                Text(
                    text = item.name,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    text = item.servingHint,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Spacer(Modifier.width(8.dp))
            Button(
                onClick = onBuyClick,
                enabled = canAffordPts,
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = AccentAmber,
                    contentColor = ObsidianBg,
                    disabledContainerColor = SurfaceHigh,
                    disabledContentColor = MaterialTheme.colorScheme.onSurfaceVariant
                ),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 0.dp),
                modifier = Modifier
                    .height(48.dp)
                    .testTag("buy_food_${item.key}")
            ) {
                Icon(Icons.Rounded.Bolt, contentDescription = null, modifier = Modifier.size(15.dp))
                Spacer(Modifier.width(2.dp))
                Text("${item.pointsCost}", style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold))
            }
        }
    }
}
