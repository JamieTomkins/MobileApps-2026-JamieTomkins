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

## Part 1 - Architecture & Initalization

### Dependencies 
To aid in matching the applications requirements, several libraries were added into the build.gradle.kts file:
**Kotlinx Serialization**: Necessary for parsing the provided JSON question banks into Kotlin Data Objects. (Kotlin, 2020) 
**Jetpack Compose Navigation**: Selected to manage the UI state, allowing better transitions between the topic list and the quiz screens. (Android, Febuary 2021) 
**Lifecycle ViewModel**: Ensuring data persistence during configuration changes (Android, June 2021)

```kotlin
implementation("androidx.lifecycle:lifecycle-viewmodel-compose:2.10.0")
implementation("androidx.navigation:navigation-compose:2.9.8")
implementation("org.jetbrains.kotlinx:kotlinx-serialization-json:1.11.0") 
```


## Bibliography
Kotlin (October, 2020) Kotlinx.Serialization [Online]. Avaliable from <https://github.com/kotlin/kotlinx.serialization>
Android (Febuary, 2021) androidx.navigation [Online]. Avaliable from: <https://developer.android.com/develop/ui/compose/navigation>
Android (June, 2021) androidx.lifecycle [Online]. Avaliable from: <https://developer.android.com/jetpack/androidx/releases/lifecycle>
