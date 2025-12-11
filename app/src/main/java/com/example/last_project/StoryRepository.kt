package com.example.last_project

import android.util.Log
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.toObjects
import db.Story
import db.Choice
import db.StoryNode
import kotlinx.coroutines.tasks.await

class StoryRepository {

    private val db = FirebaseFirestore.getInstance()
    private val storiesCollection = db.collection("stories")
    private val nodesCollection = db.collection("nodes")

    suspend fun getAllStories(): List<Story> {
        return try {
            val snapshot = storiesCollection.get().await()
            snapshot.toObjects<Story>()
        } catch (e: Exception) {
            Log.e("Firebase", "Error getting stories", e)
            emptyList()
        }
    }

    suspend fun getNodesForStory(storyId: Int): List<StoryNode> {
        return try {
            val snapshot = nodesCollection
                .whereEqualTo("storyId", storyId)
                .get()
                .await()
            snapshot.toObjects<StoryNode>()
        } catch (e: Exception) {
            Log.e("Firebase", "Error getting nodes", e)
            emptyList()
        }
    }

    fun uploadInitialData(onComplete: () -> Unit) {
        val stories = listOf(
            Story(1, "Тайна маяка", "Мрачный детектив на берегу моря.", 1, R.drawable.lighthouse),
            Story(2, "Марсианин", "Выживание на красной планете.", 10, R.drawable.space)
        )

        val nodes = listOf(
            StoryNode(1, 1, "Вы у двери маяка. Заперто.", listOf(
                Choice("Выбить дверь", 2),
                Choice("Поискать ключ", 3)
            )),
            StoryNode(2, 1, "Дверь слишком крепкая. Вы ушибли плечо.", listOf(
                Choice("Поискать ключ", 3)
            )),
            StoryNode(3, 1, "Вы нашли ключ! Вы внутри.", emptyList()),
            StoryNode(10, 2, "Кислорода осталось на 5 минут.", listOf(
                Choice("Бежать к базе", 11),
                Choice("Починить скафандр", 12)
            )),
            StoryNode(11, 2, "Вы успели! Спасение.", emptyList()),
            StoryNode(12, 2, "Не хватило времени.", emptyList())
        )

        val batch = db.batch()

        stories.forEach { story ->
            val docRef = storiesCollection.document(story.id.toString())
            batch.set(docRef, story)
        }

        nodes.forEach { node ->
            val docRef = nodesCollection.document("${node.storyId}_${node.id}")
            batch.set(docRef, node)
        }

        batch.commit()
            .addOnSuccessListener {
                Log.d("Firebase", "ВСЕ ДАННЫЕ УСПЕШНО ЗАПИСАНЫ!")
                onComplete() // Вызываем callback только когда сервер подтвердил запись
            }
            .addOnFailureListener { e ->
                Log.e("Firebase", "ОШИБКА ЗАПИСИ", e)
            }
    }
}