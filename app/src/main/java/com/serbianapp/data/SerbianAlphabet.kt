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
        AlphabetLetter("A", "А", "а", "авион", "авион", "самолёт"),
        AlphabetLetter("B", "Б", "б", "баба", "баба", "бабушка"),
        AlphabetLetter("C", "Ц", "ц", "црн", "црн", "чёрный"),
        AlphabetLetter("Č", "Ч", "ч", "чаша", "чаша", "стакан"),
        AlphabetLetter("Ć", "Ћ", "мягкое ч", "ћерка", "ћерка", "дочь"),
        AlphabetLetter("D", "Д", "д", "дан", "дан", "день"),
        AlphabetLetter("Dž", "Џ", "дж", "џеп", "џеп", "карман"),
        AlphabetLetter("Đ", "Ђ", "мягкое дж", "ђак", "ђак", "ученик"),
        AlphabetLetter("E", "Е", "э", "екран", "екран", "экран"),
        AlphabetLetter("F", "Ф", "ф", "филм", "филм", "фильм"),
        AlphabetLetter("G", "Г", "г", "град", "град", "город"),
        AlphabetLetter("H", "Х", "х", "хлеб", "хлеб", "хлеб"),
        AlphabetLetter("I", "И", "и", "игра", "игра", "игра"),
        AlphabetLetter("J", "Ј", "й", "језик", "језик", "язык"),
        AlphabetLetter("K", "К", "к", "кућа", "кућа", "дом"),
        AlphabetLetter("L", "Л", "л", "лист", "лист", "лист"),
        AlphabetLetter("Lj", "Љ", "ль", "љубав", "љубав", "любовь"),
        AlphabetLetter("M", "М", "м", "море", "море", "море"),
        AlphabetLetter("N", "Н", "н", "ноћ", "ноћ", "ночь"),
        AlphabetLetter("Nj", "Њ", "нь", "њива", "њива", "поле"),
        AlphabetLetter("O", "О", "о", "око", "око", "глаз"),
        AlphabetLetter("P", "П", "п", "пас", "пас", "собака"),
        AlphabetLetter("R", "Р", "р", "рука", "рука", "рука"),
        AlphabetLetter("S", "С", "с", "село", "село", "село"),
        AlphabetLetter("Š", "Ш", "ш", "школа", "школа", "школа"),
        AlphabetLetter("T", "Т", "т", "трава", "трава", "трава"),
        AlphabetLetter("U", "У", "у", "улица", "улица", "улица"),
        AlphabetLetter("V", "В", "в", "вода", "вода", "вода"),
        AlphabetLetter("Z", "З", "з", "зима", "зима", "зима"),
        AlphabetLetter("Ž", "Ж", "ж", "живот", "живот", "жизнь")
    )
}
