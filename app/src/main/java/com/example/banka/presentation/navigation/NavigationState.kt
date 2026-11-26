package com.example.banka.presentation.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.NavBackStack
import androidx.navigation3.runtime.NavEntry
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.rememberDecoratedNavEntries
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator

@Stable
class NavigationState(
    val startDestination: TopLevelDestination,
    currentDestination: MutableState<TopLevelDestination>,
    val backStacks: Map<TopLevelDestination, NavBackStack<NavKey>>
) {
    var currentDestination by currentDestination

    val currentStack: NavBackStack<NavKey>
        get() = backStacks.getValue(currentDestination)

    val isAtTopLevel: Boolean
        get() = currentStack.size == 1

    val visibleStacks: List<TopLevelDestination>
        get() = if (currentDestination == startDestination) {
            listOf(startDestination)
        } else {
            listOf(startDestination, currentDestination)
        }
}

@Composable
fun rememberNavigationState(
    startDestination: TopLevelDestination = TopLevelDestination.Home
): NavigationState {
    val currentDestination = rememberSaveable { mutableStateOf(startDestination) }
    val backStacks = TopLevelDestination.entries.associateWith { destination ->
        rememberNavBackStack(destination.route)
    }
    return remember { NavigationState(startDestination, currentDestination, backStacks) }
}

@Composable
fun NavigationState.toDecoratedEntries(
    entryProvider: (NavKey) -> NavEntry<NavKey>
): List<NavEntry<NavKey>> {
    val decoratedEntries = backStacks.mapValues { (_, stack) ->
        rememberDecoratedNavEntries(
            backStack = stack,
            entryDecorators = listOf(
                rememberSaveableStateHolderNavEntryDecorator(),
                rememberViewModelStoreNavEntryDecorator()
            ),
            entryProvider = entryProvider
        )
    }
    return visibleStacks.flatMap { decoratedEntries.getValue(it) }
}