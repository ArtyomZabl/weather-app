package com.example.android.weatherapp.drawer

import kotlinx.coroutines.flow.Flow


class DrawerItemRepository(private val drawerItemDao: DrawerDao) {
    fun getAllItems(): Flow<List<DrawerItem>> = drawerItemDao.getAllItems()

    fun getItemById(id: Int): Flow<DrawerItem> = drawerItemDao.getItemById(id)

    suspend fun insertItem(item: DrawerItem) = drawerItemDao.insert(item)

    suspend fun deleteItem(item: DrawerItem) = drawerItemDao.delete(item)

    suspend fun updateItem(item: DrawerItem) = drawerItemDao.update(item)

}