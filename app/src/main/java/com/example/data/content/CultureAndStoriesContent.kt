package com.example.data.content

import androidx.compose.ui.graphics.Color
import com.example.ui.theme.DinoEmerald
import com.example.ui.theme.RocketCoral
import com.example.ui.theme.SkyBlue
import com.example.ui.theme.SpaceIndigo
import com.example.ui.theme.SunnyGold

data class StoryPage(
  val illustrationEmoji: String,
  val textTr: String,
  val vocabularyWord: String? = null,
  val vocabularyMeaning: String? = null,
)

data class EducationalStory(
  val id: String,
  val titleTr: String,
  val category: String,
  val minAge: Int,
  val coverEmoji: String,
  val pages: List<StoryPage>,
  val moralMessageTr: String,
  val questionTr: String,
  val options: List<String>,
  val correctIndex: Int,
  val sourceRef: String = "Eğitici çocuk hikâyesi",
)

data class CultureItem(
  val id: String,
  val region: String,
  val title: String,
  val emoji: String,
  val descriptionTr: String,
  val accentColor: Color,
  val funQuestionTr: String,
  val options: List<String>,
  val correctIndex: Int,
)

data class ChildrenChant(
  val id: String,
  val emoji: String,
  val titleTr: String,
  val lyricsLines: List<String>,
  val melodyHz: List<Pair<Double, Int>>,
)

object CultureAndStoriesContent {
  val storiesLibrary = listOf(
    EducationalStory(
      id = "yardimsever_karinca", titleTr = "Yardımsever Karınca", category = "Değerler",
      minAge = 4, coverEmoji = "🐜",
      pages = listOf(
        StoryPage("🐜", "Minik karınca Ada, ormanda yürürken ağır bir yaprak taşıyan arkadaşını gördü."),
        StoryPage("🍃", "Ada hemen yardım etti. Birlikte yaprağı yuvalarına kadar taşıdılar.", "Yardımlaşma", "Bir işi birlikte yaparak birbirine destek olmak."),
        StoryPage("😊", "Arkadaşı teşekkür etti. Ada, iyiliğin herkesi mutlu ettiğini anladı."),
      ),
      moralMessageTr = "Yardımlaşmak güzel bir davranıştır.",
      questionTr = "Ada arkadaşına nasıl yardım etti?",
      options = listOf("Onunla alay etti", "Yaprağı birlikte taşıdı", "Uzaklaştı"), correctIndex = 1,
    ),
    EducationalStory(
      id = "paylasan_cocuk", titleTr = "Paylaşmayı Seven Efe", category = "Değerler",
      minAge = 4, coverEmoji = "🧒",
      pages = listOf(
        StoryPage("🧒", "Efe parka en sevdiği topuyla gitti."),
        StoryPage("⚽", "Arkadaşları da oynamak istedi. Efe topunu onlarla paylaştı."),
        StoryPage("🤝", "Hep birlikte neşeyle oynadılar. Paylaşınca mutlulukları arttı."),
      ),
      moralMessageTr = "Paylaşmak dostluğu güçlendirir.",
      questionTr = "Efe topunu ne yaptı?",
      options = listOf("Sakladı", "Paylaştı", "Eve götürdü"), correctIndex = 1,
    ),
    EducationalStory(
      id = "temiz_cevre", titleTr = "Temiz Orman", category = "Doğa",
      minAge = 5, coverEmoji = "🌳",
      pages = listOf(
        StoryPage("🌲", "Zeynep ailesiyle ormanda piknik yaptı."),
        StoryPage("🗑️", "Piknik bitince çöpleri poşete topladı ve geri dönüşüm kutusuna attı.", "Geri dönüşüm", "Atıkların yeniden kullanılabilecek malzemelere dönüştürülmesi."),
        StoryPage("🐿️", "Orman temiz kaldı. Hayvanlar ve insanlar mutlu oldu."),
      ),
      moralMessageTr = "Doğayı temiz tutmak hepimizin sorumluluğudur.",
      questionTr = "Zeynep çöpleri nereye attı?",
      options = listOf("Yere", "Dere içine", "Uygun çöp kutusuna"), correctIndex = 2,
    ),
  )

  val musicAndChants = listOf(
    ChildrenChant("selam", "👋", "Selamlaşma Şarkısı",
      listOf("Merhaba, merhaba, güzel bir gün", "Gülümse, selam ver, mutlu ol bugün"), listOf(523.25 to 300, 587.33 to 300, 659.25 to 450)),
    ChildrenChant("besmele", "🌙", "Besmele İlahisi",
      listOf("Bismillah der başlarım", "Güzel işler yaparım", "Allah'ı anar, şükrederim"), listOf(587.33 to 350, 659.25 to 350, 587.33 to 500)),
    ChildrenChant("temizlik", "🧼", "Temizlik Şarkısı",
      listOf("Ellerimi yıkarım", "Mis gibi temiz kalırım", "Sağlığıma dikkat ederim"), listOf(659.25 to 300, 587.33 to 300, 523.25 to 500)),
  )

  val cultureItems = listOf(
    CultureItem("nemrut", "Adıyaman", "Nemrut Dağı", "⛰️",
      "Nemrut Dağı, Kommagene uygarlığından kalan dev heykelleriyle ünlüdür.",
      SunnyGold, "Nemrut Dağı hangi ilimizdedir?", listOf("Adıyaman", "İzmir", "Edirne"), 0),
    CultureItem("cendere", "Adıyaman", "Cendere Köprüsü", "🌉",
      "Cendere Köprüsü, Roma döneminden günümüze ulaşan tarihi bir köprüdür.",
      RocketCoral, "Cendere Köprüsü hangi ilimizdedir?", listOf("Trabzon", "Adıyaman", "Antalya"), 1),
    CultureItem("istanbul", "Türkiye", "İstanbul", "🕌",
      "İstanbul, Avrupa ve Asya kıtalarında yer alan tarihi ve güzel bir şehrimizdir.",
      SkyBlue, "İstanbul hangi iki kıtada yer alır?", listOf("Avrupa ve Asya", "Asya ve Afrika", "Avrupa ve Amerika"), 0),
    CultureItem("kapadokya", "Türkiye", "Kapadokya", "🎈",
      "Kapadokya, peri bacaları ve sıcak hava balonlarıyla tanınır.",
      DinoEmerald, "Kapadokya hangi doğal oluşumlarıyla ünlüdür?", listOf("Buzullar", "Peri bacaları", "Fiyortlar"), 1),
  )
}
