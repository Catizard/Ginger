package com.github.catizard.ginger.util

enum class OrderDirection(
    val direction: String
) {
    ASC("ASC"),
    DESC("DESC");

    companion object {
        fun valueOf(rhs: String?): OrderDirection? {
            if (rhs == null) {
                return null
            }
            return entries.find { it.direction == rhs }
        }
    }
}