package com.pacer.app.data.model

enum class QuoteAuthorFilter(val storageKey: String) {
    ALL("all"),
    MUSIC("music"),
    SCIENCE("science");

    companion object {
        fun fromStorageKey(key: String?): QuoteAuthorFilter = when (key) {
            "clapton", "hendrix" -> MUSIC
            else -> entries.firstOrNull { it.storageKey == key } ?: ALL
        }
    }
}

data class Quote(
    val text: String,
    val author: String,
    val authorFilter: QuoteAuthorFilter
)

object PacerQuotes {
    val all: List<Quote> = listOf(
        Quote("Music survives everything, and like God, it is always present. It needs no help, and suffers no hindrance.", "Eric Clapton", QuoteAuthorFilter.MUSIC),
        Quote("Blues is easy to play, but hard to feel.", "Jimi Hendrix", QuoteAuthorFilter.MUSIC),
        Quote("I don’t really live on compliments.", "Jimi Hendrix", QuoteAuthorFilter.MUSIC),
        Quote("Start with a shovel, wind up with a spoon.", "Jimi Hendrix", QuoteAuthorFilter.MUSIC),
        Quote("The important thing is not to stop questioning.", "Albert Einstein", QuoteAuthorFilter.SCIENCE),
        Quote("Curiosity has its own reason for existing.", "Albert Einstein", QuoteAuthorFilter.SCIENCE),
        Quote("Imagination is more important than knowledge.", "Albert Einstein", QuoteAuthorFilter.SCIENCE),
        Quote("What I cannot create, I do not understand.", "Richard Feynman", QuoteAuthorFilter.SCIENCE),
        Quote("The first principle is that you must not fool yourself and you are the easiest person to fool.", "Richard Feynman", QuoteAuthorFilter.SCIENCE),
        Quote("We must have perseverance and above all confidence in ourselves.", "Marie Skłodowska-Curie", QuoteAuthorFilter.SCIENCE),
        Quote("I am among those who think that science has great beauty.", "Marie Skłodowska-Curie", QuoteAuthorFilter.SCIENCE),
        Quote("The progressive development of man is vitally dependent on invention.", "Nikola Tesla", QuoteAuthorFilter.SCIENCE),
        Quote("Wisdom is the daughter of experience.", "Leonardo da Vinci", QuoteAuthorFilter.SCIENCE),
        Quote("We shape our buildings and afterwards our buildings shape us.", "Winston Churchill", QuoteAuthorFilter.SCIENCE),
        Quote("You do not rise to the level of your goals. You fall to the level of your systems.", "James Clear", QuoteAuthorFilter.SCIENCE),
        Quote("Nothing, Lucilius, is ours, except time.", "Seneca", QuoteAuthorFilter.SCIENCE),
        Quote("While we are postponing, life speeds by.", "Seneca", QuoteAuthorFilter.SCIENCE),
        Quote("Lay hold of today’s task, and you will not need to depend so much upon to-morrow.", "Seneca", QuoteAuthorFilter.SCIENCE),
        Quote("To be everywhere is to be nowhere.", "Seneca", QuoteAuthorFilter.SCIENCE),
        Quote("We suffer more often in imagination than in reality.", "Seneca", QuoteAuthorFilter.SCIENCE),
        Quote("You should keep learning as long as you are ignorant,—even to the end of your life, if there is anything in the proverb.", "Seneca", QuoteAuthorFilter.SCIENCE),
        Quote("Do every act of thy life as if it were the last.", "Marcus Aurelius", QuoteAuthorFilter.SCIENCE),
        Quote("Look within.", "Marcus Aurelius", QuoteAuthorFilter.SCIENCE),
        Quote("If it is not right, do not do it. If it is not true, do not say it.", "Marcus Aurelius", QuoteAuthorFilter.SCIENCE),
        Quote("No longer talk at all about the kind of man that a good man ought to be, but be such.", "Marcus Aurelius", QuoteAuthorFilter.SCIENCE),
        Quote("Some things are in our control and others not.", "Epictetus", QuoteAuthorFilter.SCIENCE),
        Quote("First say to yourself what you would be, and then do what you have to do.", "Epictetus", QuoteAuthorFilter.SCIENCE),
        Quote("No great thing is created suddenly.", "Epictetus", QuoteAuthorFilter.SCIENCE),
        Quote("All men by nature desire to know.", "Aristotle", QuoteAuthorFilter.SCIENCE),
        Quote("For one swallow does not make a summer, nor does one day.", "Aristotle", QuoteAuthorFilter.SCIENCE),
        Quote("For the things we have to learn before we can do them, we learn by doing them.", "Aristotle", QuoteAuthorFilter.SCIENCE),
        Quote("Reading maketh a full man, conference a ready man, and writing an exact man.", "Francis Bacon", QuoteAuthorFilter.SCIENCE),
        Quote("Some books are to be tasted, others to be swallowed, and some few to be chewed and digested.", "Francis Bacon", QuoteAuthorFilter.SCIENCE),
        Quote("I think, therefore I am.", "René Descartes", QuoteAuthorFilter.SCIENCE),
        Quote("If I have seen further it is by standing on the shoulders of Giants.", "Isaac Newton", QuoteAuthorFilter.SCIENCE),
        Quote("I am a firm believer that without speculation there is no good and original observation.", "Charles Darwin", QuoteAuthorFilter.SCIENCE),
        Quote("The Analytical Engine weaves algebraical patterns just as the Jacquard-loom weaves flowers and leaves.", "Ada Lovelace", QuoteAuthorFilter.SCIENCE),
        Quote("Nothing is too wonderful to be true, if it be consistent with the laws of nature.", "Michael Faraday", QuoteAuthorFilter.SCIENCE),
        Quote("My experience is what I agree to attend to.", "William James", QuoteAuthorFilter.SCIENCE),
        Quote("Everyone knows what attention is.", "William James", QuoteAuthorFilter.SCIENCE),
        Quote("Our life is frittered away by detail.", "Henry David Thoreau", QuoteAuthorFilter.SCIENCE),
        Quote("Simplicity, simplicity, simplicity!", "Henry David Thoreau", QuoteAuthorFilter.SCIENCE),
        Quote("I went to the woods because I wished to live deliberately.", "Henry David Thoreau", QuoteAuthorFilter.SCIENCE),
        Quote("Nothing great was ever achieved without enthusiasm.", "Ralph Waldo Emerson", QuoteAuthorFilter.SCIENCE),
        Quote("A foolish consistency is the hobgoblin of little minds.", "Ralph Waldo Emerson", QuoteAuthorFilter.SCIENCE),
        Quote("Lost time is never found again.", "Benjamin Franklin", QuoteAuthorFilter.SCIENCE),
        Quote("Well done is better than well said.", "Benjamin Franklin", QuoteAuthorFilter.SCIENCE),
        Quote("Dost thou love life? Then do not squander time, for that’s the stuff life is made of.", "Benjamin Franklin", QuoteAuthorFilter.SCIENCE),
        Quote("The heart has its reasons, which reason does not know.", "Blaise Pascal", QuoteAuthorFilter.SCIENCE),
        Quote("He who knows only his own side of the case, knows little of that.", "John Stuart Mill", QuoteAuthorFilter.SCIENCE)
    )

    fun forFilter(filter: QuoteAuthorFilter): List<Quote> =
        if (filter == QuoteAuthorFilter.ALL) all else all.filter { it.authorFilter == filter }

    fun pickRandom(
        filter: QuoteAuthorFilter,
        exclude: Quote? = null
    ): Quote {
        val pool = forFilter(filter).ifEmpty { all }
        val candidates = if (pool.size > 1 && exclude != null) {
            pool.filterNot { it == exclude }.ifEmpty { pool }
        } else {
            pool
        }
        return candidates.random()
    }
}
