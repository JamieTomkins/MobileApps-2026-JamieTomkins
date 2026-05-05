# Programming Portfolio - Student Application


*Please complete this document to confirm the work that has been done. You will also add your reflective report in the space provided*

Please replace ${\color{green}-- todo}$ with ${\color{blue}-- completed}$ once done.

Include an appropriate screenshot from your application to confirm completion. Screenshots should be added to 
the /images folder in the top-level repo.

PLEASE COMMIT TO THE MAIN BRANCH

---

### Student Application ###
(Please note that all these screens are not required - please add/remove as applicable)

|   **Application Screen 1 ${\color{green}-- todo}$**   |   **Application Screen 2 ${\color{green}-- todo}$**    | **Application Screen 3 ${\color{green}-- todo}$**   |
|:-------------------------------------------:|:-------------------------------------------:|:-------------------------------------------:|
| ![application part 1](./images/placeholder.jpg) | ![application part 2](./images/placeholder.jpg) |  ![application part 3](./images/placeholder.jpg) |


|   **Application Screen 4 ${\color{green}-- todo}$** |   **Application Screen 5 ${\color{green}-- todo}$**   |   **Application Screen 6 ${\color{green}-- todo}$**    |
|:-------------------------------------------:|:-------------------------------------------:|:-------------------------------------------:|
| ![application part 4](./images/placeholder.jpg) | ![application part 5](./images/placeholder.jpg) | ![application part 6](./images/placeholder.jpg) |


---

# REFLECTIVE REPORT

##

## Part 1 - Architecture & Initalization

##### 1.1 Dependencies

To aid in matching the applications requirements, several libraries were added into the build.gradle.kts file:
**Kotlinx Serialization**: Necessary for parsing the provided JSON question banks into Kotlin Data Objects. (Kotlin, 2020) 
**Jetpack Compose Navigation**: Selected to manage the UI state, allowing better transitions between the topic list and the quiz screens. (Android, Febuary 2021) 
**Lifecycle ViewModel**: Ensuring data persistence during configuration changes (Android, June 2021)

```kotlin
implementation("androidx.lifecycle:lifecycle-viewmodel-compose:2.10.0")
implementation("androidx.navigation:navigation-compose:2.9.8")
implementation("org.jetbrains.kotlinx:kotlinx-serialization-json:1.11.0") 
```

##### 1.2 Design Pattern

The design pattern being used for this application is Model-View-ViewModel (MVVM) pattern to ensure a clean seperation of concerns.

The model is defined in Questions.kt, which represents the structure of the quiz data. The view is handeled by MainActivity.kt using Jetpack Compose UI. The view model is in QuizViewModel.kt, which manages the applications buisness logic and UI state.

##### 1.3 State management

One key feature for this project was to ensure the application remains robust during orentation changes. By utalising the ViewModel, the quiz state, such as user score and question number, is stored outside the activity lifecycle.

```kotlin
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
```

##

## Part 2 - UI & Component Design

##### 2.1 Implementation of Topic Screen

A dynamic scrollable list was added using Jetpack Compose's Lazy Column component.

LazyLists were used to ensure effecient memory usage. This component only renders items which are visible to the user. The scaffold componet provides a high-level API for material design layouts. This allowed for an easy integration of a CenterAlignedTopBar and managing screen padding was done automatically through paddingValues.

#### 2.2 Component Reusablitity

Seperating the UI into two distinct composables; TopicListScreen and TopicCard makes the code easier to maintain and test. By passing a lambada function (onClick) to the TopicCard kept the individual cards stateless, they only report that it has been clicked.

```kotlin
@Composable
fun TopicCard(topic: String, onClick: () -> Unit) {
    ElevatedCard(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(24.dp).fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(text = topic, style = MaterialTheme.typography.headlineSmall)
            Text(text = "->", style = MaterialTheme.typography.headlineSmall)
        }
    }
}
```

##

## Part 3 - Data Integration & Navigation Logic

##### 3.1 Resource Management and Asset Loading

A dynamic loading system was implemented that reads the quiz data from the android assets folder. A loadQuestions function was made that maps the users selection to a specific file. Using 'context.assets.open()', the app streams the JSON text and utalises the kotlinx seralization library to decode it into strcutured kotlin objects, i.e (QuestionList). A try-catch block was utalised to esnure that if a file is missing or contains some kind of syntax error, the app returns an empty list as opposed to crashing, therefore maintaining stability.

##### 3.2 Navigation and State Flow

The transition between the topic list and the quiz session is managed via NavHost.

For passing events the TopicListScreen is decoupled from the naviagtion logic. It just triggers an OnClick (OnTopicClicked) event. This follows the idea of seperation of concerns. A conditional check was also implemented here to ensure the app only navigates to the quiz page if the data has been successfully loaded and parsed.

```kotlin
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
```

## Part 4 - Quiz Implementation & Resource Optimization

##### 4.1 Quiz Logic

A QuizScreen function was developed to render each question dynamically. A technical challenge addressed was ensuring type safety between the UI and the ViewModel. At first, a type mismatch occurred when passing string options to the scoring logic, this was resolved by using forEachIndex in the UI to pass the integer index to the submitAnswer function. This avoids many string comparisons.

```kotlin
question.options.forEachIndexed { index, option ->
                    Button(
                        onClick = { viewModel.submitAnswer(index) },
                        colors = ButtonDefaults.buttonColors(
                            // Using colorResource from colors.xml
                            containerColor = colorResource(id = R.color.purple_500)
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp)
                    ) {
                        Text(text = option)
                    }
                }
```

##### 4.2 XML resources

To maintain good practice for Android app development, all previously hardcoded strings and colors were replaced with values stored in the res/values XML files. This allowed for easier UI maintainance, a consistent theme and possible features such as multi-language support without having to change each hard coded value in the MainActivity.kt

##### 4.3 Score Screen and Back Navigation

A score screen was added to allow the user to see their final results from the quiz, to do this a ScoreScreen function was defined. A critical aspect of this implementation was back stack managemnt. When the quiz is finished, the application uses `popUpTo("topic_list")` within the navhost. This clears the individual question states from the navigation history, preventing the user from loading into a completed quiz and ensuring a clean transition back to the home menu.

```kotlin
navController.navigate("score_screen") {
    popUpTo("topic_list") { inclusive = false }
}
```

## Bibliography

Kotlin (October, 2020) Kotlinx.Serialization [Online]. Avaliable from <https://github.com/kotlin/kotlinx.serialization>
Android (Febuary, 2021) androidx.navigation [Online]. Avaliable from: <https://developer.android.com/develop/ui/compose/navigation>
Android (June, 2021) androidx.lifecycle [Online]. Avaliable from: <https://developer.android.com/jetpack/androidx/releases/lifecycle>
