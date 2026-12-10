package com.example.data.content

import androidx.compose.ui.graphics.Color
import com.example.ui.theme.DinoEmerald
import com.example.ui.theme.RocketCoral
import com.example.ui.theme.SkyBlue
import com.example.ui.theme.SpaceIndigo
import com.example.ui.theme.SunnyGold

data class ScienceTopicCard(
  val id: String,
  val category: String,
  val title: String,
  val emoji: String,
  val summaryTr: String,
  val quizQuestionTr: String,
  val quizOptions: List<String>,
  val correctIndex: Int,
  val accentColor: Color,
)

data class SocialScenarioItem(
  val id: String,
  val emotionOrValue: String,
  val emoji: String,
  val storyTr: String,
  val questionTr: String,
  val goodChoice: String,
  val poorChoice: String,
  val praiseTr: String,
)

data class EnglishWordItem(
  val category: String,
  val english: String,
  val turkish: String,
  val emoji: String,
  val pronunciationTipTr: String,
)

object ScienceSocialEnglishContent {

  val scienceTopics: List<ScienceTopicCard> = listOf(
    ScienceTopicCard(
      id = "sci_senses",
      category = "İnsan Vücudu",
      title = "5 Duyu Organımız",
      emoji = "👀",
      summaryTr = "Gözümüzle görür, kulağımızla duyar, burnumuzla koklar, dilimizle tadar ve elimizle hissederiz!",
      quizQuestionTr = "Çiçeklerin güzel kokusunu hangi organımızla alırız?",
      quizOptions = listOf("Burun 👃", "Kulak 👂", "Göz 👀"),
      correctIndex = 0,
      accentColor = SkyBlue,
    ),
    ScienceTopicCard(
      id = "sci_water",
      category = "Doğa Olayları",
      title = "Su Döngüsü",
      emoji = "🌧️",
      summaryTr = "Güneş suları ısıtır, buhar gökyüzünde bulut olur ve yağmur olarak toprağa geri yağar!",
      quizQuestionTr = "Bulutlardan toprağa düşen sulara ne denir?",
      quizOptions = listOf("Yağmur 🌧️", "Ateş 🔥", "Kum 🏜️"),
      correctIndex = 0,
      accentColor = SpaceIndigo,
    ),
    ScienceTopicCard(
      id = "sci_plants",
      category = "Bitkiler",
      title = "Ağaçlar ve Çiçekler",
      emoji = "🌱",
      summaryTr = "Bitkiler büyümek için suya, toprağa ve güneş ışığına ihtiyaç duyar. Ağaçlar bize temiz hava verir!",
      quizQuestionTr = "Bir tohumun büyümesi için hangisi gereklidir?",
      quizOptions = listOf("Su ve Güneş 💧☀️", "Oyuncak Araba 🚗", "Plastik 🧴"),
      correctIndex = 0,
      accentColor = DinoEmerald,
    ),
    ScienceTopicCard(
      id = "sci_space",
      category = "Uzay",
      title = "Güneş, Ay ve Gezegenler",
      emoji = "🪐",
      summaryTr = "Dünya Güneş'in etrafında döner. Ay ise geceleri gökyüzünde Dünyamızı aydınlatır.",
      quizQuestionTr = "Yaşadığımız gezegenin adı nedir?",
      quizOptions = listOf("Dünya 🌍", "Satürn 🪐", "Güneş ☀️"),
      correctIndex = 0,
      accentColor = SunnyGold,
    ),
    ScienceTopicCard(
      id = "sci_recycle",
      category = "Çevre Bilinci",
      title = "Geri Dönüşüm",
      emoji = "♻️",
      summaryTr = "Kâğıt, cam ve plastikleri geri dönüşüm kutusuna atarak dünyamızı ve ormanlarımızı koruruz!",
      quizQuestionTr = "Çöplerimizi nereye atmalıyız?",
      quizOptions = listOf("Çöp ve Geri Dönüşüm Kutusuna ♻️", "Yere 🍂", "Denize 🌊"),
      correctIndex = 0,
      accentColor = DinoEmerald,
    ),
    ScienceTopicCard(
      id = "sci_traffic",
      category = "Trafik Kuralları",
      title = "Trafik Işıkları",
      emoji = "🚦",
      summaryTr = "Kırmızı ışıkta dururuz, sarı ışıkta hazırlanırız, yeşil ışıkta güvenle geçeriz!",
      quizQuestionTr = "Trafikte hangi ışıkta durmamız gerekir?",
      quizOptions = listOf("Kırmızı 🔴", "Yeşil 🟢", "Mavi 🔵"),
      correctIndex = 0,
      accentColor = RocketCoral,
    ),
    ScienceTopicCard(
      id = "sci_healthy",
      category = "Sağlıklı Yaşam",
      title = "Sağlıklı Beslenme ve Temizlik",
      emoji = "🥦",
      summaryTr = "Meyve ve sebze yemek, düzenli uyumak ve yemekten önce ellerimizi yıkamak bizi güçlü yapar!",
      quizQuestionTr = "Yemeklerden önce ne yapmalıyız?",
      quizOptions = listOf("Ellerimizi yıkamalıyız 🧼", "Koşmalıyız 🏃", "Uyumalıyız 😴"),
      correctIndex = 0,
      accentColor = SkyBlue,
    ),
    ScienceTopicCard(
      id = "sci_habitats",
      category = "Hayvanlar",
      title = "Hayvanların Evleri",
      emoji = "🐻",
      summaryTr = "Balıklar denizde, kuşlar ağaçlarda, develer çölde ve arılar kovanlarda yaşar.",
      quizQuestionTr = "Bal arıları nerede bal yapar?",
      quizOptions = listOf("Kovanda 🐝", "Denizde 🌊", "Mağarada 🦇"),
      correctIndex = 0,
      accentColor = SunnyGold,
    ),
  )

  val socialScenarios: List<SocialScenarioItem> = listOf(
    SocialScenarioItem(
      id = "soc_share",
      emotionOrValue = "Paylaşma ve Arkadaşlık",
      emoji = "🤝",
      storyTr = "Kerem parkta yeni oyuncağıyla oynuyordu. Arkadaşı Yusuf da oynamak istedi.",
      questionTr = "Kerem nasıl davranırsa arkadaşı mutlu olur?",
      goodChoice = "Oyuncağını sırayla paylaşır 😊",
      poorChoice = "Oyuncağı saklayıp kaçar 😠",
      praiseTr = "Aferin! Paylaşınca oyunlar iki kat daha eğlenceli olur!",
    ),
    SocialScenarioItem(
      id = "soc_apology",
      emotionOrValue = "Özür Dileme ve Empati",
      emoji = "💛",
      storyTr = "Zeynep koşarken yanlışlıkla kardeşinin kulesini devirdi ve kardeşi üzüldü.",
      questionTr = "Zeynep ne yapmalı?",
      goodChoice = "Özür diler ve kuleyi birlikte kurar 🧱",
      poorChoice = "Hiçbir şey olmamış gibi gider 🙈",
      praiseTr = "Harika davranış! Özür dilemek ve yardım etmek kalpleri iyileştirir!",
    ),
    SocialScenarioItem(
      id = "soc_anger",
      emotionOrValue = "Öfkeyi Yönetme ve Sabır",
      emoji = "🌬️",
      storyTr = "Ömer yapboz parçasını yerine koyamayınca çok sinirlendi.",
      questionTr = "Sakinleşmek için ne yapabilir?",
      goodChoice = "Derin nefes alır ve sakince tekrar dener 🌬️",
      poorChoice = "Yapbozu yere fırlatır 💥",
      praiseTr = "Süper! Derin nefes almak ve sabretmek bizi güçlü yapar!",
    ),
    SocialScenarioItem(
      id = "soc_queue",
      emotionOrValue = "Sıra Bekleme",
      emoji = "🛝",
      storyTr = "Kaydırakta birçok çocuk kaymak için bekliyordu.",
      questionTr = "Doğru davranış hangisidir?",
      goodChoice = "Sıramı bekleyip arkadaşıma yer veririm ⏳",
      poorChoice = "Herkesin önüne geçmeye çalışırım 🏃",
      praiseTr = "Bravo! Sıra beklemek herkese saygı göstermektir!",
    ),
    SocialScenarioItem(
      id = "soc_animals",
      emotionOrValue = "Hayvan Sevgisi",
      emoji = "🐈",
      storyTr = "Bahçede susamış minik bir kedi gördük.",
      questionTr = "Kediciğe nasıl yardım edebiliriz?",
      goodChoice = "Kaba temiz su koyarız ve nazikçe severiz 💧",
      poorChoice = "Kediye yüksek sesle bağırırız 📢",
      praiseTr = "Çok merhametlisin! Hayvanları korumak çok güzel bir davranıştır!",
    ),
    SocialScenarioItem(
      id = "soc_thanks",
      emotionOrValue = "Teşekkür ve Saygı",
      emoji = "🙏",
      storyTr = "Annemiz bize çok güzel bir akşam yemeği hazırladı.",
      questionTr = "Yemekten sonra ne söylemeliyiz?",
      goodChoice = "Ellerine sağlık anneciğim, teşekkür ederim! ❤️",
      poorChoice = "Hiçbir şey söylemeden kalkarım 😶",
      praiseTr = "Ne naziksin! Teşekkür etmek sevdiklerimizi çok mutlu eder!",
    ),
  )

  val englishWords: List<EnglishWordItem> = listOf(
    EnglishWordItem("Selamlaşma", "Hello", "Merhaba", "👋", "Helo diye okunur"),
    EnglishWordItem("Selamlaşma", "Thank you", "Teşekkür ederim", "🙏", "Tenk yu diye okunur"),
    EnglishWordItem("Renkler", "Red", "Kırmızı", "🔴", "Red diye okunur"),
    EnglishWordItem("Renkler", "Blue", "Mavi", "🔵", "Blu diye okunur"),
    EnglishWordItem("Renkler", "Yellow", "Sarı", "🟡", "Yelov diye okunur"),
    EnglishWordItem("Renkler", "Green", "Yeşil", "🟢", "Grin diye okunur"),
    EnglishWordItem("Sayılar", "One", "Bir (1)", "1️⃣", "Van diye okunur"),
    EnglishWordItem("Sayılar", "Two", "İki (2)", "2️⃣", "Tu diye okunur"),
    EnglishWordItem("Sayılar", "Three", "Üç (3)", "3️⃣", "Tiri diye okunur"),
    EnglishWordItem("Hayvanlar", "Lion", "Aslan", "🦁", "Layın diye okunur"),
    EnglishWordItem("Hayvanlar", "Cat", "Kedi", "🐱", "Ket diye okunur"),
    EnglishWordItem("Hayvanlar", "Bird", "Kuş", "🐦", "Börd diye okunur"),
    EnglishWordItem("Meyve & Sebze", "Apple", "Elma", "🍎", "Epıl diye okunur"),
    EnglishWordItem("Meyve & Sebze", "Banana", "Muz", "🍌", "Banana diye okunur"),
    EnglishWordItem("Aile", "Mother", "Anne", "👩", "Madır diye okunur"),
    EnglishWordItem("Aile", "Father", "Baba", "👨", "Fadır diye okunur"),
  )
}
