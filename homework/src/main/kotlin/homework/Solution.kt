package homework

enum class Genre(val label: String) {
    FANTASY("Фэнтези"),
    ADVENTURE("Приключения"),
    SCIENCE("Наука")
}

object LibraryRules {
    fun loanDays(genre: Genre): Int {
        return when(genre) {
            Genre.FANTASY -> 21
            Genre.ADVENTURE -> 14
            Genre.SCIENCE -> 7
        }
    }
}

data class BookInfo (
    val title: String,
    val author: String,
    val genre: Genre
)
class Book(
    val id: Int,
    val title: String,
    val author: String,
    val genre: Genre = Genre.FANTASY,
) {
    var isAvailable: Boolean = true
        private set

    init {
        require(id > 0)
        require(author.isNotBlank())
        require(title.isNotBlank())
    }
    fun info(): BookInfo {
        return BookInfo(title, author, genre)
    }
    fun borrow(): Boolean {
        when(isAvailable) {
            true -> {
                isAvailable = false
                return true
            }
            false -> return false
        }
    }

    fun returnToLibrary(): Boolean {
        when(isAvailable) {
            false -> {
                isAvailable = true
                return true
            }
            true -> return false
        }
    }
}

interface Notifier {
    fun send(message: String)
}
class ConsoleNotifier : Notifier {
    override fun send(message: String) {
        println(message)
    }
}
class CountingNotifier : Notifier {
    var sentCount: Int = 0
        private set
    var lastMessage: String = ""
        private set

    override fun send(message: String) {
        lastMessage = message
        sentCount++
    }
}
class Library(private val books: Array<Book>, private val notifier: Notifier) {
    fun hasBook(id: Int): Boolean {
        return books.any { it.id == id }
    }

    fun borrowBook(id: Int): Boolean {
        val book = books.find {it.id == id} ?: return false
        if (book.borrow()) {
            println("Выдана книга: ${book.title}")
            return true
        }
        return false

    }
    fun returnBook(id: Int): Boolean {
        if (id <= 0) return false
        val book = books.find { it.id == id } ?: return false
        if (book.returnToLibrary()) {
            notifier.send("Возвращена книга: ${book.title}")
            return true
        }
        return false
    }

    fun availableCount(): Int {
        return books.count { it.isAvailable }
    }

    fun countByGenre(genre: Genre): Int {
        return books.count { it.genre == genre }
    }

    fun report(): String {
        if (books.isEmpty()) return "Библиотека пуста"

        var result = ""
        for (i in books.indices) {
            val book = books[i]
            val status = if (book.isAvailable) "доступна" else "выдана"
            result += "${book.id}. ${book.title} — ${book.author}: $status"
            if (i < books.lastIndex) {
                result += "\n"
            }
        }
        return result
    }
}
