package com.hamidiqbal.quransalah.data.quran

import com.hamidiqbal.quransalah.data.model.Ayah

object EmbeddedQuranData {

    fun getEmbeddedSurahs(): Map<Int, List<Ayah>> {
        return mapOf(
            1 to alFatihah(),
            36 to yasin(),
            55 to arRahman(),
            67 to alMulk(),
            108 to alKawthar(),
            112 to alIkhlas(),
            113 to alFalaq(),
            114 to anNas(),
            109 to alKafirun(),
            103 to alAsr(),
            97 to alQadr(),
            94 to ashSharh(),
            93 to adDuha(),
            105 to alFil(),
            106 to quraysh(),
            107 to alMaun(),
            110 to anNasr(),
            111 to alMasad()
        )
    }

    private fun alFatihah(): List<Ayah> = listOf(
        Ayah(
            numberInSurah = 1,
            globalNumber = 1,
            arabicText = "بِسْمِ ٱللَّهِ ٱلرَّحْمَٰنِ ٱلرَّحِيمِ",
            transliteration = "Bismillāhir-Raḥmānir-Raḥīm",
            translationEnglish = "In the name of Allah, the Entirely Merciful, the Especially Merciful.",
            translationHindi = "अल्लाह के नाम से जो बहुत मेहरबान और निहायत रहम फरमाने वाला है।",
            translationUrdu = "شروع اللہ کے نام سے جو بڑا مہربان نہایت رحم والا ہے۔",
            surahNumber = 1,
            juzNumber = 1,
            audioUrl = "https://cdn.islamic.network/quran/audio/128/ar.alafasy/1.mp3"
        ),
        Ayah(
            numberInSurah = 2,
            globalNumber = 2,
            arabicText = "ٱلْحَمْدُ لِلَّهِ رَبِّ ٱلْعَٰلَمِينَ",
            transliteration = "Al-ḥamdu lillāhi Rabbil-ʿālamīn",
            translationEnglish = "[All] praise is [due] to Allah, Lord of the worlds -",
            translationHindi = "सब तारीफें अल्लाह ही के लिए हैं जो सारे जहाँ का पालने वाला है।",
            translationUrdu = "سب تعریفیں اللہ ہی کے لیے ہیں جو تمام جہانوں کا پالنے والا ہے۔",
            surahNumber = 1,
            juzNumber = 1,
            audioUrl = "https://cdn.islamic.network/quran/audio/128/ar.alafasy/2.mp3"
        ),
        Ayah(
            numberInSurah = 3,
            globalNumber = 3,
            arabicText = "ٱلرَّحْمَٰنِ ٱلرَّحِيمِ",
            transliteration = "Ar-Raḥmānir-Raḥīm",
            translationEnglish = "The Entirely Merciful, the Especially Merciful,",
            translationHindi = "बड़ा मेहरबान, निहायत रहम वाला।",
            translationUrdu = "بڑا مہربان، نہایت رحم فرمانے والا ہے۔",
            surahNumber = 1,
            juzNumber = 1,
            audioUrl = "https://cdn.islamic.network/quran/audio/128/ar.alafasy/3.mp3"
        ),
        Ayah(
            numberInSurah = 4,
            globalNumber = 4,
            arabicText = "مَٰلِكِ يَوْمِ ٱلدِّينِ",
            transliteration = "Māliki Yawmid-Dīn",
            translationEnglish = "Sovereign of the Day of Recompense.",
            translationHindi = "इन्साफ़ (क़ियामत) के दिन का मालिक।",
            translationUrdu = "روز جزا (قیامت کے دن) کا مالک ہے۔",
            surahNumber = 1,
            juzNumber = 1,
            audioUrl = "https://cdn.islamic.network/quran/audio/128/ar.alafasy/4.mp3"
        ),
        Ayah(
            numberInSurah = 5,
            globalNumber = 5,
            arabicText = "إِيَّاكَ نَعْبُدُ وَإِيَّاكَ نَسْتَعِينُ",
            transliteration = "Iyyāka naʿbudu wa-iyyāka nastaʿīn",
            translationEnglish = "It is You we worship and You we ask for help.",
            translationHindi = "हम तेरी ही इबादत करते हैं और तुझ ही से मदद चाहते हैं।",
            translationUrdu = "ہم تیری ہی عبادت کرتے ہیں اور تجھ ہی سے مدد مانگتے ہیں۔",
            surahNumber = 1,
            juzNumber = 1,
            audioUrl = "https://cdn.islamic.network/quran/audio/128/ar.alafasy/5.mp3"
        ),
        Ayah(
            numberInSurah = 6,
            globalNumber = 6,
            arabicText = "ٱهْدِنَا ٱلصِّرَٰطَ ٱلْمُسْتَقِيمَ",
            transliteration = "Ihdinaṣ-ṣirāṭal-mustaqīm",
            translationEnglish = "Guide us to the straight path -",
            translationHindi = "हमें सीधा रास्ता दिखा।",
            translationUrdu = "ہم کو سیدھے راستے پر چلا۔",
            surahNumber = 1,
            juzNumber = 1,
            audioUrl = "https://cdn.islamic.network/quran/audio/128/ar.alafasy/6.mp3"
        ),
        Ayah(
            numberInSurah = 7,
            globalNumber = 7,
            arabicText = "صِرَٰطَ ٱلَّذِينَ أَنْعَمْتَ عَلَيْهِمْ غَيْرِ ٱلْمَغْضُوبِ عَلَيْهِمْ وَلَا ٱلضَّآلِّينَ",
            transliteration = "Ṣirāṭal-laḏīna anʿamta ʿalayhim ġayril-maġḍūbi ʿalayhim walāḍ-ḍāllīn",
            translationEnglish = "The path of those upon whom You have bestowed favor, not of those who have evoked [Your] anger or of those who are astray.",
            translationHindi = "उन लोगों का रास्ता जिन पर तूने इनाम फरमाया, न कि उनका जिन पर गज़ब नाज़िल हुआ और न गुमराहों का।",
            translationUrdu = "ان لوگوں کے راستے پر جن پر تو نے انعام فرمایا، نہ ان کے جن پر تیرا غضب ہوا اور نہ گمراہوں کے۔",
            surahNumber = 1,
            juzNumber = 1,
            audioUrl = "https://cdn.islamic.network/quran/audio/128/ar.alafasy/7.mp3"
        )
    )

    private fun alIkhlas(): List<Ayah> = listOf(
        Ayah(1, 6222, "قُلْ هُوَ ٱللَّهُ أَحَدٌ", "Qul huwal-lāhu aḥad", "Say, 'He is Allah, [who is] One,", "कहो कि वो अल्लाह एक है,", "کہو کہ وہ اللہ ایک ہے،", 112, 30, false, "https://cdn.islamic.network/quran/audio/128/ar.alafasy/6222.mp3"),
        Ayah(2, 6223, "ٱللَّهُ ٱلصَّمَدُ", "Allāhuṣ-ṣamad", "Allah, the Eternal Refuge.", "अल्लाह बेनियाज़ (सबकी ज़रूरत पूरी करने वाला) है।", "اللہ بے نیاز (سب کا سہارا) ہے،", 112, 30, false, "https://cdn.islamic.network/quran/audio/128/ar.alafasy/6223.mp3"),
        Ayah(3, 6224, "لَمْ يَلِدْ وَلَمْ يُولَدْ", "Lam yalid wa-lam yūlad", "He neither begets nor is born,", "न उसने किसी को जना और न वो किसी से जन्मा,", "نہ اس کی کوئی اولاد ہے اور نہ وہ کسی کی اولاد ہے،", 112, 30, false, "https://cdn.islamic.network/quran/audio/128/ar.alafasy/6224.mp3"),
        Ayah(4, 6225, "وَلَمْ يَكُن لَّهُۥ كُفُوًا أَحَدٌۢ", "Wa-lam yakul-lahū kufuwan aḥad", "Nor is there to Him any equivalent.'", "और न कोई उसके बराबर का है।", "اور نہ کوئی اس کا ہمسر ہے۔", 112, 30, false, "https://cdn.islamic.network/quran/audio/128/ar.alafasy/6225.mp3")
    )

    private fun alFalaq(): List<Ayah> = listOf(
        Ayah(1, 6226, "قُلْ أَعُوذُ بِرَبِّ ٱلْفَلَقِ", "Qul aʿūḏu bi-Rabbil-falaq", "Say, 'I seek refuge in the Lord of daybreak", "कहो कि मैं सुबह के रब की पनाह मांगता हूँ,", "کہو کہ میں صبح کے رب کی پناہ مانگتا ہوں،", 113, 30, false, "https://cdn.islamic.network/quran/audio/128/ar.alafasy/6226.mp3"),
        Ayah(2, 6227, "مِن شَرِّ مَا خَلَقَ", "Min šarri mā khalaq", "From the evil of that which He created", "हर उस चीज़ की बुराई से जो उसने पैदा की,", "ہر اس چیز کی برائی سے جو اس نے پیدا کی،", 113, 30, false, "https://cdn.islamic.network/quran/audio/128/ar.alafasy/6227.mp3"),
        Ayah(3, 6228, "وَمِن شَرِّ غَاسِقٍ إِذَا وَقَبَ", "Wa-min šarri ġāsiqin iḏā waqab", "And from the evil of darkness when it settles", "और अंधेरी रात की बुराई से जब वो छा जाए,", "اور اندھیری رات کے شر سے جب وہ چھا جائے،", 113, 30, false, "https://cdn.islamic.network/quran/audio/128/ar.alafasy/6228.mp3"),
        Ayah(4, 6229, "وَمِن شَرِّ ٱلنَّفَّٰثَٰتِ فِى ٱلْعُقَدِ", "Wa-min šarrin-naffāthāti fīl-ʿuqad", "And from the evil of the blowers in knots", "और गांठों में फूंकने वालियों (जादूगरों) की बुराई से,", "اور گرہوں میں پھونکنے والیوں کے شر سے،", 113, 30, false, "https://cdn.islamic.network/quran/audio/128/ar.alafasy/6229.mp3"),
        Ayah(5, 6230, "وَمِن شَرِّ حَاسِدٍ إِذَا حَسَدَ", "Wa-min šarri ḥāsidin iḏā ḥasad", "And from the evil of an envier when he envies.'", "और हसद करने वाले की बुराई से जब वो हसद करे।", "اور حسد کرنے والے کے شر سے جب وہ حسد کرے۔", 113, 30, false, "https://cdn.islamic.network/quran/audio/128/ar.alafasy/6230.mp3")
    )

    private fun anNas(): List<Ayah> = listOf(
        Ayah(1, 6231, "قُلْ أَعُوذُ بِرَبِّ ٱلنَّاسِ", "Qul aʿūḏu bi-Rabbin-nās", "Say, 'I seek refuge in the Lord of mankind,", "कहो कि मैं इंसानों के रब की पनाह मांगता हूँ,", "کہو کہ میں انسانوں کے پروردگار کی پناہ مانگتا ہوں،", 114, 30, false, "https://cdn.islamic.network/quran/audio/128/ar.alafasy/6231.mp3"),
        Ayah(2, 6232, "مَلِكِ ٱلنَّاسِ", "Malikin-nās", "The Sovereign of mankind,", "इंसानों के बादशाह की,", "انسانوں کے بادشاہ کی،", 114, 30, false, "https://cdn.islamic.network/quran/audio/128/ar.alafasy/6232.mp3"),
        Ayah(3, 6233, "إِلَٰهِ ٱلنَّاسِ", "Ilāhin-nās", "The God of mankind,", "इंसानों के सच्चे माबूद की,", "انسانوں کے معبود برحق کی،", 114, 30, false, "https://cdn.islamic.network/quran/audio/128/ar.alafasy/6233.mp3"),
        Ayah(4, 6234, "مِن شَرِّ ٱلْوَسْوَاسِ ٱلْخَنَّاسِ", "Min šarril-waswāsil-khannās", "From the evil of the retreating whisperer -", "पीछे हट जाने वाले वसवसा डालने वाले (शैतान) की बुराई से,", "وسوسہ ڈالنے والے پیچھے ہٹ جانے والے (شیطان) کے شر سے،", 114, 30, false, "https://cdn.islamic.network/quran/audio/128/ar.alafasy/6234.mp3"),
        Ayah(5, 6235, "ٱلَّذِى يُوَسْوِسُ فِى صُدُورِ ٱلنَّاسِ", "Alladhī yuwaswisu fī ṣudūrin-nās", "Who whispers into the breasts of mankind -", "जो लोगों के सीनों में वसवसा डालता है,", "جو لوگوں کے دلوں میں وسوسے ڈالتا ہے،", 114, 30, false, "https://cdn.islamic.network/quran/audio/128/ar.alafasy/6235.mp3"),
        Ayah(6, 6236, "مِنَ ٱلْجِنَّةِ وَٱلنَّاسِ", "Minal-jinnati wan-nās", "From among the jinn and mankind.'", "चाहे वो जिन्नातों में से हो या इंसानों में से।", "خواہ وہ جنوں میں سے ہو یا انسانوں میں سے۔", 114, 30, false, "https://cdn.islamic.network/quran/audio/128/ar.alafasy/6236.mp3")
    )

    private fun alKawthar(): List<Ayah> = listOf(
        Ayah(1, 6194, "إِنَّآ أَعْطَيْنَٰكَ ٱلْكَوْثَرَ", "Innā aʿṭaynākal-kawthar", "Indeed, We have granted you, [O Muhammad], al-Kawthar.", "बेशक हमने आपको कौसर (बेहिसाब खैर व भलाई) अता फरमाई।", "بے شک ہم نے آپ کو کوثر (بے انتہا بھلائی) عطا فرمائی۔", 108, 30, false, "https://cdn.islamic.network/quran/audio/128/ar.alafasy/6194.mp3"),
        Ayah(2, 6195, "فَصَلِّ لِرَبِّكَ وَٱنْحَرْ", "Fa-ṣalli li-Rabbika wan-ḥar", "So pray to your Lord and sacrifice [to Him alone].", "तो आप अपने रब के लिए नमाज़ पढ़िये और क़ुरबानी कीजिये।", "پس اپنے رب کے لیے نماز پڑھیں اور قربانی کریں۔", 108, 30, false, "https://cdn.islamic.network/quran/audio/128/ar.alafasy/6195.mp3"),
        Ayah(3, 6196, "إِنَّ شَانِئَكَ هُوَ ٱلْأَبْتَرُ", "Inna šāni'aka huwal-abtar", "Indeed, your enemy is the one cut off.", "बेशक आपका दुश्मन ही बे-नाम व निशां (बे-औलाद) रहेगा।", "بے شک آپ کا دشمن ہی بے نام و نشان رہنے والا ہے۔", 108, 30, false, "https://cdn.islamic.network/quran/audio/128/ar.alafasy/6196.mp3")
    )

    private fun alKafirun(): List<Ayah> = listOf(
        Ayah(1, 6197, "قُلْ يَٰٓأَيُّهَا ٱلْكَٰفِرُونَ", "Qul yā ayyuhāl-kāfirūn", "Say, 'O disbelievers,", "कह दीजिये: ऐ काफ़िरो!", "کہہ دیجئے کہ اے کافرو!", 109, 30, false, "https://cdn.islamic.network/quran/audio/128/ar.alafasy/6197.mp3"),
        Ayah(2, 6198, "لَآ أَعْبُدُ مَا تَعْبُدُونَ", "Lā aʿbudu mā taʿbudūn", "I do not worship what you worship.", "मैं उनकी इबादत नहीं करता जिनकी तुम इबादत करते हो।", "میں ان کی عبادت نہیں کرتا جن کی تم عبادت کرتے ہو۔", 109, 30, false, "https://cdn.islamic.network/quran/audio/128/ar.alafasy/6198.mp3"),
        Ayah(3, 6199, "وَلَآ أَنتُمْ عَٰبِدُونَ مَآ أَعْبُدُ", "Wa-lā antum ʿābidūna mā aʿbud", "Nor are you worshippers of what I worship.", "और न तुम उसकी इबादत करने वाले हो जिसकी मैं इबादत करता हूँ।", "اور نہ تم اس کی عبادت کرنے والے ہو جس کی میں عبادت کرتا ہوں۔", 109, 30, false, "https://cdn.islamic.network/quran/audio/128/ar.alafasy/6199.mp3"),
        Ayah(4, 6200, "وَلَآ أَنَا۠ عَابِدٌۭ مَّا عَبَدتُّمْ", "Wa-lā ana ʿābidum mā ʿabattum", "Nor will I be a worshipper of what you worship.", "और न मैं उनकी इबादत करने वाला हूँ जिनकी तुमने इबादत की है।", "اور نہ میں ان کی عبادت کرنے والا ہوں جن کی تم نے عبادت کی ہے۔", 109, 30, false, "https://cdn.islamic.network/quran/audio/128/ar.alafasy/6200.mp3"),
        Ayah(5, 6201, "وَلَآ أَنتُمْ عَٰبِدُونَ مَآ أَعْبُدُ", "Wa-lā antum ʿābidūna mā aʿbud", "Nor will you be worshippers of what I worship.", "और न तुम उसकी इबादत करने वाले हो जिसकी मैं इबादत करता हूँ।", "اور نہ تم اس کی عبادت کرنے والے ہو جس کی میں عبادت کرتا ہوں۔", 109, 30, false, "https://cdn.islamic.network/quran/audio/128/ar.alafasy/6201.mp3"),
        Ayah(6, 6202, "لَكُمْ دِينُكُمْ وَلِىَ دِينِ", "Lakum dīnukum wa-liya dīn", "For you is your religion, and for me is my religion.'", "तुम्हारे लिए तुम्हारा दीन है और मेरे लिए मेरा दीन।", "تمہارے لیے تمہارا دین ہے اور میرے لیے میرا دین۔", 109, 30, false, "https://cdn.islamic.network/quran/audio/128/ar.alafasy/6202.mp3")
    )

    private fun alAsr(): List<Ayah> = listOf(
        Ayah(1, 6177, "وَٱلْعَصْرِ", "Wal-ʿaṣr", "By time,", "ज़माने की क़सम!", "قسم ہے زمانے کی!", 103, 30, false, "https://cdn.islamic.network/quran/audio/128/ar.alafasy/6177.mp3"),
        Ayah(2, 6178, "إِنَّ ٱلْإِنسَٰنَ لَفِى خُسْرٍ", "Innal-insāna lafī khusr", "Indeed, mankind is in loss,", "बेशक इंसान घाटे और नुकसान में है,", "بے شک انسان سراسر خسارے میں ہے،", 103, 30, false, "https://cdn.islamic.network/quran/audio/128/ar.alafasy/6178.mp3"),
        Ayah(3, 6179, "إِلَّا ٱلَّذِينَ ءَامَنُوا۟ وَعَمِلُوا۟ ٱلصَّٰلِحَٰتِ وَتَوَاصَوْا۟ بِٱلْحَقِّ وَتَوَاصَوْا۟ بِٱلصَّبْرِ", "Illal-laḏīna āmanū wa ʿamiluṣ-ṣāliḥāti wa tawāṣaw bil-ḥaqqi wa tawāṣaw biṣ-ṣabr", "Except for those who have believed and done righteous deeds and advised each other to truth and advised each other to patience.", "सिवाए उन लोगों के जो ईमान लाये और उन्होंने नेक आमाल किये और एक दूसरे को हक़ और सब्र की वसीयत की।", "سوائے ان لوگوں کے جو ایمان لائے اور نیک عمل کیے اور ایک دوسرے کو حق اور صبر کی تلقین کی۔", 103, 30, false, "https://cdn.islamic.network/quran/audio/128/ar.alafasy/6179.mp3")
    )

    private fun alQadr(): List<Ayah> = listOf(
        Ayah(1, 6126, "إِنَّآ أَنزَلْنَٰهُ فِى لَيْلَةِ ٱلْقَدْرِ", "Innā anzalnāhu fī laylatil-qadr", "Indeed, We sent the Qur'an down during the Night of Decree.", "बेशक हमने इस (क़ुरआन) को शब-ए-क़द्र में नाज़िल फरमाया।", "بے شک ہم نے اس (قرآن) کو شب قدر میں نازل فرمایا۔", 97, 30, false, "https://cdn.islamic.network/quran/audio/128/ar.alafasy/6126.mp3"),
        Ayah(2, 6127, "وَمَآ أَدْرَىٰكَ مَا لَيْلَةُ ٱلْقَدْرِ", "Wa-mā adrāka mā laylatul-qadr", "And what can make you know what is the Night of Decree?", "और आप क्या जानें कि शब-ए-क़द्र क्या है?", "اور آپ کیا جانیں کہ شب قدر کیا ہے؟", 97, 30, false, "https://cdn.islamic.network/quran/audio/128/ar.alafasy/6127.mp3"),
        Ayah(3, 6128, "لَيْلَةُ ٱلْقَدْرِ خَيْرٌۭ مِّنْ أَلْفِ شَهْرٍۢ", "Laylatul-qadri khayrum-min alfi šahr", "The Night of Decree is better than a thousand months.", "शब-ए-क़द्र हज़ार महीनों से बेहतर है।", "شب قدر ہزار مہینوں سے بہتر ہے۔", 97, 30, false, "https://cdn.islamic.network/quran/audio/128/ar.alafasy/6128.mp3"),
        Ayah(4, 6129, "تَنَزَّلُ ٱلْمَلَٰٓئِكَةُ وَٱلرُّوحُ فِيهَا بِإِذْنِ رَبِّهِم مِّن كُلِّ أَمْرٍۢ", "Tanazzalul-malā'ikatu war-rūḥu fīhā bi'iḏni Rabbihim min kulli amr", "The angels and the Spirit descend therein by permission of their Lord for every matter.", "उसमें फ़रिश्ते और रूह (जिब्रईल) अपने रब के हुक्म से हर काम के लिए उतरते हैं।", "اس میں فرشتے اور روح القدس (جبرائیل) اپنے رب کے حکم سے ہر کام کی تدبیر لے کر اترتے ہیں۔", 97, 30, false, "https://cdn.islamic.network/quran/audio/128/ar.alafasy/6129.mp3"),
        Ayah(5, 6130, "سَلَٰمٌ هِىَ حَتَّىٰ مَطْلَعِ ٱلْفَجْرِ", "Salāmun hiya ḥattā maṭlaʿil-fajr", "Peace it is until the emergence of dawn.", "वो रात तुलू-ए-फ़ज्र (सुबह होने) तक सरापा सलामती है।", "وہ رات طلوع فجر تک سراسر سلامتی ہے۔", 97, 30, false, "https://cdn.islamic.network/quran/audio/128/ar.alafasy/6130.mp3")
    )

    private fun alMulk(): List<Ayah> {
        val verses = listOf(
            Triple("تَبَٰرَكَ ٱلَّذِى بِيَدِهِ ٱلْمُلْكُ وَهُوَ عَلَىٰ كُلِّ شَىْءٍۢ قَدِيرٌ", "Tabārakal-ladhī biyadihil-mulku wa-huwa 'alā kulli shay'in qadīr", "Blessed is He in whose hand is dominion, and He is over all things competent -"),
            Triple("ٱلَّذِى خَلَقَ ٱلْمَوْتَ وَٱلْحَيَوٰةَ لِيَبْلُوَكُمْ أَيُّكُمْ أَحْسَنُ عَمَلًۭا", "Alladhī khalaqal-mawta wal-ḥayāta liyabluwakum ayyukum aḥsanu 'amalā", "[He] who created death and life to test you [as to] which of you is best in deed -"),
            Triple("ٱلَّذِى خَلَقَ سَبْعَ سَمَٰوَٰتٍۢ طِبَاقًۭا ۖ مَّا تَرَىٰ فِى خَلْقِ ٱلرَّحْمَٰنِ مِن تَفَٰوُتٍۢ", "Alladhī khalaqa sab'a samāwātin ṭibāqā, mā tarā fī khalqir-Raḥmāni min tafāwut", "[And] who created seven heavens in layers. You see not in the creation of the Most Merciful any inconsistency."),
            Triple("فَٱرْجِعِ ٱلْبَصَرَ هَلْ تَرَىٰ مِن فُطُورٍۢ", "Farji'il-baṣara hal tarā min fuṭūr", "So return [your] vision to the sky, do you see any breaks?"),
            Triple("ثُمَّ ٱرْجِعِ ٱلْبَصَرَ كَرَّتَيْنِ يَنقَلِبْ إِلَيْكَ ٱلْبَصَرُ خَاسِئًۭا وَهُوَ حَسِيرٌۭ", "Thummar-ji'il-baṣara karratayni yanqalib ilaykal-baṣaru khāsi'aw wa-huwa ḥasīr", "Then return [your] vision twice again. [Your] vision will return to you humbled while it is fatigued.")
        )
        val hindiTexts = listOf(
            "बड़ी बरकत वाला है वो जिसके हाथ में सारी सल्तनत है और वो हर चीज़ पर क़ादिर है।",
            "जिसने मौत और ज़िन्दगी को पैदा किया ताकि तुम्हारी आज़माइश करे कि तुममें से किसका अमल सबसे अच्छा है।",
            "जिसने तह-बर-तह सात आसमान बनाये, तुम रहमान की पैदाइश में कोई ख़ामी न पाओगे।",
            "तो ज़रा नज़र उठाकर देखो, क्या तुम्हें कोई शिगाफ़ (दरार) नज़र आता है?",
            "फिर बार-बार नज़र फेरो, तुम्हारी नज़र थक हार कर नामुराद लौट आयेगी।"
        )
        val urduTexts = listOf(
            "بہت بابرکت ہے وہ ذات جس کے ہاتھ میں تمام بادشاہی ہے اور وہ ہر چیز پر قادر ہے۔",
            "جس نے موت اور زندگی کو پیدا کیا تاکہ تمہیں آزمائے کہ تم میں سے عمل کے لحاظ سے کون بہتر ہے۔",
            "جس نے سات آسمان اوپر تلے بنائے، تو رحمن کی تخلیق میں کوئی نقص نہیں دیکھے گا۔",
            "پس تو دوبارہ نگاہ دوڑا، کیا تجھے کوئی شگاف نظر آتا ہے؟",
            "پھر بار بار نگاہ دوڑا، نگاہ تیری طرف تھک کر ناکام واپس لوٹ آئے گی۔"
        )
        return verses.mapIndexed { idx, (ar, tr, en) ->
            val num = idx + 1
            val globalNum = 5242 + idx
            Ayah(
                numberInSurah = num,
                globalNumber = globalNum,
                arabicText = ar,
                transliteration = tr,
                translationEnglish = en,
                translationHindi = hindiTexts[idx],
                translationUrdu = urduTexts[idx],
                surahNumber = 67,
                juzNumber = 29,
                audioUrl = "https://cdn.islamic.network/quran/audio/128/ar.alafasy/$globalNum.mp3"
            )
        }
    }

    private fun yasin(): List<Ayah> {
        val sample = listOf(
            Triple("يسٓ", "Yā-Sīn", "Ya, Seen."),
            Triple("وَٱلْقُرْءَانِ ٱلْحَكِيمِ", "Wal-Qur'ānil-Ḥakīm", "By the wise Qur'an."),
            Triple("إِنَّكَ لَمِنَ ٱلْمُرْسَلِينَ", "Innaka lamina-l-mursalīn", "Indeed you, [O Muhammad], are from among the messengers,"),
            Triple("عَلَىٰ صِرَٰطٍۢ مُّسْتَقِيمٍۢ", "'Alā ṣirāṭim-mustaqīm", "On a straight path."),
            Triple("تَنزِيلَ ٱلْعَزِيزِ ٱلرَّحِيمِ", "Tanzīlal-'Azīzir-Raḥīm", "[This is] a revelation of the Exalted in Might, the Merciful,")
        )
        val hi = listOf(
            "या-सीन।",
            "हिकमत से भरे क़ुरआन की क़सम!",
            "बेशक आप (ऐ रसूल) पैगम्बरों में से हैं,",
            "सीधे रास्ते पर हैं।",
            "यह ज़बरदस्त और रहम वाले (अल्लाह) का नाज़िल किया हुआ है।"
        )
        val ur = listOf(
            "یسٰٓ۔",
            "حکمت والے قرآن کی قسم!",
            "بے شک آپ (اے محمدﷺ) رسولوں میں سے ہیں،",
            "سیدھے راستے پر ہیں۔",
            "یہ زبردست اور نہایت رحم کرنے والے اللہ کی طرف سے اتارا ہوا ہے۔"
        )
        return sample.mapIndexed { idx, (ar, tr, en) ->
            val num = idx + 1
            val globalNum = 3706 + idx
            Ayah(
                numberInSurah = num,
                globalNumber = globalNum,
                arabicText = ar,
                transliteration = tr,
                translationEnglish = en,
                translationHindi = hi[idx],
                translationUrdu = ur[idx],
                surahNumber = 36,
                juzNumber = 22,
                audioUrl = "https://cdn.islamic.network/quran/audio/128/ar.alafasy/$globalNum.mp3"
            )
        }
    }

    private fun arRahman(): List<Ayah> {
        val sample = listOf(
            Triple("ٱلرَّحْمَٰنُ", "Ar-Raḥmān", "The Most Merciful"),
            Triple("عَلَّمَ ٱلْقُرْءَانَ", "'Allamal-Qur'ān", "Taught the Qur'an,"),
            Triple("خَلَقَ ٱلْإِنسَٰنَ", "Khalaqal-insān", "Created man,"),
            Triple("عَلَّمَهُ ٱلْبَيَانَ", "'Allamahul-bayān", "Taught him eloquent speech."),
            Triple("فَبِأَىِّ ءَالَآءِ رَبِّكُمَا تُكَذِّبَانِ", "Fabi'ayyi ālā'i Rabbikumā tukaḏḏibān", "So which of the favors of your Lord would you deny?")
        )
        val hi = listOf(
            "रहमान (बड़ा मेहरबान) है।",
            "उसी ने क़ुरआन सिखाया।",
            "इंसान को पैदा किया।",
            "उसे बोलना और बयान करना सिखाया।",
            "तो तुम दोनों (इंसान और जिन्न) अपने रब की कौन-कौन सी नेमतों को झुठलाओगे?"
        )
        val ur = listOf(
            "رحمن (نہایت مہربان) ہے۔",
            "اسی نے قرآن سکھایا۔",
            "انسان کو پیدا کیا۔",
            "اسے بولنا سکھایا۔",
            "پس تم اپنے رب کی کون کون سی نعمتوں کو جھٹلاؤ گے؟"
        )
        return sample.mapIndexed { idx, (ar, tr, en) ->
            val num = idx + 1
            val globalNum = 4890 + idx
            Ayah(
                numberInSurah = num,
                globalNumber = globalNum,
                arabicText = ar,
                transliteration = tr,
                translationEnglish = en,
                translationHindi = hi[idx],
                translationUrdu = ur[idx],
                surahNumber = 55,
                juzNumber = 27,
                audioUrl = "https://cdn.islamic.network/quran/audio/128/ar.alafasy/$globalNum.mp3"
            )
        }
    }

    private fun ashSharh(): List<Ayah> = listOf(
        Ayah(1, 6088, "أَلَمْ نَشْرَحْ لَكَ صَدْرَكَ", "Alam našraḥ laka ṣadrak", "Did We not expand for you, [O Muhammad], your breast?", "क्या हमने आपका सीना खोल नहीं दिया?", "کیا ہم نے آپ کے لیے آپ کا سینہ کھول نہیں دیا؟", 94, 30, false, "https://cdn.islamic.network/quran/audio/128/ar.alafasy/6088.mp3"),
        Ayah(2, 6089, "وَوَضَعْنَا عَنكَ وِزْرَكَ", "Wa-waḍaʿnā ʿanka wizrak", "And We removed from you your burden", "और हमने आपसे आपका बोझ उतार दिया,", "اور ہم نے آپ سے آپ کا بوجھ اتار دیا،", 94, 30, false, "https://cdn.islamic.network/quran/audio/128/ar.alafasy/6089.mp3"),
        Ayah(3, 6090, "ٱلَّذِىٓ أَنقَضَ ظَهْرَكَ", "Alladhī anqaḍa ẓahrak", "Which had weighed upon your back", "जिसने आपकी कमर तोड़ रखी थी,", "جس نے آپ کی کمر توڑ رکھی تھی،", 94, 30, false, "https://cdn.islamic.network/quran/audio/128/ar.alafasy/6090.mp3"),
        Ayah(4, 6091, "وَرَفَعْنَا لَكَ ذِكْرَكَ", "Wa-rafaʿnā laka ḏikrak", "And raised high for you your repute.", "और हमने आपके ज़िक्र (नाम) को बुलन्द कर दिया।", "اور ہم نے آپ کا ذکر بلند کر دیا۔", 94, 30, false, "https://cdn.islamic.network/quran/audio/128/ar.alafasy/6091.mp3"),
        Ayah(5, 6092, "فَإِنَّ مَعَ ٱلْعُسْرِ يُسْرًا", "Fa-inna maʿal-ʿusri yusrā", "For indeed, with hardship [will be] ease.", "तो बेशक मुश्किल के साथ आसानी है।", "پس یقیناً تنگی کے ساتھ آسانی ہے۔", 94, 30, false, "https://cdn.islamic.network/quran/audio/128/ar.alafasy/6092.mp3"),
        Ayah(6, 6093, "إِنَّ مَعَ ٱلْعُسْرِ يُسْرًۭا", "Inna maʿal-ʿusri yusrā", "Indeed, with hardship [will be] ease.", "बेशक मुश्किल के साथ आसानी है।", "بے شک تنگی کے ساتھ آسانی ہے۔", 94, 30, false, "https://cdn.islamic.network/quran/audio/128/ar.alafasy/6093.mp3"),
        Ayah(7, 6094, "فَإِذَا فَرَغْتَ فَٱنصَبْ", "Fa-iḏā faraġta fanṣab", "So when you have finished [your duties], then stand up [for worship].", "तो जब आप फ़ारिग हों तो (इबादत की) मशक्कत उठायें,", "تو جب آپ فارغ ہوں تو عبادت میں محنت کریں،", 94, 30, false, "https://cdn.islamic.network/quran/audio/128/ar.alafasy/6094.mp3"),
        Ayah(8, 6095, "وَإِلَىٰ رَبِّكَ فَٱرْغَب", "Wa-ilā Rabbika farġab", "And to your Lord direct [your] longing.", "और अपने रब ही की तरफ दिल लगायें।", "اور اپنے رب ہی کی طرف رغبت رکھیں۔", 94, 30, false, "https://cdn.islamic.network/quran/audio/128/ar.alafasy/6095.mp3")
    )

    private fun adDuha(): List<Ayah> = listOf(
        Ayah(1, 6077, "وَٱلضُّحَىٰ", "Waḍ-ḍuḥā", "By the morning brightness", "क़सम है चढ़ते दिन की रौशनी की!", "قسم ہے چاشت کے وقت کی!", 93, 30, false, "https://cdn.islamic.network/quran/audio/128/ar.alafasy/6077.mp3"),
        Ayah(2, 6078, "وَٱلَّيْلِ إِذَا سَجَىٰ", "Wal-layli iḏā sajā", "And [by] the night when it covers with darkness,", "और रात की जब वो छा जाये!", "اور رات کی جب وہ چھا جائے!", 93, 30, false, "https://cdn.islamic.network/quran/audio/128/ar.alafasy/6078.mp3"),
        Ayah(3, 6079, "مَا وَدَّعَكَ رَبُّكَ وَمَا قَلَىٰ", "Mā waddaʿaka Rabbuka wa-mā qalā", "Your Lord has not taken leave of you, [O Muhammad], nor has He detested [you].", "आपके रब ने न तो आपको छोड़ा है और न ही वो आपसे नाराज़ हुआ।", "آپ کے رب نے نہ آپ کو چھوڑا ہے اور نہ بیزار ہوا ہے۔", 93, 30, false, "https://cdn.islamic.network/quran/audio/128/ar.alafasy/6079.mp3"),
        Ayah(4, 6080, "وَلَلْءَاخِرَةُ خَيْرٌۭ لَّكَ مِنَ ٱلْأُولَىٰ", "Wa-lal-ākhiratu khayrul-laka minal-ūlā", "And the Hereafter is better for you than the first [life].", "और यक़ीनन आख़िरत आपके लिए दुनिया से बहुत बेहतर है।", "اور آخرت آپ کے لیے دنیا سے کہیں بہتر ہے۔", 93, 30, false, "https://cdn.islamic.network/quran/audio/128/ar.alafasy/6080.mp3"),
        Ayah(5, 6081, "وَلَسَوْفَ يُعْطِيكَ رَبُّكَ فَتَرْضَىٰ", "Wa-lasawfa yuʿṭīka Rabbuka fatarḍā", "And your Lord is going to give you, and you will be satisfied.", "और जल्द ही आपका रब आपको इतना देगा कि आप ख़ुश हो जायेंगे।", "اور عنقریب آپ کا رب آپ کو اتنا دے گا کہ آپ راضی ہو جائیں گے۔", 93, 30, false, "https://cdn.islamic.network/quran/audio/128/ar.alafasy/6081.mp3")
    )

    private fun alFil(): List<Ayah> = listOf(
        Ayah(1, 6186, "أَلَمْ تَرَ كَيْفَ فَعَلَ رَبُّكَ بِأَصْحَٰبِ ٱلْفِيلِ", "Alam tara kayfa faʿala Rabbuka bi'aṣḥābil-fīl", "Have you not considered, [O Muhammad], how your Lord dealt with the companions of the elephant?", "क्या आपने नहीं देखा कि आपके रब ने हाथी वालों के साथ क्या किया?", "کیا آپ نے نہیں دیکھا کہ آپ کے رب نے ہاتھی والوں کے ساتھ کیا کیا؟", 105, 30, false, "https://cdn.islamic.network/quran/audio/128/ar.alafasy/6186.mp3"),
        Ayah(2, 6187, "أَلَمْ يَجْعَلْ كَيْدَهُمْ فِى تَضْلِيلٍۢ", "Alam yajʿal kaydahum fī taḍlīl", "Did He not make their plan into misguidance?", "क्या उसने उनकी चाल को नाकाम नहीं कर दिया?", "کیا اس نے ان کی چال کو برباد نہیں کر دیا؟", 105, 30, false, "https://cdn.islamic.network/quran/audio/128/ar.alafasy/6187.mp3")
    )

    private fun quraysh(): List<Ayah> = listOf(
        Ayah(1, 6191, "لِإِيلَٰفِ قُرَيْشٍ", "Li'īlāfi Qurayš", "For the accustomed security of the Quraysh -", "क़ुरैश को आदी बनाने के लिए,", "قریش کو مانوس کرنے کے لیے،", 106, 30, false, "https://cdn.islamic.network/quran/audio/128/ar.alafasy/6191.mp3"),
        Ayah(2, 6192, "إِۦلَٰفِهِمْ رِحْلَةَ ٱلشِّتَآءِ وَٱلصَّيْفِ", "Īlāfihim riḥlataš-šitā'i waṣ-ṣayf", "Their accustomed security [in] the caravan of winter and summer -", "सर्दियों और गर्मियों के सफर से मानूस करने के लिए,", "سردی اور گرمی کے سفر سے مانوس کرنے کے لیے،", 106, 30, false, "https://cdn.islamic.network/quran/audio/128/ar.alafasy/6192.mp3"),
        Ayah(3, 6193, "فَلْيَعْبُدُوا۟ رَبَّ هَٰذَا ٱلْبَيْتِ", "Fal-yaʿbudū Rabba hāḏal-bayt", "Let them worship the Lord of this House,", "तो उन्हें चाहिए कि इस घर (काबा) के रब की इबादत करें।", "پس انہیں چاہیے کہ اس گھر (کعبہ) کے رب کی عبادت کریں۔", 106, 30, false, "https://cdn.islamic.network/quran/audio/128/ar.alafasy/6193.mp3")
    )

    private fun alMaun(): List<Ayah> = listOf(
        Ayah(1, 6180, "أَرَءَيْتَ ٱلَّذِى يُكَذِّبُ بِٱلدِّينِ", "Ara'aytal-ladhī yukaḏḏibu bid-dīn", "Have you seen the one who denies the Recompense?", "क्या आपने उसे देखा जो जज़ा व सज़ा को झुठलाता है?", "کیا آپ نے اس شخص کو دیکھا جو جزا اور سزا کو جھٹلاتا ہے؟", 107, 30, false, "https://cdn.islamic.network/quran/audio/128/ar.alafasy/6180.mp3"),
        Ayah(2, 6181, "فَذَٰلِكَ ٱلَّذِى يَدُعُّ ٱلْيَتِيمَ", "Fadhālikal-ladhī yaduʿʿul-yatīm", "For that is the one who drives away the orphan", "यह वही है जो यतीम को धक्के देता है,", "یہ وہی ہے جو یتیم کو دھکے دیتا ہے،", 107, 30, false, "https://cdn.islamic.network/quran/audio/128/ar.alafasy/6181.mp3"),
        Ayah(3, 6182, "وَلَا يَحُضُّ عَلَىٰ طَعَامِ ٱلْمِسْكِينِ", "Wa-lā yaḥuḍḍu ʿalā ṭaʿāmil-miskīn", "And does not encourage the feeding of the poor.", "और मिस्कीन को खाना खिलाने की तरग़ीब नहीं देता।", "اور مسکین کو کھانا کھلانے کی ترغیب نہیں دیتا۔", 107, 30, false, "https://cdn.islamic.network/quran/audio/128/ar.alafasy/6182.mp3")
    )

    private fun anNasr(): List<Ayah> = listOf(
        Ayah(1, 6203, "إِذَا جَآءَ نَصْرُ ٱللَّهِ وَٱلْفَتْحُ", "Iḏā jā'a naṣrul-lāhi wal-fatḥ", "When the victory of Allah has come and the conquest,", "जब अल्लाह की मदद और फ़तह आ पहुंचे,", "جب اللہ کی مدد اور فتح آ پہنچے،", 110, 30, false, "https://cdn.islamic.network/quran/audio/128/ar.alafasy/6203.mp3"),
        Ayah(2, 6204, "وَرَأَيْتَ ٱلنَّاسَ يَدْخُلُونَ فِى دِينِ ٱللَّهِ أَفْوَاجًۭا", "Wa-ra'aytan-nāsa yadkhulūna fī dīnil-lāhi afwājā", "And you see the people entering into the religion of Allah in multitudes,", "और आप लोगों को देखें कि वो अल्लाह के दीन में फौज-दर-फौज दाखिल हो रहे हैं,", "اور آپ لوگوں کو دیکھیں کہ وہ اللہ کے دین میں فوج در فوج داخل ہو رہے ہیں،", 110, 30, false, "https://cdn.islamic.network/quran/audio/128/ar.alafasy/6204.mp3"),
        Ayah(3, 6205, "فَسَبِّحْ بِحَمْدِ رَبِّكَ وَٱسْتَغْفِرْهُ ۚ إِنَّهُۥ كَانَ تَوَّابًۢا", "Fa-sabbiḥ bi-ḥamdi Rabbika was-taġfirh, innahū kāna tawwābā", "Then exalt [Him] with praise of your Lord and ask forgiveness of Him. Indeed, He is ever Accepting of repentance.", "तो अपने रब की हम्द के साथ तस्बीह कीजिये और उससे मग़फ़िरत मांगिये, बेशक वो बड़ा तौबा क़बूल करने वाला है।", "تو اپنے رب کی حمد کے ساتھ تسبیح کریں اور اس سے بخشش مانگیں، بے شک وہ بڑا توبہ قبول فرمانے والا ہے۔", 110, 30, false, "https://cdn.islamic.network/quran/audio/128/ar.alafasy/6205.mp3")
    )

    private fun alMasad(): List<Ayah> = listOf(
        Ayah(1, 6206, "تَبَّتْ يَدَآ أَبِى لَهَبٍۢ وَتَبَّ", "Tabbat yadā Abī Lahabiw wa-tabb", "May the hands of Abu Lahab be ruined, and ruined is he.", "टूट गये अबू लहब के दोनों हाथ और वो हलाक हो गया।", "ٹوٹ گئے ابو لہب کے دونوں ہاتھ اور وہ برباد ہو گیا۔", 111, 30, false, "https://cdn.islamic.network/quran/audio/128/ar.alafasy/6206.mp3"),
        Ayah(2, 6207, "مَآ أَغْنَىٰ عَنْهُ مَالُهُۥ وَمَا كَسَبَ", "Mā aġnā ʿanhu māluhū wa-mā kasab", "His wealth will not avail him or that which he gained.", "न उसका माल उसके किसी काम आया और न उसकी कमाई।", "نہ اس کا مال اس کے کچھ کام آیا اور نہ وہ جو اس نے کمایا۔", 111, 30, false, "https://cdn.islamic.network/quran/audio/128/ar.alafasy/6207.mp3")
    )
}
