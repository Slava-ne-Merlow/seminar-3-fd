package homework

data class BookInfo(
    val title: String,
    val author: String,
    val genre: Genre
)

enum class Genre(val label: String) {
    FANTASY("Фэнтези"),
    ADVENTURE("Приключения"),
    SCIENCE("Наука")
}

object LibraryRules {
    fun loanDays(genre: Genre): Int {
        return when (genre) {
            Genre.FANTASY -> 21
            Genre.ADVENTURE -> 14
            Genre.SCIENCE -> 7
        }
    }
}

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
        require(title.isNotBlank())
        require(author.isNotBlank())
    }

    fun borrow(): Boolean {
        if (isAvailable) {
            isAvailable = false
            return true
        }
        return false
    }

    fun returnToLibrary(): Boolean {
        if (isAvailable) {
            return false
        }
        isAvailable = true
        return true
    }
    fun info(): BookInfo {
        return BookInfo(title, author, genre)
    }
}

interface Notifier {
    fun send(message: String)
}

class ConsoleNotifier() : Notifier {
    override fun send(message: String) {
        println(message)
    }
}

class CountingNotifier() : Notifier {
    var sentCount: Int = 0
        private set
    var lastMessage: String = ""
        private set
    override fun send(message: String) {
        sentCount++
        lastMessage = message
    }
}

class Library(private val books: Array<Book>, private val notifier: Notifier) {
    fun hasBook(id: Int): Boolean {
        for (book in books) {
            if (book.id ==  id) return true
        }
        return false
    }

    fun borrowBook(id: Int): Boolean {
        if (!hasBook(id)) return false
        for (book in books) {
            if (book.id == id){
                if (!book.borrow()) return false
                else {
                    notifier.send("Выдана книга: ${book.title}")
                    return true
                }
            }
        }
        return false
    }

    fun returnBook(id: Int): Boolean {
        if (!hasBook(id)) return false
        for (book in books) {
            if (book.id == id){
                if (!book.returnToLibrary()) return false
                else {
                    notifier.send("Возвращена книга: ${book.title}")
                    return true
                }
            }
        }
        return false
    }

    fun availableCount(): Int {
        var count: Int = 0
        for (book in books) {
            if (book.isAvailable) count++
        }
        return count
    }

    fun countByGenre(genre: Genre): Int {
        var count: Int = 0
        for (book in books) {
            if (book.genre == genre) count++
        }
        return count
    }

    fun report(): String {
        var str: String = ""
        if (books.size < 1) return "Библиотека пуста"
        for (book in books) {
            str += "${book.id}. ${book.title} — ${book.author}: " +
                    if (book.isAvailable) "доступна" else "выдана"
            if (books.indexOf(book) != books.size - 1) str += "\n"
        }
        return str
    }
}
