package com.example.remote

object ScienceExhibitionCatalog {

    val welcomeMessage = """
        👋 Welcome!
        
        I am M.S.V AI Agent.
        
        Ask me about:
        • Artificial Intelligence
        • Science
        • Computer
        • School
        • Homework
    """.trimIndent()

    val suggestedQuestions = listOf(
        "🤖 What is AI?",
        "🔬 What is Science?",
        "💻 What is a Computer?",
        "🏫 Tell me about M.S.V School",
        "📚 Homework Help",
        "⚡ Science Project Ideas",
        "☀️ How does Solar Energy work?",
        "🧬 What is DNA?"
    )

    private val catalogMap = mapOf(
        "hello" to "Hello 👋 Welcome to M.S.V AI Agent.",
        "hi" to "Hi! How can I help you?",
        "hey" to "Hello! Ask me any question about science, computer, or AI.",
        "ai" to "Artificial Intelligence (AI) enables computers to learn, solve problems, and answer questions like a human mind.",
        "artificial intelligence" to "Artificial Intelligence (AI) is a branch of computer science that builds smart systems capable of speech recognition, decision making, and learning.",
        "science" to "Science is the systematic study of the structure and behavior of the physical and natural world through observation and experiments.",
        "computer" to "A computer is an electronic machine that accepts input, processes data, stores information, and produces accurate output.",
        "school" to "Welcome to M.S.V School! This mobile application is presented as a Science Exhibition Demonstration.",
        "m.s.v" to "M.S.V School is dedicated to excellence in education, science, and technological innovation.",
        "msv" to "Welcome to M.S.V School! We empower students with knowledge and scientific curiosity.",
        "homework" to "Please check your class homework notebook or ask your teacher for guidance.",
        "thank" to "You're welcome! 😊 Keep exploring science!",
        "thanks" to "You're welcome! Feel free to ask more questions.",
        "bye" to "Goodbye! Have a great day and happy learning!",
        "project" to "Great science project ideas:\n1. Solar powered water heater model\n2. Smart AI obstacle detector\n3. Hydraulic crane using syringes\n4. Acid-Base indicator using turmeric",
        "solar" to "Solar energy converts sunlight into electricity using photovoltaic solar cells, clean and renewable energy!",
        "dna" to "DNA (Deoxyribonucleic Acid) is the hereditary molecule that carries genetic instructions for all living organisms.",
        "gravity" to "Gravity is the fundamental force that attracts objects toward each other, keeping planets in orbit around stars."
    )

    fun findOfflineAnswer(query: String): String? {
        val lower = query.lowercase().trim()
        
        // Match exact or containment keys
        for ((key, value) in catalogMap) {
            if (lower == key || lower.contains(key)) {
                return value
            }
        }
        return null
    }

    fun getDefaultFallback(): String {
        return "I am M.S.V AI Agent in Science Exhibition Mode. You can ask me about AI, Science, Computer, M.S.V School, or Science Projects!"
    }
}
