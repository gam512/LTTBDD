
package com.example.b2_btvn_t4

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

class LibraryManager {

    private val _books = mutableStateListOf<Book>(
        Book(1, "Sách 01", "Tác giả A", "Sách học tập"),
        Book(2, "Sách 02", "Tác giả B", "Sách kiến thức"),
        ReferenceBook(
            3,
            "Sách tham khảo",
            "Tác giả C",
            "Chỉ đọc tại thư viện"
        )
    )

    private val _students = mutableStateListOf(
        Student(1, "Nguyen Van A"),
        Student(2, "Tran Thi B"),
        Student(3, "Le Van C")
    )

    val books: List<Book>
        get() = _books.toList()

    val students: List<Student>
        get() = _students.toList()

    var selectedStudent by mutableStateOf(_students.first())
        private set

    fun selectStudent(student: Student) {
        if (_students.any { it.id == student.id }) {
            selectedStudent = student
        }
    }

    fun addStudent(name: String): Boolean {
        val cleanName = name.trim()

        if (cleanName.isEmpty()) return false

        if (_students.any {
                it.name.equals(cleanName, ignoreCase = true)
            }) return false

        val id = (_students.maxOfOrNull { it.id } ?: 0) + 1
        _students.add(Student(id, cleanName))
        return true
    }

    fun addBook(title: String, author: String): Boolean {
        val cleanTitle = title.trim()
        val cleanAuthor = author.trim()

        if (cleanTitle.isEmpty() || cleanAuthor.isEmpty()) {
            return false
        }

        val id = (_books.maxOfOrNull { it.id } ?: 0) + 1

        _books.add(
            Book(
                id,
                cleanTitle,
                cleanAuthor,
                "Sách mới thêm"
            )
        )

        return true
    }

    fun borrowBook(bookId: Int): Boolean {
        val index = _books.indexOfFirst { it.id == bookId }
        if (index < 0) return false

        val book = _books[index]
        if (!book.borrow(selectedStudent.name)) return false

        _books[index] = book
        return true
    }

    fun returnBook(bookId: Int): Boolean {
        val index = _books.indexOfFirst { it.id == bookId }
        if (index < 0) return false

        val book = _books[index]
        if (!book.returnBook()) return false

        _books[index] = book
        return true
    }

    fun getBookInfo(bookId: Int): String {
        val item: LibraryItem =
            _books.find { it.id == bookId }
                ?: return "Không tìm thấy sách"

        return item.getInfo()
    }
}
