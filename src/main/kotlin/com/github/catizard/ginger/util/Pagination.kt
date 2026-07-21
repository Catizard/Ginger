package com.github.catizard.ginger.util

@Retention(AnnotationRetention.RUNTIME)
@Target(AnnotationTarget.FUNCTION)
annotation class MustBePaged

interface HasPage {
    fun getPageRequest(): PageRequest?
}

class PageRequest(
    var page: Int,
    var pageSize: Int,
)

class PageResponse<T> {
    val page: Int
    val pageSize: Int
    val pageCount: Int
    val data: T?
    val total: Int

    constructor(vo: HasPage?, count: Int = 0, data: T? = null) : this(vo?.getPageRequest(), count, data)

    constructor(req: PageRequest?, count: Int = 0, data: T? = null) {
        this.page = req?.page ?: 0
        this.pageSize = req?.pageSize ?: 0
        this.pageCount = if (this.pageSize > 0 && count > 0) {
            (count + this.pageSize - 1) / this.pageSize
        } else {
            0
        }
        this.data = data
        this.total = count
    }
}