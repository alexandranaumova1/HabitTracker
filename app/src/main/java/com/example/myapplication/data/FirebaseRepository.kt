
package com.example.myapplication.data

import com.google.firebase.firestore.FirebaseFirestore

class FirebaseRepository {

    private val firestore = FirebaseFirestore.getInstance()

    private fun habitsCollection(userId: String) =
        firestore.collection("users")
            .document(userId)
            .collection("habits")

    fun saveHabit(
        userId: String,
        habit: Habit,
        onResult: (Boolean, String?) -> Unit
    ) {
        val collection = habitsCollection(userId)

        val document = if (habit.cloudId.isBlank()) {
            collection.document()
        } else {
            collection.document(habit.cloudId)
        }

        val data = hashMapOf(
            "title" to habit.title,
            "description" to habit.description,
            "isCompleted" to habit.isCompleted,
            "date" to habit.date,
            "category" to habit.category
        )

        document.set(data)
            .addOnSuccessListener {
                onResult(true, document.id)
            }
            .addOnFailureListener { exception ->
                onResult(false, exception.message)
            }
    }

    fun loadHabits(
        userId: String,
        onResult: (List<Habit>, String?) -> Unit
    ) {
        habitsCollection(userId)
            .get()
            .addOnSuccessListener { snapshot ->

                val habits = snapshot.documents.mapNotNull { document ->

                    val title = document.getString("title") ?: return@mapNotNull null

                    Habit(
                        id = 0,
                        title = title,
                        description = document.getString("description") ?: "",
                        isCompleted = document.getBoolean("isCompleted") ?: false,
                        date = document.getString("date") ?: "",
                        category = document.getString("category") ?: "Личное",
                        cloudId = document.id
                    )
                }

                onResult(habits, null)
            }
            .addOnFailureListener { exception ->
                onResult(emptyList(), exception.message)
            }
    }


    fun deleteHabit(
        userId: String,
        cloudId: String,
        onResult: (Boolean, String?) -> Unit
    ) {
        habitsCollection(userId)
            .document(cloudId)
            .delete()
            .addOnSuccessListener {
                onResult(true, null)
            }
            .addOnFailureListener { exception ->
                onResult(false, exception.message)
            }
    }
}
