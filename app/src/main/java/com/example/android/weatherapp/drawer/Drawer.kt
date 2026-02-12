package com.example.android.weatherapp.drawer

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.Button
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.Text
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch

@Composable
fun Drawer(
    itemList: List<DrawerItem>,
    content: @Composable (openDrawer: () -> Unit) -> Unit
) {
    val drawerState = rememberDrawerState(DrawerValue.Closed)
    val coroutineScope = rememberCoroutineScope()

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            ModalDrawerSheet {
                Text("Drawer Title", modifier = Modifier.padding(16.dp))
                HorizontalDivider()
                itemList.forEach { item ->
                    NavigationDrawerItem(
                        label = { Text(text = item.text) },
                        selected = false,
                        onClick = { /*TODO*/ }
                    )
                }
                HorizontalDivider()
                Button(onClick = {

                }) {
                    Row() {
                        Icon(imageVector = Icons.Default.Add, contentDescription = "Add city")
                        Text(text = "Add city")
                    }

                }
            }
        }
    ) {
        content {
            coroutineScope.launch { drawerState.open() }
        }
    }
}