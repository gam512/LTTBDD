
package com.example.b2_btvn_t7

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

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                GradeScreen()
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

fun gradeBackground(grade: String): Color {
    return if (grade == "Giỏi") {
        Color(0xFFE4F0E6)
    } else if (grade == "Khá") {
        Color(0xFFE5EDF7)
    } else if (grade == "Trung bình") {
        Color(0xFFFBF0D9)
    } else if (grade == "Yếu") {
        Color(0xFFF8E5E3)
    } else {
        Color(0xFFEEEEF0)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GradeScreen() {
    val score = 8.5
    val grade = classify(score)

    val testScores = listOf(
        9.0, 7.0, 5.5, 3.0, 11.0
    )

    Scaffold(
        containerColor = Color(0xFFF2F2F6),
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        "Xếp loại học lực",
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
                        Color.White,
                        RoundedCornerShape(12.dp)
                    )
                    .padding(20.dp),
                horizontalAlignment =
                    Alignment.CenterHorizontally
            ) {
                Text(
                    "Điểm trung bình",
                    color = Color.Gray,
                    fontSize = 15.sp
                )

                Text(
                    score.toString(),
                    fontSize = 48.sp,
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.height(12.dp))

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            gradeBackground(grade),
                            RoundedCornerShape(8.dp)
                        )
                        .padding(12.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        grade,
                        color = gradeColor(grade),
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            Text(
                "KIỂM TRA THÊM",
                color = Color.Gray,
                fontWeight = FontWeight.Medium,
                fontSize = 14.sp
            )

            Spacer(modifier = Modifier.height(8.dp))

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Color.White,
                        RoundedCornerShape(10.dp)
                    )
                    .padding(12.dp)
            ) {
                for (i in testScores.indices) {
                    val testScore = testScores[i]
                    val testGrade = classify(testScore)

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 10.dp),
                        horizontalArrangement =
                            Arrangement.SpaceBetween,
                        verticalAlignment =
                            Alignment.CenterVertically
                    ) {
                        Text(
                            "Điểm ${testScore.toString()
                                .removeSuffix(".0")}"
                        )

                        Box(
                            modifier = Modifier
                                .background(
                                    gradeBackground(testGrade),
                                    RoundedCornerShape(6.dp)
                                )
                                .padding(
                                    horizontal = 8.dp,
                                    vertical = 4.dp
                                )
                        ) {
                            Text(
                                testGrade,
                                color = gradeColor(testGrade),
                                fontSize = 13.sp
                            )
                        }
                    }

                    if (i < testScores.lastIndex) {
                        HorizontalDivider(
                            color = Color(0xFFEEEEEE)
                        )
                    }
                }
            }
        }
    }
}
