package com.serbianapp.data

data class AlphabetLetter(
    val latin: String,
    val cyrillic: String,
    val pronunciationRu: String,
    val exampleLatin: String,
    val exampleCyrillic: String,
    val exampleRussian: String
)

/** 30 букв сербского алфавита в принятом порядке. */
object SerbianAlphabet {
    val letters = listOf(
        AlphabetLetter("A", "А", "а", "avion", "авион", "самолёт"),
        AlphabetLetter("B", "Б", "б", "baba", "баба", "бабушка"),
        AlphabetLetter("C", "Ц", "ц", "crn", "црн", "чёрный"),
        AlphabetLetter("Č", "Ч", "ч", "čaša", "чаша", "стакан"),
        AlphabetLetter("Ć", "Ћ", "мягкое ч", "ćerka", "ћерка", "дочь"),
        AlphabetLetter("D", "Д", "д", "dan", "дан", "день"),
        AlphabetLetter("Dž", "Џ", "дж", "džep", "џеп", "карман"),
        AlphabetLetter("Đ", "Ђ", "мягкое дж", "đak", "ђак", "ученик"),
        AlphabetLetter("E", "Е", "э", "ekran", "екран", "экран"),
        AlphabetLetter("F", "Ф", "ф", "film", "филм", "фильм"),
        AlphabetLetter("G", "Г", "г", "grad", "град", "город"),
        AlphabetLetter("H", "Х", "х", "hleb", "хлеб", "хлеб"),
        AlphabetLetter("I", "И", "и", "igra", "игра", "игра"),
        AlphabetLetter("J", "Ј", "й", "jezik", "језик", "язык"),
        AlphabetLetter("K", "К", "к", "kuća", "кућа", "дом"),
        AlphabetLetter("L", "Л", "л", "list", "лист", "лист"),
        AlphabetLetter("Lj", "Љ", "ль", "ljubav", "љубав", "любовь"),
        AlphabetLetter("M", "М", "м", "more", "море", "море"),
        AlphabetLetter("N", "Н", "н", "noć", "ноћ", "ночь"),
        AlphabetLetter("Nj", "Њ", "нь", "njiva", "њива", "поле"),
        AlphabetLetter("O", "О", "о", "oko", "око", "глаз"),
        AlphabetLetter("P", "П", "п", "pas", "пас", "собака"),
        AlphabetLetter("R", "Р", "р", "ruka", "рука", "рука"),
        AlphabetLetter("S", "С", "с", "selo", "село", "село"),
        AlphabetLetter("Š", "Ш", "ш", "škola", "школа", "школа"),
        AlphabetLetter("T", "Т", "т", "trava", "трава", "трава"),
        AlphabetLetter("U", "У", "у", "ulica", "улица", "улица"),
        AlphabetLetter("V", "В", "в", "voda", "вода", "вода"),
        AlphabetLetter("Z", "З", "з", "zima", "зима", "зима"),
        AlphabetLetter("Ž", "Ж", "ж", "život", "живот", "жизнь")
    )
}
