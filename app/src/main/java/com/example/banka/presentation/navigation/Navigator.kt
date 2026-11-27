package com.example.banka.presentation.navigation

import androidx.navigation3.runtime.NavKey

class Navigator(private val state: NavigationState) {

    fun navigate(route: NavKey) {
        val destination = TopLevelDestination.entries.firstOrNull { it.route == route }
        if (destination != null) {
            selectTab(destination)
        } else {
            state.currentStack.add(route)
        }
    }
    fun selectTab(destination: TopLevelDestination) {
        if (state.currentDestination == destination) {
            popToRoot()
        } else {
            state.currentDestination = destination
        }
    }

    fun goBack() {
        when {
            state.currentStack.size > 1 -> state.currentStack.removeLastOrNull()
            state.currentDestination != state.startDestination -> {
                state.currentDestination = state.startDestination
            }
        }
    }

    private fun popToRoot() {
        while (state.currentStack.size > 1) {
            state.currentStack.removeLastOrNull()
        }
    }
}

