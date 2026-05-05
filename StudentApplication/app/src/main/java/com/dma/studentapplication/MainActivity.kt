package com.dma.studentapplication

import android.content.Context
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.dma.studentapplication.model.Question
import com.dma.studentapplication.model.QuestionList
import com.dma.studentapplication.ui.theme.StudentApplicationTheme
import com.dma.studentapplication.viewmodel.QuizViewModel
import kotlinx.serialization.json.Json
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.LaunchedEffect

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            StudentApplicationTheme(dynamicColor = false) {
                val quizViewModel: QuizViewModel = viewModel()
                studentApplication(quizViewModel)
            }
        }
    }
}

@Composable
fun studentApplication(viewModel: QuizViewModel){
    val navController = rememberNavController()
    val context = LocalContext.current

    if (viewModel.isQuizFinished) {
        LaunchedEffect(Unit) {
            navController.navigate("score_screen") {
                // This clears the quiz from the backstack so "Back" doesn't go to question 10
                popUpTo("topic_list")
            }
        }
    }

    NavHost(navController = navController, startDestination = "topic_list"){
        composable("topic_list"){
            TopicListScreen(
                topics = viewModel.topics,
                onTopicClicked = { selectedTopic ->
                    val allQuestions = loadQuestions(context, selectedTopic)

                    if (allQuestions.isNotEmpty()) {
                        viewModel.startQuiz(allQuestions)
                        navController.navigate("quiz_page")
                    }
                }
            )
        }
        composable("quiz_page"){
            QuizScreen(
                viewModel = viewModel,
                onBack = { navController.popBackStack() }
            )
        }

        composable("score_screen") {
            ScoreScreen(
                score = viewModel.score,
                onRestart = {
                    viewModel.isQuizFinished = false // Reset state
                    navController.navigate("topic_list") {
                        popUpTo("topic_list") { inclusive = true }
                    }
                }
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QuizScreen(viewModel: QuizViewModel, onBack: () -> Unit) {
    val currentQuestion = viewModel.currentQuestions.getOrNull(viewModel.currentIndex)

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("Question ${viewModel.currentIndex + 1} / 10") }
            )
        }
    ) { padding ->
        currentQuestion?.let { question ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    text = question.questionText,
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(bottom = 24.dp)
                )

                // Generate buttons for options
                question.options.forEachIndexed { index, option ->
                    Button(
                        onClick = { viewModel.submitAnswer(index) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp)
                    ) {
                        Text(text = option)
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                LinearProgressIndicator(
                    progress = { (viewModel.currentIndex + 1) / 10f },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}

@Composable
fun ScoreScreen(score: Int, onRestart: () -> Unit) {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = "Quiz Complete!",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "You scored $score / 10",
                style = MaterialTheme.typography.displayMedium,
                color = MaterialTheme.colorScheme.primary
            )
            Spacer(modifier = Modifier.height(32.dp))
            Button(onClick = onRestart) {
                Text("Return to Topics")
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TopicListScreen(topics: List<String>, onTopicClicked: (String) -> Unit) {
    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text(text = "Select a Topic", fontWeight = FontWeight.Bold) }
            )
        }
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(topics) { topic ->
                TopicCard(topic = topic, onClick = { onTopicClicked(topic) })
            }
        }
    }
}
@Composable
fun TopicCard(topic: String, onClick: () -> Unit) {
    ElevatedCard(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .padding(24.dp)
                .fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = topic,
                style = MaterialTheme.typography.headlineSmall
            )
            Text(text = "->", style = MaterialTheme.typography.headlineSmall)
        }
    }
}

//load and Parse JSON from assets
fun loadQuestions(context: Context, topic: String): List<Question> {
    //Map UI topic name to JSON file
    val fileName = when (topic) {
        "Activities & Intents" -> "activity_&_intent.json"
        "Jetpack Compose" -> "jetpack_compose.json"
        "Kotlin" -> "kotlin.json"
        "ViewModel & Room" -> "viewmodel_&_room.json"
        else -> "kotlin.json"
    }

    return try {
        // Open file from assets
        val jsonString = context.assets.open(fileName).bufferedReader().use { it.readText() }

        // decode string into data class
        val decodedData = Json.decodeFromString<QuestionList>(jsonString)

        // Return list
        decodedData.questions
    } catch (e: Exception) {
        android.util.Log.e("QUIZ_ERROR", "Error loading questions: $fileName", e)
        emptyList() // Return empty list on failure
    }


}



