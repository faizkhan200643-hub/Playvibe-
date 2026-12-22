package com.example.data

data class SpyWordPair(
    val civilianWord: String,
    val spyWord: String,
    val civilianClues: List<String>,
    val spyClues: List<String>
)

data class TriviaQuestion(
    val category: String,
    val prompt: String,
    val options: List<String>,
    val correctIndex: Int
)

data class DrawPrompt(
    val word: String,
    val hint: String,
    val category: String
)

object GameContent {
    val companionNames = listOf("Zara", "Kabir", "Maya", "Rohan", "Neha", "Vikram", "Anaya")

    val spyPairs = listOf(
        SpyWordPair(
            civilianWord = "Pizza",
            spyWord = "Burger",
            civilianClues = listOf("Great for late-night parties", "Comes in slices", "Melted cheese on top", "Always ordered with friends"),
            spyClues = listOf("Best with crispy fries", "Stacked in soft buns", "Easy to eat with hands")
        ),
        SpyWordPair(
            civilianWord = "Chai",
            spyWord = "Coffee",
            civilianClues = listOf("Evening rain feels incomplete without it", "Hot cup energy booster", "Best with biscuits", "Made in every home"),
            spyClues = listOf("Strong roasted aroma", "Cafe favorite drink", "Keeps you awake late")
        ),
        SpyWordPair(
            civilianWord = "Guitar",
            spyWord = "Piano",
            civilianClues = listOf("Classic bonfire vibe", "Strummed with fingers", "Six strings of magic", "Easy to carry around"),
            spyClues = listOf("Black and white keys", "Used in grand concerts", "Makes rich melodies")
        ),
        SpyWordPair(
            civilianWord = "Beach",
            spyWord = "Pool",
            civilianClues = listOf("Sunset walks feel dreamy here", "Waves make relaxing sounds", "Sand under your shoes", "Needs sunglasses & sunscreen"),
            spyClues = listOf("Clear blue water", "Fun splash parties", "Great on a hot afternoon")
        ),
        SpyWordPair(
            civilianWord = "Instagram",
            spyWord = "YouTube",
            civilianClues = listOf("Scroll reels all night", "Filters and stories everywhere", "Daily photo updates", "Double-tap to love"),
            spyClues = listOf("Watch long vlogs and tutorials", "Subscribe and hit bell", "Full-screen video binge")
        ),
        SpyWordPair(
            civilianWord = "Cricket",
            spyWord = "Football",
            civilianClues = listOf("Whole stadium roars for sixes", "Eleven players on the field", "Bat and ball legends", "Huge summer tournaments"),
            spyClues = listOf("Ninety minutes of pure stamina", "Epic last-minute goals", "Global fever every 4 years")
        ),
        SpyWordPair(
            civilianWord = "Headphones",
            spyWord = "Speaker",
            civilianClues = listOf("Blocks out noisy crowds", "Private concert anytime", "Comfort during travel", "Essential for gaming focus"),
            spyClues = listOf("Fills the whole room with bass", "Party centerpiece", "Share music with everyone")
        ),
        SpyWordPair(
            civilianWord = "Rain",
            spyWord = "Snow",
            civilianClues = listOf("Makes roads smell earthy", "Brings cool breeze & umbrellas", "Paper boats float in it", "Calls for hot snacks"),
            spyClues = listOf("Turns rooftops bright white", "Cold enough for thick jackets", "Magic in winter mountains")
        )
    )

    val drawPrompts = listOf(
        DrawPrompt("Crown", "Kings and winners wear this", "Party"),
        DrawPrompt("Rocket", "Flies straight to the stars", "Space"),
        DrawPrompt("Pizza", "Cheesy triangle slice", "Food"),
        DrawPrompt("Headphones", "Wear to jam to music", "Music"),
        DrawPrompt("Lightning", "Flashes during a storm", "Nature"),
        DrawPrompt("Camera", "Captures happy memories", "Tech"),
        DrawPrompt("Balloon", "Floats up at birthdays", "Party"),
        DrawPrompt("Star", "Shines bright in night sky", "Space"),
        DrawPrompt("Umbrella", "Keeps you dry in monsoon", "Daily"),
        DrawPrompt("Heart", "Symbol of friendship & likes", "Vibe"),
        DrawPrompt("Moon", "Glows beside the stars", "Space"),
        DrawPrompt("Trophy", "Given to the champion", "Gaming"),
        DrawPrompt("Cupcake", "Sweet frosted treat", "Food"),
        DrawPrompt("Ice Cream", "Melts fast in summer", "Food"),
        DrawPrompt("House", "Cozy place with a roof", "Daily"),
        DrawPrompt("Sunglasses", "Cool sunny-day accessory", "Style")
    )

    val triviaQuestions = listOf(
        TriviaQuestion("Gaming", "Which classic arcade character loves eating yellow dots?", listOf("Sonic", "Pac-Man", "Mario", "Kirby"), 1),
        TriviaQuestion("Space", "Which planet is famously known as the Red Planet?", listOf("Venus", "Jupiter", "Mars", "Saturn"), 2),
        TriviaQuestion("Pop Culture", "In Minecraft, which green mob explodes if it sneaks close?", listOf("Skeleton", "Enderman", "Creeper", "Slime"), 2),
        TriviaQuestion("Music", "How many standard strings does an acoustic guitar have?", listOf("4", "5", "6", "8"), 2),
        TriviaQuestion("Tech", "What does 'Wi-Fi' help devices do wirelessly?", listOf("Charge batteries", "Connect to a network", "Cool the CPU", "Print photos"), 1),
        TriviaQuestion("Geography", "Which city is called the 'City of Lights'?", listOf("Tokyo", "Paris", "Dubai", "Sydney"), 1),
        TriviaQuestion("Science", "What gas do plants absorb from the air during photosynthesis?", listOf("Oxygen", "Nitrogen", "Carbon Dioxide", "Helium"), 2),
        TriviaQuestion("Sports", "How many rings appear on the official Olympic flag?", listOf("4", "5", "6", "7"), 1),
        TriviaQuestion("Gaming", "What is the top victory phrase in PUBG / BGMI?", listOf("Game Over", "Winner Winner Chicken Dinner", "Checkmate", "Strike Out"), 1),
        TriviaQuestion("Movies", "Which superhero uses a circular vibranium shield?", listOf("Iron Man", "Thor", "Captain America", "Flash"), 2),
        TriviaQuestion("Nature", "Which mammal is the fastest runner on land?", listOf("Lion", "Cheetah", "Horse", "Tiger"), 1),
        TriviaQuestion("Food", "Sushi originally comes from which country?", listOf("Italy", "Japan", "Mexico", "Thailand"), 1),
        TriviaQuestion("Space", "Which galaxy is our Solar System located in?", listOf("Andromeda", "Milky Way", "Whirlpool", "Sombrero"), 1),
        TriviaQuestion("Music", "Which clef is used for higher-pitched notes on piano?", listOf("Treble clef", "Bass clef", "Sharp clef", "Beat clef"), 0),
        TriviaQuestion("Gaming", "In Chess, which piece can move in an L-shape?", listOf("Bishop", "Rook", "Knight", "Queen"), 2),
        TriviaQuestion("Geography", "Which ocean is the largest on Earth?", listOf("Atlantic", "Indian", "Arctic", "Pacific"), 3)
    )
}
