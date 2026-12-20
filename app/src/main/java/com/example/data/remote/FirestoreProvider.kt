package com.example.data.remote

import com.example.data.local.CategoryEntity
import com.example.data.model.TransactionType
import com.google.firebase.Firebase
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreSettings
import com.google.firebase.firestore.firestore
import com.google.firebase.firestore.firestoreSettings
import com.google.firebase.firestore.persistentCacheSettings

object FirestoreProvider {
    @Volatile
    private var configured = false

    fun getInstance(): FirebaseFirestore {
        val db = Firebase.firestore
        if (!configured) {
            synchronized(this) {
                if (!configured) {
                    runCatching {
                        val settings = firestoreSettings {
                            setLocalCacheSettings(
                                persistentCacheSettings {
                                    setSizeBytes(FirebaseFirestoreSettings.CACHE_SIZE_UNLIMITED)
                                }
                            )
                        }
                        db.firestoreSettings = settings
                    }
                    configured = true
                }
            }
        }
        return db
    }

    /**
     * Deterministic IDs 1..16 ensure first-time category seeding is 100% idempotent
     * even across offline sessions or multiple devices.
     */
    val defaultCategoriesWithIds: List<CategoryEntity> = listOf(
        // Expense categories (11)
        CategoryEntity(id = 1L, name = "Food", type = TransactionType.EXPENSE.value, iconKey = "restaurant", colorHex = 0xFFF97316, sortOrder = 0, isDefault = true),
        CategoryEntity(id = 2L, name = "Transport", type = TransactionType.EXPENSE.value, iconKey = "directions_car", colorHex = 0xFF38BDF8, sortOrder = 1, isDefault = true),
        CategoryEntity(id = 3L, name = "Rent", type = TransactionType.EXPENSE.value, iconKey = "home", colorHex = 0xFF8B5CF6, sortOrder = 2, isDefault = true),
        CategoryEntity(id = 4L, name = "Bills", type = TransactionType.EXPENSE.value, iconKey = "bolt", colorHex = 0xFFEAB308, sortOrder = 3, isDefault = true),
        CategoryEntity(id = 5L, name = "Shopping", type = TransactionType.EXPENSE.value, iconKey = "shopping_bag", colorHex = 0xFFEC4899, sortOrder = 4, isDefault = true),
        CategoryEntity(id = 6L, name = "Health", type = TransactionType.EXPENSE.value, iconKey = "medical_services", colorHex = 0xFFF43F5E, sortOrder = 5, isDefault = true),
        CategoryEntity(id = 7L, name = "Mobile & Net", type = TransactionType.EXPENSE.value, iconKey = "wifi", colorHex = 0xFF06B6D4, sortOrder = 6, isDefault = true),
        CategoryEntity(id = 8L, name = "Family", type = TransactionType.EXPENSE.value, iconKey = "diversity_3", colorHex = 0xFF14B8A6, sortOrder = 7, isDefault = true),
        CategoryEntity(id = 9L, name = "Fun", type = TransactionType.EXPENSE.value, iconKey = "sports_esports", colorHex = 0xFFA855F7, sortOrder = 8, isDefault = true),
        CategoryEntity(id = 10L, name = "Education", type = TransactionType.EXPENSE.value, iconKey = "school", colorHex = 0xFF6366F1, sortOrder = 9, isDefault = true),
        CategoryEntity(id = 11L, name = "Other", type = TransactionType.EXPENSE.value, iconKey = "category", colorHex = 0xFF64748B, sortOrder = 10, isDefault = true),

        // Income categories (5)
        CategoryEntity(id = 12L, name = "Salary", type = TransactionType.INCOME.value, iconKey = "work", colorHex = 0xFF10B981, sortOrder = 0, isDefault = true),
        CategoryEntity(id = 13L, name = "Business", type = TransactionType.INCOME.value, iconKey = "storefront", colorHex = 0xFF14B8A6, sortOrder = 1, isDefault = true),
        CategoryEntity(id = 14L, name = "Freelance", type = TransactionType.INCOME.value, iconKey = "laptop_mac", colorHex = 0xFF0EA5E9, sortOrder = 2, isDefault = true),
        CategoryEntity(id = 15L, name = "Gift", type = TransactionType.INCOME.value, iconKey = "card_giftcard", colorHex = 0xFFEC4899, sortOrder = 3, isDefault = true),
        CategoryEntity(id = 16L, name = "Other", type = TransactionType.INCOME.value, iconKey = "payments", colorHex = 0xFF64748B, sortOrder = 4, isDefault = true)
    )

    fun seedDefaultCategoriesForUser(
        uid: String,
        db: FirebaseFirestore = getInstance(),
        timestamp: Long = System.currentTimeMillis(),
        deviceId: String? = null
    ) {
        if (uid.isBlank()) return
        val batch = db.batch()
        val userDoc = db.collection("users").document(uid)
        val categoriesRef = userDoc.collection("categories")
        defaultCategoriesWithIds.forEach { cat ->
            batch.set(
                categoriesRef.document(cat.id.toString()),
                mapOf(
                    "id" to cat.id,
                    "name" to cat.name,
                    "type" to cat.type,
                    "iconKey" to cat.iconKey,
                    "colorHex" to cat.colorHex,
                    "sortOrder" to cat.sortOrder,
                    "isDefault" to cat.isDefault,
                    "updatedAt" to timestamp,
                    "isDeleted" to false
                )
            )
        }
        if (!deviceId.isNullOrBlank()) {
            batch.set(
                userDoc.collection("meta").document("sync"),
                mapOf(
                    "lastModified" to timestamp,
                    "lastDeviceId" to deviceId
                )
            )
        }
        batch.commit()
    }
}
