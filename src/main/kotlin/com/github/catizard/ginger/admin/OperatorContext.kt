package com.github.catizard.ginger.admin

object OperatorContext {
    private val operatorHolder = ThreadLocal<String?>()

    fun set(v: String?) = operatorHolder.set(v)
    fun get(): String? = operatorHolder.get()
    fun clear() = operatorHolder.remove()
}