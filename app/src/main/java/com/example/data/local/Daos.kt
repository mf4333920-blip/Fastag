package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface WalletDao {
    @Query("SELECT * FROM user_profile WHERE id = 1 LIMIT 1")
    fun observeProfile(): Flow<UserProfileEntity?>

    @Query("SELECT * FROM user_profile WHERE id = 1 LIMIT 1")
    suspend fun getProfileOnce(): UserProfileEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertProfile(profile: UserProfileEntity)

    @Update
    suspend fun updateProfile(profile: UserProfileEntity)

    @Query("UPDATE user_profile SET balancePaise = :newBalancePaise WHERE id = 1")
    suspend fun updateBalance(newBalancePaise: Long)

    @Query("UPDATE user_profile SET keeperBalancePaise = :keeperPaise, balancePaise = :walletPaise WHERE id = 1")
    suspend fun updateWalletAndKeeper(walletPaise: Long, keeperPaise: Long)

    @Query("UPDATE user_profile SET autosaveEnabled = :enabled WHERE id = 1")
    suspend fun updateAutosave(enabled: Boolean)

    @Query("UPDATE user_profile SET weeklyBudgetPaise = :budgetPaise WHERE id = 1")
    suspend fun updateWeeklyBudget(budgetPaise: Long)

    @Query("UPDATE user_profile SET rewardsCoins = :coins, claimedRewardIds = :claimedIds WHERE id = 1")
    suspend fun updateRewards(coins: Int, claimedIds: String)

    @Query("SELECT * FROM transactions ORDER BY timestampMs DESC")
    fun observeTransactions(): Flow<List<TransactionEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTransaction(transaction: TransactionEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTransactions(transactions: List<TransactionEntity>)

    @Query("DELETE FROM transactions")
    suspend fun clearAllTransactions()

    @Query("SELECT * FROM pin_record WHERE id = 1 LIMIT 1")
    fun observePinRecord(): Flow<PinRecordEntity?>

    @Query("SELECT * FROM pin_record WHERE id = 1 LIMIT 1")
    suspend fun getPinRecordOnce(): PinRecordEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertPinRecord(record: PinRecordEntity)

    @Query("UPDATE pin_record SET failedAttempts = :attempts, lockoutUntilMs = :lockoutUntilMs WHERE id = 1")
    suspend fun updatePinLockState(attempts: Int, lockoutUntilMs: Long)

    @Query("DELETE FROM pin_record")
    suspend fun deletePinRecord()

    @Query("SELECT * FROM contacts ORDER BY name ASC")
    fun observeContacts(): Flow<List<ContactEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertContacts(contacts: List<ContactEntity>)

    @Transaction
    suspend fun executeBalanceMutation(
        deltaPaise: Long,
        transaction: TransactionEntity
    ): Long {
        val current = getProfileOnce() ?: error("Profile not found")
        val nextBalance = current.balancePaise + deltaPaise
        require(nextBalance >= 0L) { "Insufficient wallet balance" }
        updateBalance(nextBalance)
        insertTransaction(transaction)
        return nextBalance
    }

    @Transaction
    suspend fun executeDirectBalanceSet(
        newBalancePaise: Long,
        transaction: TransactionEntity
    ) {
        require(newBalancePaise >= 0L) { "Balance cannot be negative" }
        updateBalance(newBalancePaise)
        insertTransaction(transaction)
    }

    @Transaction
    suspend fun executeKeeperTransfer(
        amountPaise: Long,
        isDeposit: Boolean,
        transaction: TransactionEntity
    ) {
        val current = getProfileOnce() ?: error("Profile not found")
        val nextWallet = if (isDeposit) current.balancePaise - amountPaise else current.balancePaise + amountPaise
        val nextKeeper = if (isDeposit) current.keeperBalancePaise + amountPaise else current.keeperBalancePaise - amountPaise
        require(nextWallet >= 0L) { "Insufficient wallet balance" }
        require(nextKeeper >= 0L) { "Insufficient Keeper balance" }
        updateWalletAndKeeper(nextWallet, nextKeeper)
        insertTransaction(transaction)
    }
}
