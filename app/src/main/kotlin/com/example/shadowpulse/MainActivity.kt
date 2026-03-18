package com.example.shadowpulse

import android.content.Context
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.material3.Icon
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import kotlinx.coroutines.delay
import kotlin.math.sqrt
import kotlin.math.sin
import kotlin.random.Random

data class Entity(
    var pos: Offset,
    val type: EntityType,
    var speed: Float = 2f,
    var health: Int = 1
)

data class Particle(
    var pos: Offset,
    var alpha: Float = 1f,
    var size: Float = 10f,
    val color: Color = Color.White
)

enum class EntityType { VOID, FRAGMENT, ECLIPSE, STALKER }
enum class GameState { MENU, PLAYING, GAMEOVER, GALLERY }

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            ShadowPulseGame()
        }
    }
}

@Composable
fun ShadowPulseGame() {
    val context = LocalContext.current
    val prefs = remember { context.getSharedPreferences("shadow_pulse_prefs", Context.MODE_PRIVATE) }
    
    var playerPos by remember { mutableStateOf(Offset(500f, 1000f)) }
    var life by remember { mutableFloatStateOf(100f) } 
    var score by remember { mutableIntStateOf(0) }
    var highScore by remember { mutableIntStateOf(prefs.getInt("high_score", 0)) }
    var gameState by remember { mutableStateOf(GameState.MENU) }
    var isPaused by remember { mutableStateOf(false) }
    var showSettings by remember { mutableStateOf(false) }
    
    // Progress States
    var combo by remember { mutableIntStateOf(0) }
    var overdriveRemaining by remember { mutableIntStateOf(0) }
    var threatLevel by remember { mutableIntStateOf(1) }
    
    // Settings state
    var shakeEnabled by remember { mutableStateOf(prefs.getBoolean("shake_enabled", true)) }
    var grainEnabled by remember { mutableStateOf(prefs.getBoolean("grain_enabled", true)) }
    var showFPS by remember { mutableStateOf(prefs.getBoolean("show_fps", false)) }
    var discoveredTypes by remember { mutableStateOf(prefs.getStringSet("discovered_types", setOf("VOID")) ?: setOf("VOID")) }
    var notificationText by remember { mutableStateOf("") }
    var notificationAlpha by remember { mutableFloatStateOf(0f) }

    val entities = remember { mutableStateListOf<Entity>() }
    val particles = remember { mutableStateListOf<Particle>() }
    var time by remember { mutableLongStateOf(0L) }
    var pulseValue by remember { mutableFloatStateOf(1f) }
    var fps by remember { mutableIntStateOf(0) }
    var frameCount by remember { mutableIntStateOf(0) }
    var lastFpsUpdate by remember { mutableLongStateOf(0L) }

    // Visual Polish States
    var shakePixels by remember { mutableFloatStateOf(0f) }
    var flashAlpha by remember { mutableFloatStateOf(0f) }

    // Dash & Pulse Wave State
    var dashTimeRemaining by remember { mutableIntStateOf(0) }
    var waveRadius by remember { mutableFloatStateOf(0f) }
    var waveAlpha by remember { mutableFloatStateOf(0f) }
    var waveOrigin by remember { mutableStateOf(Offset.Zero) }

    // Reset Function
    val restartGame = {
        if (score > highScore) {
            highScore = score
            prefs.edit().putInt("high_score", highScore).apply()
        }
        playerPos = Offset(540f, 960f)
        life = 100f
        score = 0
        combo = 0
        overdriveRemaining = 0
        threatLevel = 1
        entities.clear()
        particles.clear()
        time = 0L
        frameCount = 0
        lastFpsUpdate = 0L
        shakePixels = 0f
        flashAlpha = 0f
        gameState = GameState.PLAYING
        isPaused = false
    }

    // Game Loop
    LaunchedEffect(gameState, isPaused) {
        if (gameState != GameState.PLAYING || isPaused) return@LaunchedEffect
        
        while (true) {
            time += 16
            pulseValue = 0.8f + 0.2f * sin(time / 500f).coerceIn(-1f, 1f)
            
            // Decays
            if (shakePixels > 0) shakePixels *= 0.9f
            if (flashAlpha > 0) flashAlpha *= 0.85f
            if (dashTimeRemaining > 0) dashTimeRemaining -= 16
            if (overdriveRemaining > 0) overdriveRemaining -= 16
            if (notificationAlpha > 0) notificationAlpha -= 0.015f
            if (waveAlpha > 0) {
                waveAlpha *= 0.92f
                waveRadius += 40f
            }

            // Progression thresholds
            threatLevel = 1 + (score / 500)
            val now = System.currentTimeMillis()
            frameCount++
            if (now - lastFpsUpdate >= 1000) {
                fps = frameCount
                frameCount = 0
                lastFpsUpdate = now
            }

            // Life depletion & Survival Score
            life -= 0.05f
            if (time > 0 && time % 2000L == 0L) {
                score += 5
            }
            
            // Spawn particles (trails)
            if (time % 64L == 0L || (dashTimeRemaining > 0 && time % 16L == 0L)) {
                val pColor = if (overdriveRemaining > 0) Color.Cyan else Color.White
                particles.add(Particle(playerPos, size = Random.nextFloat() * (if (dashTimeRemaining > 0) 20f else 10f) + 5f, color = pColor))
            }

            // Spawn entities
            val difficultyScale = 0.8f + (threatLevel * 0.2f)
            if (time > 0 && time % (1800L / difficultyScale).toLong() == 0L) {
                val spawnPos = Offset(Random.nextFloat() * 1080f, Random.nextFloat() * 1920f)
                if ((spawnPos - playerPos).getDistance() > 500f) {
                    val rand = Random.nextInt(100)
                    val type = when {
                        rand > 95 && threatLevel >= 3 -> EntityType.STALKER
                        rand > 85 && threatLevel >= 2 -> EntityType.ECLIPSE
                        else -> EntityType.VOID
                    }
                    val entSpeed = when(type) {
                        EntityType.ECLIPSE -> 0.8f
                        EntityType.STALKER -> 8f + Random.nextFloat() * 4f
                        else -> (1.2f + Random.nextFloat() * 2f) * difficultyScale
                    }
                    entities.add(Entity(spawnPos, type, speed = entSpeed, health = if (type == EntityType.ECLIPSE) 2 else 1))
                    
                    // Discovery Logic
                    if (type != EntityType.FRAGMENT && !discoveredTypes.contains(type.name)) {
                        val newSet = discoveredTypes + type.name
                        discoveredTypes = newSet
                        prefs.edit().putStringSet("discovered_types", newSet).apply()
                        notificationText = "NEW ENTITY DETECTED: ${type.name}"
                        notificationAlpha = 1.0f
                    }
                }
            }
            if (time > 0 && time % (3000L / difficultyScale).toLong() == 0L) {
                entities.add(Entity(Offset(Random.nextFloat() * 1080f, Random.nextFloat() * 1920f), EntityType.FRAGMENT))
            }

            // Update particles
            val pIterator = particles.iterator()
            while (pIterator.hasNext()) {
                val p = pIterator.next()
                p.alpha -= 0.02f
                p.size *= 0.98f
                if (p.alpha <= 0f) pIterator.remove()
            }

            // Update entities
            val iterator = entities.iterator()
            while (iterator.hasNext()) {
                val entity = iterator.next()
                if (entity.type != EntityType.FRAGMENT) {
                    val dir = playerPos - entity.pos
                    val dist = dir.getDistance()

                    // Eclipse Light Drain Aura
                    if (entity.type == EntityType.ECLIPSE && dist < 400f) {
                        life -= 0.15f // Extra drain
                    }

                    // Dash Strike
                    if (dist < 100f && dashTimeRemaining > 0) {
                        entity.health -= 1
                        if (entity.health <= 0) {
                            score += if (entity.type == EntityType.ECLIPSE) 150 else 50
                            if (shakeEnabled) shakePixels = 15f
                            iterator.remove()
                            continue
                        } else {
                            dashTimeRemaining = 0 // Stop dash on heavy impact
                            if (shakeEnabled) shakePixels = 10f
                            // Bounce back?
                            entity.pos -= (dir / dist) * 100f
                        }
                    }

                    // Pulse Wave logic (Annihilation)
                    if (waveAlpha > 0.1f) {
                        val dToWave = (entity.pos - waveOrigin).getDistance()
                        if (dToWave < waveRadius && dToWave > waveRadius - 100f) {
                            entity.health -= 1
                            if (entity.health <= 0) {
                                score += if (entity.type == EntityType.ECLIPSE) 100 else 25
                                if (shakeEnabled) shakePixels = 8f
                                iterator.remove()
                                continue
                            } else {
                                // Knockback for heavy
                                entity.pos += (entity.pos - waveOrigin) / dToWave * 150f
                            }
                        }
                    }

                    if (dist > 5f) {
                        entity.pos += (dir / dist) * entity.speed
                    }
                    
                    if (dist < 70f && dashTimeRemaining <= 0) {
                        life -= 1.0f
                        if (shakeEnabled) shakePixels = 15f 
                    }
                } else {
                    if ((entity.pos - playerPos).getDistance() < 80f) {
                        life = (life + 15f).coerceAtMost(100f)
                        score += 10
                        combo += 1
                        if (combo % 8 == 0) {
                            overdriveRemaining = 4000 
                            flashAlpha = 0.6f
                        }
                        flashAlpha = 0.4f 
                        if (shakeEnabled) shakePixels = 5f 
                        iterator.remove()
                    }
                }
            }

            if (life <= 0f) {
                gameState = GameState.GAMEOVER
            }

            delay(16)
        }
    }

    Surface(
        modifier = Modifier
            .fillMaxSize()
            .pointerInput(gameState) {
                if (gameState != GameState.PLAYING) return@pointerInput
                detectTapGestures(
                    onDoubleTap = {
                        val cost = if (overdriveRemaining > 0) 0f else 5f
                        if (life > cost) {
                            life -= cost
                            dashTimeRemaining = 300
                            if (shakeEnabled) shakePixels = 10f
                        }
                    },
                    onLongPress = {
                        val cost = if (overdriveRemaining > 0) 0f else 10f
                        if (life > cost) {
                            life -= cost
                            waveOrigin = playerPos
                            waveRadius = 0f
                            waveAlpha = 1f
                            if (shakeEnabled) shakePixels = 20f
                        }
                    }
                )
            }
            .pointerInput(gameState) {
                if (gameState != GameState.PLAYING) return@pointerInput
                detectDragGestures { change, dragAmount ->
                    change.consume()
                    val mult = if (dashTimeRemaining > 0) 3.5f else 1f
                    playerPos += dragAmount * mult
                }
            },
        color = Color.Black
    ) {
        val shakeOffset = if (shakePixels > 0.5f) {
            Offset(
                (Random.nextFloat() - 0.5f) * shakePixels,
                (Random.nextFloat() - 0.5f) * shakePixels
            )
        } else Offset.Zero

        Box(modifier = Modifier
            .fillMaxSize()
            .graphicsLayer {
                translationX = shakeOffset.x
                translationY = shakeOffset.y
            }
        ) {
            // Digital Grain Layer
            if (grainEnabled) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    for (i in 0..100) {
                        drawRect(
                            color = Color.White.copy(alpha = 0.03f),
                            topLeft = Offset(Random.nextFloat() * size.width, Random.nextFloat() * size.height),
                            size = androidx.compose.ui.geometry.Size(2f, 2f)
                        )
                    }
                }
            }

            ShadowRenderer(playerPos, pulseValue, life, entities, particles, dashTimeRemaining, time)
            
            if (gameState == GameState.PLAYING) {
                // Game HUD
                HUD(score, highScore, life, threatLevel, combo, overdriveRemaining, showFPS, fps, isPaused, onPause = { isPaused = !isPaused }, onSettings = { showSettings = true; isPaused = true })
            }
            
            if (gameState == GameState.MENU) {
                MainMenu(highScore, onStart = { restartGame() }, onGallery = { gameState = GameState.GALLERY })
            }

            if (gameState == GameState.GALLERY) {
                EnemyGallery(discoveredTypes, onBack = { gameState = GameState.MENU })
            }

            // Flash Overlay
            if (flashAlpha > 0.01f) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = (if (overdriveRemaining > 0) Color.Cyan else Color.White).copy(alpha = flashAlpha)
                ) {}
            }

            // Discovery Notification
            if (notificationAlpha > 0.05f) {
                Box(modifier = Modifier.fillMaxSize().padding(bottom = 100.dp), contentAlignment = Alignment.BottomCenter) {
                    Text(
                        notificationText, 
                        color = Color.Cyan.copy(alpha = notificationAlpha), 
                        fontSize = 18.sp, 
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 2.sp
                    )
                }
            }

            // Pause Overlay
            if (isPaused && gameState == GameState.PLAYING && !showSettings) {
                Box(modifier = Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.6f)).clickable { isPaused = false }, contentAlignment = Alignment.Center) {
                    Text("PAUSED", color = Color.White, fontSize = 48.sp, fontWeight = FontWeight.Bold)
                }
            }

            // Settings Panel
            if (showSettings) {
                Box(modifier = Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.8f)), contentAlignment = Alignment.Center) {
                    Column(
                        modifier = Modifier
                            .width(280.dp)
                            .background(Color(0xFF111111), RoundedCornerShape(16.dp))
                            .border(1.dp, Color.DarkGray, RoundedCornerShape(16.dp))
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text("SETTINGS", color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(24.dp))
                        
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Screen Shake", color = Color.LightGray)
                            Switch(checked = shakeEnabled, onCheckedChange = { shakeEnabled = it; prefs.edit().putBoolean("shake_enabled", it).apply() })
                        }
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Digital Grain", color = Color.LightGray)
                            Switch(checked = grainEnabled, onCheckedChange = { grainEnabled = it; prefs.edit().putBoolean("grain_enabled", it).apply() })
                        }
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Show FPS", color = Color.LightGray)
                            Switch(checked = showFPS, onCheckedChange = { showFPS = it; prefs.edit().putBoolean("show_fps", it).apply() })
                        }
                        
                        Spacer(modifier = Modifier.height(32.dp))
                        Button(
                            onClick = { showSettings = false; isPaused = false },
                            colors = ButtonDefaults.buttonColors(containerColor = Color.DarkGray)
                        ) {
                            Text("BACK", color = Color.White)
                        }
                    }
                }
            }
            
            // Pulse Wave Visual
            if (waveAlpha > 0.05f) {
                ShadowWaveRenderer(waveOrigin, waveRadius, waveAlpha)
            }

            if (gameState == GameState.GAMEOVER) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Black.copy(alpha = 0.8f))
                        .clickable { gameState = GameState.MENU },
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text("THE LIGHT FADES", color = Color.White, fontSize = 36.sp, fontWeight = FontWeight.Light)
                        Spacer(modifier = Modifier.height(8.dp))
                        Text("Final Score: $score", color = Color.Gray, fontSize = 22.sp)
                        Text("Level Reached: $threatLevel", color = Color.Gray.copy(alpha = 0.5f), fontSize = 16.sp)
                        if (score >= highScore && score > 0) {
                            Text("NEW RECORD!", color = Color.Cyan, fontSize = 16.sp)
                        }
                        Spacer(modifier = Modifier.height(64.dp))
                        Text("TAP TO RETURN", color = Color.Cyan.copy(alpha = 0.4f), fontSize = 14.sp)
                    }
                }
            }
        }
    }
}

@Composable
fun MainMenu(highScore: Int, onStart: () -> Unit, onGallery: () -> Unit) {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text("SHADOW PULSE", color = Color.White, fontSize = 48.sp, fontWeight = FontWeight.Thin, letterSpacing = 8.sp)
            Text("SURVIVE THE VOID", color = Color.Cyan.copy(alpha = 0.7f), fontSize = 14.sp, fontWeight = FontWeight.Normal)
            Spacer(modifier = Modifier.height(100.dp))
            Button(
                onClick = onStart,
                colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
                modifier = Modifier.border(1.dp, Color.Cyan, RoundedCornerShape(4.dp))
            ) {
                Text("INITIATE PULSE", color = Color.Cyan, modifier = Modifier.padding(horizontal = 24.dp, vertical = 8.dp))
            }
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                "RESIDUAL DATA", 
                color = Color.Gray, 
                fontSize = 12.sp, 
                modifier = Modifier.clickable { onGallery() }.padding(8.dp)
            )
            if (highScore > 0) {
                Spacer(modifier = Modifier.height(24.dp))
                Text("RESONANCE RECORD: $highScore", color = Color.Gray.copy(alpha = 0.5f), fontSize = 12.sp)
            }
        }
    }
}

@Composable
fun EnemyGallery(discoveredTypes: Set<String>, onBack: () -> Unit) {
    Box(modifier = Modifier.fillMaxSize().background(Color.Black).padding(32.dp)) {
        Column(modifier = Modifier.fillMaxSize()) {
            Text("ENTITY REPOSITORY", color = Color.Cyan, fontSize = 24.sp, fontWeight = FontWeight.Bold, letterSpacing = 4.sp)
            Spacer(modifier = Modifier.height(32.dp))
            
            GalleryItem("VOID", "The standard manifestation of darkness. Relentless, but fragile.", Color.Gray, discoveredTypes.contains("VOID"))
            GalleryItem("ECLIPSE", "Large mass entity. Drains light resonance passively. Requires heavy impact.", Color.Red, discoveredTypes.contains("ECLIPSE"))
            GalleryItem("STALKER", "High-frequency phase entity. Small and extremely fast. Glitches in/out of visibility.", Color.White, discoveredTypes.contains("STALKER"))
            
            Spacer(modifier = Modifier.weight(1f))
            Text("BACK TO TERMINAL", color = Color.Cyan.copy(alpha = 0.5f), modifier = Modifier.clickable { onBack() })
        }
    }
}

@Composable
fun GalleryItem(name: String, desc: String, accent: Color, discovered: Boolean) {
    val displayDesc = if (discovered) desc else "DATA CORRUPTED. ENCOUNTER ENTITY TO DECRYPT."
    val displayName = if (discovered) name else "UNKNOWN"
    val displayColor = if (discovered) accent else Color.DarkGray

    Column(modifier = Modifier.padding(vertical = 16.dp)) {
        Text(displayName, color = displayColor, fontSize = 18.sp, fontWeight = FontWeight.Bold)
        Text(displayDesc, color = Color.Gray, fontSize = 12.sp, lineHeight = 18.sp)
        Box(modifier = Modifier.fillMaxWidth().padding(top = 8.dp).height(1.dp).background(Color.White.copy(alpha = 0.1f)))
    }
}

@Composable
fun GameControlButton(
    icon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    contentDescription: String? = null
) {
    Box(
        modifier = modifier
            .size(48.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(Color.White.copy(alpha = 0.05f))
            .border(1.dp, Color.White.copy(alpha = 0.15f), RoundedCornerShape(12.dp))
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            modifier = Modifier.size(24.dp),
            tint = Color.White.copy(alpha = 0.7f)
        )
    }
}

@Composable
fun HUD(score: Int, highScore: Int, life: Float, level: Int, combo: Int, overdrive: Int, showFPS: Boolean, fps: Int, isPaused: Boolean, onPause: () -> Unit, onSettings: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(24.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Top
    ) {
        Column {
            Text(
                "SCORE", 
                color = Color.Cyan.copy(alpha = 0.4f), 
                fontSize = 10.sp, 
                fontWeight = FontWeight.Bold,
                letterSpacing = 2.sp
            )
            Text(
                score.toString().padStart(6, '0'), 
                color = Color.White.copy(alpha = 0.9f), 
                fontSize = 24.sp, 
                fontWeight = FontWeight.ExtraLight
            )
            
            if (showFPS) Text("FPS: $fps", color = Color.Green.copy(alpha = 0.6f), fontSize = 10.sp, fontWeight = FontWeight.Bold)
            
            Spacer(modifier = Modifier.height(8.dp))
            
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(modifier = Modifier.size(6.dp).background(Color.Red.copy(alpha = 0.6f), RoundedCornerShape(1.dp)))
                Spacer(modifier = Modifier.width(6.dp))
                Text("THREAT_LEVEL $level", color = Color.Red.copy(alpha = 0.6f), fontSize = 11.sp, fontWeight = FontWeight.Bold)
            }
            
            if (overdrive > 0) {
                Text("OVERDRIVE: ${(overdrive/1000f).toInt()}s", color = Color.Cyan, fontSize = 11.sp, fontWeight = FontWeight.Bold)
            }
        }
        
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            GameControlButton(
                icon = if (isPaused) Icons.Rounded.PlayArrow else Icons.Rounded.Pause,
                onClick = onPause,
                contentDescription = "Pause"
            )
            GameControlButton(
                icon = Icons.Rounded.Settings,
                onClick = onSettings,
                contentDescription = "Settings"
            )
        }
    }
    
    // Bottom Light Bar (Life)
    Box(modifier = Modifier.fillMaxSize().padding(16.dp), contentAlignment = Alignment.BottomCenter) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 32.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("INTEGRITY", color = if (life < 30f) Color.Red.copy(alpha = 0.6f) else Color.Cyan.copy(alpha = 0.4f), fontSize = 9.sp, fontWeight = FontWeight.Bold)
                Text("${life.toInt()}%", color = Color.White.copy(alpha = 0.4f), fontSize = 9.sp)
            }
            Spacer(modifier = Modifier.height(4.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(4.dp)
                    .clip(RoundedCornerShape(2.dp))
                    .background(Color.White.copy(alpha = 0.05f))
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(life / 100f)
                        .fillMaxHeight()
                        .background(
                            brush = Brush.horizontalGradient(
                                colors = if (life < 30f) 
                                    listOf(Color.Red.copy(alpha = 0.8f), Color(0xFFFF4444).copy(alpha = 0.4f))
                                else 
                                    listOf(Color.Cyan.copy(alpha = 0.8f), Color(0xFF00FFFF).copy(alpha = 0.4f))
                            )
                        )
                )
            }
        }
    }
}

@Composable
fun ShadowRenderer(playerPos: Offset, pulse: Float, life: Float, entities: List<Entity>, particles: List<Particle>, dashTimeRemaining: Int, time: Long) {
    Canvas(modifier = Modifier.fillMaxSize()) {
        val baseRadius = 150f + (life.coerceAtLeast(0f) / 100f) * 450f
        val lightRadius = baseRadius * pulse
        
        // Bloom/Glow Layers for Player
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(Color.White.copy(alpha = 0.2f), Color.Transparent),
                center = playerPos,
                radius = lightRadius * 1.5f
            ),
            radius = lightRadius * 1.5f,
            center = playerPos
        )

        // Draw Light Source
        val lightBrush = ShaderBrush(
            RadialGradientShader(
                colors = listOf(
                    Color(0xFFFFFFFF), 
                    Color(0xFF444444), 
                    Color.Transparent
                ),
                center = playerPos,
                radius = lightRadius
            )
        )
        drawCircle(brush = lightBrush, radius = lightRadius, center = playerPos)

        // Draw Particles (Trails)
        particles.forEach { p ->
            drawCircle(
                color = p.color.copy(alpha = p.alpha * 0.5f),
                radius = p.size,
                center = p.pos
            )
        }

        // Draw Entities
        entities.forEach { entity ->
            val dist = (entity.pos - playerPos).getDistance()
            val visibility = (1f - (dist / lightRadius)).coerceIn(0f, 1f)
            
            if (visibility > 0f) {
                when (entity.type) {
                    EntityType.VOID -> {
                        drawCircle(
                            color = Color.Black.copy(alpha = visibility),
                            radius = 45f,
                            center = entity.pos
                        )
                        drawCircle(
                            color = Color(0xFF111111).copy(alpha = visibility * 0.5f),
                            radius = 60f,
                            center = entity.pos
                        )
                    }
                    EntityType.ECLIPSE -> {
                        // Heavy Distortion Aura
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(Color.Red.copy(alpha = visibility * 0.2f), Color.Transparent),
                                center = entity.pos,
                                radius = 300f
                            ),
                            radius = 300f,
                            center = entity.pos
                        )
                        drawCircle(
                            color = Color.Black.copy(alpha = visibility),
                            radius = 120f,
                            center = entity.pos
                        )
                        drawCircle(
                            color = Color(0xFF220000).copy(alpha = visibility * 0.8f),
                            radius = 130f,
                            center = entity.pos,
                            style = Stroke(width = 4f)
                        )
                    }
                    EntityType.STALKER -> {
                        val flicker = (sin(time / 50.0) * 0.5 + 0.5).toFloat().coerceIn(0.1f, 1f)
                        drawCircle(
                            color = Color.White.copy(alpha = visibility * flicker),
                            radius = 20f,
                            center = entity.pos
                        )
                        drawCircle(
                            color = Color.Cyan.copy(alpha = visibility * flicker * 0.5f),
                            radius = 30f,
                            center = entity.pos,
                            style = Stroke(width = 2f)
                        )
                    }
                    EntityType.FRAGMENT -> {
                        // Bloom for fragment
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(Color.Cyan.copy(alpha = visibility * 0.4f), Color.Transparent),
                                center = entity.pos,
                                radius = 60f
                            ),
                            radius = 60f,
                            center = entity.pos
                        )
                        drawCircle(
                            color = Color(0xFF00FFFF).copy(alpha = visibility),
                            radius = 10f,
                            center = entity.pos
                        )
                    }
                }
            }
        }
        
        // Player Core (always visible)
        drawCircle(color = if (dashTimeRemaining > 0) Color.Cyan else Color.White, radius = 6f, center = playerPos)
    }
}

@Composable
fun ShadowWaveRenderer(origin: Offset, radius: Float, alpha: Float) {
    Canvas(modifier = Modifier.fillMaxSize()) {
        drawCircle(
            color = Color.Cyan.copy(alpha = alpha),
            radius = radius,
            center = origin,
            style = Stroke(width = 4f)
        )
        drawCircle(
            color = Color.White.copy(alpha = alpha * 0.5f),
            radius = radius * 0.95f,
            center = origin,
            style = Stroke(width = 2f)
        )
    }
}



