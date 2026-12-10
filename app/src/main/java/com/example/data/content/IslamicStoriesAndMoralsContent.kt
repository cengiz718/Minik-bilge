package com.example.data.content

data class NumberedIslamicLesson(
  val number: Int,
  val titleTr: String,
  val childExplanationTr: String,
  val emoji: String,
  val sourceRef: String,
)

data class ProphetOrSahabeStory(
  val id: String,
  val nameTr: String,
  val badgeEmoji: String,
  val sourceRef: String,
  val shortStoryTr: String,
  val keyLessonTr: String,
  val quizQuestionTr: String,
  val options: List<String>,
  val correctIndex: Int,
)

data class WuduStep(
  val stepNumber: Int,
  val titleTr: String,
  val descriptionTr: String,
  val emoji: String,
)

data class NamazConcept(
  val titleTr: String,
  val explanationTr: String,
  val emoji: String,
)

data class IslamicSpecialDay(
  val titleTr: String,
  val explanationTr: String,
  val emoji: String,
)

object IslamicStoriesAndMoralsContent {
  private const val source = "Kur'an-ı Kerim ve güvenilir temel İslami kaynaklar; ebeveyn eşliğinde öğrenme"

  val pillarsOfIslam = listOf(
    NumberedIslamicLesson(1, "Kelime-i Şehadet", "Allah'ın bir olduğuna ve Hz. Muhammed'in O'nun elçisi olduğuna inanırız.", "☝️", source),
    NumberedIslamicLesson(2, "Namaz", "Günde beş vakit namaz kılar, Allah'ı anarız.", "🕌", source),
    NumberedIslamicLesson(3, "Oruç", "Ramazan ayında imsak ile akşam arasında oruç tutarız.", "🌙", source),
    NumberedIslamicLesson(4, "Zekât", "İmkânı olanlar mallarının belirli bir bölümünü ihtiyaç sahipleriyle paylaşır.", "🤲", source),
    NumberedIslamicLesson(5, "Hac", "Gücü yeten Müslümanlar ömürlerinde bir kez Kâbe'yi ziyaret eder.", "🕋", source),
  )
  val pillarsOfIman = listOf(
    NumberedIslamicLesson(1, "Allah'a iman", "Allah'ın var ve bir olduğuna inanırız.", "☝️", source),
    NumberedIslamicLesson(2, "Meleklere iman", "Allah'ın yarattığı meleklere inanırız.", "✨", source),
    NumberedIslamicLesson(3, "Kitaplara iman", "Allah'ın peygamberlerine kitaplar gönderdiğine inanırız.", "📖", source),
    NumberedIslamicLesson(4, "Peygamberlere iman", "Allah'ın insanlara yol gösteren peygamberler gönderdiğine inanırız.", "🌟", source),
    NumberedIslamicLesson(5, "Ahiret gününe iman", "Dünya hayatından sonra ahiret hayatı olduğuna inanırız.", "🌅", source),
    NumberedIslamicLesson(6, "Kadere iman", "Her şeyin Allah'ın bilgisi dâhilinde olduğuna inanırız.", "🤍", source),
  )

  val siyerStories = listOf(
    ProphetOrSahabeStory("muhammed_guvenilir", "Hz. Muhammed (s.a.v.) ve Güvenilirlik", "🌹", "Siyer kaynakları", "Peygamberimiz doğruluğu ve güvenilirliğiyle tanınırdı. İnsanlar önemli eşyalarını ona emanet ederdi.", "Her zaman doğru sözlü ve güvenilir olmalıyız.", "İnsanlar Peygamberimize neden güvenirlerdi?", listOf("Doğru ve güvenilir olduğu için", "Çok hızlı koştuğu için", "Çok eşya taşıdığı için"), 0),
    ProphetOrSahabeStory("muhammed_merhamet", "Peygamberimizin Merhameti", "💚", "Siyer kaynakları", "Peygamberimiz çocuklara, yaşlılara ve hayvanlara şefkatle davranırdı.", "Canlılara merhametli davranmalıyız.", "Peygamberimiz canlılara nasıl davranırdı?", listOf("Merhametle", "Kaba davranırdı", "İlgilenmezdi"), 0),
  )
  val otherProphetsStories = listOf(
    ProphetOrSahabeStory("adem", "Hz. Âdem", "🌱", "Kur'an-ı Kerim", "Hz. Âdem ilk insandır ve Allah tarafından yaratılmıştır.", "Allah'ın yarattığı canlılara saygı duyarız.", "İlk insan kimdir?", listOf("Hz. Âdem", "Hz. Musa", "Hz. Nuh"), 0),
    ProphetOrSahabeStory("nuh", "Hz. Nuh", "🚢", "Kur'an-ı Kerim, Hûd suresi", "Hz. Nuh kavmini uzun süre Allah'a inanmaya çağırdı ve gemi yaptı.", "Sabırlı ve kararlı olmalıyız.", "Hz. Nuh ne yaptı?", listOf("Gemi yaptı", "Saray yaptı", "Uçak yaptı"), 0),
    ProphetOrSahabeStory("ibrahim", "Hz. İbrahim", "⭐", "Kur'an-ı Kerim", "Hz. İbrahim Allah'a bağlılığı ve teslimiyetiyle tanınır.", "Allah'a güvenmeli ve iyilik yapmalıyız.", "Hz. İbrahim hangi özelliğiyle tanınır?", listOf("Allah'a bağlılığıyla", "Tembelliğiyle", "Kibirlenmesiyle"), 0),
    ProphetOrSahabeStory("musa", "Hz. Musa", "🌊", "Kur'an-ı Kerim", "Hz. Musa Allah'ın izniyle Firavun'a karşı hakikati anlattı.", "Zorluklar karşısında cesur ve sabırlı olmalıyız.", "Hz. Musa kime hakikati anlattı?", listOf("Firavun'a", "Nemrut'a", "Kisra'ya"), 0),
    ProphetOrSahabeStory("isa", "Hz. İsa", "🕊️", "Kur'an-ı Kerim", "Hz. İsa Allah'ın peygamberidir. Kendisine İncil verilmiştir.", "Peygamberlerimize inanır ve saygı duyarız.", "Hz. İsa'ya hangi kitap verilmiştir?", listOf("İncil", "Tevrat", "Zebur"), 0),
  )
  val sahabeStories = listOf(
    ProphetOrSahabeStory("ebu_bekir", "Hz. Ebû Bekir", "🤝", "Sahabe hayatı kaynakları", "Hz. Ebû Bekir doğruluğu, dostluğu ve cömertliğiyle tanınırdı.", "Dürüst ve yardımsever olmalıyız.", "Hz. Ebû Bekir hangi özelliğiyle tanınırdı?", listOf("Doğruluğuyla", "İsrafıyla", "Kabalığıyla"), 0),
    ProphetOrSahabeStory("bilal", "Hz. Bilâl-i Habeşî", "🕌", "Sahabe hayatı kaynakları", "Hz. Bilâl sabrı ve güzel sesiyle ezan okumasıyla tanınırdı.", "İnancımızda sabırlı olmalıyız.", "Hz. Bilâl ne okumasıyla tanınır?", listOf("Ezan", "Şiir", "Masal"), 0),
  )
  val wuduSteps = listOf(
    WuduStep(1, "Niyet ve Besmele", "Abdest almaya niyet eder, Besmele çekeriz.", "🤲"),
    WuduStep(2, "Eller", "Ellerimizi bileklerle birlikte üç kez yıkarız.", "👐"),
    WuduStep(3, "Ağız", "Sağ elimizle ağzımıza su alıp çalkalarız.", "💧"),
    WuduStep(4, "Burun", "Burnumuza hafifçe su alıp temizleriz.", "👃"),
    WuduStep(5, "Yüz", "Yüzümüzü üç kez yıkarız.", "😊"),
    WuduStep(6, "Kollar", "Önce sağ, sonra sol kolumuzu dirseklerle birlikte yıkarız.", "💪"),
    WuduStep(7, "Baş ve kulaklar", "Islak elimizle başımızı mesh eder, kulaklarımızı temizleriz.", "🧑"),
    WuduStep(8, "Ayaklar", "Önce sağ, sonra sol ayağımızı topuklarla birlikte yıkarız.", "🦶"),
  )
  val namazConcepts = listOf(
    NamazConcept("Namaz vakitleri", "Müslümanlar günde beş vakit namaz kılar: sabah, öğle, ikindi, akşam ve yatsı.", "🕰️"),
    NamazConcept("Temizlik", "Namazdan önce bedenimizin, elbisemizin ve namaz kılacağımız yerin temiz olmasına dikkat ederiz.", "🧼"),
    NamazConcept("Kıble", "Namaz kılarken Kâbe'nin bulunduğu yöne, kıbleye döneriz.", "🕋"),
    NamazConcept("Cemaat", "Namazı birlikte kılmak birlik ve kardeşlik duygusunu güçlendirir.", "🤝"),
  )
  val islamicMorals = listOf(
    ProphetOrSahabeStory("dogruluk", "Doğru Sözlü Olmak", "💬", "İslami ahlak öğretisi", "Doğru sözlü çocuk arkadaşlarının güvenini kazanır. Hata yaptığında da gerçeği söyler.", "Her zaman doğruyu söylemeliyiz.", "Güven kazanmak için nasıl davranmalıyız?", listOf("Doğru söylemeliyiz", "Yalan söylemeliyiz", "Sözümüzü tutmamalıyız"), 0),
    ProphetOrSahabeStory("paylasma", "Paylaşmak", "🎁", "İslami ahlak öğretisi", "Bir çocuk oyuncağını arkadaşıyla paylaşınca ikisi de mutlu olur.", "Paylaşmak sevgiyi artırır.", "Paylaşmak neyi artırır?", listOf("Sevgiyi", "Üzüntüyü", "Kavgayı"), 0),
    ProphetOrSahabeStory("anne_baba", "Anne Babaya Saygı", "🏡", "Kur'an-ı Kerim, İsrâ suresi 23. ayet", "Anne ve babamıza güzel söz söyler, onlara sevgi ve saygıyla davranırız.", "Ailemize nazik davranmalıyız.", "Ailemize nasıl davranmalıyız?", listOf("Saygı ve sevgiyle", "Kaba davranarak", "Bağırarak"), 0),
  )
  val specialDays = listOf(
    IslamicSpecialDay("Ramazan", "Paylaşma, sabır ve yardımlaşmanın önemini öğrendiğimiz mübarek aydır.", "🌙"),
    IslamicSpecialDay("Ramazan Bayramı", "Ailemizle ve sevdiklerimizle bayramlaşır, büyüklerimizi ziyaret ederiz.", "🍬"),
    IslamicSpecialDay("Kurban Bayramı", "Paylaşmanın, dayanışmanın ve ihtiyaç sahiplerini gözetmenin önemini hatırlarız.", "🐑"),
    IslamicSpecialDay("Mevlid Kandili", "Peygamberimizin hayatını ve güzel ahlakını öğrenmek için vesile kabul edilir.", "🕌"),
  )
}
