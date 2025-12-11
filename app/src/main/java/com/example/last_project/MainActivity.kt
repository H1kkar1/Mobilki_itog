package com.example.last_project

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import androidx.lifecycle.Observer
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.last_project.databinding.ActivityMainBinding
import com.google.android.material.floatingactionbutton.FloatingActionButton
import kotlinx.coroutines.launch

class MainActivity : AppCompatActivity() {

    private val storyViewModel: StoryViewModel by viewModels()
    val repository = StoryRepository()
    private lateinit var binding: ActivityMainBinding
    private lateinit var adapter: StoryListAdapter
    private val requestPermissionLauncher =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { isGranted: Boolean ->
            if (isGranted) {
                sendNotification()
            } else {
                Toast.makeText(this, "Уведомления отключены", Toast.LENGTH_SHORT).show()
            }
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val recyclerView = findViewById<RecyclerView>(R.id.recyclerView)
        val btnUploadData = findViewById<Button>(R.id.btnUploadData) // Наша кнопка
        val notifyButton = findViewById<FloatingActionButton>(R.id.notifyButton)
        binding = ActivityMainBinding.inflate(layoutInflater)
        recyclerView.layoutManager = LinearLayoutManager(this)

        adapter = StoryListAdapter(emptyList()) { story ->
            // Код перехода на экран истории (Intent)
            val intent = android.content.Intent(this, StoryActivity::class.java)
            intent.putExtra("STORY_ID", story.id)
            intent.putExtra("STORY_TITLE", story.title)
            startActivity(intent)
        }

        // --- ЛОГИКА FIREBASE ---
        storyViewModel.stories.observe(this, Observer { stories ->
            if (!stories.isNullOrEmpty()) {
                btnUploadData.visibility = View.GONE
                recyclerView.visibility = View.VISIBLE

                recyclerView.adapter = StoryListAdapter(stories) { story ->
                    val intent = Intent(this, StoryActivity::class.java).apply {
                        // Передаем простые типы данных
                        putExtra("STORY_ID", story.id)
                        putExtra("STORY_TITLE", story.title)
                    }
                    startActivity(intent)
                }
            } else {
                btnUploadData.visibility = View.VISIBLE
                recyclerView.visibility = View.GONE
            }
        })

        btnUploadData.setOnClickListener {
            Toast.makeText(this, "Отправка данных на сервер...", Toast.LENGTH_SHORT).show()
            storyViewModel.uploadDefaultData() // Вызов метода загрузки в Firebase
        }

        createNotificationChannel()

        notifyButton.setOnClickListener {
            askForNotificationPermission()
        }
        binding.recyclerView.layoutManager = LinearLayoutManager(this)
        binding.recyclerView.adapter = adapter
        // --- ЭТО МЫ ЗАКРЫВАЕМ, ДАННЫЕ УЖЕ ЕСТЬ ---
        /*
        repository.uploadInitialData {
            // Этот код сработает, когда отправка завершится
            runOnUiThread {
                Toast.makeText(this, "Данные отправлены!", Toast.LENGTH_SHORT).show()
                loadStories() // Обновляем список на экране
            }
        }
        */
        // -----------------------------------------
    }

    private fun askForNotificationPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            when {
                ContextCompat.checkSelfPermission(
                    this, Manifest.permission.POST_NOTIFICATIONS
                ) == PackageManager.PERMISSION_GRANTED -> {
                    sendNotification()
                }
                else -> {
                    requestPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                }
            }
        } else {
            sendNotification()
        }
    }
    private fun loadStories() {
        val repository = StoryRepository()
        lifecycleScope.launch {
            val stories = repository.getAllStories()
            if (stories.isNotEmpty()) {
                adapter.stories = stories
                adapter.notifyDataSetChanged()
            } else {
                Toast.makeText(this@MainActivity, "Список историй пуст", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val name = "StorySphere Reminders"
            val descriptionText = "Уведомления о новых историях"
            val importance = NotificationManager.IMPORTANCE_DEFAULT
            val channel = NotificationChannel("story_channel", name, importance).apply {
                description = descriptionText
            }
            val notificationManager: NotificationManager =
                getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            notificationManager.createNotificationChannel(channel)
        }
    }

    private fun sendNotification() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
            return
        }

        try {
            val builder = NotificationCompat.Builder(this, "story_channel")
                .setSmallIcon(android.R.drawable.ic_dialog_info)
                .setContentTitle("Новая история ждет!")
                .setContentText("Загляните в StorySphere, чтобы начать новое приключение.")
                .setPriority(NotificationCompat.PRIORITY_DEFAULT)
                .setAutoCancel(true)

            NotificationManagerCompat.from(this).notify(1, builder.build())
        } catch (e: SecurityException) {
            e.printStackTrace()
        }
    }
}