package db

data class Story(
    // Firebase использует строковые ID для документов, но мы можем хранить int id как поле
    val id: Int = 0,
    val title: String = "",
    val description: String = "",
    val startNodeId: Int = 0,
    val imageResId: Int = 0,
)