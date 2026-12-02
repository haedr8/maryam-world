package com.maryamworld.app.data

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Delete
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

/** Gender decides how Maryam speaks to the child (أنتِ / أنتَ). */
enum class Gender { GIRL, BOY }

/** Age groups from the project plan. The parent can change it at any time. */
enum class AgeGroup(val label: String) {
    A2_3("2–3 سنوات"), A4_5("4–5 سنوات"), A6_8("6–8 سنوات"), A9_10("9–10 سنوات")
}

@Entity(tableName = "children")
data class Child(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val gender: String = Gender.GIRL.name,
    val ageGroup: String = AgeGroup.A4_5.name,
    val stars: Int = 0,
    val createdAt: Long = System.currentTimeMillis(),
) {
    val isGirl: Boolean get() = gender == Gender.GIRL.name
    val age: AgeGroup get() = runCatching { AgeGroup.valueOf(ageGroup) }.getOrDefault(AgeGroup.A4_5)
}

/** One row per learned item / skill per child (e.g. "animal:Lion", "arLetter:ب"). */
@Entity(tableName = "progress", primaryKeys = ["childId", "skill"])
data class Progress(
    val childId: Long,
    val skill: String,
    val seen: Int = 0,
    val correct: Int = 0,
    val wrong: Int = 0,
    val updatedAt: Long = System.currentTimeMillis(),
)

@Dao
interface ChildDao {
    @Query("SELECT * FROM children ORDER BY createdAt")
    fun observeAll(): Flow<List<Child>>

    @Query("SELECT COUNT(*) FROM children")
    suspend fun count(): Int

    @Insert
    suspend fun insert(child: Child): Long

    @Update
    suspend fun update(child: Child)

    @Delete
    suspend fun delete(child: Child)

    @Query("UPDATE children SET stars = stars + :n WHERE id = :id")
    suspend fun addStars(id: Long, n: Int)
}

@Dao
interface ProgressDao {
    @Query("SELECT * FROM progress WHERE childId = :childId")
    fun observeFor(childId: Long): Flow<List<Progress>>

    @Query("DELETE FROM progress WHERE childId = :childId")
    suspend fun clearFor(childId: Long)
}

@Database(entities = [Child::class, Progress::class], version = 1, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {
    abstract fun children(): ChildDao
    abstract fun progress(): ProgressDao

    companion object {
        const val NAME = "maryam.db"
        @Volatile private var instance: AppDatabase? = null
        fun get(context: Context): AppDatabase = instance ?: synchronized(this) {
            instance ?: Room.databaseBuilder(context.applicationContext, AppDatabase::class.java, NAME)
                .build().also { instance = it }
        }
    }
}
