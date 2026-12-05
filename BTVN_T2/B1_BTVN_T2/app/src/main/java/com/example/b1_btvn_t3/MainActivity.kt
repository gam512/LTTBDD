
package com.example.th3_t7

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                CalculatorScreen()
            }
        }
    }
}

@Composable
fun CalculatorScreen() {
    var number1 by remember { mutableStateOf("") }
    var number2 by remember { mutableStateOf("") }
    var operation by remember { mutableStateOf("") }

    val a = number1.toDoubleOrNull()
    val b = number2.toDoubleOrNull()

    val result = if (operation.isEmpty()) {
        ""
    } else if (a == null || b == null) {
        "Vui lòng nhập hai số"
    } else if (operation == "/" && b == 0.0) {
        "Không thể chia cho 0"
    } else {
        val value = when (operation) {
            "+" -> a + b
            "-" -> a - b
            "*" -> a * b
            "/" -> a / b
            else -> 0.0
        }

        if (value % 1 == 0.0) {
            value.toLong().toString()
        } else {
            value.toString()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
            .statusBarsPadding()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.height(100.dp))

        Text(
            text = "Thực hành 03",
            fontSize = 20.sp,
            fontWeight = FontWeight.Medium
        )

        Spacer(modifier = Modifier.height(60.dp))

        OutlinedTextField(
            value = number1,
            onValueChange = { number1 = it },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            shape = RoundedCornerShape(15.dp),
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Number
            )
        )

        Spacer(modifier = Modifier.height(20.dp))

        val operations = listOf("+", "-", "*", "/")

        val colors = listOf(
            Color(0xFFD64541),
            Color(0xFFDFAB48),
            Color(0xFF5939DB),
            Color(0xFF202020)
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            for (i in operations.indices) {
                Box(
                    modifier = Modifier
                        .size(52.dp)
                        .background(
                            colors[i],
                            RoundedCornerShape(8.dp)
                        )
                        .border(
                            width = if (
                                operation == operations[i]
                            ) 3.dp else 0.dp,
                            color = if (
                                operation == operations[i]
                            ) Color.Black else Color.Transparent,
                            shape = RoundedCornerShape(8.dp)
                        )
                        .clickable {
                            operation = operations[i]
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = operations[i],
                        color = Color.White,
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        OutlinedTextField(
            value = number2,
            onValueChange = { number2 = it },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            shape = RoundedCornerShape(15.dp),
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Number
            )
        )

        Spacer(modifier = Modifier.height(12.dp))

        Text(
            text = "Kết quả: $result",
            modifier = Modifier.fillMaxWidth(),
            fontSize = 17.sp
        )
    }
}
