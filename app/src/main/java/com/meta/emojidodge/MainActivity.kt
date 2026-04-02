package com.meta.emojidodge

import android.os.Bundle
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.key
import androidx.compose.runtime.setValue
import androidx.compose.runtime.getValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.tween
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp as colorLerp
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.meta.emojidodge.ui.theme.EmojiDodgeTheme
import kotlinx.coroutines.isActive
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min
import kotlin.random.Random
import kotlin.math.sin
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            EmojiDodgeTheme {
                Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
                    EmojiDodgeApp()
                }
            }
        }
    }
}

private enum class ScreenState {
    Home,
    Game,
    GameOver,
}

@Composable
private fun EmojiDodgeApp() {
    val screenState = remember { mutableStateOf(ScreenState.Home) }
    val finalScore = remember { mutableIntStateOf(0) }
    val gameSession = remember { mutableIntStateOf(0) }

    Box(modifier = Modifier.fillMaxSize()) {
        AnimatedVisibility(
            visible = screenState.value == ScreenState.Home,
            enter = fadeIn(tween(250)),
            exit = fadeOut(tween(150))
        ) {
            HomeScreen(
                onStart = {
                    gameSession.intValue += 1
                    screenState.value = ScreenState.Game
                }
            )
        }

        AnimatedVisibility(
            visible = screenState.value == ScreenState.Game,
            enter = fadeIn(tween(150)),
            exit = fadeOut(tween(150))
        ) {
            key(gameSession.intValue) {
                GameScreen(
                    onGameOver = { score ->
                        finalScore.intValue = score
                        screenState.value = ScreenState.GameOver
                    }
                )
            }
        }

        AnimatedVisibility(
            visible = screenState.value == ScreenState.GameOver,
            enter = fadeIn(tween(200)),
            exit = fadeOut(tween(150))
        ) {
            GameOverScreen(
                score = finalScore.intValue,
                onPlayAgain = {
                    gameSession.intValue += 1
                    screenState.value = ScreenState.Game
                },
                onBackHome = { screenState.value = ScreenState.Home }
            )
        }
    }
}

@Composable
private fun HomeScreen(onStart: () -> Unit) {
    val gradient = Brush.verticalGradient(
        0f to Color(0xFF0F2027),
        0.5f to Color(0xFF203A43),
        1f to Color(0xFF2C5364)
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(gradient)
            .padding(24.dp)
    ) {
        Column(
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.fillMaxSize()
        ) {
            Text(
                text = "Emoji Dodge",
                fontSize = 38.sp,
                fontWeight = FontWeight.Black,
                color = Color.White
            )
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = "Avoid the falling emojis and survive as long as you can.",
                textAlign = TextAlign.Center,
                fontSize = 16.sp,
                color = Color(0xFFDCE7EC),
                modifier = Modifier.padding(horizontal = 8.dp)
            )
            Spacer(modifier = Modifier.height(28.dp))
            Button(
                onClick = onStart,
                shape = RoundedCornerShape(14.dp),
                contentPadding = PaddingValues(horizontal = 32.dp, vertical = 14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFFC857))
            ) {
                Text(
                    text = "Start Game",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = Color(0xFF1B1B1B)
                )
            }
        }

        Row(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(top = 8.dp)
        ) {
            Text(text = "😈", fontSize = 24.sp)
            Spacer(modifier = Modifier.width(6.dp))
            Text(text = "🎯", fontSize = 24.sp)
        }
    }
}

private data class Obstacle(
    val id: Int,
    val emoji: String,
    val x: Float,
    val y: Float,
    val speed: Float
)

private data class Bubble(
    val x: Float,
    val size: Float,
    val speed: Float,
    val alpha: Float
)

private data class BlastTarget(
    val emoji: String,
    val x: Float,
    val y: Float,
    val driftX: Float,
    val driftY: Float,
    val spin: Float
)

private data class Cloud(
    val startX: Float,
    val y: Float,
    val scale: Float,
    val speed: Float
)

private data class SkyPalette(
    val top: Color,
    val middle: Color,
    val bottom: Color,
    val horizonGlow: Color,
    val cloudColor: Color,
    val starAlpha: Float
)

private fun skyPaletteFor(progress: Float): SkyPalette {
    val dawn = SkyPalette(
        top = Color(0xFF4568A8),
        middle = Color(0xFF87B4E8),
        bottom = Color(0xFFFFC897),
        horizonGlow = Color(0xFFFFD8B4),
        cloudColor = Color(0xFFF9FCFF),
        starAlpha = 0.08f
    )
    val day = SkyPalette(
        top = Color(0xFF5FB8FF),
        middle = Color(0xFF8FD3FF),
        bottom = Color(0xFFD8F0FF),
        horizonGlow = Color(0x66FFF0B8),
        cloudColor = Color(0xFFFFFFFF),
        starAlpha = 0f
    )
    val sunset = SkyPalette(
        top = Color(0xFF4F63B8),
        middle = Color(0xFFFF8A65),
        bottom = Color(0xFFFFC56E),
        horizonGlow = Color(0x88FFB067),
        cloudColor = Color(0xFFFFF1E8),
        starAlpha = 0.12f
    )
    val night = SkyPalette(
        top = Color(0xFF06152E),
        middle = Color(0xFF0E2F59),
        bottom = Color(0xFF1D4470),
        horizonGlow = Color(0x444C7BB8),
        cloudColor = Color(0xFFB7C7E4),
        starAlpha = 0.95f
    )

    return when {
        progress < 0.25f -> lerpSkyPalette(dawn, day, progress / 0.25f)
        progress < 0.5f -> lerpSkyPalette(day, sunset, (progress - 0.25f) / 0.25f)
        progress < 0.75f -> lerpSkyPalette(sunset, night, (progress - 0.5f) / 0.25f)
        else -> lerpSkyPalette(night, dawn, (progress - 0.75f) / 0.25f)
    }
}

private fun lerpSkyPalette(start: SkyPalette, end: SkyPalette, progress: Float): SkyPalette {
    return SkyPalette(
        top = colorLerp(start.top, end.top, progress),
        middle = colorLerp(start.middle, end.middle, progress),
        bottom = colorLerp(start.bottom, end.bottom, progress),
        horizonGlow = colorLerp(start.horizonGlow, end.horizonGlow, progress),
        cloudColor = colorLerp(start.cloudColor, end.cloudColor, progress),
        starAlpha = start.starAlpha + ((end.starAlpha - start.starAlpha) * progress)
    )
}

@Composable
private fun GameScreen(onGameOver: (Int) -> Unit) {
    val obstacleEmojis = remember {
        listOf("😈", "💣", "👾", "🔥", "⚡", "🧨", "💀", "🪐")
    }

    val obstacles = remember { mutableStateOf(listOf<Obstacle>()) }
    val bubbles = remember {
        List(12) {
            Bubble(
                x = Random.nextFloat(),
                size = Random.nextFloat() * 0.6f + 0.2f,
                speed = Random.nextFloat() * 0.18f + 0.08f,
                alpha = Random.nextFloat() * 0.2f + 0.08f
            )
        }
    }
    val clouds = remember {
        listOf(
            Cloud(startX = -0.15f, y = 0.16f, scale = 1.2f, speed = 0.020f),
            Cloud(startX = 0.20f, y = 0.22f, scale = 0.9f, speed = 0.015f),
            Cloud(startX = 0.58f, y = 0.13f, scale = 1.05f, speed = 0.018f)
        )
    }
    val score = remember { mutableIntStateOf(0) }
    val timeAliveMs = remember { mutableLongStateOf(0L) }
    val playerX = remember { mutableFloatStateOf(0.5f) }
    val lastSpawnMs = remember { mutableLongStateOf(0L) }
    val lives = remember { mutableIntStateOf(3) }
    val lastHitMs = remember { mutableLongStateOf(0L) }
    val shakeOffset = remember { Animatable(0f) }
    val hitFlash = remember { Animatable(0f) }
    val nextBlastReadyScore = remember { mutableIntStateOf(0) }
    val blastStartMs = remember { mutableLongStateOf(-1L) }
    val blastTargets = remember { mutableStateOf(listOf<BlastTarget>()) }
    val blastDurationMs = 650L
    val scope = rememberCoroutineScope()

    val isGameOver = remember { mutableStateOf(false) }
    val density = LocalDensity.current
    val context = LocalContext.current
    val blastReady = score.intValue >= nextBlastReadyScore.intValue
    val blastPointsRemaining = (nextBlastReadyScore.intValue - score.intValue).coerceAtLeast(0)
    val skyCycleMs = 85_000L
    val skyProgress = (timeAliveMs.longValue % skyCycleMs).toFloat() / skyCycleMs.toFloat()
    val skyPalette = skyPaletteFor(skyProgress)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(skyPalette.top, skyPalette.middle, skyPalette.bottom)
                )
            )
            .offset {
                val x = (Random.nextInt(-6, 6) * shakeOffset.value).toInt()
                val y = (Random.nextInt(-6, 6) * shakeOffset.value).toInt()
                IntOffset(x, y)
            }
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            BoxWithConstraints(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .pointerInput(Unit) {
                        detectTapGestures { offset ->
                            val width = size.width.toFloat()
                            val step = 0.12f
                            if (offset.x < width / 2f) {
                                playerX.floatValue = (playerX.floatValue - step).coerceIn(0.08f, 0.92f)
                            } else {
                                playerX.floatValue = (playerX.floatValue + step).coerceIn(0.08f, 0.92f)
                            }
                        }
                    }
                    .pointerInput(Unit) {
                        detectDragGestures { change, dragAmount ->
                            change.consume()
                            val width = size.width.toFloat()
                            val newX = (playerX.floatValue * width + dragAmount.x) / width
                            playerX.floatValue = newX.coerceIn(0.08f, 0.92f)
                        }
                    }
            ) {
                val widthPx = constraints.maxWidth.toFloat()
                val heightPx = constraints.maxHeight.toFloat()
                val playerSize = 44.dp
                val obstacleSize = 34.dp
                val playerSizePx = with(density) { playerSize.toPx() }
                val obstacleSizePx = with(density) { obstacleSize.toPx() }
                val playerY = heightPx - playerSizePx * 1.5f
                val timeSeconds = timeAliveMs.longValue / 1000f
                val blastActive = blastStartMs.longValue >= 0L &&
                    timeAliveMs.longValue - blastStartMs.longValue <= blastDurationMs
                val blastProgress = if (blastActive) {
                    ((timeAliveMs.longValue - blastStartMs.longValue).toFloat() / blastDurationMs).coerceIn(0f, 1f)
                } else {
                    0f
                }
                val sunGlowRadiusPx = with(density) { 52.dp.toPx() }
                val sunCoreRadiusPx = with(density) { 22.dp.toPx() }
                val moonGlowRadiusPx = with(density) { 44.dp.toPx() }
                val moonCoreRadiusPx = with(density) { 16.dp.toPx() }
                val sunProgress = (skyProgress / 0.5f).coerceIn(0f, 1f)
                val moonProgress = ((skyProgress - 0.5f) / 0.5f).coerceIn(0f, 1f)
                val sunAlpha = (1f - (abs(skyProgress - 0.24f) / 0.30f)).coerceIn(0f, 1f)
                val moonAlpha = (1f - (abs(skyProgress - 0.76f) / 0.28f)).coerceIn(0f, 1f)

                if (sunAlpha > 0.01f) {
                    val sunX = widthPx * (0.12f + (sunProgress * 0.76f))
                    val sunY = heightPx * (0.62f - (0.34f * sin((sunProgress * PI).toFloat())))
                    Box(
                        modifier = Modifier
                            .offset {
                                IntOffset(
                                    (sunX - sunGlowRadiusPx).toInt(),
                                    (sunY - sunGlowRadiusPx).toInt()
                                )
                            }
                            .size(104.dp)
                            .background(
                                Brush.radialGradient(
                                    listOf(
                                        Color(0xFFFFF5B1).copy(alpha = 0.48f * sunAlpha),
                                        Color.Transparent
                                    )
                                ),
                                CircleShape
                            )
                    )
                    Box(
                        modifier = Modifier
                            .offset {
                                IntOffset(
                                    (sunX - sunCoreRadiusPx).toInt(),
                                    (sunY - sunCoreRadiusPx).toInt()
                                )
                            }
                            .size(44.dp)
                            .background(
                                Color(0xFFFFE07A).copy(alpha = sunAlpha),
                                CircleShape
                            )
                    )
                }

                if (moonAlpha > 0.01f) {
                    val moonX = widthPx * (0.14f + (moonProgress * 0.72f))
                    val moonY = heightPx * (0.60f - (0.30f * sin((moonProgress * PI).toFloat())))
                    Box(
                        modifier = Modifier
                            .offset {
                                IntOffset(
                                    (moonX - moonGlowRadiusPx).toInt(),
                                    (moonY - moonGlowRadiusPx).toInt()
                                )
                            }
                            .size(88.dp)
                            .background(
                                Brush.radialGradient(
                                    listOf(
                                        Color(0x99DCEBFF).copy(alpha = 0.34f * moonAlpha),
                                        Color.Transparent
                                    )
                                ),
                                CircleShape
                            )
                    )
                    Box(
                        modifier = Modifier
                            .offset {
                                IntOffset(
                                    (moonX - moonCoreRadiusPx).toInt(),
                                    (moonY - moonCoreRadiusPx).toInt()
                                )
                            }
                            .size(32.dp)
                            .background(
                                Color(0xFFE9F2FF).copy(alpha = moonAlpha),
                                CircleShape
                            )
                    )
                }

                clouds.forEachIndexed { index, cloud ->
                    val cloudProgress = ((timeSeconds * cloud.speed) + cloud.startX + 1.2f) % 1.4f - 0.2f
                    Text(
                        text = "☁",
                        fontSize = (54f * cloud.scale).sp,
                        color = skyPalette.cloudColor.copy(alpha = (1f - skyPalette.starAlpha) * 0.88f),
                        modifier = Modifier
                            .offset {
                                IntOffset(
                                    (cloudProgress * widthPx).toInt(),
                                    (cloud.y * heightPx + (sin(timeSeconds + index) * 8f)).toInt()
                                )
                            }
                    )
                }

                bubbles.forEachIndexed { index, bubble ->
                    val sizePx = bubble.size * widthPx * 0.35f
                    val travel = heightPx + sizePx * 2f
                    val raw = (timeAliveMs.longValue / 10f) * bubble.speed + index * 180f
                    val y = heightPx - (raw % travel)
                    val x = bubble.x * widthPx
                    val twinkle = 0.6f + 0.4f * sin(timeSeconds + index)
                    Box(
                        modifier = Modifier
                            .offset {
                                IntOffset(
                                    (x - sizePx / 2f).toInt(),
                                    (y - sizePx / 2f).toInt()
                            )
                        }
                        .size(with(density) { sizePx.toDp() })
                        .background(
                            Color.White.copy(alpha = bubble.alpha * twinkle * skyPalette.starAlpha),
                            CircleShape
                        )
                    )
                }

                repeat(6) { index ->
                    val floatY = (sin(timeSeconds * 0.8f + index) * 12f) + 20f
                    val floatX = (index * 0.18f + 0.1f) * widthPx
                    val shimmer = 0.5f + 0.5f * sin(timeSeconds * 1.6f + index)
                    Text(
                        text = "✨",
                        fontSize = 16.sp,
                        color = Color.White.copy(alpha = skyPalette.starAlpha),
                        modifier = Modifier
                            .offset { IntOffset(floatX.toInt(), floatY.toInt()) }
                            .graphicsLayer { alpha = shimmer * skyPalette.starAlpha }
                    )
                }

                Box(
                    modifier = Modifier
                        .offset { IntOffset((widthPx * 0.05f).toInt(), (-heightPx * 0.1f).toInt()) }
                        .size(220.dp)
                        .background(
                            Brush.radialGradient(
                                listOf(skyPalette.horizonGlow.copy(alpha = 0.55f), Color.Transparent)
                            ),
                            CircleShape
                        )
                )

        LaunchedEffect(Unit) {
            var lastFrameNanos = 0L
            while (isActive && !isGameOver.value) {
                val frameNanos = withFrameNanos { it }
                if (lastFrameNanos == 0L) {
                    lastFrameNanos = frameNanos
                    continue
                }
                val deltaMs = (frameNanos - lastFrameNanos) / 1_000_000L
                lastFrameNanos = frameNanos
                timeAliveMs.longValue += deltaMs
                score.intValue = (timeAliveMs.longValue / 100).toInt()

                val difficultyBoost = 1f + (timeAliveMs.longValue / 15000f)
                val baseSpeed = heightPx * 0.35f
                val currentSpeed = baseSpeed * difficultyBoost

                val updated = obstacles.value.map { obstacle ->
                    obstacle.copy(y = obstacle.y + currentSpeed * (deltaMs / 1000f))
                }.filter { obstacle ->
                    obstacle.y < heightPx + obstacleSizePx
                }

                obstacles.value = updated

                val spawnIntervalMs = max(350L, (850L - timeAliveMs.longValue / 20L))
                if (timeAliveMs.longValue - lastSpawnMs.longValue > spawnIntervalMs) {
                    val x = Random.nextFloat().coerceIn(0.1f, 0.9f)
                    val emoji = obstacleEmojis.random()
                    obstacles.value = obstacles.value + Obstacle(
                        id = timeAliveMs.longValue.toInt(),
                        emoji = emoji,
                        x = x * widthPx,
                        y = -obstacleSizePx,
                        speed = currentSpeed
                    )
                    lastSpawnMs.longValue = timeAliveMs.longValue
                }

                val playerCenter = Offset(playerX.floatValue * widthPx, playerY)
                val playerRadius = playerSizePx / 2f
                val hit = obstacles.value.any { obstacle ->
                    val obstacleCenter = Offset(obstacle.x, obstacle.y)
                    val distX = abs(playerCenter.x - obstacleCenter.x)
                    val distY = abs(playerCenter.y - obstacleCenter.y)
                    distX < (playerRadius + obstacleSizePx / 2f) &&
                        distY < (playerRadius + obstacleSizePx / 2f)
                }

                if (hit) {
                    val nowMs = timeAliveMs.longValue
                    if (nowMs - lastHitMs.longValue > 350L) {
                        lastHitMs.longValue = nowMs
                        lives.intValue = (lives.intValue - 1).coerceAtLeast(0)
                        triggerVibration(context)
                        scope.launch {
                            shakeOffset.snapTo(1f)
                            shakeOffset.animateTo(
                                targetValue = 0f,
                                animationSpec = tween(durationMillis = 420)
                            )
                        }
                        scope.launch {
                            hitFlash.snapTo(1f)
                            hitFlash.animateTo(
                                targetValue = 0f,
                                animationSpec = tween(durationMillis = 300)
                            )
                        }

                        obstacles.value = obstacles.value.filterNot { obstacle ->
                            val obstacleCenter = Offset(obstacle.x, obstacle.y)
                            val distX = abs(playerCenter.x - obstacleCenter.x)
                            val distY = abs(playerCenter.y - obstacleCenter.y)
                            distX < (playerRadius + obstacleSizePx / 2f) &&
                                distY < (playerRadius + obstacleSizePx / 2f)
                        }

                        if (lives.intValue == 0) {
                            isGameOver.value = true
                            onGameOver(score.intValue)
                        }
                    }
                }
            }
        }

        Text(
            text = "Score: ${score.intValue}",
            color = Color.White,
            fontSize = 18.sp,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(16.dp)
                .shadow(4.dp, RoundedCornerShape(10.dp))
                .background(Color(0x88000000), RoundedCornerShape(10.dp))
                .padding(horizontal = 12.dp, vertical = 6.dp)
        )

        Row(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(16.dp)
                .background(Color(0x55000000), RoundedCornerShape(14.dp))
                .padding(horizontal = 10.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            repeat(3) { index ->
                Text(
                    text = if (index < lives.intValue) "❤️" else "🤍",
                    fontSize = 16.sp
                )
            }
        }

        Text(
            text = "Drag or tap to dodge",
            color = Color(0xFFE0F2FF),
            fontSize = 12.sp,
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(start = 16.dp, top = 52.dp)
        )

        obstacles.value.forEach { obstacle ->
            val wobble = sin(timeSeconds * 2.2f + obstacle.id * 0.01f) * 6f
            val pulse = 1f + 0.06f * sin(timeSeconds * 3f + obstacle.id * 0.03f)
            Text(
                text = obstacle.emoji,
                fontSize = 26.sp,
                modifier = Modifier
                    .offset {
                        IntOffset(
                            (obstacle.x - obstacleSizePx / 2f).toInt(),
                            (obstacle.y - obstacleSizePx / 2f).toInt()
                        )
                    }
                    .graphicsLayer {
                        rotationZ = wobble
                        scaleX = pulse
                        scaleY = pulse
                    }
            )
        }

        if (blastActive) {
            val heroCenter = Offset(playerX.floatValue * widthPx, playerY)
            val maxRadius = min(widthPx, heightPx) * 0.78f
            Canvas(modifier = Modifier.fillMaxSize()) {
                drawCircle(
                    color = Color(0xFFFFAA33).copy(alpha = 0.28f * (1f - blastProgress)),
                    radius = maxRadius * 0.16f * (1f + blastProgress),
                    center = heroCenter
                )
                drawCircle(
                    color = Color(0xFFFF5A36).copy(alpha = 0.95f * (1f - blastProgress)),
                    radius = maxRadius * 0.09f * (1f + blastProgress * 0.4f),
                    center = heroCenter
                )

                repeat(4) { index ->
                    val waveProgress = (blastProgress + index * 0.10f).coerceIn(0f, 1f)
                    drawCircle(
                        color = if (index % 2 == 0) Color(0xFFFFF2A8) else Color(0xFFFF6438),
                        radius = maxRadius * (0.12f + waveProgress * (0.30f + index * 0.12f)),
                        center = heroCenter,
                        style = Stroke(width = (18f - index * 3f).coerceAtLeast(6f) * (1f - waveProgress * 0.55f))
                    )
                }

                blastTargets.value.forEachIndexed { index, target ->
                    val targetProgress = (blastProgress * 1.25f - index * 0.04f).coerceIn(0f, 1f)
                    if (targetProgress > 0f) {
                        val targetCenter = Offset(target.x, target.y)
                        drawLine(
                            color = Color(0xFFFFE082).copy(alpha = (1f - targetProgress) * 0.95f),
                            start = heroCenter,
                            end = targetCenter,
                            strokeWidth = 18f * (1f - targetProgress * 0.6f)
                        )
                        drawLine(
                            color = Color(0xFFFF5A36).copy(alpha = (1f - targetProgress) * 0.88f),
                            start = heroCenter,
                            end = targetCenter,
                            strokeWidth = 8f * (1f - targetProgress * 0.5f)
                        )
                        drawCircle(
                            color = Color(0xFFFFC54D).copy(alpha = (1f - targetProgress) * 0.85f),
                            radius = 12f + targetProgress * 34f,
                            center = targetCenter,
                            style = Stroke(width = 8f * (1f - targetProgress * 0.5f))
                        )
                        drawCircle(
                            color = Color(0xFFFF3B30).copy(alpha = (1f - targetProgress) * 0.65f),
                            radius = 18f + targetProgress * 54f,
                            center = targetCenter
                        )
                    }
                }
            }

            blastTargets.value.forEachIndexed { index, target ->
                val targetProgress = (blastProgress * 1.2f - index * 0.05f).coerceIn(0f, 1f)
                if (targetProgress > 0f) {
                    val scatterX = target.x + target.driftX * 120f * targetProgress
                    val scatterY = target.y + target.driftY * 140f * targetProgress - 40f * targetProgress
                    Text(
                        text = target.emoji,
                        fontSize = (26f + targetProgress * 18f).sp,
                        modifier = Modifier
                            .offset {
                                IntOffset(
                                    scatterX.toInt(),
                                    scatterY.toInt()
                                )
                            }
                            .graphicsLayer {
                                translationX = -obstacleSizePx / 2f
                                translationY = -obstacleSizePx / 2f
                                rotationZ = target.spin * 280f * targetProgress
                                scaleX = 1f + targetProgress * 1.1f
                                scaleY = 1f + targetProgress * 1.1f
                                alpha = (1f - targetProgress).coerceAtLeast(0f)
                            }
                    )
                }
            }
        }

        PlayerCharacter(
            size = playerSize,
            modifier = Modifier.offset {
                IntOffset(
                    (playerX.floatValue * widthPx - playerSizePx / 2f).toInt(),
                    (playerY - playerSizePx / 2f).toInt()
                )
            }
        )
            }

            ControlBar(
                onLeft = { playerX.floatValue = (playerX.floatValue - 0.12f).coerceIn(0.08f, 0.92f) },
                onRight = { playerX.floatValue = (playerX.floatValue + 0.12f).coerceIn(0.08f, 0.92f) },
                onBlast = {
                    if (blastReady) {
                        nextBlastReadyScore.intValue = score.intValue + 100
                        blastStartMs.longValue = timeAliveMs.longValue
                        blastTargets.value = obstacles.value.map { obstacle ->
                            BlastTarget(
                                emoji = obstacle.emoji,
                                x = obstacle.x,
                                y = obstacle.y,
                                driftX = Random.nextFloat() * 2f - 1f,
                                driftY = -(Random.nextFloat() * 0.9f + 0.25f),
                                spin = if (Random.nextBoolean()) 1f else -1f
                            )
                        }
                        obstacles.value = emptyList()
                        scope.launch {
                            shakeOffset.snapTo(1.4f)
                            shakeOffset.animateTo(
                                targetValue = 0f,
                                animationSpec = tween(durationMillis = 260)
                            )
                        }
                    }
                },
                blastReady = blastReady,
                blastPointsRemaining = blastPointsRemaining
            )
        }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.White.copy(alpha = 0.25f * hitFlash.value))
        )
    }
}

@Composable
private fun ControlBar(
    onLeft: () -> Unit,
    onRight: () -> Unit,
    onBlast: () -> Unit,
    blastReady: Boolean,
    blastPointsRemaining: Int
) {
    val pulse = rememberInfiniteTransition().animateFloat(
        initialValue = 0.98f,
        targetValue = 1.02f,
        animationSpec = infiniteRepeatable(
            animation = tween(1200),
            repeatMode = RepeatMode.Reverse
        )
    )
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 20.dp, vertical = 16.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(
            modifier = Modifier
                .shadow(10.dp, RoundedCornerShape(40.dp))
                .background(Color(0xFF101820), RoundedCornerShape(40.dp))
                .padding(horizontal = 10.dp, vertical = 8.dp)
                .graphicsLayer {
                    scaleX = pulse.value
                    scaleY = pulse.value
                },
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Button(
                onClick = onLeft,
                shape = RoundedCornerShape(30.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1C2A3A)),
                contentPadding = PaddingValues(horizontal = 18.dp, vertical = 6.dp)
            ) {
                Text(text = "◀", color = Color.White, fontWeight = FontWeight.Bold)
            }
            Box(
                modifier = Modifier
                    .width(1.dp)
                    .height(24.dp)
                    .background(Color(0xFF2F3E52))
            )
            Button(
                onClick = onBlast,
                enabled = blastReady,
                shape = RoundedCornerShape(30.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (blastReady) Color(0xFFFF6B6B) else Color(0xFF4A4A4A),
                    disabledContainerColor = Color(0xFF4A4A4A)
                ),
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp)
            ) {
                Text(
                    text = if (blastReady) "Blast" else "+$blastPointsRemaining",
                    color = Color.White,
                    fontWeight = FontWeight.Bold
                )
            }
            Box(
                modifier = Modifier
                    .width(1.dp)
                    .height(24.dp)
                    .background(Color(0xFF2F3E52))
            )
            Button(
                onClick = onRight,
                shape = RoundedCornerShape(30.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1C2A3A)),
                contentPadding = PaddingValues(horizontal = 18.dp, vertical = 6.dp)
            ) {
                Text(text = "▶", color = Color.White, fontWeight = FontWeight.Bold)
            }
        }
    }
}

private fun triggerVibration(context: android.content.Context) {
    val duration = 80L
    val effect = VibrationEffect.createOneShot(duration, VibrationEffect.DEFAULT_AMPLITUDE)
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        val manager = context.getSystemService(VibratorManager::class.java)
        manager?.defaultVibrator?.vibrate(effect)
    } else {
        @Suppress("DEPRECATION")
        val vibrator = context.getSystemService(Vibrator::class.java)
        @Suppress("DEPRECATION")
        vibrator?.vibrate(effect)
    }
}

@Composable
private fun PlayerCharacter(size: Dp, modifier: Modifier = Modifier) {
    val infinite = rememberInfiniteTransition()
    val bob = infinite.animateFloat(
        initialValue = -4f,
        targetValue = 4f,
        animationSpec = infiniteRepeatable(
            animation = tween(1200),
            repeatMode = RepeatMode.Reverse
        )
    )
    val glow = infinite.animateFloat(
        initialValue = 0.6f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(900),
            repeatMode = RepeatMode.Reverse
        )
    )
    Box(
        modifier = modifier
            .offset { IntOffset(0, bob.value.toInt()) }
            .size(size)
            .shadow(8.dp, CircleShape)
            .background(Color(0xFFFFC857), CircleShape),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .size(size * 1.4f)
                .background(Color(0xFFFFE7A8).copy(alpha = 0.35f * glow.value), CircleShape)
        )
        Text(text = "🙂", fontSize = 22.sp)
    }
}

@Composable
private fun GameOverScreen(score: Int, onPlayAgain: () -> Unit, onBackHome: () -> Unit) {
    val gradient = Brush.verticalGradient(
        0f to Color(0xFF2C3E50),
        1f to Color(0xFF4CA1AF)
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(gradient)
            .padding(24.dp)
    ) {
        Column(
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.fillMaxSize()
        ) {
            Text(
                text = "Game Over",
                fontSize = 34.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = "Score: $score",
                fontSize = 20.sp,
                fontWeight = FontWeight.Medium,
                color = Color(0xFFEAF6FF)
            )
            Spacer(modifier = Modifier.height(28.dp))
            Button(
                onClick = onPlayAgain,
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFFC857))
            ) {
                Text(
                    text = "Play Again",
                    color = Color(0xFF1B1B1B),
                    fontWeight = FontWeight.SemiBold
                )
            }
            Spacer(modifier = Modifier.height(12.dp))
            Button(
                onClick = onBackHome,
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1B1B1B))
            ) {
                Text(
                    text = "Back Home",
                    color = Color.White,
                    fontWeight = FontWeight.Medium
                )
            }
        }
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
private fun HomePreview() {
    EmojiDodgeTheme {
        HomeScreen(onStart = {})
    }
}
