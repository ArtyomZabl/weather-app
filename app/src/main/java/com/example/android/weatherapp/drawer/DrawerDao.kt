package com.example.android.weatherapp.drawer

import android.content.ClipData
import androidx.lifecycle.LiveData
import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface DrawerDao {
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insert(item: DrawerItem)

    @Update
    suspend fun update(item: DrawerItem)

    @Delete
    suspend fun delete(item: DrawerItem)

    @Query("SELECT * from items WHERE id = :id")
    fun getItemById(id: Int): Flow<DrawerItem>

    @Query("SELECT * from items ORDER BY id ASC")
    fun getAllItems(): Flow<List<DrawerItem>>
}