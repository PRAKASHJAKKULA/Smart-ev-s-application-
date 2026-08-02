package com.example.model

data class GreenMilesStats(
    val totalCo2SavedKg: Double = 214.5,
    val petrolEquivalentLiters: Double = 91.2,
    val treesPlantedEquivalent: Int = 11,
    val greenMilesPoints: Int = 1450,
    val renewableChargingPercent: Int = 82,
    val userTier: String = "Solar Champion",
    val userRank: Int = 3
)

data class LeaderboardEntry(
    val rank: Int,
    val userName: String,
    val avatarInitial: String,
    val co2SavedKg: Double,
    val points: Int,
    val renewablePercent: Int,
    val tier: String,
    val isCurrentUser: Boolean = false
)

data class GreenReward(
    val id: String,
    val title: String,
    val description: String,
    val pointsCost: Int,
    val category: String, // "Voucher", "Perk", "Badge", "Credits"
    val providerName: String,
    val discountValue: String,
    val isUnlocked: Boolean = false,
    val redeemCode: String = ""
)
