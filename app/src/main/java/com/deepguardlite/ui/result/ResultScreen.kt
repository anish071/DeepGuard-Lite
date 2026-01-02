package com.deepguardlite.ui.result

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.deepguardlite.data.db.MediaType
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ResultScreen(
    reportId: Long?,
    navController: NavController,
    viewModel: ResultViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    
    LaunchedEffect(reportId) {
        reportId?.let { viewModel.loadReport(it) }
    }
    
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Forensic Report") },
                navigationIcon = {
                    IconButton(onClick = { navController.navigateUp() }) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    IconButton(onClick = { /* Share report */ }) {
                        Icon(Icons.Default.Share, contentDescription = "Share")
                    }
                }
            )
        }
    ) { paddingValues ->
        when {
            uiState.isLoading -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(paddingValues),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
            }
            uiState.error != null -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(paddingValues),
                    contentAlignment = Alignment.Center
                ) {
                    Text("Error: ${uiState.error}")
                }
            }
            uiState.report != null -> {
                ReportContent(
                    report = uiState.report!!,
                    modifier = Modifier.padding(paddingValues)
                )
            }
        }
    }
}

@Composable
fun ReportContent(report: com.deepguardlite.data.db.ForensicReport, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        // Overall Score Card
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(
                containerColor = if (report.videoAuthenticityScore ?: report.audioAuthenticityScore ?: 0f >= 70f)
                    MaterialTheme.colorScheme.primaryContainer
                else
                    MaterialTheme.colorScheme.errorContainer
            )
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Icon(
                    imageVector = if (report.videoAuthenticityScore ?: report.audioAuthenticityScore ?: 0f >= 70f)
                        Icons.Default.CheckCircle
                    else
                        Icons.Default.Warning,
                    contentDescription = null,
                    modifier = Modifier.size(64.dp)
                )
                
                Spacer(modifier = Modifier.height(16.dp))
                
                Text(
                    text = if (report.videoAuthenticityScore ?: report.audioAuthenticityScore ?: 0f >= 70f)
                        "🟢 Likely Authentic"
                    else
                        "🔴 Likely Manipulated",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold
                )
                
                Spacer(modifier = Modifier.height(8.dp))
                
                Text(
                    text = "Authenticity Score: ${String.format("%.1f", report.videoAuthenticityScore ?: report.audioAuthenticityScore ?: 0f)}%",
                    style = MaterialTheme.typography.titleLarge
                )
            }
        }
        
        Spacer(modifier = Modifier.height(16.dp))
        
        // File Details
        InfoCard(title = "File Details") {
            InfoRow("File Name", report.fileName)
            InfoRow("Media Type", report.mediaType.name)
            InfoRow("File Hash", report.fileHash.take(16) + "...")
            InfoRow("Analysis Date", formatTimestamp(report.timestamp))
            InfoRow("Analysis Time", "${report.analysisTimeMs}ms")
        }
        
        Spacer(modifier = Modifier.height(16.dp))
        
        // Video Analysis (if applicable)
        if (report.mediaType == MediaType.VIDEO || report.mediaType == MediaType.BOTH) {
            report.videoAuthenticityScore?.let { score ->
                InfoCard(title = "Video Analysis") {
                    InfoRow("Authenticity Score", "${String.format("%.1f", score)}%")
                    InfoRow("Status", if (score >= 70f) "✅ Authentic" else "⚠️ Manipulated")
                    report.manipulatedFrames?.let {
                        if (it.isNotEmpty()) {
                            InfoRow("Manipulated Frames", it.split(",").size.toString())
                        }
                    }
                }
                Spacer(modifier = Modifier.height(16.dp))
            }
        }
        
        // Audio Analysis (if applicable)
        if (report.mediaType == MediaType.AUDIO || report.mediaType == MediaType.BOTH) {
            report.audioAuthenticityScore?.let { score ->
                InfoCard(title = "Audio Analysis") {
                    InfoRow("Authenticity Score", "${String.format("%.1f", score)}%")
                    InfoRow("Status", if (score >= 70f) "🟢 Authentic" else "🔴 Manipulated")
                }
                Spacer(modifier = Modifier.height(16.dp))
            }
        }
        
        // Watermark Verification
        report.watermarkMessage?.let { message ->
            InfoCard(title = "Watermark Verification") {
                Text(
                    text = message,
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        }
    }
}

@Composable
fun InfoCard(title: String, content: @Composable ColumnScope.() -> Unit) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold
            )
            Spacer(modifier = Modifier.height(12.dp))
            content()
        }
    }
}

@Composable
fun InfoRow(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Medium
        )
    }
}

private fun formatTimestamp(timestamp: Long): String {
    val sdf = SimpleDateFormat("MMM dd, yyyy HH:mm", Locale.getDefault())
    return sdf.format(Date(timestamp))
}
