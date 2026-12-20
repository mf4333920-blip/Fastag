package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Database(
    entities = [
        UserProfileEntity::class,
        TransactionEntity::class,
        PinRecordEntity::class,
        ContactEntity::class
    ],
    version = 2,
    exportSchema = false
)
abstract class FamAppDatabase : RoomDatabase() {
    abstract fun walletDao(): WalletDao

    companion object {
        @Volatile
        private var INSTANCE: FamAppDatabase? = null

        fun getInstance(context: Context): FamAppDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: buildDatabase(context.applicationContext).also { INSTANCE = it }
            }
        }

        private fun buildDatabase(context: Context): FamAppDatabase {
            lateinit var db: FamAppDatabase
            db = Room.databaseBuilder(
                context,
                FamAppDatabase::class.java,
                "famapp_wallet.db"
            )
                .fallbackToDestructiveMigration(dropAllTables = true)
                .addCallback(object : Callback() {
                    override fun onCreate(sqlDb: SupportSQLiteDatabase) {
                        super.onCreate(sqlDb)
                        CoroutineScope(Dispatchers.IO).launch {
                            seedInitialData(db.walletDao())
                        }
                    }
                })
                .build()
            return db
        }

        suspend fun seedInitialData(dao: WalletDao) {
            if (dao.getProfileOnce() == null) {
                dao.upsertProfile(
                    UserProfileEntity(
                        id = 1,
                        fullName = "Faizan Khan",
                        email = "faizan@famapp.local",
                        phone = "+91 88585 40668",
                        walletHandle = "8858540668@fam",
                        balancePaise = 12_450_00L,
                        monthlyLimitPaise = 50_000_00L,
                        weeklyBudgetPaise = 5_000_00L,
                        keeperBalancePaise = 150_00L,
                        keeperRewardsPaise = 96L,
                        autosaveEnabled = false,
                        rewardsCoins = 240,
                        claimedRewardIds = ""
                    )
                )
            }

            val now = System.currentTimeMillis()
            val hour = 3_600_000L
            val day = 24 * hour

            val starterContacts = listOf(
                ContactEntity("divyansh@fam", "Divyansh Joshi", "Sent ₹450 • 23h", "DJ", isMerchant = false),
                ContactEntity("famapp.bills@fam", "Famapp Bills", "Utility & recharges", "FB", isMerchant = true),
                ContactEntity("amazon@fam", "Amazon", "Shopping store", "AM", isMerchant = true),
                ContactEntity("jeevan@fam", "Jeevan Patel", "Friend", "JP", isMerchant = false),
                ContactEntity("rohan@fam", "Rohan Kulkarni", "Frequent contact", "RK", isMerchant = false),
                ContactEntity("ananya@fam", "Ananya Sharma", "College group", "AS", isMerchant = false)
            )
            dao.insertContacts(starterContacts)

            val starterTx = listOf(
                TransactionEntity(
                    id = "tx_seed_1",
                    title = "TECHNICAL-CLANUJ",
                    counterpartyName = "TECHNICAL-CLANUJ",
                    counterpartyHandle = "clanuj@fam",
                    amountPaise = 450_00L,
                    type = TxType.SENT.name,
                    category = "People",
                    status = TxStatus.COMPLETED.name,
                    note = "Weekend payout",
                    referenceId = "FAM-TEST-904812",
                    timestampMs = now - (4 * hour),
                    isSimulated = true,
                    sourceFormat = "FAMAPP"
                ),
                TransactionEntity(
                    id = "tx_seed_2",
                    title = "Play Store Gift Code",
                    counterpartyName = "Play Gift Card",
                    counterpartyHandle = "playstore@fam",
                    amountPaise = 200_00L,
                    type = TxType.QR_PAY.name,
                    category = "Shopping",
                    status = TxStatus.COMPLETED.name,
                    note = "Digital voucher",
                    referenceId = "FAM-TEST-904731",
                    timestampMs = now - (2 * day),
                    isSimulated = true,
                    sourceFormat = "FAMAPP"
                ),
                TransactionEntity(
                    id = "tx_seed_3",
                    title = "Third Wave Coffee",
                    counterpartyName = "Third Wave Coffee",
                    counterpartyHandle = "thirdwave@fam",
                    amountPaise = 420_00L,
                    type = TxType.QR_PAY.name,
                    category = "Food",
                    status = TxStatus.COMPLETED.name,
                    note = "Cold brew & sandwich",
                    referenceId = "FAM-TEST-904620",
                    timestampMs = now - (3 * day),
                    isSimulated = true,
                    sourceFormat = "FAMAPP"
                ),
                TransactionEntity(
                    id = "tx_seed_4",
                    title = "Keeper",
                    counterpartyName = "Savings Jar",
                    counterpartyHandle = "keeper@fam",
                    amountPaise = 150_00L,
                    type = TxType.KEEPER_SAVE.name,
                    category = "Others",
                    status = TxStatus.COMPLETED.name,
                    note = "Emergency jar deposit",
                    referenceId = "FAM-TEST-904510",
                    timestampMs = now - (6 * day),
                    isSimulated = true,
                    sourceFormat = "KEEPER_SIM"
                ),
                TransactionEntity(
                    id = "tx_seed_5",
                    title = "SUU",
                    counterpartyName = "SUU",
                    counterpartyHandle = "suu@fam",
                    amountPaise = 500_00L,
                    type = TxType.SENT.name,
                    category = "People",
                    status = TxStatus.COMPLETED.name,
                    note = "Group dinner split",
                    referenceId = "FAM-TEST-904189",
                    timestampMs = now - (6 * day),
                    isSimulated = true,
                    sourceFormat = "FAMAPP"
                ),
                TransactionEntity(
                    id = "tx_seed_6",
                    title = "Wallet Top-Up",
                    counterpartyName = "Test Funding Source",
                    counterpartyHandle = "funding@fam",
                    amountPaise = 5_000_00L,
                    type = TxType.ADDED.name,
                    category = "Others",
                    status = TxStatus.COMPLETED.name,
                    note = "Added simulated funds",
                    referenceId = "FAM-TEST-903922",
                    timestampMs = now - (8 * day),
                    isSimulated = true,
                    sourceFormat = "BANK_SIM"
                ),
                TransactionEntity(
                    id = "tx_seed_7",
                    title = "MOHD ARSHAD",
                    counterpartyName = "MOHD ARSHAD",
                    counterpartyHandle = "arshad@fam",
                    amountPaise = 200_00L,
                    type = TxType.SENT.name,
                    category = "People",
                    status = TxStatus.COMPLETED.name,
                    note = "Fuel share",
                    referenceId = "FAM-TEST-903401",
                    timestampMs = now - (12 * day),
                    isSimulated = true,
                    sourceFormat = "FAMAPP"
                ),
                TransactionEntity(
                    id = "tx_seed_8",
                    title = "Mobile Recharge",
                    counterpartyName = "Prepaid Recharge",
                    counterpartyHandle = "mobile.bills@fam",
                    amountPaise = 299_00L,
                    type = TxType.BILL.name,
                    category = "Others",
                    status = TxStatus.COMPLETED.name,
                    note = "28-day pack",
                    referenceId = "FAM-TEST-903200",
                    timestampMs = now - (14 * day),
                    isSimulated = true,
                    sourceFormat = "BILL_SIM"
                )
            )
            dao.insertTransactions(starterTx)
        }
    }
}
