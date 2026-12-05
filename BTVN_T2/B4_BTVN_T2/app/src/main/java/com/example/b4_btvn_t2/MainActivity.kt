
package com.example.b3_btvn_t7

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.math.BigDecimal
import java.math.RoundingMode

data class Student(
    val name: String,
    val score: Double?
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                ClassScoreScreen()
            }
        }
    }
}

fun classify(score: Double): String {
    return if (score < 0 || score > 10) {
        "Không hợp lệ"
    } else if (score >= 8.0) {
        "Giỏi"
    } else if (score >= 6.5) {
        "Khá"
    } else if (score >= 5.0) {
        "Trung bình"
    } else {
        "Yếu"
    }
}

fun gradeColor(grade: String): Color {
    return if (grade == "Giỏi") {
        Color(0xFF39734C)
    } else if (grade == "Khá") {
        Color(0xFF315F91)
    } else if (grade == "Trung bình") {
        Color(0xFF986B28)
    } else if (grade == "Yếu") {
        Color(0xFFA34B45)
    } else {
        Color.Gray
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ClassScoreScreen() {
    val students = listOf(
        Student("Nguyễn Văn An", 9.0),
        Student("Trần Thị Bình", 7.2),
        Student("Lê Minh Chi", null),
        Student("Phạm Quốc Dũng", 4.5),
        Student("Võ Thanh Em", 5.8)
    )

    var total = 0.0
    var count = 0
    var excellent = 0
    var missing = 0
    var highest: Double? = null

    for (student in students) {
        val score = student.score

        if (score == null) {
            missing++
        } else {
            total += score
            count++

            if (classify(score) == "Giỏi") {
                excellent++
            }

            if (highest == null || score > highest) {
                highest = score
            }
        }
    }

    val average = if (count > 0) {
        BigDecimal.valueOf(total)
            .divide(
                BigDecimal.valueOf(count.toLong()),
                2,
                RoundingMode.HALF_UP
            )
            .toPlainString()
    } else {
        "—"
    }

    Scaffold(
        containerColor = Color(0xFFF2F2F6),
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        "Bảng điểm lớp",
                        color = Color.White
                    )
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color(0xFF2C416F)
                )
            )
        }
    ) { padding ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Color(0xFF2C416F),
                        RoundedCornerShape(14.dp)
                    )
                    .padding(16.dp)
            ) {
                Text(
                    "Điểm trung bình lớp",
                    color = Color(0xFFCDD7EB),
                    fontSize = 14.sp
                )

                Text(
                    average,
                    color = Color.White,
                    fontSize = 42.sp,
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.height(12.dp))

                HorizontalDivider(
                    color = Color(0xFF62769D)
                )

                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement =
                        Arrangement.SpaceBetween
                ) {
                    StatisticItem(
                        "Giỏi",
                        excellent.toString()
                    )

                    StatisticItem(
                        "Chưa có điểm",
                        missing.toString()
                    )

                    StatisticItem(
                        "Cao nhất",
                        highest?.toString() ?: "—"
                    )
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            Text(
                "DANH SÁCH · ${students.size} SINH VIÊN",
                color = Color.Gray,
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium
            )

            Spacer(modifier = Modifier.height(8.dp))

            for (student in students) {
                StudentScoreItem(student)

                Spacer(modifier = Modifier.height(10.dp))
            }
        }
    }
}

@Composable
fun StatisticItem(
    title: String,
    value: String
) {
    Column {
        Text(
            title,
            color = Color(0xFFCDD7EB),
            fontSize = 12.sp
        )

        Text(
            value,
            color = Color.White,
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
fun StudentScoreItem(student: Student) {
    val grade = if (student.score == null) {
        "Chưa có điểm"
    } else {
        classify(student.score)
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                Color.White,
                RoundedCornerShape(10.dp)
            )
            .padding(14.dp),
        horizontalArrangement =
            Arrangement.SpaceBetween,
        verticalAlignment =
            Alignment.CenterVertically
    ) {
        Column {
            Text(
                student.name,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold
            )

            Text(
                grade,
                fontSize = 13.sp,
                color = gradeColor(grade)
            )
        }

        Text(
            student.score?.toString() ?: "—",
            fontSize = 23.sp,
            fontWeight = FontWeight.Bold,
            color = if (student.score == null)
                Color.Gray else Color(0xFF202020)
        )
    }
}
