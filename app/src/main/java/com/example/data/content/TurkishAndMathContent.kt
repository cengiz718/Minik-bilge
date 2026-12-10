package com.example.data.content

import androidx.compose.ui.graphics.Color
import com.example.ui.theme.DinoEmerald
import com.example.ui.theme.RocketCoral
import com.example.ui.theme.SkyBlue
import com.example.ui.theme.SpaceIndigo
import com.example.ui.theme.SunnyGold

data class TurkishLetterItem(
  val upper: String,
  val lower: String,
  val phoneticCueTr: String,
  val exampleWord: String,
  val emoji: String,
  val syllableHint: String,
  val accentColor: Color,
)

data class AntonymPair(
  val wordA: String,
  val emojiA: String,
  val wordB: String,
  val emojiB: String,
  val explanationTr: String,
)

data class SynonymPair(
  val wordA: String,
  val wordB: String,
  val emoji: String,
  val exampleTr: String,
)

data class SyllableCard(
  val syllables: List<String>,
  val fullWord: String,
  val sampleSentence: String,
  val emoji: String,
)

data class MathConceptCard(
  val id: String,
  val title: String,
  val leftLabel: String,
  val leftEmoji: String,
  val rightLabel: String,
  val rightEmoji: String,
  val explanationTr: String,
  val minAge: Int,
)

data class MathWordProblem(
  val id: String,
  val questionTr: String,
  val visualEmoji: String,
  val countA: Int,
  val countB: Int,
  val isAddition: Boolean,
  val answer: Int,
  val options: List<Int>,
  val minAge: Int,
)

object TurkishAndMathContent {

  val turkishAlphabet: List<TurkishLetterItem> = listOf(
    TurkishLetterItem("A", "a", "Ağzını aç ve 'Aaa' de!", "Arslan / Arı", "🐝", "A - RI", SunnyGold),
    TurkishLetterItem("B", "b", "Dudaklarını birleştir: 'Bı'", "Balık", "🐟", "BA - LIK", SkyBlue),
    TurkishLetterItem("C", "c", "Yumuşak 'Ce' sesi!", "Ceviz", "🌰", "CE - VİZ", DinoEmerald),
    TurkishLetterItem("Ç", "ç", "'Çe' sesi, çiçek gibi!", "Çilek", "🍓", "Çİ - LEK", RocketCoral),
    TurkishLetterItem("D", "d", "'De' sesi, dinozor gibi!", "Dinozor", "🦖", "Dİ - NO - ZOR", DinoEmerald),
    TurkishLetterItem("E", "e", "'Ee' sesi, elma gibi!", "Elma", "🍎", "EL - MA", RocketCoral),
    TurkishLetterItem("F", "f", "Üfler gibi 'Fe' sesi!", "Fil", "🐘", "FİL", SkyBlue),
    TurkishLetterItem("G", "g", "'Ge' sesi, güneş gibi!", "Güneş", "☀️", "GÜ - NEŞ", SunnyGold),
    TurkishLetterItem("Ğ", "ğ", "Yumuşak G, sesi uzatır!", "Ağaç", "🌳", "A - ĞAÇ", DinoEmerald),
    TurkishLetterItem("H", "h", "Nefes verir gibi 'He'!", "Havuç", "🥕", "HA - VUÇ", RocketCoral),
    TurkishLetterItem("I", "ı", "Kalın 'Iı' sesi!", "Irmak", "🏞️", "IR - MAK", SkyBlue),
    TurkishLetterItem("İ", "i", "İnce ve neşeli 'İi'!", "İnek", "🐄", "İ - NEK", SpaceIndigo),
    TurkishLetterItem("J", "j", "'Je' sesi, jet uçağı gibi!", "Jet", "🛩️", "JET", RocketCoral),
    TurkishLetterItem("K", "k", "Güçlü 'Ke' sesi!", "Kamyon", "🚛", "KAM - YON", SunnyGold),
    TurkishLetterItem("L", "l", "Dilini yukarı dokundur: 'Le'!", "Limon", "🍋", "Lİ - MON", SunnyGold),
    TurkishLetterItem("M", "m", "'Me' sesi, muz gibi!", "Muz", "🍌", "MUZ", DinoEmerald),
    TurkishLetterItem("N", "n", "'Ne' sesi, nar gibi!", "Nar", "🍎", "NAR", RocketCoral),
    TurkishLetterItem("O", "o", "Dudaklar yuvarlak: 'Oo'!", "Otobüs", "🚌", "O - TO - BÜS", SkyBlue),
    TurkishLetterItem("Ö", "ö", "İnce yuvarlak 'Öö'!", "Ördek", "🦆", "ÖR - DEK", DinoEmerald),
    TurkishLetterItem("P", "p", "Hafif patlat: 'Pe'!", "Penguen", "🐧", "PEN - GU - EN", SpaceIndigo),
    TurkishLetterItem("R", "r", "Motor gibi titre: 'Re'!", "Roket", "🚀", "RO - KET", RocketCoral),
    TurkishLetterItem("S", "s", "Yılan gibi 'Ss'!", "Saat", "⏰", "SA - AT", SkyBlue),
    TurkishLetterItem("Ş", "ş", "Sessiz ol işareti: 'Şş'!", "Şemsiye", "☂️", "ŞEM - Sİ - YE", SpaceIndigo),
    TurkishLetterItem("T", "t", "'Te' sesi, tren gibi!", "Tren", "🚂", "TREN", DinoEmerald),
    TurkishLetterItem("U", "u", "Kalın 'Uu' sesi!", "Uçak", "✈️", "U - ÇAK", SkyBlue),
    TurkishLetterItem("Ü", "ü", "İnce 'Üü' sesi!", "Üzüm", "🍇", "Ü - ZÜM", SpaceIndigo),
    TurkishLetterItem("V", "v", "'Ve' sesi, vagon gibi!", "Vagon", "🚃", "VA - GON", RocketCoral),
    TurkishLetterItem("Y", "y", "'Ye' sesi, yıldız gibi!", "Yıldız", "⭐", "YIL - DIZ", SunnyGold),
    TurkishLetterItem("Z", "z", "Arı vızıltısı gibi 'Zz'!", "Zürafa", "🦒", "ZÜ - RA - FA", DinoEmerald),
  )

  val syllablesAndSentences: List<SyllableCard> = listOf(
    SyllableCard(listOf("EL", "MA"), "ELMA", "Ali kırmızı elma yedi.", "🍎"),
    SyllableCard(listOf("AR", "MUT"), "ARMUT", "Sarı armut çok tatlıdır.", "🍐"),
    SyllableCard(listOf("RO", "KET"), "ROKET", "Roket gökyüzüne uçtu.", "🚀"),
    SyllableCard(listOf("GÜ", "NEŞ"), "GÜNEŞ", "Güneş sabah doğar.", "☀️"),
    SyllableCard(listOf("Kİ", "TAP"), "KİTAP", "Her gün kitap okuruz.", "📖"),
    SyllableCard(listOf("AN", "NE"), "ANNE", "Annemi çok seviyorum.", "❤️"),
  )

  val antonyms: List<AntonymPair> = listOf(
    AntonymPair("Büyük", "🐘", "Küçük", "🐁", "Fil büyüktür, fare küçüktür."),
    AntonymPair("Uzun", "🦒", "Kısa", "🐢", "Zürafanın boynu uzun, kaplumbağa kısadır."),
    AntonymPair("Sıcak", "☀️", "Soğuk", "⛄", "Güneş sıcaktır, kardan adam soğuktur."),
    AntonymPair("Mutlu", "😊", "Üzgün", "😢", "Gülünce mutlu, ağlayınca üzgün oluruz."),
    AntonymPair("Gündüz", "🌤️", "Gece", "🌙", "Gündüz güneş, gece ay ve yıldızlar çıkar."),
    AntonymPair("Hızlı", "🚀", "Yavaş", "🐌", "Roket çok hızlı, salyangoz yavaştır."),
  )

  val synonyms: List<SynonymPair> = listOf(
    SynonymPair("Al", "Kırmızı", "🍎", "Al bayrak ve kırmızı elma aynı renktedir."),
    SynonymPair("Ak", "Beyaz", "☁️", "Bulutlar hem ak hem beyaz renktedir."),
    SynonymPair("Konuk", "Misafir", "🏡", "Evimize gelen misafire konuk da denir."),
    SynonymPair("Okul", "Mektep", "🏫", "Öğrenmeye gittiğimiz yer okuldur."),
  )

  val mathConcepts: List<MathConceptCard> = listOf(
    MathConceptCard("mc_big_small", "Büyük ve Küçük", "Büyük Balina", "🐋", "Küçük Balık", "🐠", "Balina çok büyüktür, küçük balık ise miniktir!", 3),
    MathConceptCard("mc_few_many", "Az ve Çok", "Az Yıldız (2)", "⭐⭐", "Çok Yıldız (6)", "⭐⭐⭐⭐⭐⭐", "İki yıldız az, altı yıldız ise çoktur!", 3),
    MathConceptCard("mc_long_short", "Uzun ve Kısa", "Uzun Tren", "🚂🚃🚃🚃", "Kısa Araba", "🚗", "Vagonlu tren uzundur, araba kısadır!", 4),
    MathConceptCard("mc_heavy_light", "Ağır ve Hafif", "Ağır Fil", "🐘", "Hafif Tüy", "🪶", "Fil çok ağırdır, kuş tüyü ise hafiftir!", 4),
    MathConceptCard("mc_clock", "Saat Kavramı", "Sabah 08:00", "🌅", "Uyku 21:00", "🌙", "Akrep küçük saati, yelkovan dakikayı gösterir!", 5),
    MathConceptCard("mc_money", "Paramızı Tanıyalım", "1 Türk Lirası", "🪙", "5 Türk Lirası", "💵", "Alışveriş yaparken paramızı dikkatli ve tutumlu kullanırız!", 6),
  )

  val daysOfWeekTr = listOf("Pazartesi", "Salı", "Çarşamba", "Perşembe", "Cuma", "Cumartesi", "Pazar")
  val seasonsAndMonthsTr = listOf(
    "İlkbahar: Mart, Nisan, Mayıs 🌸",
    "Yaz: Haziran, Temmuz, Ağustos ☀️",
    "Sonbahar: Eylül, Ekim, Kasım 🍂",
    "Kış: Aralık, Ocak, Şubat ❄️",
  )

  val mathProblems: List<MathWordProblem> = listOf(
    MathWordProblem("mp_1", "2 elmaya 1 elma daha eklersek kaç elma olur?", "🍎", 2, 1, true, 3, listOf(2, 3, 4), 3),
    MathWordProblem("mp_2", "3 roketin yanına 2 roket daha geldi. Kaç roket oldu?", "🚀", 3, 2, true, 5, listOf(4, 5, 6), 4),
    MathWordProblem("mp_3", "5 yıldızdan 2 tanesi kayboldu. Kaç yıldız kaldı?", "⭐", 5, 2, false, 3, listOf(2, 3, 4), 4),
    MathWordProblem("mp_4", "4 arabaya 4 araba daha katılırsa kaç araba olur?", "🚗", 4, 4, true, 8, listOf(7, 8, 9), 5),
    MathWordProblem("mp_5", "9 balondan 4 tanesi uçtu. Kaç balon kaldı?", "🎈", 9, 4, false, 5, listOf(4, 5, 6), 5),
    MathWordProblem("mp_6", "6 kitap ve 5 kitap toplam kaç kitap eder?", "📚", 6, 5, true, 11, listOf(10, 11, 12), 6),
  )
}
