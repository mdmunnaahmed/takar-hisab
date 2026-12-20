package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.data.model.TransactionType

@Database(
    entities = [
        CategoryEntity::class,
        TransactionEntity::class,
        LoanPersonEntity::class,
        LoanEntryEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class TakaFlowDatabase : RoomDatabase() {
    abstract fun categoryDao(): CategoryDao
    abstract fun transactionDao(): TransactionDao
    abstract fun loanDao(): LoanDao

    companion object {
        @Volatile
        private var INSTANCE: TakaFlowDatabase? = null

        fun getInstance(context: Context): TakaFlowDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    TakaFlowDatabase::class.java,
                    "takaflow_offline.db"
                ).build().also { INSTANCE = it }
            }
        }

        val defaultCategories: List<CategoryEntity> = listOf(
            // Expense categories (11)
            CategoryEntity(name = "Food", type = TransactionType.EXPENSE.value, iconKey = "restaurant", colorHex = 0xFFF97316, sortOrder = 0, isDefault = true),
            CategoryEntity(name = "Transport", type = TransactionType.EXPENSE.value, iconKey = "directions_car", colorHex = 0xFF38BDF8, sortOrder = 1, isDefault = true),
            CategoryEntity(name = "Rent", type = TransactionType.EXPENSE.value, iconKey = "home", colorHex = 0xFF8B5CF6, sortOrder = 2, isDefault = true),
            CategoryEntity(name = "Bills", type = TransactionType.EXPENSE.value, iconKey = "bolt", colorHex = 0xFFEAB308, sortOrder = 3, isDefault = true),
            CategoryEntity(name = "Shopping", type = TransactionType.EXPENSE.value, iconKey = "shopping_bag", colorHex = 0xFFEC4899, sortOrder = 4, isDefault = true),
            CategoryEntity(name = "Health", type = TransactionType.EXPENSE.value, iconKey = "medical_services", colorHex = 0xFFF43F5E, sortOrder = 5, isDefault = true),
            CategoryEntity(name = "Mobile & Net", type = TransactionType.EXPENSE.value, iconKey = "wifi", colorHex = 0xFF06B6D4, sortOrder = 6, isDefault = true),
            CategoryEntity(name = "Family", type = TransactionType.EXPENSE.value, iconKey = "diversity_3", colorHex = 0xFF14B8A6, sortOrder = 7, isDefault = true),
            CategoryEntity(name = "Fun", type = TransactionType.EXPENSE.value, iconKey = "sports_esports", colorHex = 0xFFA855F7, sortOrder = 8, isDefault = true),
            CategoryEntity(name = "Education", type = TransactionType.EXPENSE.value, iconKey = "school", colorHex = 0xFF6366F1, sortOrder = 9, isDefault = true),
            CategoryEntity(name = "Other", type = TransactionType.EXPENSE.value, iconKey = "category", colorHex = 0xFF64748B, sortOrder = 10, isDefault = true),

            // Income categories (5)
            CategoryEntity(name = "Salary", type = TransactionType.INCOME.value, iconKey = "work", colorHex = 0xFF10B981, sortOrder = 0, isDefault = true),
            CategoryEntity(name = "Business", type = TransactionType.INCOME.value, iconKey = "storefront", colorHex = 0xFF14B8A6, sortOrder = 1, isDefault = true),
            CategoryEntity(name = "Freelance", type = TransactionType.INCOME.value, iconKey = "laptop_mac", colorHex = 0xFF0EA5E9, sortOrder = 2, isDefault = true),
            CategoryEntity(name = "Gift", type = TransactionType.INCOME.value, iconKey = "card_giftcard", colorHex = 0xFFEC4899, sortOrder = 3, isDefault = true),
            CategoryEntity(name = "Other", type = TransactionType.INCOME.value, iconKey = "payments", colorHex = 0xFF64748B, sortOrder = 4, isDefault = true)
        )
    }
}
