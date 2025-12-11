package db

data class StoryNode(
    val id: Int = 0,
    val storyId: Int = 0,
    val text: String = "",
    val choices: List<Choice> = emptyList()
)