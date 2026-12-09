package com.altarnik88.calculator.data.local

import android.content.Context
import androidx.room.ColumnInfo
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Index
import androidx.room.Insert
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.withTransaction
import com.altarnik88.calculator.data.HistoryEntry
import com.altarnik88.calculator.data.HistoryRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

@Entity(
    tableName = "history",
    indices = [Index(value = ["createdAt"], name = "index_history_createdAt")],
)
data class HistoryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val expression: String,
    val result: String,
    @ColumnInfo(defaultValue = "''") val comment: String = "",
    val createdAt: Long,
)

@Dao
interface HistoryDao {
    @Query("SELECT * FROM history ORDER BY createdAt DESC, id DESC")
    fun observeAll(): Flow<List<HistoryEntity>>

    @Query("SELECT * FROM history ORDER BY createdAt DESC, id DESC")
    suspend fun list(): List<HistoryEntity>

    @Insert
    suspend fun insert(entity: HistoryEntity): Long

    @Query("UPDATE history SET comment = :comment WHERE id = :id")
    suspend fun updateComment(id: Long, comment: String): Int

    @Query("DELETE FROM history WHERE id = :id")
    suspend fun deleteById(id: Long): Int

    @Query("DELETE FROM history")
    suspend fun clear()

    @Query("SELECT COUNT(*) FROM history")
    suspend fun count(): Int

    @Query(
        """
        DELETE FROM history WHERE id IN (
            SELECT id FROM history
            ORDER BY createdAt ASC, id ASC
            LIMIT :limit
        )
        """,
    )
    suspend fun deleteOldest(limit: Int)
}

@Database(entities = [HistoryEntity::class], version = 1, exportSchema = true)
abstract class CalculatorDatabase : RoomDatabase() {
    abstract fun historyDao(): HistoryDao

    companion object {
        @Volatile
        private var instance: CalculatorDatabase? = null

        fun create(context: Context): CalculatorDatabase {
            return instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    CalculatorDatabase::class.java,
                    "calculator.db",
                ).build().also { instance = it }
            }
        }
    }
}

internal fun HistoryEntity.toEntry(): HistoryEntry = HistoryEntry(
    id = id,
    expression = expression,
    result = result,
    comment = comment,
    createdAt = createdAt,
)

class RoomHistoryRepository(
    private val dao: HistoryDao,
    private val db: CalculatorDatabase,
) : HistoryRepository {
    override fun observe(): Flow<List<HistoryEntry>> =
        dao.observeAll().map { rows -> rows.map { it.toEntry() } }

    override suspend fun list(): List<HistoryEntry> =
        dao.list().map { it.toEntry() }

    override suspend fun add(
        expression: String,
        result: String,
        comment: String,
        createdAt: Long,
    ): Long {
        if (expression.isBlank() || result.isBlank()) {
            throw IllegalArgumentException("expression and result must be non-blank")
        }
        val storedComment = comment.take(HistoryRepository.MAX_COMMENT)
        return db.withTransaction {
            val id = dao.insert(
                HistoryEntity(
                    expression = expression,
                    result = result,
                    comment = storedComment,
                    createdAt = createdAt,
                ),
            )
            val overflow = dao.count() - HistoryRepository.MAX_ENTRIES
            if (overflow > 0) {
                dao.deleteOldest(overflow)
            }
            id
        }
    }

    override suspend fun updateComment(id: Long, comment: String) {
        dao.updateComment(id, comment.take(HistoryRepository.MAX_COMMENT))
    }

    override suspend fun remove(id: Long) {
        dao.deleteById(id)
    }

    override suspend fun clear() {
        dao.clear()
    }
}
