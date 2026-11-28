
package com.example.b2_btvn_t4

abstract class LibraryItem(
    val id: Int,
    val title: String
) {
    abstract fun getInfo(): String
}

open class Book(
    id: Int,
    title: String,
    val author: String,
    val description: String,
    borrowedBy: String? = null
) : LibraryItem(id, title) {

    var borrowedBy: String? = borrowedBy
        private set

    val isAvailable: Boolean
        get() = borrowedBy == null

    open fun canBorrow(): Boolean = isAvailable

    fun borrow(studentName: String): Boolean {
        if (!canBorrow()) return false
        borrowedBy = studentName
        return true
    }

    fun returnBook(): Boolean {
        if (borrowedBy == null) return false
        borrowedBy = null
        return true
    }

    override fun getInfo(): String {
        return "$title - Tác giả: $author"
    }
}

class ReferenceBook(
    id: Int,
    title: String,
    author: String,
    description: String
) : Book(id, title, author, description) {

    override fun canBorrow(): Boolean = false

    override fun getInfo(): String {
        return "$title - Sách tham khảo - $author"
    }
}

data class Student(
    val id: Int,
    val name: String
)
