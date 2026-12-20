package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "user_profile")
data class UserProfileEntity(
    @PrimaryKey val id: Int = 1,
    val fullName: String,
    val email: String,
    val phone: String,
    val walletHandle: String,
    val balancePaise: Long,
    val monthlyLimitPaise: Long = 50_000_00L,
    val weeklyBudgetPaise: Long = 5_000_00L,
    val keeperBalancePaise: Long = 150_00L,
    val keeperRewardsPaise: Long = 96L,
    val autosaveEnabled: Boolean = false,
    val rewardsCoins: Int = 240,
    val claimedRewardIds: String = "",
    val memberSinceMs: Long = System.currentTimeMillis()
)

enum class TxType {
    SENT,
    RECEIVED,
    ADDED,
    QR_PAY,
    BILL,
    KEEPER_SAVE,
    KEEPER_WITHDRAW
}

enum class TxStatus {
    COMPLETED,
    FAILED
}

@Entity(tableName = "transactions")
data class TransactionEntity(
    @PrimaryKey val id: String,
    val title: String,
    val counterpartyName: String,
    val counterpartyHandle: String,
    val amountPaise: Long,
    val type: String, // TxType.name
    val category: String = "Others", // People, Food, Others, Shopping
    val status: String, // TxStatus.name
    val note: String,
    val referenceId: String,
    val timestampMs: Long,
    val isSimulated: Boolean = true,
    val sourceFormat: String = "FAMAPP" // FAMAPP, UPI_SIM, BANK_SIM, BILL_SIM, KEEPER_SIM
)

@Entity(tableName = "pin_record")
data class PinRecordEntity(
    @PrimaryKey val id: Int = 1,
    val saltBase64: String,
    val protectedHashBase64: String,
    val pinLength: Int,
    val keyWrapped: Boolean,
    val failedAttempts: Int = 0,
    val lockoutUntilMs: Long = 0L,
    val updatedAtMs: Long = System.currentTimeMillis()
)

@Entity(tableName = "contacts")
data class ContactEntity(
    @PrimaryKey val handle: String,
    val name: String,
    val subtitle: String,
    val initials: String,
    val isMerchant: Boolean = false
)
