package com.example.b1_btvn_t4

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import kotlinx.coroutines.delay

private val Blue = Color(0xFF395BDF)
private val LightBlue = Color(0xFFEDF1FF)
private val Dark = Color(0xFF171717)
private val Gray = Color(0xFF777777)

@Composable
fun TodoApp(repository: TodoRepository) {
    val navController = rememberNavController()
    val pages = repository.onboarding
    val homeRoute = repository.home.route

    NavHost(navController = navController, startDestination = repository.splash.route) {
        composable(repository.splash.route) {
            SplashScreen(repository.splash)
            LaunchedEffect(Unit) {
                delay(repository.splash.durationMillis)
                navController.navigate(pages.first().route) {
                    popUpTo(repository.splash.route) { inclusive = true }
                    launchSingleTop = true
                }
            }
        }
        pages.forEachIndexed { index, page ->
            composable(page.route) {
                OnboardingScreen(
                    page = page,
                    appInfo = repository.appInfo,
                    totalPages = pages.size,
                    categories = repository.categories,
                    reminder = repository.reminder,
                    onNext = {
                        if (index == pages.lastIndex) {
                            navController.navigate(homeRoute) {
                                popUpTo(pages.first().route) { inclusive = true }
                                launchSingleTop = true
                            }
                        } else {
                            navController.navigate(pages[index + 1].route) {
                                launchSingleTop = true
                            }
                        }
                    },
                    onSkip = {
                        navController.navigate(homeRoute) {
                            popUpTo(pages.first().route) { inclusive = true }
                            launchSingleTop = true
                        }
                    }
                )
            }
        }
        composable(homeRoute) {
            HomeScreen(repository.home)
        }
    }
}

@Composable
private fun SplashScreen(page: SplashPage) {
    Box(
        modifier = Modifier.fillMaxSize().background(Blue),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            TodoLogo(true)
            Spacer(Modifier.height(18.dp))
            Text(page.title, color = Color.White, fontSize = 30.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(8.dp))
            Text(page.description, color = Color.White, fontSize = 12.sp)
        }
        Column(
            modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 30.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(Modifier.width(50.dp).height(3.dp).background(Color.White))
            Spacer(Modifier.height(8.dp))
            Text(page.version, color = Color.White, fontSize = 10.sp)
        }
    }
}


@Composable
private fun TodoLogo(large: Boolean) {
    val logoSize = if (large) 90.dp else 26.dp

    Box(
        modifier = Modifier
            .size(logoSize)
            .clip(RoundedCornerShape(if (large) 20.dp else 6.dp))
            .background(if (large) Color.White else Blue),
        contentAlignment = Alignment.Center
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(
                if (large) 9.dp else 3.dp
            )
        ) {
            repeat(2) { index ->
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(
                        if (large) 7.dp else 3.dp
                    )
                ) {
                    Box(
                        modifier = Modifier
                            .size(if (large) 16.dp else 6.dp)
                            .clip(CircleShape)
                            .background(
                                if (large && index == 1) Color.LightGray
                                else if (large) Blue
                                else Color.White
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        if (index == 0) {
                            Canvas(
                                modifier = Modifier.fillMaxSize()
                            ) {
                                val canvasWidth = size.width
                                val canvasHeight = size.height
                                val lineColor =
                                    if (large) Color.White else Blue
                                val lineStroke =
                                    if (large) 1.8.dp.toPx() else 0.8.dp.toPx()

                                drawLine(
                                    color = lineColor,
                                    start = Offset(
                                        canvasWidth * 0.24f,
                                        canvasHeight * 0.50f
                                    ),
                                    end = Offset(
                                        canvasWidth * 0.43f,
                                        canvasHeight * 0.68f
                                    ),
                                    strokeWidth = lineStroke,
                                    cap = StrokeCap.Round
                                )

                                drawLine(
                                    color = lineColor,
                                    start = Offset(
                                        canvasWidth * 0.43f,
                                        canvasHeight * 0.68f
                                    ),
                                    end = Offset(
                                        canvasWidth * 0.76f,
                                        canvasHeight * 0.30f
                                    ),
                                    strokeWidth = lineStroke,
                                    cap = StrokeCap.Round
                                )
                            }
                        }
                    }

                    Box(
                        modifier = Modifier
                            .width(if (large) 32.dp else 10.dp)
                            .height(if (large) 6.dp else 2.dp)
                            .clip(RoundedCornerShape(5.dp))
                            .background(
                                if (large) Blue else Color.White
                            )
                    )
                }
            }
        }
    }
}

@Composable
private fun OnboardingScreen(
    page: OnboardingPage,
    appInfo: TodoAppInfo,
    totalPages: Int,
    categories: List<TodoCategory>,
    reminder: TodoReminder,
    onNext: () -> Unit,
    onSkip: () -> Unit
) {
    Column(
        modifier = Modifier.fillMaxSize().background(Color.White)
            .padding(horizontal = 24.dp).padding(top = 24.dp, bottom = 20.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                TodoLogo(false)
                Text(appInfo.name, fontWeight = FontWeight.SemiBold, fontSize = 15.sp, color = Dark)
            }
            TextButton(onClick = onSkip) {
                Text(appInfo.skipText, color = Gray, fontSize = 12.sp)
            }
        }

        Spacer(Modifier.weight(1f))
        Box(
            modifier = Modifier.fillMaxWidth().height(230.dp),
            contentAlignment = Alignment.Center
        ) {
            Box(
                modifier = Modifier.size(205.dp).clip(RoundedCornerShape(24.dp)).background(LightBlue),
                contentAlignment = Alignment.Center
            ) {
                when (page.illustration) {
                    IllustrationType.CHECKLIST -> ChecklistPicture()
                    IllustrationType.CATEGORY -> CategoryPicture(categories)
                    IllustrationType.BELL -> BellPicture(reminder)
                }
            }
        }
        Spacer(Modifier.weight(1f))
        Text(page.title, fontSize = 23.sp, lineHeight = 29.sp, fontWeight = FontWeight.Bold, color = Dark)
        Spacer(Modifier.height(12.dp))
        Text(page.description, fontSize = 14.sp, lineHeight = 20.sp, color = Gray)
        Spacer(Modifier.height(24.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
            repeat(totalPages) { index ->
                Box(
                    Modifier.width(if (index == page.index) 23.dp else 7.dp).height(5.dp)
                        .clip(RoundedCornerShape(5.dp))
                        .background(if (index == page.index) Blue else Color.LightGray)
                )
            }
        }
        Spacer(Modifier.height(18.dp))
        Button(
            onClick = onNext,
            modifier = Modifier.fillMaxWidth().height(52.dp),
            shape = RoundedCornerShape(10.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Blue)
        ) {
            Text(page.buttonText, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
        }
    }
}

@Composable
private fun ChecklistPicture() {
    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        repeat(3) { index ->
            Row(
                modifier = Modifier.fillMaxWidth().height(42.dp)
                    .clip(RoundedCornerShape(10.dp)).background(Color.White).padding(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier.size(17.dp)
                        .border(1.dp, if (index == 0) Blue else Color.LightGray, RoundedCornerShape(5.dp))
                        .background(if (index == 0) Blue else Color.White, RoundedCornerShape(5.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    if (index == 0) Text("✓", color = Color.White, fontSize = 11.sp)
                }
                Spacer(Modifier.width(12.dp))
                Box(
                    Modifier.width(if (index == 1) 85.dp else 105.dp).height(5.dp)
                        .background(Color(0xFFE0E0E0), RoundedCornerShape(5.dp))
                )
            }
        }
    }
}

@Composable
private fun CategoryPicture(categories: List<TodoCategory>) {
    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        categories.forEachIndexed { index, category ->
            Column(
                modifier = Modifier.fillMaxWidth().height(64.dp)
                    .background(Color.White, RoundedCornerShape(11.dp)).padding(12.dp)
            ) {
                Text(
                    category.name,
                    color = if (index == 0) Blue else Color(0xFFB88C32),
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 12.sp
                )
                Spacer(Modifier.height(9.dp))
                Box(Modifier.width(115.dp).height(5.dp).background(Color.LightGray, RoundedCornerShape(5.dp)))
            }
        }
    }
}

@Composable
private fun BellPicture(reminder: TodoReminder) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(15.dp)
    ) {
        Box(
            modifier = Modifier.size(68.dp).background(Color.White, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Canvas(Modifier.size(40.dp)) {
                val w = size.width
                val h = size.height
                val bell = Path().apply {
                    moveTo(w * .20f, h * .72f)
                    lineTo(w * .30f, h * .57f)
                    lineTo(w * .30f, h * .37f)
                    cubicTo(w * .30f, h * .10f, w * .70f, h * .10f, w * .70f, h * .37f)
                    lineTo(w * .70f, h * .57f)
                    lineTo(w * .80f, h * .72f)
                    close()
                }
                drawPath(bell, color = Blue, style = Stroke(width = 2.5.dp.toPx(), cap = StrokeCap.Round))
                drawLine(
                    Blue,
                    Offset(w * .43f, h * .83f),
                    Offset(w * .57f, h * .83f),
                    strokeWidth = 2.5.dp.toPx(),
                    cap = StrokeCap.Round
                )
            }
        }
        Box(
            Modifier.background(Color.White, RoundedCornerShape(9.dp))
                .padding(horizontal = 13.dp, vertical = 10.dp)
        ) {
            Text(reminder.message, fontSize = 11.sp, color = Dark)
        }
    }
}

@Composable
private fun HomeScreen(page: HomePage) {
    Column(
        modifier = Modifier.fillMaxSize().background(Color.White).padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(page.title, fontSize = 30.sp, fontWeight = FontWeight.Bold, color = Blue)
        Spacer(Modifier.height(16.dp))
        Text(page.description, textAlign = TextAlign.Center)
    }
}
