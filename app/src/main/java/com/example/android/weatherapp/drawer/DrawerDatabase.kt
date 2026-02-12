package com.example.android.weatherapp.drawer

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(entities = [DrawerItem::class], version = 1, exportSchema = false)
abstract class DrawerDatabase : RoomDatabase() {
    abstract fun drawerItemDao(): DrawerDao

    companion object {
        @Volatile
        private var INSTANCE: DrawerDatabase? = null

        fun getDatabase(context: Context): DrawerDatabase {
            return INSTANCE ?: synchronized(this) {
                Room.databaseBuilder(
                    context,
                    DrawerDatabase::class.java,
                    "item_database"
                )
                    .build()
                    .also {
                        INSTANCE = it
                    }
            }
        }
    }


}