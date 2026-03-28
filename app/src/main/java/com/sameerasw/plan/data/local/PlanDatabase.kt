package com.sameerasw.plan.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.util.UUID

@Database(entities = [TaskEntity::class, TaskListEntity::class], version = 1, exportSchema = false)
@TypeConverters(com.sameerasw.plan.data.local.TypeConverters::class)
abstract class PlanDatabase : RoomDatabase() {

    abstract fun taskDao(): TaskDao
    abstract fun taskListDao(): TaskListDao

    companion object {
        @Volatile
        private var INSTANCE: PlanDatabase? = null

        fun getDatabase(context: Context): PlanDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    PlanDatabase::class.java,
                    "plan_database"
                )
                // Initialize default list if database is created for the first time
                .addCallback(object : Callback() {
                    override fun onCreate(db: androidx.sqlite.db.SupportSQLiteDatabase) {
                        super.onCreate(db)
                        INSTANCE?.let { database ->
                            CoroutineScope(Dispatchers.IO).launch {
                                val defaultListId = UUID.randomUUID().toString()
                                val defaultList = TaskListEntity(
                                    id = defaultListId,
                                    title = "Personal",
                                    iconResName = "rounded_account_circle_24",
                                    colorHex = "#FF5252" // Material Red 400 as a default example
                                )
                                database.taskListDao().insertList(defaultList)
                            }
                        }
                    }
                })
                .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
