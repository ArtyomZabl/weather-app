package com.example.android.weatherapp.drawer

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "items")
data class DrawerItem(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,

    @ColumnInfo(name = "city_name")
    val text: String,

    @ColumnInfo(name = "route")
    val route: String
)