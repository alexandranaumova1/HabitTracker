
package com.example.myapplication.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.MutableLiveData
import com.example.myapplication.data.DatabaseHelper
import com.example.myapplication.data.Habit
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthException
import com.example.myapplication.data.FirebaseRepository
import java.util.UUID

class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val db = DatabaseHelper(application)
    private val firebaseRepository = FirebaseRepository()
    private val firebaseUserId: String
        get() = FirebaseAuth.getInstance().currentUser?.uid.orEmpty()
    private val auth = FirebaseAuth.getInstance()

    // Текущий пользователь
    var currentUserEmail: String = ""
        private set

    val isLoggedIn = MutableLiveData(false)
    val authLoading = MutableLiveData(false)

    // Список привычек
    val habits = MutableLiveData<List<Habit>>(emptyList())

    init {
        val user = auth.currentUser
        if (user != null) {
            currentUserEmail = user.email.orEmpty()
            isLoggedIn.value = true
            loadHabits()
            syncHabitsFromCloud()
        }
    }

    // Вход через Firebase
    fun login(
        email: String,
        pass: String,
        onResult: (Boolean, String?) -> Unit
    ) {
        val normalizedEmail = email.trim().lowercase()

        if (normalizedEmail.isBlank() || pass.isBlank()) {
            onResult(false, "Заполни все поля")
            return
        }

        authLoading.value = true

        auth.signInWithEmailAndPassword(normalizedEmail, pass)
            .addOnCompleteListener { task ->

                authLoading.value = false

                if (task.isSuccessful) {
                    currentUserEmail = auth.currentUser?.email.orEmpty()
                    isLoggedIn.value = true
                    loadHabits()
                    syncHabitsFromCloud()

                    onResult(true, null)
                } else {
                    onResult(
                        false,
                        getAuthError(task.exception)
                    )
                }
            }
    }

    // Регистрация через Firebase
    fun register(
        email: String,
        pass: String,
        onResult: (Boolean, String?) -> Unit
    ) {
        val normalizedEmail = email.trim().lowercase()

        if (normalizedEmail.isBlank() ||
            !android.util.Patterns.EMAIL_ADDRESS
                .matcher(normalizedEmail).matches()
        ) {
            onResult(false, "Введи корректный Email")
            return
        }

        if (pass.length < 6) {
            onResult(false, "Пароль должен содержать минимум 6 символов")
            return
        }

        authLoading.value = true

        auth.createUserWithEmailAndPassword(normalizedEmail, pass)
            .addOnCompleteListener { task ->

                authLoading.value = false

                if (task.isSuccessful) {
                    currentUserEmail = auth.currentUser?.email.orEmpty()
                    isLoggedIn.value = true
                    loadHabits()
                    syncHabitsFromCloud()

                    onResult(true, null)
                } else {
                    onResult(
                        false,
                        getAuthError(task.exception)
                    )
                }
            }
    }

    // Сообщения об ошибках авторизации
    private fun getAuthError(exception: Exception?): String {
        val errorCode = (exception as? FirebaseAuthException)?.errorCode

        return when (errorCode) {
            "ERROR_INVALID_EMAIL" ->
                "Некорректный Email"

            "ERROR_USER_NOT_FOUND" ->
                "Пользователь не найден"

            "ERROR_WRONG_PASSWORD",
            "ERROR_INVALID_CREDENTIAL" ->
                "Неверный Email или пароль"

            "ERROR_EMAIL_ALREADY_IN_USE" ->
                "Этот Email уже зарегистрирован"

            "ERROR_WEAK_PASSWORD" ->
                "Слишком простой пароль"

            "ERROR_NETWORK_REQUEST_FAILED" ->
                "Проверь подключение к интернету"

            else ->
                "Не удалось выполнить операцию. Попробуй ещё раз"
        }
    }

    // Выход из аккаунта
    fun logout() {
        auth.signOut()

        currentUserEmail = ""
        isLoggedIn.value = false
        habits.value = emptyList()
    }

    // Загрузка привычек из SQLite
    fun loadHabits() {
        if (currentUserEmail.isBlank()) {
            habits.value = emptyList()
            return
        }

        habits.value = db.getHabits(currentUserEmail)
    }

    // Добавление привычки

    fun addHabit(
        title: String,
        desc: String,
        date: String,
        category: String = "Личное"
    ): Boolean {
        if (currentUserEmail.isBlank() || title.isBlank()) return false

        val cloudId = UUID.randomUUID().toString()

        val success = db.addHabit(
            currentUserEmail,
            title.trim(),
            desc.trim(),
            date,
            category,
            cloudId
        )

        if (success) {
            loadHabits()

            val newHabit = db.getHabitByCloudId(cloudId)

            if (newHabit != null && firebaseUserId.isNotBlank()) {
                firebaseRepository.saveHabit(firebaseUserId, newHabit) { saved, documentId ->
                    if (saved) {
                        android.util.Log.d("FIREBASE", "Привычка сохранена: $documentId")
                    } else {
                        android.util.Log.e("FIREBASE", "Ошибка сохранения: $documentId")
                    }
                }
            }
        }

        return success
    }


    // Редактирование привычки

    fun updateHabit(id: Int, title: String, desc: String, category: String) {
        if (title.isBlank()) return

        db.updateHabit(id, title.trim(), desc.trim(), category)
        loadHabits()

        val habit = habits.value?.find { it.id == id }

        if (habit != null && firebaseUserId.isNotBlank()) {
            firebaseRepository.saveHabit(firebaseUserId, habit) { saved, message ->
                if (!saved) {
                    android.util.Log.e("FIREBASE", "Ошибка обновления: $message")
                }
            }
        }
    }


    // Удаление привычки

    fun deleteHabit(habit: Habit) {
        db.deleteHabit(habit.id)
        loadHabits()

        if (habit.cloudId.isNotBlank() && firebaseUserId.isNotBlank()) {
            firebaseRepository.deleteHabit(firebaseUserId, habit.cloudId) { success, message ->
                if (!success) {
                    android.util.Log.e("FIREBASE", "Ошибка удаления: $message")
                }
            }
        }
    }


    // Изменение статуса привычки

    fun toggleHabit(habit: Habit) {
        db.toggleHabit(habit.id, !habit.isCompleted)
        loadHabits()

        val updatedHabit = habits.value?.find { it.id == habit.id }

        if (updatedHabit != null && firebaseUserId.isNotBlank()) {
            firebaseRepository.saveHabit(firebaseUserId, updatedHabit) { saved, message ->
                if (!saved) {
                    android.util.Log.e("FIREBASE", "Ошибка обновления: $message")
                }
            }
        }
    }
    fun syncHabitsFromCloud() {
        val uid = firebaseUserId

        if (uid.isBlank() || currentUserEmail.isBlank()) return

        firebaseRepository.loadHabits(uid) { cloudHabits, error ->
            if (error != null) {
                android.util.Log.e("FIREBASE", "Ошибка загрузки: $error")
            } else {
                cloudHabits.forEach { habit ->
                    db.importHabit(currentUserEmail, habit)
                }

                loadHabits()
            }
        }
    }

}
