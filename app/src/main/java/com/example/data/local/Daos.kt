package com.example.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface CategoryDao {
    @Query("SELECT * FROM categories ORDER BY sortOrder ASC, id ASC")
    fun observeAllCategories(): Flow<List<CategoryEntity>>

    @Query("SELECT * FROM categories WHERE type = :type ORDER BY sortOrder ASC, id ASC")
    fun observeCategoriesByType(type: String): Flow<List<CategoryEntity>>

    @Query("SELECT * FROM categories ORDER BY sortOrder ASC, id ASC")
    suspend fun getAllCategoriesOnce(): List<CategoryEntity>

    @Query("SELECT COUNT(*) FROM categories")
    suspend fun countCategories(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCategory(category: CategoryEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCategories(categories: List<CategoryEntity>)

    @Update
    suspend fun updateCategory(category: CategoryEntity)

    @Delete
    suspend fun deleteCategory(category: CategoryEntity)

    @Query("DELETE FROM categories")
    suspend fun clearAll()
}

@Dao
interface TransactionDao {
    @Query("SELECT * FROM transactions ORDER BY dateIso DESC, createdAt DESC")
    fun observeAllTransactions(): Flow<List<TransactionEntity>>

    @Query("SELECT * FROM transactions WHERE dateIso >= :startIso AND dateIso <= :endIso ORDER BY dateIso DESC, createdAt DESC")
    fun observeTransactionsInRange(startIso: String, endIso: String): Flow<List<TransactionEntity>>

    @Query("SELECT * FROM transactions ORDER BY dateIso DESC, createdAt DESC")
    suspend fun getAllTransactionsOnce(): List<TransactionEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTransaction(transaction: TransactionEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTransactions(transactions: List<TransactionEntity>)

    @Update
    suspend fun updateTransaction(transaction: TransactionEntity)

    @Delete
    suspend fun deleteTransaction(transaction: TransactionEntity)

    @Query("DELETE FROM transactions WHERE id = :id")
    suspend fun deleteTransactionById(id: Long)

    @Query("DELETE FROM transactions")
    suspend fun clearAll()
}

@Dao
interface LoanDao {
    @Query("SELECT * FROM loan_persons ORDER BY updatedAt DESC, name ASC")
    fun observeAllPersons(): Flow<List<LoanPersonEntity>>

    @Query("SELECT * FROM loan_persons WHERE id = :personId LIMIT 1")
    fun observePersonById(personId: Long): Flow<LoanPersonEntity?>

    @Query("SELECT * FROM loan_persons WHERE LOWER(TRIM(name)) = LOWER(TRIM(:name)) LIMIT 1")
    suspend fun findPersonByName(name: String): LoanPersonEntity?

    @Query("SELECT * FROM loan_persons ORDER BY updatedAt DESC, name ASC")
    suspend fun getAllPersonsOnce(): List<LoanPersonEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPerson(person: LoanPersonEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPersons(persons: List<LoanPersonEntity>)

    @Update
    suspend fun updatePerson(person: LoanPersonEntity)

    @Delete
    suspend fun deletePerson(person: LoanPersonEntity)

    @Query("UPDATE loan_persons SET updatedAt = :updatedAt WHERE id = :personId")
    suspend fun touchPerson(personId: Long, updatedAt: Long)

    @Query("SELECT * FROM loan_entries ORDER BY dateIso DESC, createdAt DESC")
    fun observeAllEntries(): Flow<List<LoanEntryEntity>>

    @Query("SELECT * FROM loan_entries WHERE personId = :personId ORDER BY dateIso DESC, createdAt DESC")
    fun observeEntriesForPerson(personId: Long): Flow<List<LoanEntryEntity>>

    @Query("SELECT * FROM loan_entries ORDER BY dateIso ASC, createdAt ASC")
    suspend fun getAllEntriesOnce(): List<LoanEntryEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertEntry(entry: LoanEntryEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertEntries(entries: List<LoanEntryEntity>)

    @Delete
    suspend fun deleteEntry(entry: LoanEntryEntity)

    @Query("DELETE FROM loan_entries")
    suspend fun clearAllEntries()

    @Query("DELETE FROM loan_persons")
    suspend fun clearAllPersons()
}
