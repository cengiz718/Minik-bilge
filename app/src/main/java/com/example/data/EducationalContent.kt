package com.example.data

import androidx.compose.ui.graphics.Color
import com.example.ui.theme.DinoEmerald
import com.example.ui.theme.RocketCoral
import com.example.ui.theme.SkyBlue
import com.example.ui.theme.SpaceIndigo
import com.example.ui.theme.SunnyGold

enum class CardCategory(val titleTr: String, val accentColor: Color, val emoji: String) {
  DINOSAURS("Dinozorlar", DinoEmerald, "🦕"),
  VEHICLES("Araçlar", RocketCoral, "🚒"),
  SPACE("Uzay", SpaceIndigo, "🚀"),
  ANIMALS("Hayvanlar", SunnyGold, "🦁"),
}

enum class IllustrationKind {
  TREX,
  TRICERATOPS,
  STEGOSAURUS,
  BRONTOSAURUS,
  FIRE_TRUCK,
  EXCAVATOR,
  DUMP_TRUCK,
  POLICE_CAR,
  ROCKET,
  PLANET,
  ASTRONAUT,
  SUN,
  LION,
  ELEPHANT,
  SHARK,
  DOLPHIN,
  ROBOT,
  TRAIN,
}

data class FlashcardItem(
  val id: String,
  val titleTr: String,
  val category: CardCategory,
  val illustration: IllustrationKind,
  val emoji: String,
  val accentColor: Color,
  val soundCueTr: String,
  val funFactTr: String,
)

data class NumberItem(
  val number: Int,
  val wordTr: String,
  val objectNameTr: String,
  val objectEmoji: String,
  val accentColor: Color,
  val narrationTr: String,
)

enum class SpotSceneType {
  SPACE_ADVENTURE,
  DINO_VALLEY,
  CONSTRUCTION_SITE,
  SUBMARINE_SEA,
}

data class DifferenceSpot(
  val id: String,
  val normX: Float,
  val normY: Float,
  val normRadius: Float,
  val labelTr: String,
  val hintTr: String,
)

data class SpotDifferenceLevel(
  val id: String,
  val titleTr: String,
  val subtitleTr: String,
  val sceneType: SpotSceneType,
  val accentColor: Color,
  val differences: List<DifferenceSpot>,
)

data class LogicPuzzle(
  val id: String,
  val titleTr: String,
  val promptSpeechTr: String,
  val isPatternPuzzle: Boolean,
  val sequenceEmojis: List<String>, // For pattern: e.g. ["🚀", "🪐", "🚀", "?"] ; for shadow: [targetEmoji]
  val options: List<LogicOption>,
  val correctOptionId: String,
)

data class LogicOption(
  val id: String,
  val labelTr: String,
  val emoji: String,
  val accentColor: Color,
)

object EducationalContent {

  val flashcards: List<FlashcardItem> = listOf(
    // Dinozorlar
    FlashcardItem(
      id = "dino_trex",
      titleTr = "T-Rex Dinozor",
      category = CardCategory.DINOSAURS,
      illustration = IllustrationKind.TREX,
      emoji = "🦖",
      accentColor = DinoEmerald,
      soundCueTr = "Raaawr! Ben güçlü T-Rex!",
      funFactTr = "T-Rex dev adımlarla yürür ve kocaman gülümser!",
    ),
    FlashcardItem(
      id = "dino_triceratops",
      titleTr = "Üç Boynuzlu Dino",
      category = CardCategory.DINOSAURS,
      illustration = IllustrationKind.TRICERATOPS,
      emoji = "🦕",
      accentColor = SkyBlue,
      soundCueTr = "Merhaba! Kafamda üç boynuz var!",
      funFactTr = "Triceratops taze yaprakları yemeyi çok sever!",
    ),
    FlashcardItem(
      id = "dino_stego",
      titleTr = "Zırhlı Stegosaurus",
      category = CardCategory.DINOSAURS,
      illustration = IllustrationKind.STEGOSAURUS,
      emoji = "🐊",
      accentColor = SunnyGold,
      soundCueTr = "Sırtımdaki pullar çok havalı!",
      funFactTr = "Sırtındaki plakalar güneşten ısınmasına yardım eder!",
    ),
    FlashcardItem(
      id = "dino_bronto",
      titleTr = "Uzun Boyunlu Dino",
      category = CardCategory.DINOSAURS,
      illustration = IllustrationKind.BRONTOSAURUS,
      emoji = "🦕",
      accentColor = DinoEmerald,
      soundCueTr = "En yüksek dallara ulaşabilirim!",
      funFactTr = "Uzun boynuyla ağaçların tepesindeki yapraklara uzanır!",
    ),

    // Araçlar & İş Makineleri
    FlashcardItem(
      id = "veh_firetruck",
      titleTr = "İtfaiye Arabası",
      category = CardCategory.VEHICLES,
      illustration = IllustrationKind.FIRE_TRUCK,
      emoji = "🚒",
      accentColor = RocketCoral,
      soundCueTr = "Viiiuuu viuu! İtfaiye yardıma geliyor!",
      funFactTr = "Kırmızı itfaiye arabası merdiveniyle yüksek yerlere ulaşır!",
    ),
    FlashcardItem(
      id = "veh_excavator",
      titleTr = "Sarı Kepçe",
      category = CardCategory.VEHICLES,
      illustration = IllustrationKind.EXCAVATOR,
      emoji = "🚜",
      accentColor = SunnyGold,
      soundCueTr = "Gırrr! Kepçemle toprağı kazıyorum!",
      funFactTr = "Kepçenin büyük kolu kumları ve taşları kolayca taşır!",
    ),
    FlashcardItem(
      id = "veh_dumptruck",
      titleTr = "Damperli Kamyon",
      category = CardCategory.VEHICLES,
      illustration = IllustrationKind.DUMP_TRUCK,
      emoji = "🚛",
      accentColor = SkyBlue,
      soundCueTr = "Bip bip! Kasam taşlarla dolu!",
      funFactTr = "Damperli kamyon kasasını kaldırıp yükünü boşaltır!",
    ),
    FlashcardItem(
      id = "veh_police",
      titleTr = "Polis Arabası",
      category = CardCategory.VEHICLES,
      illustration = IllustrationKind.POLICE_CAR,
      emoji = "🚓",
      accentColor = SpaceIndigo,
      soundCueTr = "Düt düt! Trafikte güvenliği sağlar!",
      funFactTr = "Mavi kırmızı ışıklarıyla hızlıca yardıma koşar!",
    ),
    FlashcardItem(
      id = "veh_train",
      titleTr = "Hızlı Tren",
      category = CardCategory.VEHICLES,
      illustration = IllustrationKind.TRAIN,
      emoji = "🚂",
      accentColor = DinoEmerald,
      soundCueTr = "Çuf çuf! Raylarda yolculuk başlıyor!",
      funFactTr = "Trenler uzun rayların üzerinde vagonları çeker!",
    ),

    // Uzay
    FlashcardItem(
      id = "space_rocket",
      titleTr = "Uzay Roketi",
      category = CardCategory.SPACE,
      illustration = IllustrationKind.ROCKET,
      emoji = "🚀",
      accentColor = RocketCoral,
      soundCueTr = "3, 2, 1, Ateş! Uzaya çıkıyoruz!",
      funFactTr = "Roketler çok hızlı uçar ve astronotları uzaya taşır!",
    ),
    FlashcardItem(
      id = "space_saturn",
      titleTr = "Halkalı Satürn",
      category = CardCategory.SPACE,
      illustration = IllustrationKind.PLANET,
      emoji = "🪐",
      accentColor = SunnyGold,
      soundCueTr = "Etrafımda parlak halkalarım var!",
      funFactTr = "Satürn gezegeninin etrafı buz ve taş halkalarla çevrilidir!",
    ),
    FlashcardItem(
      id = "space_astronaut",
      titleTr = "Astronot",
      category = CardCategory.SPACE,
      illustration = IllustrationKind.ASTRONAUT,
      emoji = "🧑‍🚀",
      accentColor = SkyBlue,
      soundCueTr = "Uzayda süzülmek çok eğlenceli!",
      funFactTr = "Astronotlar özel kıyafet ve kasklarıyla uzayı keşfeder!",
    ),
    FlashcardItem(
      id = "space_sun",
      titleTr = "Parlak Güneş",
      category = CardCategory.SPACE,
      illustration = IllustrationKind.SUN,
      emoji = "☀️",
      accentColor = SunnyGold,
      soundCueTr = "Dünyamızı ısıtır ve aydınlatırım!",
      funFactTr = "Güneş bizim en yakın yıldızımızdır ve bize ışık verir!",
    ),

    // Hayvanlar
    FlashcardItem(
      id = "ani_lion",
      titleTr = "Cesur Aslan",
      category = CardCategory.ANIMALS,
      illustration = IllustrationKind.LION,
      emoji = "🦁",
      accentColor = SunnyGold,
      soundCueTr = "Kükre! Ben ormanın kralıyım!",
      funFactTr = "Erkek aslanların başlarının etrafında güzel yeleleri vardır!",
    ),
    FlashcardItem(
      id = "ani_elephant",
      titleTr = "Neşeli Fil",
      category = CardCategory.ANIMALS,
      illustration = IllustrationKind.ELEPHANT,
      emoji = "🐘",
      accentColor = SkyBlue,
      soundCueTr = "Pruuu! Hortumumla su fışkırtırım!",
      funFactTr = "Filler uzun hortumlarıyla su içer ve arkadaşlarını selamlar!",
    ),
    FlashcardItem(
      id = "ani_dolphin",
      titleTr = "Akıllı Yunus",
      category = CardCategory.ANIMALS,
      illustration = IllustrationKind.DOLPHIN,
      emoji = "🐬",
      accentColor = SpaceIndigo,
      soundCueTr = "Şıp şıp! Dalgaların üstünde zıplarım!",
      funFactTr = "Yunuslar çok akıllıdır ve ıslık çalarak konuşurlar!",
    ),
    FlashcardItem(
      id = "ani_shark",
      titleTr = "Hızlı Köpekbalığı",
      category = CardCategory.ANIMALS,
      illustration = IllustrationKind.SHARK,
      emoji = "🦈",
      accentColor = DinoEmerald,
      soundCueTr = "Vınnn! Okyanusta hızla yüzerim!",
      funFactTr = "Köpekbalıkları büyük yüzgeçleriyle denizlerde süzülür!",
    ),
  )

  val numbers: List<NumberItem> = listOf(
    NumberItem(1, "Bir", "Roket", "🚀", RocketCoral, "Bir! Gökyüzünde 1 tane uzay roketi var!"),
    NumberItem(2, "İki", "Dinozor", "🦖", DinoEmerald, "İki! Parkta 2 tane neşeli dinozor var!"),
    NumberItem(3, "Üç", "İtfaiye", "🚒", SkyBlue, "Üç! Yolda 3 tane kırmızı itfaiye var!"),
    NumberItem(4, "Dört", "Yıldız", "⭐", SunnyGold, "Dört! Uzayda 4 tane parlak yıldız var!"),
    NumberItem(5, "Beş", "Kamyon", "🚛", SpaceIndigo, "Beş! Şantiyede 5 tane sarı kamyon var!"),
    NumberItem(6, "Altı", "Robot", "🤖", RocketCoral, "Altı! Laboratuvarda 6 tane akıllı robot var!"),
    NumberItem(7, "Yedi", "Balık", "🐠", SkyBlue, "Yedi! Denizde 7 tane renkli balık yüzüyor!"),
    NumberItem(8, "Sekiz", "Top", "⚽", DinoEmerald, "Sekiz! Sahada 8 tane futbol topu var!"),
    NumberItem(9, "Dokuz", "Uçak", "✈️", SpaceIndigo, "Dokuz! Bulutlarda 9 tane uçak uçuyor!"),
    NumberItem(10, "On", "Gezegen", "🪐", SunnyGold, "On! Uzayda 10 tane harika gezegen var!"),
  )

  val spotDifferenceLevels: List<SpotDifferenceLevel> = listOf(
    SpotDifferenceLevel(
      id = "spot_space",
      titleTr = "Uzay Macerası",
      subtitleTr = "İki uzay resmi arasındaki farkları bul!",
      sceneType = SpotSceneType.SPACE_ADVENTURE,
      accentColor = SpaceIndigo,
      differences = listOf(
        DifferenceSpot("sp_1", 0.28f, 0.25f, 0.12f, "Eksik Yıldız", "Sol üstteki büyük yıldıza bak!"),
        DifferenceSpot("sp_2", 0.50f, 0.53f, 0.14f, "Roket Penceresi", "Roketin ortasındaki pencere rengine bak!"),
        DifferenceSpot("sp_3", 0.78f, 0.28f, 0.14f, "Gezegen Halkası", "Sağ üstteki gezegene dikkatli bak!"),
        DifferenceSpot("sp_4", 0.50f, 0.84f, 0.13f, "Roket Alevi", "Roketin altındaki alev farklı!"),
        DifferenceSpot("sp_5", 0.18f, 0.74f, 0.12f, "Küçük Ay", "Sol alttaki aya dikkat et!"),
      ),
    ),
    SpotDifferenceLevel(
      id = "spot_dino",
      titleTr = "Dinozor Vadisi",
      subtitleTr = "Dinozorların yaşadığı vadideki farkları bul!",
      sceneType = SpotSceneType.DINO_VALLEY,
      accentColor = DinoEmerald,
      differences = listOf(
        DifferenceSpot("dn_1", 0.18f, 0.20f, 0.12f, "Gülümseyen Güneş", "Sol üstteki güneşe dikkat et!"),
        DifferenceSpot("dn_2", 0.54f, 0.22f, 0.13f, "Bulut Şekli", "Gökyüzündeki buluta bak!"),
        DifferenceSpot("dn_3", 0.34f, 0.64f, 0.14f, "Dinozor Sırtı", "Yeşil dinozorun sırtındaki dikenlere bak!"),
        DifferenceSpot("dn_4", 0.78f, 0.72f, 0.13f, "Dinozor Yumurtası", "Sağ alttaki yumurtaya dikkat et!"),
        DifferenceSpot("dn_5", 0.80f, 0.38f, 0.13f, "Yanardağ Dumanı", "Sağdaki yanardağın tepesine bak!"),
      ),
    ),
    SpotDifferenceLevel(
      id = "spot_construction",
      titleTr = "Şantiye Kahramanları",
      subtitleTr = "Kamyon ve şantiyedeki farkları yakala!",
      sceneType = SpotSceneType.CONSTRUCTION_SITE,
      accentColor = SunnyGold,
      differences = listOf(
        DifferenceSpot("cn_1", 0.42f, 0.64f, 0.14f, "Kamyon Tekerleği", "Kamyonun arka tekerleğine bak!"),
        DifferenceSpot("cn_2", 0.32f, 0.46f, 0.13f, "Kamyon Farı / Tepe Lambası", "Kamyonun üstündeki ışığa bak!"),
        DifferenceSpot("cn_3", 0.77f, 0.72f, 0.12f, "Trafik Konisi", "Sağ alttaki turuncu koniye dikkat et!"),
        DifferenceSpot("cn_4", 0.78f, 0.22f, 0.12f, "Güneş Gözlüğü / Güneş", "Sağ üstteki güneşe bak!"),
        DifferenceSpot("cn_5", 0.16f, 0.24f, 0.12f, "Uçan Kuş", "Sol üstteki gökyüzüne bak!"),
      ),
    ),
    SpotDifferenceLevel(
      id = "spot_sea",
      titleTr = "Denizaltı Keşfi",
      subtitleTr = "Mavi okyanusun altındaki gizli farkları bul!",
      sceneType = SpotSceneType.SUBMARINE_SEA,
      accentColor = SkyBlue,
      differences = listOf(
        DifferenceSpot("sb_1", 0.48f, 0.48f, 0.15f, "Denizaltı Periskobu", "Denizaltının üstündeki dürbüne bak!"),
        DifferenceSpot("sb_2", 0.46f, 0.60f, 0.13f, "Denizaltı Penceresi", "Denizaltının yuvarlak camlarına bak!"),
        DifferenceSpot("sb_3", 0.20f, 0.30f, 0.12f, "Turuncu Balık", "Sol üstteki balığa dikkat et!"),
        DifferenceSpot("sb_4", 0.80f, 0.76f, 0.13f, "Deniz Yıldızı", "Sağ alttaki kumların üstüne bak!"),
        DifferenceSpot("sb_5", 0.76f, 0.28f, 0.13f, "Su Baloncukları", "Sağ üstteki baloncuklara bak!"),
      ),
    ),
  )

  val logicPuzzles: List<LogicPuzzle> = listOf(
    LogicPuzzle(
      id = "lg_1",
      titleTr = "Sıradaki Hangisi?",
      promptSpeechTr = "Roket, Gezegen, Roket... Sırada hangisi gelmeli?",
      isPatternPuzzle = true,
      sequenceEmojis = listOf("🚀", "🪐", "🚀", "?"),
      options = listOf(
        LogicOption("opt_planet", "Gezegen", "🪐", SunnyGold),
        LogicOption("opt_dino", "Dinozor", "🦖", DinoEmerald),
        LogicOption("opt_truck", "Kamyon", "🚛", SkyBlue),
      ),
      correctOptionId = "opt_planet",
    ),
    LogicPuzzle(
      id = "lg_2",
      titleTr = "Gölgeyi Eşleştir",
      promptSpeechTr = "Bu gölge hangi araca ait? Doğru olanı seç!",
      isPatternPuzzle = false,
      sequenceEmojis = listOf("🚒"),
      options = listOf(
        LogicOption("opt_train", "Tren", "🚂", DinoEmerald),
        LogicOption("opt_fire", "İtfaiye", "🚒", RocketCoral),
        LogicOption("opt_plane", "Uçak", "✈️", SpaceIndigo),
      ),
      correctOptionId = "opt_fire",
    ),
    LogicPuzzle(
      id = "lg_3",
      titleTr = "Örüntüyü Tamamla",
      promptSpeechTr = "Dinozor, Dinozor, Aslan, Dinozor, Dinozor... Sırada kim var?",
      isPatternPuzzle = true,
      sequenceEmojis = listOf("🦖", "🦖", "🦁", "🦖", "🦖", "?"),
      options = listOf(
        LogicOption("opt_lion", "Aslan", "🦁", SunnyGold),
        LogicOption("opt_shark", "Köpekbalığı", "🦈", SkyBlue),
        LogicOption("opt_robot", "Robot", "🤖", SpaceIndigo),
      ),
      correctOptionId = "opt_lion",
    ),
    LogicPuzzle(
      id = "lg_4",
      titleTr = "Gölgeyi Eşleştir",
      promptSpeechTr = "Bu gizemli gölge hangi kahramana ait?",
      isPatternPuzzle = false,
      sequenceEmojis = listOf("🤖"),
      options = listOf(
        LogicOption("opt_robot", "Robot", "🤖", SpaceIndigo),
        LogicOption("opt_dolphin", "Yunus", "🐬", SkyBlue),
        LogicOption("opt_elephant", "Fil", "🐘", DinoEmerald),
      ),
      correctOptionId = "opt_robot",
    ),
    LogicPuzzle(
      id = "lg_5",
      titleTr = "Sıradaki Hangisi?",
      promptSpeechTr = "İtfaiye, Kepçe, İtfaiye... Sırada hangi araç var?",
      isPatternPuzzle = true,
      sequenceEmojis = listOf("🚒", "🚜", "🚒", "?"),
      options = listOf(
        LogicOption("opt_excavator", "Kepçe", "🚜", SunnyGold),
        LogicOption("opt_rocket", "Roket", "🚀", RocketCoral),
        LogicOption("opt_train", "Tren", "🚂", DinoEmerald),
      ),
      correctOptionId = "opt_excavator",
    ),
  )
}
