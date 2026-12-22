package com.mahdidavar.expensesmanagement.feature.auth.screen

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import com.mahdidavar.expensesmanagement.R
import com.mahdidavar.expensesmanagement.core.design.theme.LocalAppColors
import com.mahdidavar.expensesmanagement.core.design.theme.negare
import com.mahdidavar.expensesmanagement.core.design.theme.roosta
import com.mahdidavar.expensesmanagement.core.design.theme.yekan
import com.mahdidavar.expensesmanagement.feature.auth.presentation.viewModel.SplashViewModel
import com.mahdidavar.expensesmanagement.feature.profile.presentation.viewModel.UserViewModel
import com.mahdidavar.expensesmanagement.navigation.Routes
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.first

@Composable
fun SplashScreen(
    navController: NavHostController,
    viewModel: SplashViewModel = hiltViewModel(),
    userViewModel: UserViewModel = hiltViewModel()
) {
    val user by userViewModel.getUser().collectAsStateWithLifecycle(null)

    val colors = LocalAppColors.current

    var startAnimation by remember {
        mutableStateOf(false)
    }

    LaunchedEffect(Unit) {
        startAnimation = true
    }

    val logoAlpha by animateFloatAsState(
        targetValue = if (startAnimation) 1f else 0f,
        animationSpec = tween(
            durationMillis = 800,
            delayMillis = 100
        ),
        label = "logoAlpha"
    )

    val logoScale by animateFloatAsState(
        targetValue = if (startAnimation) 1f else 0.75f,
        animationSpec = tween(
            durationMillis = 800,
            delayMillis = 100
        ),
        label = "logoScale"
    )

    val titleAlpha by animateFloatAsState(
        targetValue = if (startAnimation) 1f else 0f,
        animationSpec = tween(
            durationMillis = 600,
            delayMillis = 350
        ),
        label = "TitleAlpha"
    )

    val subtitleAlpha by animateFloatAsState(
        targetValue = if (startAnimation) 1f else 0f,
        animationSpec = tween(
            durationMillis = 600,
            delayMillis = 550
        ),
        label = "SubtitleAlpha"
    )

    val loadingAlpha by animateFloatAsState(
        targetValue = if (startAnimation) 1f else 0f,
        animationSpec = tween(
            durationMillis = 500,
            delayMillis = 750
        ),
        label = "loadingAlpha"
    )

    LaunchedEffect(Unit) {

        // خواندن وضعیت ورود هم‌زمان با انیمیشن
        val loginStatus = async {
            try {
                viewModel.userIsLoggedIn()
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                // در صورت خطای DataStore،
                // کاربر به صفحه Login هدایت می‌شود.
                false
            }
        }

        // انتظار تا پایان انیمیشن Splash
        snapshotFlow {
            loadingAlpha >= 1f
        }.first { it }

        // دریافت نتیجه وضعیت ورود
        val isLoggedIn = loginStatus.await()

        // انتقال به صفحه مناسب
        navController.navigate(
            if (isLoggedIn) Routes.HomePage
            else Routes.LoginPage
        ) {
            popUpTo(Routes.SplashPage) {
                inclusive = true
            }
        }
    }
    BoxWithConstraints(
        modifier = Modifier.Companion
            .fillMaxSize()
            .background(colors.background)
    ) {
        val compactLayout = maxHeight < 680.dp

        val logoHeight = if (compactLayout) 200.dp else 320.dp

        SplashWaveBackground()

        Column(
            modifier = Modifier.Companion
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(
                    horizontal = 24.dp,
                    vertical = if (compactLayout) 16.dp else 32.dp
                ),
            horizontalAlignment = Alignment.Companion.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Image(
                painter = painterResource(R.drawable.logo_with_pedestal),
                contentDescription = null,
                modifier = Modifier.Companion
                    .fillMaxWidth(0.95f)
                    .height(height = logoHeight)
                    .graphicsLayer {
                        alpha = logoAlpha
                        scaleX = logoScale
                        scaleY = logoScale
                    },
                contentScale = ContentScale.Companion.Fit
            )
            Spacer(Modifier.Companion.height(height = if (compactLayout) 16.dp else 20.dp))
            Text(
                text = "مدیریت هزینه‌ها",
                fontFamily = roosta,
                fontSize = 30.sp,
                fontWeight = FontWeight.Companion.ExtraBold,
                color = colors.textPrimary,
                textAlign = TextAlign.Companion.Center,
                modifier = Modifier.Companion.graphicsLayer {
                    alpha = titleAlpha
                }
            )
            Spacer(Modifier.Companion.height(8.dp))
            Text(
                text = "برنامه‌ای هوشمند برای مدیریت بهتر امور مالی",
                fontSize = if (compactLayout) 16.sp else 20.sp,
                fontFamily = negare,
                color = colors.textSecondary,
                textAlign = TextAlign.Companion.Center,
                modifier = Modifier.Companion.graphicsLayer {
                    alpha = subtitleAlpha
                }
            )
            Spacer(Modifier.Companion.height(height = if (compactLayout) 28.dp else 45.dp))
            CircularProgressIndicator(
                modifier = Modifier.Companion
                    .size(43.dp)
                    .graphicsLayer {
                        alpha = loadingAlpha
                    },
                color = colors.primary,
                trackColor = colors.border,
                strokeWidth = 5.dp
            )
            Spacer(Modifier.Companion.height(18.dp))
            Text(
                text = user?.username
                    ?.takeIf { it.isNotBlank() }
                    ?.let { "خوش آمدید، $it" }
                    ?: "به برنامه خوش آمدید",
                fontSize = 17.sp,
                fontWeight = FontWeight.Companion.SemiBold,
                fontFamily = yekan,
                color = colors.primary,
                textAlign = TextAlign.Companion.Center
            )
        }
    }
}


@Composable
private fun SplashWaveBackground() {

    val colors = LocalAppColors.current

    Canvas(
        modifier = Modifier.Companion.fillMaxSize()
    ) {
        val w = size.width
        val h = size.height

        // موج بنفش بالای صفحه
        val topWave = Path().apply {
            moveTo(0f, 0f)
            lineTo(w, 0f)
            lineTo(w, h * 0.10f)

            cubicTo(
                w * 0.72f, h * 0.22f,
                w * 0.35f, h * 0.08f,
                0f, h * 0.25f
            )

            close()
        }

        drawPath(
            path = topWave,
            brush = Brush.Companion.linearGradient(
                colors = listOf(
                    colors.primaryDark.copy(alpha = 0.58f),
                    colors.primary.copy(alpha = 0.32f),
                    colors.primary.copy(alpha = 0.08f),
                ),
                start = Offset.Companion.Zero,
                end = Offset(w * 0.85f, h * 0.3f)
            )
        )

        // لایه دوم موج بالایی
        val topAccent = Path().apply {
            moveTo(0f, h * 0.13f)

            cubicTo(
                w * 0.25f, h * 0.05f,
                w * 0.40f, h * 0.20f,
                w * 0.62f, 0f
            )

            lineTo(0f, 0f)
            close()
        }

        drawPath(
            path = topAccent,
            color = colors.primary.copy(alpha = 0.22f)
        )

        // دایره‌های تزئینی محو
        drawCircle(
            color = colors.primary.copy(alpha = 0.07f),
            radius = w * 0.055f,
            center = Offset(w * 0.08f, h * 0.38f)
        )

        drawCircle(
            color = colors.primary.copy(alpha = 0.045f),
            radius = w * 0.12f,
            center = Offset(w * 0.92f, h * 0.53f)
        )

        // موج اصلی پایین
        val bottomWave = Path().apply {
            moveTo(0f, h * 0.87f)

            cubicTo(
                w * 0.23f, h * 0.78f,
                w * 0.43f, h * 0.96f,
                w * 0.64f, h * 0.88f
            )

            cubicTo(
                w * 0.80f, h * 0.82f,
                w * 0.90f, h * 0.81f,
                w, h * 0.85f
            )

            lineTo(w, h)
            lineTo(0f, h)
            close()
        }

        drawPath(
            path = bottomWave,
            brush = Brush.Companion.linearGradient(
                colors = listOf(
                    colors.primaryDark,
                    colors.primary,
                    colors.success
                ),
                start = Offset(0f, h * 0.84f),
                end = Offset(w, h)
            )
        )

        // موج دوم با شفافیت بیشتر
        val bottomAccent = Path().apply {
            moveTo(0f, h * 0.93f)

            cubicTo(
                w * 0.25f, h * 0.86f,
                w * 0.45f, h * 0.99f,
                w * 0.68f, h * 0.92f
            )

            cubicTo(
                w * 0.83f, h * 0.87f,
                w * 0.92f, h * 0.89f,
                w, h * 0.92f
            )

            lineTo(w, h)
            lineTo(0f, h)
            close()
        }

        drawPath(
            path = bottomAccent,
            brush = Brush.Companion.linearGradient(
                colors = listOf(
                    colors.primary.copy(alpha = 0.85f),
                    colors.success.copy(alpha = 0.75f)
                ),
                start = Offset(0f, h * 0.90f),
                end = Offset(w, h)
            )
        )
    }
}