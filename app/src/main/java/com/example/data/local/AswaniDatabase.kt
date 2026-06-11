package com.example.data.local

import android.content.Context
import androidx.room.*
import kotlinx.coroutines.flow.Flow

// --- Room Entities ---

@Entity(tableName = "favorite_offers")
data class FavoriteOfferEntity(
    @PrimaryKey val id: String,
    val title: String,
    val store: String,
    val category: String,
    val originalPrice: Double,
    val discountedPrice: Double,
    val discountPercentage: Int,
    val validUntil: String,
    val imageUrl: String,
    val savedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "shopping_list_products")
data class ShoppingListProductEntity(
    @PrimaryKey val name: String,
    val store: String,
    val price: Double,
    val quantity: Int = 1,
    val addedAt: Long = System.currentTimeMillis(),
    val isCompleted: Boolean = false
)

// --- Room DAOs ---

@Dao
interface FavoriteOfferDao {
    @Query("SELECT * FROM favorite_offers ORDER BY savedAt DESC")
    fun getAllFavorites(): Flow<List<FavoriteOfferEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFavorite(offer: FavoriteOfferEntity)

    @Delete
    suspend fun deleteFavorite(offer: FavoriteOfferEntity)

    @Query("DELETE FROM favorite_offers WHERE id = :offerId")
    suspend fun deleteFavoriteById(offerId: String)

    @Query("SELECT EXISTS(SELECT * FROM favorite_offers WHERE id = :offerId)")
    fun isFavorite(offerId: String): Flow<Boolean>
}

@Dao
interface ShoppingListProductDao {
    @Query("SELECT * FROM shopping_list_products ORDER BY addedAt DESC")
    fun getShoppingList(): Flow<List<ShoppingListProductEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProduct(product: ShoppingListProductEntity)

    @Delete
    suspend fun deleteProduct(product: ShoppingListProductEntity)

    @Query("DELETE FROM shopping_list_products")
    suspend fun clearAll()

    @Query("UPDATE shopping_list_products SET isCompleted = :checked WHERE name = :name")
    suspend fun toggleChecked(name: String, checked: Boolean)
}

// --- App Database ---

@Database(
    entities = [FavoriteOfferEntity::class, ShoppingListProductEntity::class],
    version = 1,
    exportSchema = false
)
abstract class AswaniDatabase : RoomDatabase() {
    abstract fun favoriteOfferDao(): FavoriteOfferDao
    abstract fun shoppingListProductDao(): ShoppingListProductDao

    companion object {
        @Volatile
        private var INSTANCE: AswaniDatabase? = null

        fun getDatabase(context: Context): AswaniDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AswaniDatabase::class.java,
                    "aswani_database"
                )
                    .fallbackToDestructiveMigration()
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
