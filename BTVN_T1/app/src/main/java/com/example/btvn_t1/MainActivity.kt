package com.example.btvn_t1

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            MaterialTheme {
                ProfileScreen()
            }
        }
    }
}

@Composable
fun ProfileScreen() {

    val teal = Color(0xFF008577)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF5F9FC))
            .systemBarsPadding()
    ) {

        // Hai nút phía trên
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(
                    horizontal = 20.dp,
                    vertical = 20.dp
                ),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {

            // Nút quay lại
            IconButton(
                onClick = {},
                modifier = Modifier
                    .size(44.dp)
                    .background(
                        Color.Transparent,
                        RoundedCornerShape(6.dp)
                    )
                    .border(
                        1.dp,
                        Color.LightGray,
                        RoundedCornerShape(6.dp)
                    )
            ) {
                Icon(
                    imageVector = Icons.Default.ArrowBack,
                    contentDescription = "Quay lại",
                    tint = Color.Black,
                    modifier = Modifier.size(20.dp)
                )
            }

            // Nút chỉnh sửa
            IconButton(
                onClick = {},
                modifier = Modifier
                    .size(44.dp)
                    .background(
                        Color.Transparent,
                        RoundedCornerShape(6.dp)
                    )
                    .border(
                        1.dp,
                        Color.LightGray,
                        RoundedCornerShape(6.dp)
                    )
            ) {
                Icon(
                    imageVector = Icons.Default.Edit,
                    contentDescription = "Chỉnh sửa",
                    tint = teal,
                    modifier = Modifier.size(20.dp)
                )
            }
        }

        // Thông tin sinh viên
        Column(
            modifier = Modifier
                .align(Alignment.Center)
                .padding(horizontal = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {

            // Ảnh đại diện
            Image(
                painter = painterResource(
                    id = R.drawable.avatar
                ),
                contentDescription = "Ảnh đại diện",
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(180.dp)
                    .clip(CircleShape)
            )

            Spacer(modifier = Modifier.height(20.dp))

            // Họ và tên
            Text(
                text = "Nguyễn Thị Hồng Gấm",
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
                color = Color(0xFF212121)
            )

            Spacer(modifier = Modifier.height(6.dp))

            // Mã số sinh viên
            Text(
                text = "SV079306039691",
                fontSize = 22.sp,
                fontWeight = FontWeight.Normal,
                color = Color(0xFF757575),
                textAlign = TextAlign.Center
            )
        }
    }
}