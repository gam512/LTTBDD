package com.example.b1_btvn_t6

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Checklist
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val Blue = Color(0xFF395CE5)
private val Background = Color(0xFFF6F5FA)
private val Dark = Color(0xFF22232B)
private val Gray = Color(0xFF858793)
private val LightBlue = Color(0xFFE9EEFF)
private val LightOrange = Color(0xFFFAEBDD)

@Composable
fun LoginScreen(
    loading: Boolean,
    onGoogle: () -> Unit,
    onGuest: () -> Unit
) {
    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
            .padding(horizontal = 26.dp)
    ) {
        val screenHeight = maxHeight

        Column(
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(top = screenHeight * 0.28f)
        ) {
            Box(
                modifier = Modifier
                    .size(62.dp)
                    .background(
                        Blue,
                        RoundedCornerShape(15.dp)
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    Icons.Filled.Checklist,
                    contentDescription = "UTH Todo",
                    tint = Color.White,
                    modifier = Modifier.size(37.dp)
                )
            }

            Spacer(Modifier.height(22.dp))

            Text(
                "Chào mừng đến với\nUTH Todo",
                fontSize = 26.sp,
                lineHeight = 30.sp,
                fontWeight = FontWeight.ExtraBold,
                color = Dark
            )

            Spacer(Modifier.height(10.dp))

            Text(
                "Đăng nhập để lưu công việc và đồng bộ\n" +
                        "trên mọi thiết bị của bạn.",
                fontSize = 12.sp,
                lineHeight = 18.sp,
                color = Gray
            )
        }

        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 22.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            OutlinedButton(
                onClick = onGoogle,
                enabled = !loading,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
                shape = RoundedCornerShape(10.dp),
                border = BorderStroke(
                    1.dp,
                    Color(0xFFE4E4E9)
                ),
                colors = ButtonDefaults.outlinedButtonColors(
                    containerColor = Color.White
                )
            ) {
                Box(
                    modifier = Modifier
                        .size(20.dp)
                        .border(
                            1.dp,
                            Color.LightGray,
                            CircleShape
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        "G",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = Blue
                    )
                }

                Spacer(Modifier.width(10.dp))

                Text(
                    if (loading) "Đang đăng nhập..."
                    else "Tiếp tục với Google",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = Dark
                )
            }

            Spacer(Modifier.height(12.dp))

            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                HorizontalDivider(
                    modifier = Modifier.weight(1f),
                    color = Color(0xFFEDEDF1)
                )

                Text(
                    "hoặc",
                    modifier = Modifier.padding(horizontal = 12.dp),
                    fontSize = 10.sp,
                    color = Gray
                )

                HorizontalDivider(
                    modifier = Modifier.weight(1f),
                    color = Color(0xFFEDEDF1)
                )
            }

            TextButton(
                onClick = onGuest,
                enabled = !loading
            ) {
                Text(
                    "Dùng thử không cần tài khoản",
                    color = Blue,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }

            Spacer(Modifier.height(12.dp))

            Text(
                "Khi tiếp tục, bạn đồng ý với Điều khoản sử dụng và Chính\n" +
                        "sách quyền riêng tư của UTH Todo.",
                fontSize = 9.sp,
                lineHeight = 14.sp,
                textAlign = TextAlign.Center,
                color = Gray
            )
        }
    }
}