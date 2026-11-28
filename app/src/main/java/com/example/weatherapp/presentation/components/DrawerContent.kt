package com.example.weatherapp.presentation.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.shape.RoundedCornerShape
import com.example.weatherapp.presentation.navigation.Screen

@Composable
fun DrawerContent(
    onItemClick: (String) -> Unit
) {

    ModalDrawerSheet {

        Spacer(modifier = Modifier.height(24.dp))

        Text(
            text = "Погода+",
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.padding(horizontal = 20.dp, vertical = 18.dp)
        )

        HorizontalDivider()

        NavigationDrawerItem(
            icon = { Text("⌂", style = MaterialTheme.typography.titleLarge) },
            label = {
                Text("Главная")
            },

            selected = false,

            onClick = {
                onItemClick(Screen.Home.route)
            },
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
        )

        NavigationDrawerItem(
            icon = { Text("⌕", style = MaterialTheme.typography.titleLarge) },
            label = {
                Text("Поиск")
            },

            selected = false,

            onClick = {
                onItemClick(Screen.Search.route)
            },
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
        )

        NavigationDrawerItem(
            icon = { Text("★", style = MaterialTheme.typography.titleLarge) },
            label = {
                Text("Избранное")
            },

            selected = false,

            onClick = {
                onItemClick(Screen.Favorites.route)
            },
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
        )

        NavigationDrawerItem(
            icon = { Text("⚙", style = MaterialTheme.typography.titleLarge) },
            label = { Text("Настройки") },
            selected = false,
            onClick = { onItemClick(Screen.Settings.route) },
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
        )
    }
}