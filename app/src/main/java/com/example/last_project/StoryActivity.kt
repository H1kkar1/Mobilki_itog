package com.example.last_project

import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.last_project.databinding.ActivityStoryBinding
import db.StoryNode
import kotlinx.coroutines.launch

class StoryActivity : AppCompatActivity() {

    private lateinit var binding: ActivityStoryBinding
    private val repository = StoryRepository()
    private var currentNode: StoryNode? = null
    private var allNodes: List<StoryNode> = emptyList()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityStoryBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val storyId = intent.getIntExtra("STORY_ID", -1)
        val storyTitle = intent.getStringExtra("STORY_TITLE") ?: "История"
        title = storyTitle

        if (storyId == -1) {
            finish()
            return
        }

        loadGameData(storyId)

        // Обработчики кнопок выбора (пример для 2 кнопок)
        binding.btnChoice1.setOnClickListener {
            makeChoice(0)
        }
        binding.btnChoice2.setOnClickListener {
            makeChoice(1)
        }
    }

    private fun loadGameData(storyId: Int) {
        lifecycleScope.launch {
            // Загружаем ВСЕ узлы этой истории из Firebase
            allNodes = repository.getNodesForStory(storyId)

            if (allNodes.isNotEmpty()) {

                val startNode = allNodes.find { it.id == 1 || it.id == 10 }

                if (startNode != null) {
                    showNode(startNode)
                } else {
                    showNode(allNodes[0])
                }
            } else {
                Toast.makeText(this@StoryActivity, "Ошибка загрузки истории", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun showNode(node: StoryNode) {
        currentNode = node
        binding.tvStoryText.text = node.text

        val choices = node.choices

        if (choices.isEmpty()) {


            binding.btnChoice1.text = "Вернуться в меню"
            binding.btnChoice1.isEnabled = true
            binding.btnChoice1.alpha = 1.0f
            binding.btnChoice1.setOnClickListener {
                finish()
            }

            binding.btnChoice2.text = ""
            binding.btnChoice2.isEnabled = false
            binding.btnChoice2.alpha = 0.0f

        } else {
            binding.btnChoice1.text = choices[0].text
            binding.btnChoice1.isEnabled = true
            binding.btnChoice1.alpha = 1.0f
            binding.btnChoice1.setOnClickListener {
                makeChoice(0)
            }

            if (choices.size > 1) {
                binding.btnChoice2.text = choices[1].text
                binding.btnChoice2.isEnabled = true
                binding.btnChoice2.alpha = 1.0f
                binding.btnChoice2.setOnClickListener {
                    makeChoice(1)
                }
            } else {
                binding.btnChoice2.text = "-"
                binding.btnChoice2.isEnabled = false
                binding.btnChoice2.alpha = 0.5f
            }
        }
    }

    private fun makeChoice(choiceIndex: Int) {
        currentNode?.let { node ->
            if (choiceIndex < node.choices.size) {
                val nextId = node.choices[choiceIndex].nextNodeId
                val nextNode = allNodes.find { it.id == nextId }
                if (nextNode != null) {
                    showNode(nextNode)
                } else {
                    Toast.makeText(this, "Конец ветки", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }
}