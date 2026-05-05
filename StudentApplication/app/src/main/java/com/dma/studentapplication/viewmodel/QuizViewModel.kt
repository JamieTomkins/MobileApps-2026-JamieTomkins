package com.dma.studentapplication.viewmodel

import androidx.compose.runtime.*
import androidx.lifecycle.ViewModel
import com.dma.studentapplication.model.Question

class QuizViewModel : ViewModel() {

    val topics = listOf("Activities & Intents", "Jetpack Compose", "Kotlin", "ViewModel & Room")

    // state management for quiz
    var currentQuestions by mutableStateOf<List<Question>>(emptyList())
    var currentIndex by mutableStateOf(0)
    var score by mutableStateOf(0)
    var isQuizFinished by mutableStateOf(false)

    // initialize the quiz
    fun startQuiz(allQuestions: List<Question>) {
        // Randomly shuffle the bank and take 10 to meet the requirement[cite: 9]
        currentQuestions = allQuestions.shuffled().take(10)
        currentIndex = 0
        score = 0
        isQuizFinished = false
    }

    // submit the answer and move to the next question
    fun submitAnswer(selectedIndex: Int) {
        val currentQuestion = currentQuestions.getOrNull(currentIndex)

        currentQuestion?.let { question ->
            if (selectedIndex == question.correctAnswerIndex) {
                score++
            }

            if (currentIndex < currentQuestions.size - 1) {
                currentIndex++
            } else {
                isQuizFinished = true
            }
        }
    }
}