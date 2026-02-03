package com.turab.infinitynback

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.random.Random

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                InfinityNBackApp()
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun InfinityNBackApp() {

    var showHelp by remember { mutableStateOf(false) }

    val defaultColor = MaterialTheme.colorScheme.onBackground
    val correctColor = MaterialTheme.colorScheme.tertiary
    val wrongColor = MaterialTheme.colorScheme.error
    var resultColor by remember { mutableStateOf(defaultColor) }
    var score by remember { mutableIntStateOf(0) }

    var showGrid by remember { mutableStateOf(true) }
    var trigger by remember { mutableIntStateOf(0) }

    var level by remember { mutableIntStateOf(1) }
    var depth by remember { mutableIntStateOf(1) }
    var resultText by remember { mutableStateOf("Press Next") }

    val history = remember { mutableStateListOf<List<Int>>() }
    var current by remember { mutableStateOf<List<Int>>(emptyList()) }

    Box(
        modifier = Modifier
            .fillMaxSize()
    ) {
        // Background image
        Image(
            painter = painterResource(id = R.drawable.bg_purple),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )

        // Optional overlay for readability (recommended)
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.15f))
        )

        // Your actual UI
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {

            // --- Controls ---
            Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                NumberStepper(
                    label = "Level",
                    value = level,
                    onChange = { level = it }
                )
            }

            Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                NumberStepper(
                    label = "Depth",
                    value = depth,
                    onChange = { depth = it }
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {

                Button(onClick = {
                    showGrid = false
                    resultText = "Waiting..."

                    current = List(depth) { Random.nextInt(1, 10) }
                    history.add(current)

                    trigger++
                }) {
                    Text("Next")
                }

                Button(
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.error
                    ),
                    onClick = {
                        level = 1
                        depth = 1

                        history.clear()
                        current = emptyList()
                        resultText = "Press Next"
                        showGrid = true
                        trigger = 0
                        score = 0
                        resultColor = defaultColor
                    }
                ) {
                    Text("Reset")
                }

                OutlinedButton(onClick = {
                    showHelp = !showHelp
                }) {
                    Text(if (showHelp) "Hide Help" else "Help")
                }
            }
            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = "Score: $score",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = resultText,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = resultColor
            )

            Spacer(modifier = Modifier.height(24.dp))

            LaunchedEffect(trigger) {
                if (!showGrid) {
                    kotlinx.coroutines.delay(500)
                    showGrid = true
                }
            }

            if (showHelp) {
                Spacer(modifier = Modifier.height(12.dp))

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceVariant
                    )
                ) {
                    Text(
                        text = """
            How to play Infinity N Back:

            • Press Next to generate a new sequence.
            • Each number corresponds to its position.
            • If a number matches the one shown N steps ago
              (based on the Level), tap it.
            • Correct answers increase your score.
            • Wrong answers decrease your score.

            Tip:
            Start with Level 1 and low Depth.
            Increase gradually as it gets easier.
            """.trimIndent(),
                        modifier = Modifier.padding(16.dp),
                        fontSize = 14.sp
                    )
                }
            }

            // --- Grid of numbers ---
            if (showGrid) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .fillMaxHeight()
                        .verticalScroll(rememberScrollState())
                ) {
                    Box(
                        modifier = Modifier.fillMaxWidth(),
                        contentAlignment = Alignment.Center
                    ) {
                        FlowRow(
                            maxItemsInEachRow = 4,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            current.forEachIndexed { index, value ->
                                Button(
                                    modifier = Modifier.size(72.dp),
                                    onClick = {
                                        val compareIndex = history.size - 1 - level

                                        if (compareIndex < 0) {
                                            resultText = "Press more Next"
                                            resultColor = defaultColor
                                        } else {
                                            val expected = history[compareIndex][index]

                                            if (expected == value) {
                                                score += 1
                                                resultText = "Correct"
                                                resultColor = correctColor
                                            } else {
                                                score -= 1
                                                resultText = "Nope"
                                                resultColor = wrongColor
                                            }
                                        }
                                    }
                                ) {
                                    Text(value.toString(), fontSize = 24.sp)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun NumberStepper(
    label: String,
    value: Int,
    onChange: (Int) -> Unit,
    min: Int = 1
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(30.dp)
        ) {
            Column(
                modifier = Modifier.width(100.dp),
                horizontalAlignment = Alignment.Start
            ) {
                Button(onClick = {
                    if (value > min) onChange(value - 1)
                }) {
                    Text("−")
                }
            }
            Column(
                modifier = Modifier.width(100.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row{
                    Text(label)
                    Text(":")
                    Text(
                        value.toString(),
                        fontSize = 20.sp,
                        modifier = Modifier.width(50.dp),
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center
                    )
                }
            }
            Column(
                modifier = Modifier.width(100.dp),
                horizontalAlignment = Alignment.End
            ) {
                Button(onClick = {
                    onChange(value + 1)
                }) {
                    Text("+")
                }
            }
        }
    }
}
