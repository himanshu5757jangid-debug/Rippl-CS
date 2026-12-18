package com.lagradost.cloudstream3.rippl

import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.lifecycle.LiveData
import androidx.lifecycle.Observer

@Composable
fun <T> LiveData<T>.observeAsRipplState(initial: T): State<T> {
    val state = remember(this) { mutableStateOf(value ?: initial) }
    DisposableEffect(this) {
        val observer = Observer<T> { newValue ->
            if (newValue != null) {
                state.value = newValue
            }
        }
        observeForever(observer)
        onDispose { removeObserver(observer) }
    }
    return state
}

@Composable
fun <T> LiveData<T>.observeAsRipplStateNullable(): State<T?> {
    val state = remember(this) { mutableStateOf(value) }
    DisposableEffect(this) {
        val observer = Observer<T> { newValue ->
            state.value = newValue
        }
        observeForever(observer)
        onDispose { removeObserver(observer) }
    }
    return state
}
