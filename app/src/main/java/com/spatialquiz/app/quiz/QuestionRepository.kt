package com.spatialquiz.app.quiz

class QuestionRepository {

    private val questions = listOf(
        // Spatial Computing & CV
        Question(
            id = 1,
            category = QuizCategory.SPATIAL_COMPUTING,
            questionText = "What coordinate axis in 3D spatial computing represents depth (distance from user)?",
            options = listOf("X-axis", "Y-axis", "Z-axis", "W-axis"),
            correctIndex = 2,
            explanation = "In 3D Cartesian coordinate systems, the Z-axis represents depth toward or away from the viewer."
        ),
        Question(
            id = 2,
            category = QuizCategory.SPATIAL_COMPUTING,
            questionText = "How many degrees of freedom (DoF) track both rotational and translational movements?",
            options = listOf("3 DoF", "4 DoF", "6 DoF", "9 DoF"),
            correctIndex = 2,
            explanation = "6 DoF tracks 3 positional dimensions (X, Y, Z) and 3 rotational dimensions (Pitch, Yaw, Roll)."
        ),
        Question(
            id = 3,
            category = QuizCategory.SPATIAL_COMPUTING,
            questionText = "Which hand gesture is universally used for primary selection in spatial UI?",
            options = listOf("Fist bump", "Pinch gesture", "Open palm wave", "Thumb downward"),
            correctIndex = 1,
            explanation = "Pinching index finger and thumb provides precise, natural physical contact confirmation."
        ),
        Question(
            id = 4,
            category = QuizCategory.SPATIAL_COMPUTING,
            questionText = "What computer vision technique reconstructs 3D environments from camera movements?",
            options = listOf("SLAM", "OCR", "Raytracing", "Bloom Filter"),
            correctIndex = 0,
            explanation = "SLAM (Simultaneous Localization and Mapping) tracks device position while mapping surroundings."
        ),
        Question(
            id = 5,
            category = QuizCategory.SPATIAL_COMPUTING,
            questionText = "What optical phenomenon simulates translucency and background blur in modern spatial UI?",
            options = listOf("Glassmorphism", "Skeuomorphism", "Brutalism", "Flat 2.0"),
            correctIndex = 0,
            explanation = "Glassmorphism uses translucent backdrops, frosted blur, and soft glowing edges."
        ),

        // AI & Tech
        Question(
            id = 6,
            category = QuizCategory.AI_AND_TECH,
            questionText = "Which neural network architecture introduced the self-attention mechanism in 2017?",
            options = listOf("CNN", "Transformer", "RNN", "Perceptron"),
            correctIndex = 1,
            explanation = "The Transformer architecture introduced self-attention in the famous 'Attention Is All You Need' paper."
        ),
        Question(
            id = 7,
            category = QuizCategory.AI_AND_TECH,
            questionText = "What is the standard Android framework for building modern reactive Compose UIs?",
            options = listOf("Jetpack Compose", "Flutter", "React Native", "SwiftUI"),
            correctIndex = 0,
            explanation = "Jetpack Compose is Android's modern declarative toolkit for building native UI."
        ),
        Question(
            id = 8,
            category = QuizCategory.AI_AND_TECH,
            questionText = "Which Camera API provides a simplified, lifecycle-aware pipeline in Android?",
            options = listOf("Camera1", "Camera2 NDK", "CameraX", "DirectShow"),
            correctIndex = 2,
            explanation = "CameraX provides a consistent, easy-to-use API that works across 99%+ of Android devices."
        ),

        // Cosmos & Science
        Question(
            id = 9,
            category = QuizCategory.SCIENCE_AND_SPACE,
            questionText = "What is the speed of light in a vacuum approximately in km/s?",
            options = listOf("150,000 km/s", "300,000 km/s", "500,000 km/s", "1,000,000 km/s"),
            correctIndex = 1,
            explanation = "Light travels at approximately 299,792 km per second in vacuum."
        ),
        Question(
            id = 10,
            category = QuizCategory.SCIENCE_AND_SPACE,
            questionText = "Which space telescope captured the deepest infrared image of the early universe in 2022?",
            options = listOf("Hubble", "James Webb (JWST)", "Spitzer", "Kepler"),
            correctIndex = 1,
            explanation = "The James Webb Space Telescope uses high-resolution infrared instruments to observe deep cosmos."
        ),

        // Logic & Math
        Question(
            id = 11,
            category = QuizCategory.LOGIC_AND_MATH,
            questionText = "What is the result of 25 + 17 × 2 in standard order of operations?",
            options = listOf("84", "59", "67", "72"),
            correctIndex = 1,
            explanation = "Multiplication first: 17 × 2 = 34, then 25 + 34 = 59."
        ),
        Question(
            id = 12,
            category = QuizCategory.LOGIC_AND_MATH,
            questionText = "If a 3D bounding box has dimensions 4 × 5 × 6, what is its total volume?",
            options = listOf("60", "120", "150", "240"),
            correctIndex = 1,
            explanation = "Volume = length × width × height = 4 × 5 × 6 = 120."
        ),

        // General Knowledge & World
        Question(
            id = 13,
            category = QuizCategory.GENERAL_KNOWLEDGE,
            questionText = "Which ocean is the largest and deepest on planet Earth?",
            options = listOf("Atlantic Ocean", "Indian Ocean", "Pacific Ocean", "Arctic Ocean"),
            correctIndex = 2,
            explanation = "The Pacific Ocean covers over 30% of Earth's surface and contains the Mariana Trench."
        ),
        Question(
            id = 14,
            category = QuizCategory.GENERAL_KNOWLEDGE,
            questionText = "Which island nation is famous for the Komodo dragon, the world's largest living lizard?",
            options = listOf("Madagascar", "Indonesia", "Australia", "Philippines"),
            correctIndex = 1,
            explanation = "Komodo dragons are native to the Indonesian islands of Komodo, Rinca, and Flores."
        )
    )

    fun getQuestions(category: QuizCategory? = null, count: Int = 8): List<Question> {
        val pool = if (category == null) questions else questions.filter { it.category == category }
        return pool.shuffled().take(count)
    }

    fun getAllCategories(): List<QuizCategory> = QuizCategory.values().toList()
}
