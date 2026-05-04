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
            QuizPlaceHolderScreen(viewModel)
        }
    }
}

@Composable
fun QuizPlaceHolderScreen(viewModel: QuizViewModel) {
    Scaffold { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues),
            contentAlignment = Alignment.Center
        ) {
            Text(text = "Loaded ${viewModel.currentQuestions.size} questions")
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



