
package com.example.b2_btvn_t4

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val Blue = Color(0xFF2855A7)
private val Red = Color(0xFF9D2947)
private val GrayBox = Color(0xFFD9D9D9)
private val Dark = Color(0xFF171717)

@Composable
fun LibraryApp(manager: LibraryManager) {
    var tab by remember { mutableIntStateOf(0) }
    var showStudents by remember { mutableStateOf(false) }
    var showAddBook by remember { mutableStateOf(false) }
    var selectedBookId by remember { mutableStateOf<Int?>(null) }
    var message by remember { mutableStateOf("") }

    val checkedBooks = remember {
        mutableStateListOf(1, 2)
    }

    Scaffold(
        containerColor = Color.White,
        bottomBar = {
            LibraryBottomBar(
                selectedTab = tab,
                onSelect = {
                    tab = it
                    message = ""
                }
            )
        }
    ) { innerPadding ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(Color.White)
        ) {
            Text(
                text = "Hệ thống\nQuản lý Thư viện",
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 29.dp),
                textAlign = TextAlign.Center,
                fontSize = 23.sp,
                lineHeight = 26.sp,
                fontWeight = FontWeight.Bold,
                color = Color.Black
            )

            Spacer(Modifier.height(60.dp))

            when (tab) {
                0 -> ManagementScreen(
                    manager = manager,
                    checkedBooks = checkedBooks,
                    onChangeStudent = { showStudents = true },
                    onAddBook = { showAddBook = true },
                    onBookClick = { selectedBookId = it }
                )

                1 -> BookListScreen(
                    manager = manager,
                    onBookClick = { selectedBookId = it },
                    onBorrow = { id ->
                        message = if (manager.borrowBook(id))
                            "Mượn sách thành công"
                        else
                            "Không thể mượn sách này"
                    },
                    onReturn = { id ->
                        message = if (manager.returnBook(id))
                            "Trả sách thành công"
                        else
                            "Sách chưa được mượn"
                    }
                )

                2 -> StudentScreen(
                    manager = manager,
                    onSelect = { manager.selectStudent(it) },
                    onAdd = { manager.addStudent(it) }
                )
            }

            if (message.isNotEmpty()) {
                Text(
                    message,
                    modifier = Modifier.padding(
                        horizontal = 23.dp,
                        vertical = 12.dp
                    ),
                    color = Blue,
                    fontSize = 13.sp
                )
            }
        }
    }

    if (showStudents) {
        AlertDialog(
            onDismissRequest = { showStudents = false },
            title = { Text("Chọn sinh viên") },
            text = {
                Column {
                    manager.students.forEach { student ->
                        TextButton(
                            onClick = {
                                manager.selectStudent(student)
                                showStudents = false
                            }
                        ) {
                            Text(student.name, color = Dark)
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showStudents = false }) {
                    Text("Đóng")
                }
            }
        )
    }

    if (showAddBook) {
        AddBookDialog(
            onDismiss = { showAddBook = false },
            onAdd = { title, author ->
                if (manager.addBook(title, author)) {
                    showAddBook = false
                }
            }
        )
    }

    selectedBookId?.let { id ->
        val book = manager.books.find { it.id == id }

        if (book != null) {
            AlertDialog(
                onDismissRequest = { selectedBookId = null },
                title = { Text(book.title) },
                text = {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(manager.getBookInfo(id))
                        Text(book.description)
                        Text(
                            if (book.isAvailable)
                                "Trạng thái: Có sẵn"
                            else
                                "Đang mượn: ${book.borrowedBy}"
                        )
                    }
                },
                confirmButton = {
                    TextButton(onClick = { selectedBookId = null }) {
                        Text("Đóng")
                    }
                }
            )
        }
    }
}

@Composable
private fun ManagementScreen(
    manager: LibraryManager,
    checkedBooks: MutableList<Int>,
    onChangeStudent: () -> Unit,
    onAddBook: () -> Unit,
    onBookClick: (Int) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 23.dp)
    ) {
        Text(
            "Sinh viên",
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            color = Dark
        )

        Spacer(Modifier.height(8.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(46.dp)
                    .border(
                        1.dp,
                        Color(0xFFAAAAAA),
                        RoundedCornerShape(8.dp)
                    )
                    .padding(horizontal = 13.dp),
                contentAlignment = Alignment.CenterStart
            ) {
                Text(
                    manager.selectedStudent.name,
                    fontSize = 17.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = Dark,
                    maxLines = 1
                )
            }

            Button(
                onClick = onChangeStudent,
                modifier = Modifier.height(46.dp),
                shape = RoundedCornerShape(8.dp),
                contentPadding = PaddingValues(horizontal = 12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Blue
                )
            ) {
                Text(
                    "Thay đổi",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        Spacer(Modifier.height(24.dp))

        Text(
            "Danh sách sách",
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            color = Dark
        )

        Spacer(Modifier.height(12.dp))

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .height(195.dp)
                .background(
                    GrayBox,
                    RoundedCornerShape(9.dp)
                )
                .padding(
                    horizontal = 13.dp,
                    vertical = 18.dp
                ),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            manager.books.take(2).forEach { book ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(47.dp)
                        .background(
                            Color.White,
                            RoundedCornerShape(28.dp)
                        )
                        .padding(horizontal = 13.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    LibraryCheckbox(
                        checked = book.id in checkedBooks,
                        onClick = {
                            if (book.id in checkedBooks)
                                checkedBooks.remove(book.id)
                            else
                                checkedBooks.add(book.id)
                        }
                    )

                    Spacer(Modifier.width(13.dp))

                    Text(
                        book.title,
                        modifier = Modifier
                            .weight(1f)
                            .clickable { onBookClick(book.id) },
                        fontSize = 15.sp,
                        color = Color(0xFF555555)
                    )
                }
            }
        }

        Spacer(Modifier.height(19.dp))

        Button(
            onClick = onAddBook,
            modifier = Modifier
                .align(Alignment.CenterHorizontally)
                .width(170.dp)
                .height(46.dp),
            shape = RoundedCornerShape(8.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = Blue
            )
        ) {
            Text(
                "Thêm",
                fontSize = 17.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
private fun LibraryCheckbox(
    checked: Boolean,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .size(20.dp)
            .background(
                if (checked) Red else Color.White,
                RoundedCornerShape(3.dp)
            )
            .border(
                1.dp,
                if (checked) Red else Color.LightGray,
                RoundedCornerShape(3.dp)
            )
            .clickable { onClick() },
        contentAlignment = Alignment.Center
    ) {
        if (checked) {
            Canvas(modifier = Modifier.size(14.dp)) {
                val path = Path().apply {
                    moveTo(
                        size.width * 0.17f,
                        size.height * 0.50f
                    )
                    lineTo(
                        size.width * 0.40f,
                        size.height * 0.73f
                    )
                    lineTo(
                        size.width * 0.83f,
                        size.height * 0.25f
                    )
                }

                drawPath(
                    path = path,
                    color = Color.White,
                    style = Stroke(
                        width = 1.8.dp.toPx(),
                        cap = StrokeCap.Round,
                        join = StrokeJoin.Round
                    )
                )
            }
        }
    }
}

@Composable
private fun LibraryBottomBar(
    selectedTab: Int,
    onSelect: (Int) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(78.dp)
            .border(0.5.dp, Color.LightGray)
            .background(Color.White),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.CenterVertically
    ) {
        listOf("Quản lý", "DS Sách", "Sinh viên")
            .forEachIndexed { index, title ->

                val color = if (selectedTab == index)
                    Color(0xFF547DBB)
                else
                    Color(0xFFD0D0D0)

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .clickable { onSelect(index) },
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    Canvas(modifier = Modifier.size(27.dp)) {
                        val w = size.width
                        val h = size.height

                        when (index) {
                            0 -> {
                                val roof = Path().apply {
                                    moveTo(w * 0.08f, h * 0.45f)
                                    lineTo(w * 0.50f, h * 0.08f)
                                    lineTo(w * 0.92f, h * 0.45f)
                                    lineTo(w * 0.82f, h * 0.45f)
                                    lineTo(w * 0.82f, h * 0.90f)
                                    lineTo(w * 0.18f, h * 0.90f)
                                    lineTo(w * 0.18f, h * 0.45f)
                                    close()
                                }
                                drawPath(roof, color)
                            }

                            1 -> {
                                drawRoundRect(
                                    color = color,
                                    topLeft = Offset(
                                        w * 0.18f,
                                        h * 0.12f
                                    ),
                                    size = Size(
                                        w * 0.64f,
                                        h * 0.78f
                                    )
                                )

                                repeat(3) { line ->
                                    drawLine(
                                        color = Color.White,
                                        start = Offset(
                                            w * 0.30f,
                                            h * (0.35f + line * 0.17f)
                                        ),
                                        end = Offset(
                                            w * 0.70f,
                                            h * (0.35f + line * 0.17f)
                                        ),
                                        strokeWidth = 1.5.dp.toPx()
                                    )
                                }
                            }

                            2 -> {
                                drawCircle(
                                    color = color,
                                    radius = w * 0.19f,
                                    center = Offset(
                                        w * 0.50f,
                                        h * 0.29f
                                    )
                                )

                                drawOval(
                                    color = color,
                                    topLeft = Offset(
                                        w * 0.16f,
                                        h * 0.52f
                                    ),
                                    size = Size(
                                        w * 0.68f,
                                        h * 0.38f
                                    )
                                )
                            }
                        }
                    }

                    Text(
                        title,
                        fontSize = 12.sp,
                        color = color
                    )
                }
            }
    }
}

@Composable
private fun BookListScreen(
    manager: LibraryManager,
    onBookClick: (Int) -> Unit,
    onBorrow: (Int) -> Unit,
    onReturn: (Int) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 23.dp)
    ) {
        Text(
            "Danh sách sách",
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold
        )

        Spacer(Modifier.height(16.dp))

        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(manager.books, key = { it.id }) { book ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = Color(0xFFF1F1F1)
                    )
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp)
                    ) {
                        Text(
                            book.title,
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp
                        )

                        Text(
                            "Tác giả: ${book.author}",
                            fontSize = 13.sp
                        )

                        Text(
                            when {
                                book is ReferenceBook ->
                                    "Chỉ đọc tại thư viện"
                                book.isAvailable ->
                                    "Có sẵn"
                                else ->
                                    "Đang mượn bởi ${book.borrowedBy}"
                            },
                            fontSize = 12.sp,
                            color = Blue
                        )

                        Row {
                            TextButton(
                                onClick = { onBookClick(book.id) }
                            ) {
                                Text("Chi tiết")
                            }

                            if (book.isAvailable) {
                                TextButton(
                                    onClick = { onBorrow(book.id) },
                                    enabled = book.canBorrow()
                                ) {
                                    Text("Mượn sách")
                                }
                            } else {
                                TextButton(
                                    onClick = { onReturn(book.id) }
                                ) {
                                    Text("Trả sách")
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun StudentScreen(
    manager: LibraryManager,
    onSelect: (Student) -> Unit,
    onAdd: (String) -> Boolean
) {
    var name by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 23.dp)
    ) {
        Text(
            "Danh sách sinh viên",
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold
        )

        Spacer(Modifier.height(15.dp))

        manager.students.forEach { student ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onSelect(student) }
                    .padding(vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                RadioButton(
                    selected = student.id == manager.selectedStudent.id,
                    onClick = { onSelect(student) }
                )

                Text(student.name)
            }
        }

        Spacer(Modifier.height(20.dp))

        OutlinedTextField(
            value = name,
            onValueChange = { name = it },
            label = { Text("Tên sinh viên") },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(Modifier.height(12.dp))

        Button(
            onClick = {
                if (onAdd(name)) {
                    name = ""
                }
            },
            colors = ButtonDefaults.buttonColors(
                containerColor = Blue
            )
        ) {
            Text("Thêm sinh viên")
        }
    }
}

@Composable
private fun AddBookDialog(
    onDismiss: () -> Unit,
    onAdd: (String, String) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var author by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Thêm sách mới") },
        text = {
            Column {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Tên sách") }
                )

                Spacer(Modifier.height(10.dp))

                OutlinedTextField(
                    value = author,
                    onValueChange = { author = it },
                    label = { Text("Tác giả") }
                )
            }
        },
        confirmButton = {
            TextButton(
                enabled = title.isNotBlank() &&
                        author.isNotBlank(),
                onClick = {
                    onAdd(title.trim(), author.trim())
                }
            ) {
                Text("Thêm")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Hủy")
            }
        }
    )
}
