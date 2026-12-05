
package com.example.b1_btvn_t7

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

data class Student(
    val name: String,
    val email: String?,
    val phone: String?
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                StudentScreen()
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StudentScreen() {
    val students = listOf(
        Student(
            "Nguyễn Văn An",
            "an@sv.edu.vn",
            "0901 234 567"
        ),
        Student(
            "Trần Thị Bình",
            null,
            "0912 888 999"
        ),
        Student(
            "Lê Minh Chi",
            "chi@sv.edu.vn",
            null
        ),
        Student(
            "Phạm Quốc Dũng",
            null,
            null
        ),
        Student(
            "Võ Thanh Em",
            "em@sv.edu.vn",
            "0933 111 222"
        )
    )

    var missingEmail = 0

    for (student in students) {
        if (student.email == null) {
            missingEmail++
        }
    }

    Scaffold(
        containerColor = Color(0xFFF2F2F6),
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        "Danh sách sinh viên",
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
            for (student in students) {
                StudentItem(student)
                Spacer(modifier = Modifier.height(10.dp))
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Color(0xFFE2E9F2),
                        RoundedCornerShape(8.dp)
                    )
                    .padding(12.dp),
                horizontalArrangement =
                    Arrangement.SpaceBetween
            ) {
                Text(
                    "Tổng: ${students.size} sinh viên",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium
                )

                Text(
                    "Thiếu email: $missingEmail",
                    fontSize = 14.sp,
                    color = Color(0xFFB34545)
                )
            }
        }
    }
}

@Composable
fun StudentItem(student: Student) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                Color.White,
                RoundedCornerShape(10.dp)
            )
            .padding(14.dp)
    ) {
        Text(
            text = student.name,
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(4.dp))

        Row {
            Text(
                "Email: ",
                fontSize = 13.sp,
                color = Color.Gray
            )

            Text(
                text = student.email ?: "Chưa cập nhật",
                fontSize = 13.sp,
                color = if (student.email == null)
                    Color(0xFFA65A50) else Color.Gray,
                fontStyle = if (student.email == null)
                    FontStyle.Italic else FontStyle.Normal
            )
        }

        Row {
            Text(
                "SĐT: ",
                fontSize = 13.sp,
                color = Color.Gray
            )

            Text(
                text = student.phone ?: "Chưa cập nhật",
                fontSize = 13.sp,
                color = if (student.phone == null)
                    Color(0xFFA65A50) else Color.Gray,
                fontStyle = if (student.phone == null)
                    FontStyle.Italic else FontStyle.Normal
            )
        }
    }
}
