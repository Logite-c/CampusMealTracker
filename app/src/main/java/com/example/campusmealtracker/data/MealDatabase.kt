package com.example.campusmealtracker.data

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Delete
import androidx.room.Embedded
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.Insert
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Relation
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.Transaction
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "meal_records")
data class MealRecordEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val date: String,
    val time: String,
    val mealType: String,
    val photoUri: String? = null,
    val memo: String = ""
)

@Entity(
    tableName = "meal_items",
    foreignKeys = [
        ForeignKey(
            entity = MealRecordEntity::class,
            parentColumns = ["id"],
            childColumns = ["mealId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("mealId")]
)
data class MealItemEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val mealId: Long,
    val foodName: String,
    val grams: Double,
    val kcal: Double,
    val carbs: Double,
    val protein: Double,
    val fat: Double
)

data class MealWithItems(
    @Embedded val meal: MealRecordEntity,
    @Relation(
        parentColumn = "id",
        entityColumn = "mealId"
    )
    val items: List<MealItemEntity>
)

@Dao
interface MealDao {
    @Transaction
    @Query("SELECT * FROM meal_records ORDER BY date DESC, time DESC, id DESC")
    fun getAllMealsWithItems(): Flow<List<MealWithItems>>

    @Insert
    suspend fun insertMeal(meal: MealRecordEntity): Long

    @Insert
    suspend fun insertItems(items: List<MealItemEntity>)

    @Transaction
    suspend fun insertMealWithItems(meal: MealRecordEntity, items: List<MealItemEntity>): Long {
        val mealId = insertMeal(meal)
        val childItems = items.map { it.copy(mealId = mealId) }
        insertItems(childItems)
        return mealId
    }

    @Delete
    suspend fun deleteMeal(meal: MealRecordEntity)

    @Query("DELETE FROM meal_records")
    suspend fun deleteAll()
}

@Database(
    entities = [MealRecordEntity::class, MealItemEntity::class],
    version = 1,
    exportSchema = false
)
abstract class MealDatabase : RoomDatabase() {
    abstract fun mealDao(): MealDao

    companion object {
        @Volatile
        private var Instance: MealDatabase? = null

        fun getDatabase(context: Context): MealDatabase {
            return Instance ?: synchronized(this) {
                Room.databaseBuilder(
                    context.applicationContext,
                    MealDatabase::class.java,
                    "campus_meal_database"
                ).build().also { Instance = it }
            }
        }
    }
}
