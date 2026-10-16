package com.github.catizard.ginger.admin

object OperatorContext {
    private val operatorHolder = ThreadLocal<String?>()

    const val DEFAULT_SYSTEM_OPERATOR = "System"

    fun set(v: String?) = operatorHolder.set(v)
    fun get(): String? = operatorHolder.get()
    fun clear() = operatorHolder.remove()

    fun safeGet(): String {
        return get() ?: DEFAULT_SYSTEM_OPERATOR
    }
}