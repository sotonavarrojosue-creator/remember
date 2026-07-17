package com.classnotes.ai.ui.screens.recording

import android.Manifest
import android.content.Context
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.classnotes.ai.ui.theme.DeepNavy
import com.classnotes.ai.ui.theme.DarkPurple
import com.classnotes.ai.ui.theme.ElectricBlue
import com.classnotes.ai.ui.theme.RecordRed
import com.classnotes.ai.ui.theme.TextPrimary
import com.classnotes.ai.ui.theme.TextSecondary
import com.classnotes.ai.ui.theme.VioletPrimary
import com.classnotes.ai.util.MarkdownExporter

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RecordingScreen(
    subjectId: Long,
    onNavigateBack: () -> Unit,
    onNavigateToSummary: (Long) -> Unit,
    viewModel: RecordingViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val context = LocalContext.current

    LaunchedEffect(subjectId) {
        viewModel.loadSubject(subjectId)
    }

    LaunchedEffect(uiState.recordingId) {
        val recId = uiState.recordingId
        if (recId != null && !uiState.isRecording && !uiState.isPaused &&
            uiState.elapsedSeconds > 0) {
            onNavigateToSummary(recId)
        }
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        val audioGranted = permissions[Manifest.permission.RECORD_AUDIO] == true
        if (audioGranted) {
            viewModel.startRecording(context)
        }
    }

    Scaffold(
        containerColor = DeepNavy,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = uiState.subject?.name ?: "Grabación",
                        color = TextPrimary,
                        fontWeight = FontWeight.SemiBold
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Volver",
                            tint = TextPrimary
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = DeepNavy)
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(16.dp))

            uiState.subject?.let { subject ->
                Text(
                    text = "Prof. ${subject.teacherName}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary
                )
            }

            Spacer(modifier = Modifier.height(32.dp))

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = DarkPurple.copy(alpha = 0.6f)),
                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    AudioWaveform(isActive = uiState.isRecording && !uiState.isPaused)
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            TimerDisplay(seconds = uiState.elapsedSeconds, isRecording = uiState.isRecording)

            Spacer(modifier = Modifier.height(16.dp))

            if (uiState.error != null) {
                Text(
                    text = "⚠️ ${uiState.error}",
                    color = RecordRed,
                    style = MaterialTheme.typography.bodySmall,
                    modifier = Modifier.padding(bottom = 8.dp)
                )
            }

            TranscriptionBox(
                transcript = uiState.transcript,
                partialTranscript = uiState.partialTranscript,
                modifier = Modifier.weight(1f)
            )

            Spacer(modifier = Modifier.weight(1f))

            if (!uiState.isRecording && !uiState.isPaused) {
                StartRecordingButton(
                    onClick = {
                        val perms = mutableListOf(Manifest.permission.RECORD_AUDIO)
                        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.TIRAMISU) {
                            perms.add(Manifest.permission.POST_NOTIFICATIONS)
                        }
                        permissionLauncher.launch(perms.toTypedArray())
                    }
                )
            } else {
                RecordingControls(
                    isPaused = uiState.isPaused,
                    onPause = { viewModel.pauseRecording() },
                    onResume = { viewModel.resumeRecording(context) },
                    onStop = { viewModel.stopRecording(context) }
                )
            }

            Spacer(modifier = Modifier.height(32.dp))
        }
    }
}

@Composable
private fun AudioWaveform(isActive: Boolean) {
    val infiniteTransition = rememberInfiniteTransition(label = "waveform")
    val animProgress by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(1200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "waveAnim"
    )

    Canvas(
        modifier = Modifier
            .fillMaxWidth()
            .height(100.dp)
    ) {
        val barCount = 40
        val barWidth = size.width / (barCount * 2)
        val amplitude = if (isActive) size.height * 0.4f else size.height * 0.05f

        for (i in 0 until barCount) {
            val x = i * barWidth * 2
            val normalizedIndex = i.toFloat() / barCount
            val phase = (normalizedIndex * 20 + animProgress * 10) % 10
            val barHeight = if (isActive) {
                amplitude * (0.3f + 0.7f * kotlin.math.sin(phase))
            } else {
                amplitude
            }

            val gradient = Brush.verticalGradient(
                colors = listOf(
                    VioletPrimary,
                    ElectricBlue
                ),
                startY = size.height / 2 - barHeight,
                endY = size.height / 2 + barHeight
            )

            drawRoundRect(
                brush = gradient,
                topLeft = Offset(x, size.height / 2 - barHeight),
                size = androidx.compose.ui.geometry.Size(barWidth - 2, barHeight * 2),
                cornerRadius = androidx.compose.ui.geometry.CornerRadius(4f, 4f)
            )
        }
    }
}

@Composable
private fun TimerDisplay(seconds: Int, isRecording: Boolean) {
    val formatted = MarkdownExporter.formatDuration(seconds)

    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(24.dp))
            .background(DarkPurple)
            .padding(horizontal = 24.dp, vertical = 12.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            if (isRecording) {
                Box(
                    modifier = Modifier
                        .size(10.dp)
                        .clip(CircleShape)
                        .background(RecordRed)
                )
                Spacer(modifier = Modifier.width(8.dp))
            }
            Text(
                text = if (isRecording) "● $formatted" else formatted,
                style = MaterialTheme.typography.titleLarge,
                color = if (isRecording) RecordRed else TextPrimary,
                fontWeight = FontWeight.Medium
            )
        }
    }
}

@Composable
private fun TranscriptionBox(
    transcript: String,
    partialTranscript: String,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = DarkPurple.copy(alpha = 0.6f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp)
        ) {
            Text(
                text = "Transcripción en vivo:",
                style = MaterialTheme.typography.labelLarge,
                color = TextSecondary
            )
            Spacer(modifier = Modifier.height(8.dp))
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
            ) {
                Text(
                    text = transcript.ifBlank { partialTranscript.ifBlank { "Esperando audio..." } },
                    style = MaterialTheme.typography.bodyLarge,
                    color = if (transcript.isBlank()) TextSecondary.copy(alpha = 0.7f) else TextPrimary,
                    fontFamily = FontFamily.Monospace
                )
            }
        }
    }
}

@Composable
private fun StartRecordingButton(onClick: () -> Unit) {
    val infiniteTransition = rememberInfiniteTransition(label = "pulseRec")
    val anim by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = 1.1f,
        animationSpec = infiniteRepeatable(
            animation = tween(800, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulseRecAnim"
    )

    Box(
        modifier = Modifier
            .size(120.dp)
            .clip(CircleShape)
            .background(
                Brush.radialGradient(
                    colors = listOf(
                        RecordRed,
                        RecordRed.copy(alpha = 0.7f),
                        VioletPrimary
                    )
                )
            ),
        contentAlignment = Alignment.Center
    ) {
        androidx.compose.material3.IconButton(
            onClick = onClick,
            modifier = Modifier.size(100.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(if (anim > 1.05f) 50.dp else 45.dp)
                    .clip(CircleShape)
                    .background(Color.White),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "🎙️",
                    fontSize = 24.sp
                )
            }
        }
    }
}

@Composable
private fun RecordingControls(
    isPaused: Boolean,
    onPause: () -> Unit,
    onResume: () -> Unit,
    onStop: () -> Unit
) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(24.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Button(
            onClick = if (isPaused) onResume else onPause,
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(containerColor = VioletPrimary),
            modifier = Modifier.size(56.dp)
        ) {
            Icon(
                imageVector = if (isPaused) Icons.Default.PlayArrow else Icons.Default.Pause,
                contentDescription = if (isPaused) "Reanudar" else "Pausar",
                tint = Color.White,
                modifier = Modifier.size(28.dp)
            )
        }

        Button(
            onClick = onStop,
            shape = CircleShape,
            colors = ButtonDefaults.buttonColors(containerColor = RecordRed),
            modifier = Modifier.size(72.dp)
        ) {
            Icon(
                imageVector = Icons.Default.Stop,
                contentDescription = "Terminar",
                tint = Color.White,
                modifier = Modifier.size(36.dp)
            )
        }
    }
}
