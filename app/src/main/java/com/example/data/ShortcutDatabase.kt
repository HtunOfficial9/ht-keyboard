package com.example.data

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Delete
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch

@Entity(tableName = "text_shortcuts")
data class TextShortcut(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val trigger: String,
    val expansion: String,
)

@Entity(tableName = "voice_transcripts")
data class VoiceTranscript(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val languageLabel: String,
    val text: String,
    val translation: String = "",
    val durationSec: Int = 0,
    val createdAtMs: Long = System.currentTimeMillis(),
)

@Dao
interface TextShortcutDao {
    @Query("SELECT * FROM text_shortcuts ORDER BY trigger ASC")
    fun observeAll(): Flow<List<TextShortcut>>

    @Query("SELECT * FROM text_shortcuts")
    suspend fun getAllNow(): List<TextShortcut>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(shortcut: TextShortcut)

    @Delete
    suspend fun delete(shortcut: TextShortcut)
}

@Dao
interface VoiceTranscriptDao {
    @Query("SELECT * FROM voice_transcripts ORDER BY createdAtMs DESC LIMIT 30")
    fun observeRecent(): Flow<List<VoiceTranscript>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(item: VoiceTranscript)

    @Delete
    suspend fun delete(item: VoiceTranscript)
}

@Database(
    entities = [TextShortcut::class, VoiceTranscript::class],
    version = 2,
    exportSchema = false,
)
abstract class HTKeyboardDatabase : RoomDatabase() {
    abstract fun textShortcutDao(): TextShortcutDao
    abstract fun voiceTranscriptDao(): VoiceTranscriptDao

    companion object {
        @Volatile
        private var INSTANCE: HTKeyboardDatabase? = null

        fun getInstance(context: Context): HTKeyboardDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    HTKeyboardDatabase::class.java,
                    "ht_keyboard_local.db",
                )
                    .fallbackToDestructiveMigration(dropAllTables = true)
                    .addCallback(object : Callback() {
                        override fun onCreate(db: SupportSQLiteDatabase) {
                            super.onCreate(db)
                            CoroutineScope(Dispatchers.IO).launch {
                                val dao = getInstance(context).textShortcutDao()
                                dao.insert(TextShortcut(trigger = "mgl", expansion = "မင်္ဂလာပါ"))
                                dao.insert(TextShortcut(trigger = "ty", expansion = "ကျေးဇူးတင်ပါတယ်"))
                                dao.insert(TextShortcut(trigger = "brb", expansion = "ခဏနေ ပြန်လာပါမယ်"))
                            }
                        }
                    })
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
