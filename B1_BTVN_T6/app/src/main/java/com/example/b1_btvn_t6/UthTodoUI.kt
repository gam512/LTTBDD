package com.example.b1_btvn_t6

import androidx.activity.compose.BackHandler
import kotlinx.coroutines.launch
import kotlinx.coroutines.CancellationException
import android.widget.Toast
import androidx.compose.ui.platform.LocalContext
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val TodoBlue = Color(0xFF4056D9)
private val TodoBackground = Color(0xFFF3F2F7)
private val TodoDark = Color(0xFF202124)
private val TodoGray = Color(0xFF85858D)
private val StudyColor = Color(0xFFE8EDFF)
private val LifeColor = Color(0xFFFFEBD8)

internal data class UiSubtask(
    val title: String,
    val done: Boolean = false
)

internal data class UiTask(
    val id: Int,
    val title: String,
    val category: String,
    val time: String,
    val done: Boolean = false,
    val note: String = "",
    val priority: String = "Ưu tiên vừa",
    val subtasks: List<UiSubtask> = emptyList(),
    val date: String = "",
    val remind: Boolean = true
)

@Composable
fun UthTodoUI(
    name: String,
    email: String,
    onLogout: () -> Unit
) {
    var screen by remember { mutableStateOf("home") }
    var previousScreen by remember { mutableStateOf("home") }
    var selectedId by remember { mutableStateOf(-1) }
    var showAdd by remember { mutableStateOf(false) }
    var editTask by remember { mutableStateOf<UiTask?>(null) }

    var tasks by remember {
        mutableStateOf(emptyList<UiTask>())
    }

    var busy by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }

    val scope = rememberCoroutineScope()
    val context = LocalContext.current

    fun request(action: suspend () -> Unit) {
        if (busy) return

        busy = true
        error = null

        scope.launch {
            try {
                action()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                error = e.message ?: "Không kết nối được API"

                Toast.makeText(
                    context,
                    error,
                    Toast.LENGTH_LONG
                ).show()
            } finally {
                busy = false
            }
        }
    }

    fun reload() = request {
        tasks = TodoApi.service
            .getTasks()
            .map { it.toUi() }
    }

    LaunchedEffect(Unit) {
        reload()
    }

    fun updateTask(task: UiTask) = request {
        TodoApi.service
            .updateTask(task.id, task.toApi())
            .requireSuccess()

        tasks = tasks.map {
            if (it.id == task.id) task else it
        }
    }

    fun openDetail(task: UiTask) = request {
        val detail = TodoApi.service
            .getTask(task.id)
            .toUi()

        check(detail.id == task.id) {
            "API trả về ID không khớp"
        }

        tasks = tasks.map {
            if (it.id == task.id) detail else it
        }

        previousScreen = screen
        selectedId = task.id
        screen = "detail"
    }

    BackHandler(enabled = screen != "home") {
        screen = if (screen == "detail") {
            previousScreen
        } else {
            "home"
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(TodoBackground)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {

        if (busy) {
            LinearProgressIndicator(
                modifier = Modifier.fillMaxWidth(),
                color = TodoBlue
            )
        }

        error?.let { message ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color(0xFFFFE4E1))
                    .padding(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = message,
                    modifier = Modifier.weight(1f),
                    color = Color.Red,
                    fontSize = 12.sp
                )

                TextButton(onClick = { reload() }) {
                    Text("Tải lại")
                }
            }
        }

        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
        ) {
            when (screen) {

                "home" -> TodoHome(
                    name = name,
                    tasks = tasks,
                    onProfile = { screen = "profile" },
                    onNotification = {
                        screen = "notification"
                    },
                    onViewAll = { screen = "list" },
                    onToggle = {
                        updateTask(it.copy(done = !it.done))
                    },
                    onDetail = { openDetail(it) }
                )

                "list" -> TodoList(
                    tasks = tasks,
                    onToggle = {
                        updateTask(it.copy(done = !it.done))
                    },
                    onDetail = { openDetail(it) }
                )

                "detail" -> {
                    val task = tasks.find {
                        it.id == selectedId
                    }

                    if (task != null) {
                        TodoDetail(
                            task = task,
                            onBack = {
                                screen = previousScreen
                            },
                            onEdit = {
                                editTask = task
                            },
                            onUpdate = {
                                updateTask(it)
                            },
                            onDelete = {
                                request {
                                    TodoApi.service
                                        .deleteTask(task.id)
                                        .requireSuccess()

                                    tasks = tasks.filter {
                                        it.id != task.id
                                    }

                                    screen = previousScreen
                                }
                            }
                        )
                    }
                }

                "notification" -> TodoNotification()

                "settings" -> TodoSettings(
                    onProfile = { screen = "profile" },
                    onLogout = onLogout
                )

                "profile" -> TodoProfileScreen(
                    name = name,
                    email = email,
                    tasks = tasks,
                    onBack = { screen = "home" },
                    onLogout = onLogout
                )
            }
        }

        if (screen != "detail" && screen != "profile") {
            HorizontalDivider(
                color = Color(0xFFE5E5EA)
            )

            TodoBottomBar(
                screen = screen,
                onNavigate = { screen = it },
                onAdd = { showAdd = true }
            )
        }
    }

    if (showAdd) {
        TodoTaskDialog(
            task = null,
            onDismiss = { showAdd = false },
            onSave = { task ->
                request {
                    val created = TodoApi.service
                        .createTask(task.toApi())
                        .toUi()

                    check(tasks.none { it.id == created.id }) {
                        "API trả về ID đã tồn tại"
                    }

                    tasks = tasks + created
                    showAdd = false
                }
            }
        )
    }

    editTask?.let { task ->
        TodoTaskDialog(
            task = task,
            onDismiss = { editTask = null },
            onSave = { updated ->
                request {
                    TodoApi.service
                        .updateTask(
                            updated.id,
                            updated.toApi()
                        )
                        .requireSuccess()

                    tasks = tasks.map {
                        if (it.id == updated.id) {
                            updated
                        } else {
                            it
                        }
                    }

                    editTask = null
                }
            }
        )
    }
}

// ==================== TRANG CHỦ ====================

@Composable
private fun TodoHome(
    name: String,
    tasks: List<UiTask>,
    onProfile: () -> Unit,
    onNotification: () -> Unit,
    onViewAll: () -> Unit,
    onToggle: (UiTask) -> Unit,
    onDetail: (UiTask) -> Unit
) {
    val todayTasks = tasks.filter { it.date == java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.US).format(java.util.Date()) }
    val completed = todayTasks.count { it.done }

    val progress = if (todayTasks.isEmpty()) {
        0f
    } else {
        completed.toFloat() / todayTasks.size
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(43.dp)
                        .background(
                            StudyColor,
                            CircleShape
                        )
                        .clickable(onClick = onProfile),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        name.firstOrNull()
                            ?.uppercase() ?: "K",
                        color = TodoBlue,
                        fontWeight = FontWeight.Bold
                    )
                }

                Spacer(Modifier.width(12.dp))

                Column(
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        java.text.SimpleDateFormat("EEEE, dd MMMM", java.util.Locale("vi", "VN")).format(java.util.Date()),
                        fontSize = 12.sp,
                        color = TodoGray
                    )

                    Text(
                        "Chào bạn!",
                        fontSize = 23.sp,
                        fontWeight = FontWeight.Bold,
                        color = TodoDark
                    )
                }

                IconButton(onClick = onNotification) {
                    Icon(
                        Icons.Outlined.Notifications,
                        contentDescription = "Thông báo"
                    )
                }
            }
        }

        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(
                    containerColor = TodoBlue
                )
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(18.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(
                            "Tiến độ hôm nay",
                            color = Color.White,
                            fontSize = 13.sp
                        )

                        Spacer(Modifier.height(5.dp))

                        Text(
                            "$completed/${todayTasks.size} việc",
                            color = Color.White,
                            fontSize = 27.sp,
                            fontWeight = FontWeight.Bold
                        )

                        Spacer(Modifier.height(5.dp))

                        Text(
                            if (progress >= 1f)
                                "Bạn đã hoàn thành tất cả!"
                            else
                                "Cố lên, bạn làm được!",
                            color = Color.White,
                            fontSize = 12.sp
                        )
                    }

                    Box(
                        modifier = Modifier.size(68.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(
                            progress = { progress },
                            modifier = Modifier.fillMaxSize(),
                            color = Color.White,
                            trackColor = Color.White.copy(
                                alpha = 0.25f
                            ),
                            strokeWidth = 6.dp
                        )

                        Text(
                            "${(progress * 100).toInt()}%",
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp
                        )
                    }
                }
            }
        }

        item {
            Row(
                horizontalArrangement =
                    Arrangement.spacedBy(12.dp)
            ) {
                TodoCategoryCard(
                    title = "Học tập",
                    count = tasks.count {
                        it.category == "Học tập" && !it.done
                    },
                    study = true,
                    modifier = Modifier.weight(1f)
                )

                TodoCategoryCard(
                    title = "Cuộc sống",
                    count = tasks.count {
                        it.category == "Cuộc sống" && !it.done
                    },
                    study = false,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement =
                    Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    "Việc hôm nay",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )

                Text(
                    "Xem tất cả",
                    color = TodoBlue,
                    fontSize = 13.sp,
                    modifier = Modifier.clickable(
                        onClick = onViewAll
                    )
                )
            }
        }

        items(todayTasks, key = { it.id }) { task ->
            TodoTaskCard(
                task = task,
                onToggle = { onToggle(task) },
                onDetail = { onDetail(task) }
            )
        }
    }
}

// ==================== THẺ DANH MỤC ====================

@Composable
private fun TodoCategoryCard(
    title: String,
    count: Int,
    study: Boolean,
    modifier: Modifier
) {
    Card(
        modifier = modifier.height(116.dp),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color.White
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(14.dp),
            verticalArrangement =
                Arrangement.SpaceBetween
        ) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .background(
                        if (study) StudyColor else LifeColor,
                        RoundedCornerShape(9.dp)
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    if (study)
                        Icons.Outlined.School
                    else
                        Icons.Outlined.Home,
                    contentDescription = null,
                    tint = if (study)
                        TodoBlue
                    else
                        Color(0xFFB47B45)
                )
            }

            Text(
                title,
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp
            )

            Text(
                "$count việc còn lại",
                color = TodoGray,
                fontSize = 12.sp
            )
        }
    }
}

// ==================== THẺ CÔNG VIỆC ====================

@Composable
private fun TodoTaskCard(
    task: UiTask,
    onToggle: () -> Unit,
    onDetail: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onDetail),
        shape = RoundedCornerShape(13.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color.White
        )
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(23.dp)
                    .then(
                        if (task.done) {
                            Modifier.background(
                                TodoBlue,
                                CircleShape
                            )
                        } else {
                            Modifier.border(
                                1.5.dp,
                                Color.LightGray,
                                CircleShape
                            )
                        }
                    )
                    .clickable(onClick = onToggle),
                contentAlignment = Alignment.Center
            ) {
                if (task.done) {
                    Icon(
                        Icons.Default.Check,
                        contentDescription = "Hoàn thành",
                        tint = Color.White,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }

            Spacer(Modifier.width(12.dp))

            Column(
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    task.title,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium,
                    color = if (task.done)
                        TodoGray else TodoDark,
                    textDecoration = if (task.done)
                        TextDecoration.LineThrough
                    else null
                )

                Spacer(Modifier.height(5.dp))

                Row(
                    verticalAlignment =
                        Alignment.CenterVertically
                ) {
                    Text(
                        task.category,
                        fontSize = 10.sp,
                        color = if (task.category == "Học tập")
                            TodoBlue
                        else
                            Color(0xFF9D6B3B),
                        modifier = Modifier
                            .background(
                                if (task.category == "Học tập")
                                    StudyColor else LifeColor,
                                RoundedCornerShape(4.dp)
                            )
                            .padding(
                                horizontal = 6.dp,
                                vertical = 2.dp
                            )
                    )

                    Spacer(Modifier.width(8.dp))

                    Text(
                        task.time,
                        color = TodoGray,
                        fontSize = 11.sp
                    )
                }
            }

            if (task.priority == "Gấp") {
                Text(
                    "Gấp",
                    color = Color(0xFFB94B43),
                    fontSize = 10.sp,
                    modifier = Modifier
                        .background(
                            Color(0xFFFFE4E1),
                            RoundedCornerShape(5.dp)
                        )
                        .padding(5.dp)
                )
            } else {
                Icon(
                    Icons.Default.KeyboardArrowRight,
                    contentDescription = "Chi tiết",
                    tint = Color.LightGray
                )
            }
        }
    }
}

// ==================== DANH SÁCH ====================

@Composable
private fun TodoList(
    tasks: List<UiTask>,
    onToggle: (UiTask) -> Unit,
    onDetail: (UiTask) -> Unit
) {
    var search by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("Tất cả") }

    val filtered = tasks.filter {
        it.title.contains(search, ignoreCase = true) &&
                (category == "Tất cả" ||
                        it.category == category)
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(9.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement =
                    Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    "Danh sách",
                    fontSize = 25.sp,
                    fontWeight = FontWeight.Bold
                )

                Text(
                    "${tasks.count { !it.done }} việc chưa xong",
                    fontSize = 12.sp,
                    color = TodoGray
                )
            }
        }

        item {
            OutlinedTextField(
                value = search,
                onValueChange = { search = it },
                placeholder = {
                    Text("Tìm công việc")
                },
                leadingIcon = {
                    Icon(
                        Icons.Default.Search,
                        contentDescription = null
                    )
                },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            )
        }

        item {
            Row(
                horizontalArrangement =
                    Arrangement.spacedBy(8.dp)
            ) {
                listOf(
                    "Tất cả",
                    "Học tập",
                    "Cuộc sống"
                ).forEach { item ->

                    FilterChip(
                        selected = category == item,
                        onClick = { category = item },
                        label = { Text(item) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = TodoDark,
                            selectedLabelColor = Color.White
                        )
                    )
                }
            }
        }

        item {
            Text(
                "CẦN LÀM",
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = TodoGray
            )
        }

        items(
            filtered.filter { !it.done },
            key = { it.id }
        ) { task ->
            TodoTaskCard(
                task,
                { onToggle(task) },
                { onDetail(task) }
            )
        }

        item {
            Spacer(Modifier.height(5.dp))

            Text(
                "ĐÃ XONG",
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = TodoGray
            )
        }

        items(
            filtered.filter { it.done },
            key = { it.id }
        ) { task ->
            TodoTaskCard(
                task,
                { onToggle(task) },
                { onDetail(task) }
            )
        }
    }
}

// ==================== CHI TIẾT ====================

@Composable
private fun TodoDetail(
    task: UiTask,
    onBack: () -> Unit,
    onEdit: () -> Unit,
    onUpdate: (UiTask) -> Unit,
    onDelete: () -> Unit
) {
    var newSubtask by remember { mutableStateOf("") }
    var confirmDelete by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState()),
            verticalArrangement =
                Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement =
                    Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                TextButton(onClick = onBack) {
                    Icon(
                        Icons.Default.KeyboardArrowLeft,
                        contentDescription = null,
                        tint = TodoBlue
                    )

                    Text(
                        "Quay lại",
                        color = TodoBlue
                    )
                }

                TextButton(onClick = onEdit) {
                    Text("Sửa", color = TodoBlue)
                }
            }

            Row(
                horizontalArrangement =
                    Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    task.category,
                    color = TodoBlue,
                    fontSize = 12.sp,
                    modifier = Modifier
                        .background(
                            StudyColor,
                            RoundedCornerShape(5.dp)
                        )
                        .padding(6.dp)
                )

                Text(
                    task.priority,
                    color = TodoGray,
                    fontSize = 12.sp,
                    modifier = Modifier
                        .background(
                            Color(0xFFE8E8EB),
                            RoundedCornerShape(5.dp)
                        )
                        .padding(6.dp)
                )
            }

            Text(
                task.title,
                fontSize = 25.sp,
                fontWeight = FontWeight.Bold
            )

            Card(
                colors = CardDefaults.cardColors(
                    containerColor = Color.White
                ),
                shape = RoundedCornerShape(13.dp)
            ) {
                Column {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(15.dp),
                        verticalAlignment =
                            Alignment.CenterVertically
                    ) {
                        Icon(
                            Icons.Outlined.DateRange,
                            contentDescription = null,
                            tint = TodoGray
                        )

                        Spacer(Modifier.width(10.dp))

                        Text(
                            "Hạn chót",
                            modifier = Modifier.weight(1f)
                        )

                        Text(
                            "${task.date} ${task.time}",
                            fontWeight = FontWeight.Medium
                        )
                    }

                    HorizontalDivider()

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(15.dp),
                        verticalAlignment =
                            Alignment.CenterVertically
                    ) {
                        Icon(
                            Icons.Outlined.Notifications,
                            contentDescription = null,
                            tint = TodoGray
                        )

                        Spacer(Modifier.width(10.dp))

                        Text(
                            "Nhắc nhở",
                            modifier = Modifier.weight(1f)
                        )

                        Text(if (task.remind) "Bật" else "Tắt")
                    }
                }
            }

            Text(
                "Ghi chú",
                color = TodoGray,
                fontSize = 13.sp
            )

            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = Color.White
                )
            ) {
                Text(
                    task.note.ifBlank { "Không có ghi chú" },
                    modifier = Modifier.padding(15.dp)
                )
            }

            val done = task.subtasks.count { it.done }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement =
                    Arrangement.SpaceBetween
            ) {
                Text("Việc nhỏ", color = TodoGray)

                Text(
                    "$done/${task.subtasks.size}",
                    color = TodoGray
                )
            }

            LinearProgressIndicator(
                progress = {
                    if (task.subtasks.isEmpty()) 0f
                    else done.toFloat() / task.subtasks.size
                },
                modifier = Modifier.fillMaxWidth(),
                color = TodoBlue,
                trackColor = Color(0xFFE0E0E8)
            )

            Card(
                colors = CardDefaults.cardColors(
                    containerColor = Color.White
                ),
                shape = RoundedCornerShape(13.dp)
            ) {
                Column {
                    task.subtasks.forEachIndexed { index, sub ->

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment =
                                Alignment.CenterVertically
                        ) {
                            Checkbox(
                                checked = sub.done,
                                onCheckedChange = { checked ->
                                    onUpdate(
                                        task.copy(
                                            subtasks =
                                                task.subtasks.mapIndexed {
                                                        i, item ->
                                                    if (i == index)
                                                        item.copy(
                                                            done = checked
                                                        )
                                                    else item
                                                }
                                        )
                                    )
                                },
                                colors = CheckboxDefaults.colors(
                                    checkedColor = TodoBlue
                                )
                            )

                            Text(
                                sub.title,
                                modifier = Modifier.weight(1f),
                                fontSize = 13.sp,
                                textDecoration =
                                    if (sub.done)
                                        TextDecoration.LineThrough
                                    else null
                            )

                            IconButton(
                                onClick = {
                                    onUpdate(
                                        task.copy(
                                            subtasks =
                                                task.subtasks.filterIndexed {
                                                        i, _ -> i != index
                                                }
                                        )
                                    )
                                }
                            ) {
                                Icon(
                                    Icons.Outlined.Delete,
                                    contentDescription = "Xóa",
                                    tint = Color(0xFFB94B43)
                                )
                            }
                        }

                        HorizontalDivider()
                    }

                    Row(
                        modifier = Modifier.padding(8.dp),
                        verticalAlignment =
                            Alignment.CenterVertically
                    ) {
                        OutlinedTextField(
                            value = newSubtask,
                            onValueChange = {
                                newSubtask = it
                            },
                            placeholder = {
                                Text("Thêm việc nhỏ")
                            },
                            modifier = Modifier.weight(1f),
                            singleLine = true
                        )

                        TextButton(
                            onClick = {
                                if (newSubtask.isNotBlank()) {
                                    onUpdate(
                                        task.copy(
                                            subtasks =
                                                task.subtasks +
                                                        UiSubtask(
                                                            newSubtask
                                                        )
                                        )
                                    )

                                    newSubtask = ""
                                }
                            }
                        ) {
                            Text("Thêm", color = TodoBlue)
                        }
                    }
                }
            }
        }

        Spacer(Modifier.height(12.dp))

        Button(
            onClick = {
                onUpdate(task.copy(done = !task.done))
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp),
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = TodoBlue
            )
        ) {
            Text(
                if (task.done)
                    "Đánh dấu chưa hoàn thành"
                else
                    "Đánh dấu hoàn thành"
            )
        }

        TextButton(
            onClick = { confirmDelete = true },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                "Xóa công việc",
                color = Color(0xFFB94B43)
            )
        }
    }

    if (confirmDelete) {
        AlertDialog(
            onDismissRequest = {
                confirmDelete = false
            },
            title = { Text("Xóa công việc") },
            text = {
                Text("Bạn có chắc muốn xóa công việc này?")
            },
            confirmButton = {
                TextButton(onClick = onDelete) {
                    Text("Xóa", color = Color.Red)
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { confirmDelete = false }
                ) {
                    Text("Hủy")
                }
            }
        )
    }
}

// ==================== THANH ĐIỀU HƯỚNG ====================

@Composable
private fun TodoBottomBar(
    screen: String,
    onNavigate: (String) -> Unit,
    onAdd: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(72.dp)
            .background(Color.White),
        verticalAlignment = Alignment.CenterVertically
    ) {

        TodoNavItem(
            title = "Trang chủ",
            icon = Icons.Outlined.Home,
            selected = screen == "home",
            modifier = Modifier.weight(1f),
            onClick = { onNavigate("home") }
        )

        TodoNavItem(
            title = "Danh sách",
            icon = Icons.Default.List,
            selected = screen == "list",
            modifier = Modifier.weight(1f),
            onClick = { onNavigate("list") }
        )

        Box(
            modifier = Modifier.weight(1f),
            contentAlignment = Alignment.Center
        ) {
            FloatingActionButton(
                onClick = onAdd,
                modifier = Modifier.size(48.dp),
                shape = CircleShape,
                containerColor = TodoBlue,
                contentColor = Color.White
            ) {
                Icon(
                    Icons.Default.Add,
                    contentDescription = "Thêm công việc"
                )
            }
        }

        TodoNavItem(
            title = "Thông báo",
            icon = Icons.Outlined.Notifications,
            selected = screen == "notification",
            modifier = Modifier.weight(1f),
            onClick = { onNavigate("notification") }
        )

        TodoNavItem(
            title = "Cài đặt",
            icon = Icons.Outlined.Settings,
            selected = screen == "settings",
            modifier = Modifier.weight(1f),
            onClick = { onNavigate("settings") }
        )
    }
}

@Composable
private fun TodoNavItem(
    title: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    selected: Boolean,
    modifier: Modifier,
    onClick: () -> Unit
) {
    val color = if (selected) TodoBlue else TodoGray

    Column(
        modifier = modifier
            .fillMaxHeight()
            .clickable(onClick = onClick),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = title,
            tint = color,
            modifier = Modifier.size(23.dp)
        )

        Spacer(Modifier.height(5.dp))

        Text(
            text = title,
            color = color,
            fontSize = 10.sp
        )
    }
}
@Composable
private fun todoNavColors() =
    NavigationBarItemDefaults.colors(
        selectedIconColor = TodoBlue,
        selectedTextColor = TodoBlue,
        unselectedIconColor = TodoGray,
        unselectedTextColor = TodoGray,
        indicatorColor = Color.Transparent
    )

// ==================== THÊM VÀ SỬA ====================

@Composable
private fun TodoTaskDialog(
    task: UiTask?,
    onDismiss: () -> Unit,
    onSave: (UiTask) -> Unit
) {
    var title by remember {
        mutableStateOf(task?.title ?: "")
    }

    var category by remember {
        mutableStateOf(task?.category ?: "Học tập")
    }

    var time by remember {
        mutableStateOf(task?.time ?: "09:00")
    }

    var note by remember {
        mutableStateOf(task?.note ?: "")
    }

    var priority by remember {
        mutableStateOf(task?.priority ?: "Ưu tiên vừa")
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                if (task == null)
                    "Thêm công việc"
                else
                    "Sửa công việc"
            )
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(
                    rememberScrollState()
                ),
                verticalArrangement =
                    Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Tên công việc") },
                    modifier = Modifier.fillMaxWidth()
                )

                Row(
                    horizontalArrangement =
                        Arrangement.spacedBy(8.dp)
                ) {
                    listOf(
                        "Học tập",
                        "Cuộc sống"
                    ).forEach { item ->
                        FilterChip(
                            selected = category == item,
                            onClick = { category = item },
                            label = { Text(item) }
                        )
                    }
                }

                OutlinedTextField(
                    value = time,
                    onValueChange = { time = it },
                    label = { Text("Thời gian") },
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = note,
                    onValueChange = { note = it },
                    label = { Text("Ghi chú") },
                    modifier = Modifier.fillMaxWidth()
                )

                Row(
                    horizontalArrangement =
                        Arrangement.spacedBy(8.dp)
                ) {
                    listOf(
                        "Ưu tiên vừa",
                        "Gấp"
                    ).forEach { item ->
                        FilterChip(
                            selected = priority == item,
                            onClick = { priority = item },
                            label = { Text(item) }
                        )
                    }
                }
            }
        },
        confirmButton = {
            TextButton(
                enabled = title.isNotBlank(),
                onClick = {
                    onSave(
                        UiTask(
                            id = task?.id ?: 0,
                            title = title,
                            category = category,
                            time = time,
                            done = task?.done ?: false,
                            note = note,
                            priority = priority,
                            subtasks = task?.subtasks ?: emptyList(),
                            date = task?.date ?: java.text.SimpleDateFormat(
                                "yyyy-MM-dd",
                                java.util.Locale.US
                            ).format(java.util.Date()),
                            remind = task?.remind ?: true
                        )
                    )
                }
            ) {
                Text("Lưu", color = TodoBlue)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Hủy")
            }
        }
    )
}

// ==================== THÔNG BÁO ====================

@Composable
private fun TodoNotification() {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text(
            "Thông báo",
            fontSize = 25.sp,
            fontWeight = FontWeight.Bold
        )

        Spacer(Modifier.height(20.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(
                containerColor = Color.White
            )
        ) {
            Row(
                modifier = Modifier.padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    Icons.Outlined.Notifications,
                    contentDescription = null,
                    tint = TodoBlue
                )

                Spacer(Modifier.width(12.dp))

                Column {
                    Text(
                        "Không có thông báo mới",
                        fontWeight = FontWeight.Bold
                    )

                    Text(
                        "Thông báo sẽ hiển thị tại đây",
                        fontSize = 12.sp,
                        color = TodoGray
                    )
                }
            }
        }
    }
}

// ==================== CÀI ĐẶT ====================

@Composable
private fun TodoSettings(
    onProfile: () -> Unit,
    onLogout: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement =
            Arrangement.spacedBy(15.dp)
    ) {
        Text(
            "Cài đặt",
            fontSize = 25.sp,
            fontWeight = FontWeight.Bold
        )

        Card(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(onClick = onProfile),
            colors = CardDefaults.cardColors(
                containerColor = Color.White
            )
        ) {
            Row(
                modifier = Modifier.padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    Icons.Outlined.Person,
                    contentDescription = null,
                    tint = TodoBlue
                )

                Spacer(Modifier.width(12.dp))

                Text(
                    "Hồ sơ cá nhân",
                    modifier = Modifier.weight(1f)
                )

                Icon(
                    Icons.Default.KeyboardArrowRight,
                    contentDescription = null
                )
            }
        }

        OutlinedButton(
            onClick = onLogout,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                "Đăng xuất",
                color = Color(0xFFB94B43)
            )
        }
    }
}

// ==================== HỒ SƠ ====================

@Composable
private fun TodoProfileScreen(
    name: String,
    email: String,
    tasks: List<UiTask>,
    onBack: () -> Unit,
    onLogout: () -> Unit
) {
    val completed = tasks.count { it.done }

    val percent = if (tasks.isEmpty()) 0
    else completed * 100 / tasks.size

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            TextButton(onClick = onBack) {
                Text("‹ Quay lại", color = TodoBlue)
            }

            Spacer(Modifier.weight(1f))

            Text(
                "Hồ sơ",
                fontWeight = FontWeight.Bold,
                fontSize = 19.sp
            )

            Spacer(Modifier.weight(1f))
        }

        Spacer(Modifier.height(25.dp))

        Box(
            modifier = Modifier
                .size(85.dp)
                .background(
                    StudyColor,
                    CircleShape
                ),
            contentAlignment = Alignment.Center
        ) {
            Text(
                name.firstOrNull()?.uppercase() ?: "K",
                color = TodoBlue,
                fontSize = 30.sp,
                fontWeight = FontWeight.Bold
            )
        }

        Spacer(Modifier.height(15.dp))

        Text(
            name,
            fontSize = 23.sp,
            fontWeight = FontWeight.Bold
        )

        Text(
            email.ifBlank { "Tài khoản khách" },
            color = TodoGray,
            fontSize = 13.sp
        )

        Spacer(Modifier.height(8.dp))

        Text(
            if (email.isNotBlank())
                "✓ Đã liên kết tài khoản Google"
            else
                "Đang sử dụng tài khoản khách",
            color = Color(0xFF38885A),
            fontSize = 12.sp
        )

        Spacer(Modifier.height(25.dp))

        Row(
            horizontalArrangement =
                Arrangement.spacedBy(10.dp)
        ) {
            TodoProfileStat(
                "$completed",
                "Việc đã xong",
                Modifier.weight(1f)
            )

            TodoProfileStat(
                "${tasks.size - completed}",
                "Đang chờ",
                Modifier.weight(1f)
            )

            TodoProfileStat(
                "$percent%",
                "Hoàn thành",
                Modifier.weight(1f)
            )
        }

        Spacer(Modifier.weight(1f))

        Button(
            onClick = onLogout,
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = Color.White,
                contentColor = Color(0xFFB94B43)
            ),
            shape = RoundedCornerShape(12.dp)
        ) {
            Text("Đăng xuất")
        }
    }
}

@Composable
private fun TodoProfileStat(
    value: String,
    label: String,
    modifier: Modifier
) {
    Card(
        modifier = modifier.height(80.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color.White
        ),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(10.dp),
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                value,
                fontSize = 23.sp,
                fontWeight = FontWeight.Bold
            )

            Text(
                label,
                color = TodoGray,
                fontSize = 11.sp
            )
        }
    }
}