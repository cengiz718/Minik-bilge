package com.example.data.content

data class ElifbaLetter(
  val arabic: String,
  val nameTr: String,
  val soundCueTr: String,
  val formsTr: String, // Başta - Ortada - Sonda
  val ustunSample: String,
  val esreSample: String,
  val otreSample: String,
)

data class SurahVerse(
  val verseNumber: Int,
  val arabic: String,
  val turkishReading: String,
  val turkishMeaning: String,
)

data class ShortSurah(
  val id: String,
  val titleTr: String,
  val arabicTitle: String,
  val sourceRef: String,
  val childSummaryTr: String,
  val verses: List<SurahVerse>,
)

data class DailyDuaItem(
  val id: String,
  val titleTr: String,
  val emoji: String,
  val arabic: String,
  val turkishReading: String,
  val meaningTr: String,
  val childExplanationTr: String,
  val sourceRef: String,
)

object IslamicEducationContent {

  val elifbaLetters: List<ElifbaLetter> = listOf(
    ElifbaLetter("ا", "Elif", "İnce ve dik durur: E / A sesi verir", "ا  ـا  ـا", "اَ (E)", "اِ (İ)", "اُ (Ü)"),
    ElifbaLetter("ب", "Be", "Altında tek noktası vardır: B sesi", "بـ  ـبـ  ـب", "بَ (Be)", "بِ (Bi)", "بُ (Bü)"),
    ElifbaLetter("ت", "Te", "Üstünde iki nokta: T sesi", "تـ  ـتـ  ـت", "تَ (Te)", "تِ (Ti)", "تُ (Tü)"),
    ElifbaLetter("ث", "Se", "Üstünde üç nokta: Peltek S sesi", "ثـ  ـثـ  ـث", "ثَ (Se)", "ثِ (Si)", "ثُ (Sü)"),
    ElifbaLetter("ج", "Cim", "Karnında bir nokta: C sesi", "جـ  ـجـ  ـج", "جَ (Ce)", "جِ (Ci)", "جُ (Cü)"),
    ElifbaLetter("ح", "Ha", "Noktasız boğazdan H sesi", "حـ  ـحـ  ـح", "حَ (Ha)", "حِ (Hi)", "حُ (Hu)"),
    ElifbaLetter("خ", "Hı", "Üstünde tek nokta: Kalın Hı sesi", "خـ  ـخـ  ـخ", "خَ (Ha)", "خِ (Hı)", "خُ (Hu)"),
    ElifbaLetter("د", "Dal", "Noktasız D sesi", "د  ـد  ـد", "دَ (De)", "دِ (Di)", "دُ (Dü)"),
    ElifbaLetter("ذ", "Zel", "Üstünde bir nokta: Peltek Z sesi", "ذ  ـذ  ـذ", "ذَ (Ze)", "ذِ (Zi)", "ذُ (Zü)"),
    ElifbaLetter("ر", "Ra", "Noktasız R sesi", "ر  ـر  ـر", "رَ (Ra)", "رِ (Ri)", "رُ (Ru)"),
    ElifbaLetter("ز", "Ze", "Üstünde bir nokta: Keskin Z sesi", "ز  ـز  ـز", "زَ (Ze)", "زِ (Zi)", "زُ (Zü)"),
    ElifbaLetter("س", "Sin", "Üç dişli noktasız S sesi", "سـ  ـسـ  ـس", "سَ (Se)", "سِ (Si)", "سُ (Sü)"),
    ElifbaLetter("ش", "Şın", "Üstünde üç nokta: Ş sesi", "شـ  ـشـ  ـش", "شَ (Şe)", "شِ (Şi)", "شُ (Şü)"),
    ElifbaLetter("ص", "Sad", "Kalın S sesi", "صـ  ـصـ  ـص", "صَ (Sa)", "صِ (Sı)", "صُ (Su)"),
    ElifbaLetter("ض", "Dad", "Kalın D sesi", "ضـ  ـضـ  ـض", "ضَ (Da)", "ضِ (Dı)", "ضُ (Du)"),
    ElifbaLetter("ط", "Tı", "Kalın T sesi", "طـ  ـطـ  ـط", "طَ (Ta)", "طِ (Tı)", "طُ (Tu)"),
    ElifbaLetter("ظ", "Zı", "Kalın peltek Z sesi", "ظـ  ـظـ  ـظ", "ظَ (Za)", "ظِ (Zı)", "ظُ (Zu)"),
    ElifbaLetter("ع", "Ayn", "Boğazdan Ayn sesi", "عـ  ـعـ  ـع", "عَ (A)", "عِ (İ)", "عُ (U)"),
    ElifbaLetter("غ", "Gayn", "Üstünde noktalı kalın G sesi", "غـ  ـغـ  ـغ", "غَ (Ga)", "غِ (Gı)", "غُ (Gu)"),
    ElifbaLetter("ف", "Fe", "Üstünde bir nokta: F sesi", "فـ  ـفـ  ـف", "فَ (Fe)", "فِ (Fi)", "فُ (Fü)"),
    ElifbaLetter("ق", "Kaf", "Üstünde iki nokta: Kalın K sesi", "قـ  ـقـ  ـق", "قَ (Ka)", "قِ (Kı)", "قُ (Ku)"),
    ElifbaLetter("ك", "Kef", "İnce K sesi", "كـ  ـكـ  ـك", "كَ (Ke)", "كِ (Ki)", "كُ (Kü)"),
    ElifbaLetter("ل", "Lam", "L sesi", "لـ  ـلـ  ـل", "لَ (Le)", "لِ (Li)", "لُ (Lü)"),
    ElifbaLetter("م", "Mim", "M sesi", "مـ  ـمـ  ـم", "مَ (Me)", "مِ (Mi)", "مُ (Mü)"),
    ElifbaLetter("ن", "Nun", "Üstünde tek nokta: N sesi", "نـ  ـنـ  ـن", "نَ (Ne)", "نِ (Ni)", "نُ (Nü)"),
    ElifbaLetter("و", "Vav", "Dudak büzerek V sesi", "و  ـو  ـو", "وَ (Ve)", "وِ (Vi)", "وُ (Vü)"),
    ElifbaLetter("ه", "He", "İnce H sesi", "هـ  ـهـ  ـه", "هَ (He)", "هِ (Hi)", "هُ (Hü)"),
    ElifbaLetter("ي", "Ye", "Altında iki nokta: Y sesi", "يـ  ـيـ  ـي", "يَ (Ye)", "يِ (Yi)", "يُ (Yü)"),
  )

  val harekeLessons: List<Triple<String, String, String>> = listOf(
    Triple("Üstün ( ـَ )", "Harfin üstüne konur ve ince harfleri 'e', kalınları 'a' okutur.", "Örnek: بَ (Be), رَ (Ra), كَتَبَ (Ketebe)"),
    Triple("Esre ( ـِ )", "Harfin altına konur ve ince harfleri 'i', kalınları 'ı' okutur.", "Örnek: بِ (Bi), سِ (Si), بِسْمِ (Bismi)"),
    Triple("Ötre ( ـُ )", "Harfin üstüne konur ve 'ü' veya 'u' sesini verir.", "Örnek: بُ (Bü), قُلْ (Kul), كُتُبُ (Kütübü)"),
    Triple("Cezm ( ـْ )", "Harfi kendinden önceki harfe bağlar ve sakin okutur.", "Örnek: اَبْ (Eb), مَنْ (Men), قُلْ (Kul)"),
    Triple("Şedde ( ـّ )", "Harfi iki kere kuvvetlice okutur.", "Örnek: رَبِّ (Rabbi), اُمِّ (Ümmi), اِنَّ (İnne)"),
    Triple("Tenvin ( ـً ـٍ ـٌ )", "Kelime sonunda '-en, -in, -ün' sesi verir.", "Örnek: كِتَابًا (Kitâben), اَحَدٌ (Ehadün)"),
  )

  val shortSurahs: List<ShortSurah> = listOf(
    ShortSurah(
      id = "sure_fatiha",
      titleTr = "Fâtiha Suresi",
      arabicTitle = "سُورَةُ الْفَاتِحَةِ",
      sourceRef = "Kur'an-ı Kerim, 1. Sure (1-7) — Diyanet Meali",
      childSummaryTr = "Fâtiha, Kur'an'ın açılış suresidir. Her namazda okuruz ve Rabbimize hamd edip yardım dileriz.",
      verses = listOf(
        SurahVerse(1, "بِسْمِ اللّٰهِ الرَّحْمٰنِ الرَّح۪يمِ", "Bismillâhirrahmânirrahîm", "Rahmân ve Rahîm olan Allah'ın adıyla."),
        SurahVerse(2, "اَلْحَمْدُ لِلّٰهِ رَبِّ الْعَالَم۪ينَۙ", "Elhamdü lillâhi rabbil-âlemîn", "Hamd, âlemlerin Rabbi Allah'a mahsustur."),
        SurahVerse(3, "اَلرَّحْمٰنِ الرَّح۪يمِۙ", "Errahmânirrahîm", "O, Rahmân'dır, Rahîm'dir."),
        SurahVerse(4, "مَالِكِ يَوْمِ الدّ۪ينِۜ", "Mâliki yevmiddîn", "Hesap gününün sahibidir."),
        SurahVerse(5, "اِيَّاكَ نَعْبُدُ وَاِيَّاكَ نَسْتَع۪ينُۜ", "İyyâke na'büdü ve iyyâke nestaîn", "Yalnız sana ibadet eder ve yalnız senden yardım dileriz."),
        SurahVerse(6, "اِهْدِنَا الصِّرَاطَ الْمُسْتَق۪يمَۙ", "İhdinas-sırâtal-müstekîm", "Bizi doğru yola ilet."),
        SurahVerse(7, "صِرَاطَ الَّذ۪ينَ اَنْعَمْتَ عَلَيْهِمْۙ غَيْرِ الْمَغْضُوبِ عَلَيْهِمْ وَلَا الضَّٓالّ۪ينَ", "Sırâtallezîne en'amte aleyhim ğayril-mağdûbi aleyhim ve led-dâllîn", "Nimet verdiklerinin yoluna ilet."),
      ),
    ),
    ShortSurah(
      id = "sure_ihlas",
      titleTr = "İhlâs Suresi",
      arabicTitle = "سُورَةُ الْإِخْلَاصِ",
      sourceRef = "Kur'an-ı Kerim, 112. Sure (1-4) — Diyanet Meali",
      childSummaryTr = "İhlâs suresi bize Allah'ın bir ve tek olduğunu, hiçbir şeye muhtaç olmadığını öğretir.",
      verses = listOf(
        SurahVerse(1, "قُلْ هُوَ اللّٰهُ اَحَدٌۚ", "Kul hüvellâhü ehad", "De ki: O Allah birdir."),
        SurahVerse(2, "اَللّٰهُ الصَّمَدُۚ", "Allâhüs-samed", "Allah Samed'dir (her şey O'na muhtaçtır)."),
        SurahVerse(3, "لَمْ يَلِدْ وَلَمْ يُولَدْۙ", "Lem yelid ve lem yûled", "O doğurmamış ve doğmamıştır."),
        SurahVerse(4, "وَلَمْ يَكُنْ لَهُ كُفُوًا اَحَدٌ", "Ve lem yekün lehû küfüven ehad", "Hiçbir şey O'na denk değildir."),
      ),
    ),
    ShortSurah(
      id = "sure_felak",
      titleTr = "Felak Suresi",
      arabicTitle = "سُورَةُ الْفَلَقِ",
      sourceRef = "Kur'an-ı Kerim, 113. Sure (1-5) — Diyanet Meali",
      childSummaryTr = "Felak suresi, sabahın Rabbi olan Allah'a sığınıp O'nun bizi korumasını istemektir.",
      verses = listOf(
        SurahVerse(1, "قُلْ اَعُوذُ بِرَبِّ الْفَلَقِۙ", "Kul eûzü birabbil-felak", "De ki: Sabahın Rabbine sığınırım."),
        SurahVerse(2, "مِنْ شَرِّ مَا خَلَقَۙ", "Min şerri mâ halak", "Yarattığı şeylerin kötülüğünden,"),
        SurahVerse(3, "وَمِنْ شَرِّ غَاسِقٍ اِذَا وَقَبَۙ", "Ve min şerri ğâsikın izâ vekab", "Karanlık çöktüğü zaman gecenin şerrinden,"),
        SurahVerse(4, "وَمِنْ شَرِّ النَّفَّاثَاتِ فِي الْعُقَدِۙ", "Ve min şerrin-neffâsâti fil-ukad", "Düğümlere üfleyenlerin şerrinden,"),
        SurahVerse(5, "وَمِنْ شَرِّ حَاسِدٍ اِذَا حَسَدَ", "Ve min şerri hâsidin izâ hased", "Kıskandığı vakit hasetçinin şerrinden Allah'a sığınırım."),
      ),
    ),
    ShortSurah(
      id = "sure_nas",
      titleTr = "Nâs Suresi",
      arabicTitle = "سُورَةُ النَّاسِ",
      sourceRef = "Kur'an-ı Kerim, 114. Sure (1-6) — Diyanet Meali",
      childSummaryTr = "Nâs suresi, insanların Rabbi olan Allah'ın bizi her zaman koruduğunu hatırlatır.",
      verses = listOf(
        SurahVerse(1, "قُلْ اَعُوذُ بِرَبِّ النَّاسِۙ", "Kul eûzü birabbin-nâs", "De ki: İnsanların Rabbine sığınırım,"),
        SurahVerse(2, "مَلِكِ النَّاسِۙ", "Melikin-nâs", "İnsanların hükümdarına,"),
        SurahVerse(3, "اِلٰهِ النَّاسِۙ", "İlâhin-nâs", "İnsanların ilahına sığınırım,"),
        SurahVerse(4, "مِنْ شَرِّ الْوَسْوَاسِ الْخَنَّاسِۙ", "Min şerril-vesvâsil-hannâs", "Sinsi vesvesecinin şerrinden,"),
        SurahVerse(5, "اَلَّذ۪ي يُوَسْوِسُ ف۪ي صُدُورِ النَّاسِۙ", "Ellezî yüvesvisü fî sudûrin-nâs", "O ki insanların kalplerine vesvese verir,"),
        SurahVerse(6, "مِنَ الْجِنَّةِ وَالنَّاسِ", "Minel-cinneti ven-nâs", "Gerek cinlerden gerek insanlardan olanların şerrinden."),
      ),
    ),
    ShortSurah(
      id = "sure_kevser",
      titleTr = "Kevser Suresi",
      arabicTitle = "سُورَةُ الْكَوْثَرِ",
      sourceRef = "Kur'an-ı Kerim, 108. Sure (1-3) — Diyanet Meali",
      childSummaryTr = "Kur'an'ın en kısa suresidir. Rabbimizin verdiği nimetlere şükretmeyi ve namaz kılmayı öğretir.",
      verses = listOf(
        SurahVerse(1, "اِنَّٓا اَعْطَيْنَاكَ الْكَوْثَرَۜ", "İnnâ a'taynâkel-kevser", "Şüphesiz biz sana Kevser'i verdik."),
        SurahVerse(2, "فَصَلِّ لِرَبِّكَ وَانْحَرْۜ", "Fesalli lirabbike venhar", "Öyleyse Rabbin için namaz kıl ve kurban kes."),
        SurahVerse(3, "اِنَّ شَانِئَكَ هُوَ الْاَبْتَرُ", "İnne şânieke hüvel-ebter", "Doğrusu sana kin besleyen soyu kesik olandır."),
      ),
    ),
    ShortSurah(
      id = "sure_asr",
      titleTr = "Asr Suresi",
      arabicTitle = "سُورَةُ الْعَصْرِ",
      sourceRef = "Kur'an-ı Kerim, 103. Sure (1-3) — Diyanet Meali",
      childSummaryTr = "Zamanın kıymetini bilmeyi, güzel işler yapmayı ve birbirimize sabırla iyilik önermeyi öğretir.",
      verses = listOf(
        SurahVerse(1, "وَالْعَصْرِۙ", "Vel-asr", "Asra (zamana) yemin olsun ki,"),
        SurahVerse(2, "اِنَّ الْاِنْسَانَ لَف۪ي خُسْرٍۙ", "İnnel-insâne lefî husr", "İnsan gerçekten ziyan içindedir,"),
        SurahVerse(3, "اِلَّا الَّذ۪ينَ اٰمَنُوا وَعَمِلُوا الصَّالِحَاتِ وَتَوَاصَوْا بِالْحَقِّ وَتَوَاصَوْا بِالصَّبْرِ", "İllellezîne âmenû ve amilüs-sâlihâti ve tevâsav bil-hakkı ve tevâsav bis-sabr", "Ancak iman edip güzel işler yapanlar, hakkı ve sabrı tavsiye edenler hariç."),
      ),
    ),
    ShortSurah(
      id = "sure_kureys",
      titleTr = "Kureyş Suresi",
      arabicTitle = "سُورَةُ قُرَيْشٍ",
      sourceRef = "Kur'an-ı Kerim, 106. Sure (1-4) — Diyanet Meali",
      childSummaryTr = "Bize yiyecek veren ve güven içinde yaşatan Kâbe'nin Rabbine şükretmeyi anlatır.",
      verses = listOf(
        SurahVerse(1, "لِا۪يلَافِ قُرَيْشٍۙ", "Li îlâfi Kureyş", "Kureyş'in güvenliği ve alışkanlığı için,"),
        SurahVerse(2, "ا۪يلَافِهِمْ رِحْلَةَ الشِّتَٓاءِ وَالصَّيْفِۚ", "Îlâfihim rıhleteş-şitâi ves-sayf", "Kış ve yaz yolculuklarındaki güvenlikleri için,"),
        SurahVerse(3, "فَلْيَعْبُدُوا رَبَّ هٰذَا الْبَيْتِۙ", "Felya'büdû rabbe hâzel-beyt", "Bu Beyt'in (Kâbe'nin) Rabbine ibadet etsinler."),
        SurahVerse(4, "اَلَّذ۪ٓي اَطْعَمَهُمْ مِنْ جُوعٍ وَاٰمَنَهُمْ مِنْ خَوْفٍ", "Ellezî at'amehüm min cûin ve âmenehüm min havf", "O ki onları açlıktan doyurdu ve korkudan güvende kıldı."),
      ),
    ),
    ShortSurah(
      id = "sure_maun",
      titleTr = "Mâûn Suresi",
      arabicTitle = "سُورَةُ الْمَاعُونِ",
      sourceRef = "Kur'an-ı Kerim, 107. Sure (1-7) — Diyanet Meali",
      childSummaryTr = "Yetimleri korumayı, yoksullara yardım etmeyi ve namazımızı özenle kılmayı öğretir.",
      verses = listOf(
        SurahVerse(1, "اَرَاَيْتَ الَّذ۪ي يُكَذِّبُ بِالدّ۪ينِۜ", "Eraeytellezî yükezzibü bid-dîn", "Hesap gününü yalanlayanı gördün mü?"),
        SurahVerse(2, "فَذٰلِكَ الَّذ۪ي يَدُعُّ الْيَت۪يمَۙ", "Fezâlikellezî yedu'ul-yetîm", "İşte o, yetimi itip kakar."),
        SurahVerse(3, "وَلَا يَحُضُّ عَلٰى طَعَامِ الْمِسْك۪ينِۜ", "Ve lâ yehuddu alâ taâmil-miskîn", "Yoksulu doyurmaya teşvik etmez."),
        SurahVerse(4, "فَوَيْلٌ لِلْمُصَلّ۪ينَۙ", "Feveylül lil-musallîn", "Yazıklar olsun o namaz kılanlara ki,"),
        SurahVerse(5, "اَلَّذ۪ينَ هُمْ عَنْ صَلَاتِهِمْ سَاهُونَۙ", "Ellezîne hüm an salâtihim sâhûn", "Onlar namazlarından gafildirler."),
        SurahVerse(6, "اَلَّذ۪ينَ هُمْ يُرَٓاؤُ۫نَۙ", "Ellezîne hüm yürâûn", "Gösteriş yaparlar,"),
        SurahVerse(7, "وَيَمْنَعُونَ الْمَاعُونَ", "Ve yemneûnel-mâûn", "Ve en küçük yardımı bile esirgerler."),
      ),
    ),
    ShortSurah(
      id = "sure_nasr",
      titleTr = "Nasr Suresi",
      arabicTitle = "سُورَةُ النَّصْرِ",
      sourceRef = "Kur'an-ı Kerim, 110. Sure (1-3) — Diyanet Meali",
      childSummaryTr = "Allah yardım ettiğinde ve güzel sonuçlar gördüğümüzde O'nu tesbih edip şükretmeyi anlatır.",
      verses = listOf(
        SurahVerse(1, "اِذَا جَٓاءَ نَصْرُ اللّٰهِ وَالْفَتْحُۙ", "İzâ câe nasrullâhi vel-feth", "Allah'ın yardımı ve fetih geldiği zaman,"),
        SurahVerse(2, "وَرَاَيْتَ النَّاسَ يَدْخُلُونَ ف۪ي د۪ينِ اللّٰهِ اَفْوَاجًاۙ", "Ve raeyten-nâse yedhulûne fî dînillâhi efvâcâ", "İnsanların grup grup Allah'ın dinine girdiğini gördüğünde,"),
        SurahVerse(3, "فَسَبِّحْ بِحَمْدِ رَبِّكَ وَاسْتَغْفِرْهُۜ اِنَّهُ كَانَ تَوَّابًا", "Fesebbih bihamdi rabbike vestağfirh, innehû kâne tevvâbâ", "Rabbini hamd ile tesbih et ve bağışlanma dile; O tövbeleri çok kabul edendir."),
      ),
    ),
    ShortSurah(
      id = "sure_tebbet",
      titleTr = "Tebbet (Mesed) Suresi",
      arabicTitle = "سُورَةُ الْمَسَدِ",
      sourceRef = "Kur'an-ı Kerim, 111. Sure (1-5) — Diyanet Meali",
      childSummaryTr = "Peygamberimize haksızlık yapanların değil, doğruluk ve iyiliğin kazanacağını anlatır.",
      verses = listOf(
        SurahVerse(1, "تَبَّتْ يَدَٓا اَب۪ي لَهَبٍ وَتَبَّۜ", "Tebbet yedâ ebî lehebin ve tebb", "Ebû Leheb'in elleri kurusun, kendisi de mahvoldu."),
        SurahVerse(2, "مَٓا اَغْنٰى عَنْهُ مَالُهُ وَمَا كَسَبَۜ", "Mâ ağnâ anhü mâlühû ve mâ keseb", "Malı ve kazandıkları ona fayda vermedi."),
        SurahVerse(3, "سَيَصْلٰى نَارًا ذَاتَ لَهَبٍۚ", "Seyaslâ nâren zâte leheb", "Alevli bir ateşe girecektir."),
        SurahVerse(4, "وَامْرَاَتُهُۜ حَمَّالَةَ الْحَطَبِۚ", "Vemraetüh, hammâletel-hatab", "Odun taşıyıcısı olarak karısı da."),
        SurahVerse(5, "ف۪ي ج۪يدِهَا حَبْلٌ مِنْ مَسَدٍ", "Fî cîdihâ hablün min mesed", "Boynunda bükülmüş hurma lifinden bir ip olduğu hâlde."),
      ),
    ),
    ShortSurah(
      id = "sure_fil",
      titleTr = "Fîl Suresi",
      arabicTitle = "سُورَةُ الْف۪يلِ",
      sourceRef = "Kur'an-ı Kerim, 105. Sure (1-5) — Diyanet Meali",
      childSummaryTr = "Allah'ın kutsal Kâbe'yi nasıl koruduğunu anlatan tarihi bir suredir.",
      verses = listOf(
        SurahVerse(1, "اَلَمْ تَرَ كَيْفَ فَعَلَ رَبُّكَ بِاَصْحَابِ الْف۪يلِۜ", "Elem tera keyfe feale rabbüke bi-ashâbil-fîl", "Rabbinin fil sahiplerine ne yaptığını görmedin mi?"),
        SurahVerse(2, "اَلَمْ يَجْعَلْ كَيْدَهُمْ ف۪ي تَضْل۪يلٍۙ", "Elem yec'al keydehüm fî tadlîl", "Onların tuzaklarını boşa çıkarmadı mı?"),
        SurahVerse(3, "وَاَرْسَلَ عَلَيْهِمْ طَيْرًا اَبَاب۪يلَۙ", "Ve ersele aleyhim tayren ebâbîl", "Üzerlerine sürü sürü kuşlar gönderdi."),
        SurahVerse(4, "تَرْم۪يهِمْ بِحِجَارَةٍ مِنْ سِجّ۪يلٍۙ", "Termîhim bihicâratin min siccîl", "Onlara pişmiş çamurdan taşlar atıyorlardı."),
        SurahVerse(5, "فَجَعَلَهُمْ كَعَصْفٍ مَأْكُولٍ", "Fecealehüm keasfin me'kûl", "Böylece onları yenilmiş ekin yaprağına çevirdi."),
      ),
    ),
    ShortSurah(
      id = "sure_kafirun",
      titleTr = "Kâfirûn Suresi",
      arabicTitle = "سُورَةُ الْكَافِرُونَ",
      sourceRef = "Kur'an-ı Kerim, 109. Sure (1-6) — Diyanet Meali",
      childSummaryTr = "Müslümanların yalnızca bir olan Allah'a ibadet ettiğini net ve saygılı şekilde ifade eder.",
      verses = listOf(
        SurahVerse(1, "قُلْ يَٓا اَيُّهَا الْكَافِرُونَۙ", "Kul yâ eyyühel-kâfirûn", "De ki: Ey inkâr edenler!"),
        SurahVerse(2, "لَٓا اَعْبُدُ مَا تَعْبُدُونَۙ", "Lâ a'büdü mâ ta'büdûn", "Ben sizin taptıklarınıza tapmam."),
        SurahVerse(3, "وَلَٓا اَنْتُمْ عَابِدُونَ مَٓا اَعْبُدُۚ", "Ve lâ entüm âbidûne mâ a'büd", "Siz de benim ibadet ettiğime ibadet edecek değilsiniz."),
        SurahVerse(4, "وَلَٓا اَنَا عَابِدٌ مَا عَبَدْتُمْۙ", "Ve lâ ene âbidün mâ abedtüm", "Ben sizin taptıklarınıza tapacak değilim."),
        SurahVerse(5, "وَلَٓا اَنْتُمْ عَابِدُونَ مَٓا اَعْبُدُۜ", "Ve lâ entüm âbidûne mâ a'büd", "Siz de benim ibadet ettiğime ibadet edecek değilsiniz."),
        SurahVerse(6, "لَكُمْ د۪ينُكُمْ وَلِيَ د۪ينِ", "Leküm dînüküm veliye dîn", "Sizin dininiz size, benim dinim banadır."),
      ),
    ),
  )

  val dailyDuas: List<DailyDuaItem> = listOf(
    DailyDuaItem("dua_bismillah", "Yemekten Önce (Bismillah)", "🍽️", "بِسْمِ اللّٰهِ الرَّحْمٰنِ الرَّح۪يمِ", "Bismillâhirrahmânirrahîm", "Rahmân ve Rahîm olan Allah'ın adıyla.", "Her güzel işe ve yemeğe başlarken Bismillah deriz!", "Kütüb-i Sitte / Diyanet Çocuk Duaları"),
    DailyDuaItem("dua_elhamdulillah", "Yemekten Sonra (Şükür)", "🍎", "اَلْحَمْدُ لِلّٰهِ الَّذ۪ي اَطْعَمَنَا وَسَقَانَا", "Elhamdülillâhillezî et'amenâ ve sekânâ", "Bizi doyuran ve içiren Allah'a hamd olsun.", "Yemeğimizi bitirince nimetler için Rabbimize teşekkür ederiz.", "Ebû Dâvûd, Et'ime, 52"),
    DailyDuaItem("dua_uyku", "Uyku Duası", "🌙", "بِاسْمِكَ اللّٰهُمَّ اَمُوتُ وَاَحْيَا", "Bismike Allâhümme emûtü ve ahyâ", "Allah'ım! Senin adınla uyur ve senin adınla uyanırım.", "Gece yatağımıza yatınca huzurla bu duayı okuruz.", "Buhârî, Deavât, 7"),
    DailyDuaItem("dua_uyanma", "Uyanma Duası", "🌅", "اَلْحَمْدُ لِلّٰهِ الَّذ۪ي اَحْيَانَا", "Elhamdülillâhillezî ahyânâ", "Bizi yeni bir güne uyandıran Allah'a hamd olsun.", "Sabah gözlerimizi açınca gülümseyerek söyleriz.", "Buhârî, Deavât, 7"),
    DailyDuaItem("dua_ev_gir", "Eve Girerken", "🏡", "بِسْمِ اللّٰهِ وَلَجْنَا", "Bismillâhi velecnâ ve esselâmü aleyküm", "Allah'ın adıyla eve girdik, evimize selam olsun.", "Eve girerken sevdiklerimize selam veririz.", "Ebû Dâvûd, Edeb, 102"),
    DailyDuaItem("dua_ev_cik", "Evden Çıkarken", "🚪", "بِسْمِ اللّٰهِ تَوَكَّلْتُ عَلَى اللّٰهِ", "Bismillâhi tevekkeltü alallâh", "Allah'ın adıyla çıkar, O'na güvenirim.", "Dışarı çıkarken Rabbimizin bizi koruduğunu biliriz.", "Tirmizî, Deavât, 34"),
    DailyDuaItem("dua_tuvalet_gir", "Lavaboya Girerken", "🧼", "بِسْمِ اللّٰهِ اَللّٰهُمَّ اِنّ۪ي اَعُوذُ بِكَ", "Bismillâh, Allâhümme innî eûzü bike", "Allah'ım, temizlik ve korunma dilerim.", "Sol adımla girip temizliğe dikkat ederiz.", "Buhârî, Vudû, 9"),
    DailyDuaItem("dua_tuvalet_cik", "Lavabodan Çıkarken", "✨", "غُفْرَانَكَ", "Ğufrâneke, elhamdülillâh", "Allah'ım affını dilerim, sana hamd olsun.", "Sağ adımla çıkıp ellerimizi sabunla yıkarız.", "Ebû Dâvûd, Tahâret, 17"),
    DailyDuaItem("dua_yolculuk", "Yolculuk Duası", "🚗", "سُبْحَانَ الَّذ۪ي سَخَّرَ لَنَا هٰذَا", "Sübhânellezî sehhara lenâ hâzâ", "Bu aracı bizim hizmetimize veren Allah'ı tesbih ederiz.", "Arabaya binince güvenli bir yolculuk için okuruz.", "Zuhruf Suresi, 13"),
    DailyDuaItem("dua_anne_baba", "Anne ve Baba Duası", "❤️", "رَبِّ اغْفِرْ ل۪ي وَلِوَالِدَيَّ", "Rabbiğfir lî ve li-vâlideyye", "Rabbim! Beni ve anne babamı bağışla, onlara merhamet et.", "Annemizi ve babamızı çok sever, onlara hep dua ederiz.", "İbrâhîm Suresi, 41 / İsrâ, 24"),
    DailyDuaItem("dua_ilim", "İlim Öğrenme Duası", "📚", "رَبِّ زِدْن۪ي عِلْمًا", "Rabbi zidnî ilmâ", "Rabbim! Benim ilmimi ve bilgimi artır.", "Ders çalışmadan ve oyun öğrenmeden önce okuruz.", "Tâhâ Suresi, 114"),
    DailyDuaItem("dua_selam", "Selamlaşma", "👋", "اَلسَّلَامُ عَلَيْكُمْ", "Esselâmü aleyküm — Ve aleyküm selam", "Allah'ın selamı ve esenliği üzerinize olsun.", "Arkadaşlarımızı ve büyüklerimizi güler yüzle selamlarız.", "Diyanet Çocuk İlmihali"),
    DailyDuaItem("dua_masallah", "Mâşallah", "🌟", "مَا شَٓاءَ اللّٰهُ", "Mâşâallâh", "Allah'ın dilediği ne güzel olmuş!", "Güzel bir şey gördüğümüzde söyleriz.", "Kehf Suresi, 39"),
    DailyDuaItem("dua_insallah", "İnşallah", "🌤️", "اِنْ شَٓاءَ اللّٰهُ", "İnşâallâh", "Allah dilerse olur.", "Geleceğe dair güzel bir plan yaptığımızda söyleriz.", "Kehf Suresi, 23-24"),
    DailyDuaItem("dua_estagfirullah", "Estağfirullah", "🕊️", "اَسْتَغْفِرُ اللّٰهَ", "Estağfirullâh", "Allah'tan bağışlanma dilerim.", "Hata yaptığımızda özür dileyip Rabbimize yöneliriz.", "Diyanet Temel Dini Bilgiler"),
    DailyDuaItem("dua_subhanallah", "Sübhânallah", "🌸", "سُبْحَانَ اللّٰهِ", "Sübhânallâh", "Allah her türlü eksiklikten uzaktır.", "Doğadaki harika çiçekleri, yıldızları görünce söyleriz.", "Kur'an-ı Kerim / Tesbihat"),
  )
}
