package com.example.data.local

import androidx.annotation.Keep
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import com.example.data.model.LoanEntryType
import com.example.data.model.TransactionType

@Entity(tableName = "categories")
data class CategoryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val name: String,
    val type: String, // "EXPENSE" or "INCOME"
    val iconKey: String, // Material icon key or "emoji:<char>"
    val colorHex: Long,
    val sortOrder: Int = 0,
    val isDefault: Boolean = false
) {
    val transactionType: TransactionType
        get() = TransactionType.fromValue(type)
}

@Entity(
    tableName = "transactions",
    indices = [
        Index(value = ["dateIso"]),
        Index(value = ["categoryId"]),
        Index(value = ["type"])
    ]
)
data class TransactionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val type: String, // "EXPENSE" or "INCOME"
    val amount: Double,
    val categoryId: Long,
    val note: String = "",
    val dateIso: String, // YYYY-MM-DD (API 24+ safe, lexicographically sortable)
    val createdAt: Long = System.currentTimeMillis()
) {
    val transactionType: TransactionType
        get() = TransactionType.fromValue(type)
}

@Entity(tableName = "loan_persons")
data class LoanPersonEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val name: String,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "loan_entries",
    foreignKeys = [
        ForeignKey(
            entity = LoanPersonEntity::class,
            parentColumns = ["id"],
            childColumns = ["personId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index(value = ["personId"]),
        Index(value = ["dateIso"])
    ]
)
data class LoanEntryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val personId: Long,
    val entryType: String, // LENT, BORROWED, RECEIVED_REPAYMENT, PAID_REPAYMENT
    val amount: Double,
    val dateIso: String,
    val dueDateIso: String? = null,
    val note: String = "",
    val createdAt: Long = System.currentTimeMillis()
) {
    val loanEntryType: LoanEntryType
        get() = LoanEntryType.fromValue(entryType)
}

data class TransactionWithCategory(
    val transaction: TransactionEntity,
    val category: CategoryEntity?
)

data class CategoryBreakdownItem(
    val categoryId: Long,
    val categoryName: String,
    val iconKey: String,
    val colorHex: Long,
    val amount: Double,
    val percentage: Float,
    val count: Int
)

data class LoanPersonSummary(
    val person: LoanPersonEntity,
    val netBalance: Double, // >0: they owe you (You'll Get); <0: you owe them (You'll Give); ~0: Settled
    val lastEntryDateIso: String,
    val entryCount: Int,
    val nextDueDateIso: String?
) {
    val isSettled: Boolean get() = kotlin.math.abs(netBalance) < 0.005
    val isToGet: Boolean get() = netBalance >= 0.005
    val isToGive: Boolean get() = netBalance <= -0.005
}
