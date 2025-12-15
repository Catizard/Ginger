package com.github.catizard.ginger.util

import kotlin.collections.mutableListOf

fun <T> List<T>.shunt(p: Function1<T, Boolean>): Pair<List<T>, List<T>> {
    val ret = Pair(mutableListOf<T>(), mutableListOf<T>())
    this.forEach {
        if (p(it)) {
            ret.first += it
        } else {
            ret.second += it
        }
    }
    return ret
}