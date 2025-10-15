package com.undip.siapschedule.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.undip.siapschedule.data.model.SubjectEntity
import com.undip.siapschedule.data.model.TaskEntity
import com.undip.siapschedule.data.model.UserEntity

@Database(
    entities = [
        UserEntity::class,
        SubjectEntity::class,
        TaskEntity::class
    ],
    version = 3, // ✅ INCREMENT VERSION karena schema berubah lagi
    exportSchema = false
)
@TypeConverters(Converters::class)
abstract class SiapDatabase : RoomDatabase() {
    abstract fun userDao(): UserDao
    abstract fun subjectDao(): SubjectDao
    abstract fun taskDao(): TaskDao
}

// Pastikan di tempat Anda menginisialisasi Room database (biasanya di AppModule/Hilt/DatabaseProvider), tambahkan .fallbackToDestructiveMigration() pada builder jika ingin reset otomatis saat migrasi schema.
