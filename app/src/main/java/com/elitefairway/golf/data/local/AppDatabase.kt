package com.elitefairway.golf.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import androidx.sqlite.db.SupportSQLiteDatabase
import com.elitefairway.golf.data.local.converter.Converters
import com.elitefairway.golf.data.local.dao.BookingDao
import com.elitefairway.golf.data.local.dao.GolfCourseDao
import com.elitefairway.golf.data.local.dao.UserDao
import com.elitefairway.golf.data.local.entity.Booking
import com.elitefairway.golf.data.local.entity.GolfCourse
import com.elitefairway.golf.data.local.entity.User
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Database(
    entities = [User::class, GolfCourse::class, Booking::class],
    version = 3,
    exportSchema = false
)
@TypeConverters(Converters::class)
abstract class AppDatabase : RoomDatabase() {

    abstract fun userDao(): UserDao
    abstract fun courseDao(): GolfCourseDao
    abstract fun bookingDao(): BookingDao

    companion object {
        private const val DB_NAME = "golf_range_booking.db"

        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context, scope: CoroutineScope): AppDatabase =
            INSTANCE ?: synchronized(this) {
                INSTANCE ?: build(context.applicationContext, scope).also { INSTANCE = it }
            }

        private fun build(context: Context, scope: CoroutineScope): AppDatabase =
            Room.databaseBuilder(context, AppDatabase::class.java, DB_NAME)
                .addCallback(SeedCallback(scope))
                .fallbackToDestructiveMigration()
                .build()


        private class SeedCallback(private val scope: CoroutineScope) : Callback() {
            // Seed on every open, guarded by a count check so it is idempotent.
            // This self-heals an empty database — including one that was wiped by a
            // destructive migration (which triggers onDestructiveMigration, not onCreate) —
            // without requiring the app data to be cleared.
            override fun onOpen(db: SupportSQLiteDatabase) {
                super.onOpen(db)
                val database = INSTANCE ?: return
                scope.launch(Dispatchers.IO) {
                    if (database.courseDao().count() == 0) {
                        database.courseDao().insertAll(SeedData.courses())
                    }
                }
            }
        }
    }
}
