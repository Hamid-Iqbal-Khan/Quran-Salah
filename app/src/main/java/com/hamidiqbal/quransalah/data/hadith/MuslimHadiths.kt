package com.hamidiqbal.quransalah.data.hadith

import com.hamidiqbal.quransalah.data.model.HadithBookType
import com.hamidiqbal.quransalah.data.model.HadithCategory
import com.hamidiqbal.quransalah.data.model.HadithChapter
import com.hamidiqbal.quransalah.data.model.HadithItem

object MuslimHadiths {

    val MUSLIM_CHAPTERS = MuslimChapters.CHAPTERS

    fun getHadiths(): List<HadithItem> {
        val narrators = HadithDataProvider.NARRATORS

        return listOf(
            // --- CHAPTER 1: THE BOOK OF FAITH (KITAB AL-IMAAN) ---
            HadithItem(
                id = 201,
                hadithNumber = 8,
                bookName = "Sahih Muslim",
                bookNameArabic = "صحيح مسلم",
                bookNameUrdu = "صحیح مسلم",
                bookType = HadithBookType.SAHIH_MUSLIM,
                chapter = "The Book of Faith (Kitab al-Imaan)",
                chapterArabic = "كتاب الإيمان",
                chapterUrdu = "کتاب ایمان",
                category = HadithCategory.FAITH,
                narrator = narrators["umar"]!!,
                matnArabic = "عَنْ عُمَرَ بْنِ الْخَطَّابِ رَضِيَ اللَّهُ عَنْهُ قَالَ: بَيْنَمَا نَحْنُ عِنْدَ رَسُولِ اللَّهِ ﷺ ذَاتَ يَوْمٍ إِذْ طَلَعَ عَلَيْنَا رَجُلٌ شَدِيدُ بَيَاضِ الثِّيَابِ شَدِيدُ سَوَادِ الشَّعَرِ، لاَ يُرَى عَلَيْهِ أَثَرُ السَّفَرِ، وَلاَ يَعْرِفُهُ مِنَّا أَحَدٌ... فَقَالَ: «يَا مُحَمَّدُ، أَخْبِرْنِي عَنِ الإِسْلاَمِ... ثُمَّ قَالَ: فَأَخْبِرْنِي عَنِ الإِيمَانِ: أَنْ تُؤْمِنَ بِاللَّهِ، وَمَلاَئِكَتِهِ، وَكُتُبِهِ، وَرُسُلِهِ، وَالْيَوْمِ الآخِرِ، وَتُؤْمِنَ بِالْقَدَرِ خَيْرِهِ وَشَرِّهِ... ثُمَّ قَالَ: فَأَخْبِرْنِي عَنِ الإِحْسَانِ: أَنْ تَعْبُدَ اللَّهَ كَأَنَّكَ تَرَاهُ، فَإِنْ لَمْ تَكُنْ تَرَاهُ فَإِنَّهُ يَرَاكَ... قَالَ: هَذَا جِبْرِيلُ أَتَاكُمْ يُعَلِّمُكُمْ دِينَكُمْ».",
                translationEnglish = "Umar ibn al-Khattab narrated: One day while we were sitting with the Messenger of Allah ﷺ, a man appeared before us with intensely white clothes and intensely black hair. No signs of travel were visible upon him, yet none of us knew him. He asked: 'O Muhammad, inform me about Islam... inform me about Faith (Imaan)... inform me about Excellence (Ihsan)...' The Prophet said: 'Ihsan is to worship Allah as though you see Him, and if you do not see Him, truly He sees you.' Later the Prophet said: 'That was Jibreel who came to teach you your religion.'",
                translationUrdu = "حضرت عمر بن خطاب رضی اللہ عنہ سے روایت ہے: ایک دن ہم رسول اللہ ﷺ کی خدمت میں بیٹھے ہوئے تھے کہ اچانک ہمارے سامنے ایک شخص نمودار ہوا جس کے کپڑے انتہائی سفید اور بال نہایت سیاہ تھے، نہ اس پر سفر کے آثار تھے اور نہ ہم میں سے کوئی اسے جانتا تھا۔ اس نے عرض کیا: 'اے محمد ﷺ! مجھے اسلام کے بارے میں بتائیے... پھر پوچھا مجھے ایمان کے بارے میں بتائیے: تو آپ ﷺ نے فرمایا: ایمان یہ ہے کہ تم اللہ پر، اس کے فرشتوں پر، اس کی کتابوں پر، اس کے رسولوں پر، قیامت کے دن پر اور اچھی و بری تقدیر پر یقین رکھو... پھر پوچھا مجھے احسان کے بارے میں بتائیے: فرمایا: احسان یہ ہے کہ تم اللہ کی عبادت اس طرح کرو گویا تم اسے دیکھ رہے ہو، اور اگر تم اسے نہ دیکھ سکو تو وہ یقیناً تمہیں دیکھ رہا ہے... آپ ﷺ نے فرمایا: یہ جبرائیل علیہ السلام تھے جو تمہیں تمہارا دین سکھانے آئے تھے۔'",
                translationHindi = "हज़रत उमर रज़ियल्लाहु अन्हु से रिवायत है: एक दिन हम रसूलुल्लाह ﷺ के पास बैठे थे कि एक शख़्स आया जिसके कपड़े बहुत सफ़ेद और बाल गहरे काले थे... उसने पूछा: 'ऐ मुहम्मद ﷺ! मुझे इस्लाम, ईमान और एहसान के बारे में बताइए।' फ़रमाया: 'एहसान यह है कि तुम अल्लाह की इबादत ऐसे करो गोया तुम उसे देख रहे हो, और अगर तुम उसे नहीं देख सकते तो वह तुम्हें देख ही रहा है।' फ़रमाया: 'यह जिब्रील अलैहिस्सलाम थे जो तुम्हें तुम्हारा दीन सिखाने आए थे।'",
                grade = "Sahih (Authentic)",
                reference = "Sahih Muslim 8, Book 1, Hadith 1",
                explanation = "Known throughout history as the 'Mother of the Sunnah' (Umm al-Sunnah) because it comprehensively unites the outer actions (Islam), inner convictions (Imaan), and supreme spiritual mindfulness (Ihsan)."
            ),

            HadithItem(
                id = 202,
                hadithNumber = 55,
                bookName = "Sahih Muslim",
                bookNameArabic = "صحيح مسلم",
                bookNameUrdu = "صحیح مسلم",
                bookType = HadithBookType.SAHIH_MUSLIM,
                chapter = "The Book of Faith (Kitab al-Imaan)",
                chapterArabic = "كتاب الإيمان",
                chapterUrdu = "کتاب ایمان",
                category = HadithCategory.CHARACTER_MANNERS,
                narrator = narrators["tamim_al_dari"] ?: narrators["abu_hurayrah"]!!,
                matnArabic = "عَنِ النَّبِيِّ ﷺ قَالَ: «الدِّينُ النَّصِيحَةُ». قُلْنَا: لِمَنْ؟ قَالَ: «لِلَّهِ، وَلِكِتَابِهِ، وَلِرَسُولِهِ، وَلِأَئِمَّةِ الْمُسْلِمِينَ، وَعَامَّتِهِمْ».",
                translationEnglish = "The Prophet ﷺ said: 'The Religion is Nasihah (sincerity and goodwill).' We asked: 'To whom?' He replied: 'To Allah, His Book, His Messenger, the leaders of the Muslims, and their common folk.'",
                translationUrdu = "نبی کریم ﷺ نے ارشاد فرمایا: 'دین سراپا خیر خواہی اور اخلاص کا نام ہے۔' ہم نے عرض کیا: 'کس کے لیے یا رسول اللہ؟' آپ ﷺ نے فرمایا: 'اللہ کے لیے، اس کی کتاب کے لیے، اس کے رسول کے لیے، مسلمانوں کے حکمرانوں کے لیے، اور تمام عام مسلمانوں کے لیے۔'",
                translationHindi = "नबी करीम ﷺ ने फ़रमाया: 'दीन सरासर ख़ैरख़्वाही (नसीहत) का नाम है।' हमने पूछा: 'किसके लिए?' फ़रमाया: 'अल्लाह के लिए, उसकी किताब के लिए, उसके रसूल के लिए, मुसलमानों के हाकिमों के लिए और आम मुसलमानों के लिए।'",
                grade = "Sahih (Authentic)",
                reference = "Sahih Muslim 55, Book 1, Hadith 95",
                explanation = "Teaches that the core of Islamic living is absolute purity of motive toward the Creator and compassionate, constructive goodwill toward all human beings."
            ),

            // --- CHAPTER 2: PURIFICATION (KITAB AT-TAHARAH) ---
            HadithItem(
                id = 203,
                hadithNumber = 223,
                bookName = "Sahih Muslim",
                bookNameArabic = "صحيح مسلم",
                bookNameUrdu = "صحیح مسلم",
                bookType = HadithBookType.SAHIH_MUSLIM,
                chapter = "The Book of Purification (Kitab at-Taharah)",
                chapterArabic = "كتاب الطهارة",
                chapterUrdu = "کتاب طہارت و پاکیزگی",
                category = HadithCategory.SALAH_WORSHIP,
                narrator = narrators["abu_malik_al_ashari"] ?: narrators["abu_hurayrah"]!!,
                matnArabic = "قَالَ رَسُولُ اللَّهِ ﷺ: «الطُّهُورُ شَطْرُ الإِيمَانِ، وَالْحَمْدُ لِلَّهِ تَمْلأُ الْمِيزَانَ، وَسُبْحَانَ اللَّهِ وَالْحَمْدُ لِلَّهِ تَمْلَآنِ - أَوْ تَمْلأُ - مَا بَيْنَ السَّمَاوَاتِ وَالأَرْضِ، وَالصَّلاَةُ نُورٌ، وَالصَّدَقَةُ بُرْهَانٌ، وَالصَّبْرُ ضِيَاءٌ، وَالْقُرْآنُ حُجَّةٌ لَكَ أَوْ عَلَيْكَ، كُلُّ النَّاسِ يَغْدُو فَبَائِعٌ نَفْسَهُ فَمُعْتِقُهَا أَوْ مُوبِقُهَا».",
                translationEnglish = "The Messenger of Allah ﷺ said: 'Purity is half of faith. Alhamdulillah (All praise is for Allah) fills the Scale. SubhanAllah and Alhamdulillah fill what is between the heavens and the earth. Prayer is light, charity is a proof, patience is illumination, and the Quran is an argument for you or against you. Every morning all people go forth, selling their souls, either freeing them or destroying them.'",
                translationUrdu = "رسول اللہ ﷺ نے فرمایا: 'پاکیزگی اور طہارت نصف ایمان ہے۔ اور الْحَمْدُ لِلَّهِ کا کلمہ نیکیوں کے ترازو کو بھر دیتا ہے۔ اور سُبْحَانَ اللَّهِ وَالْحَمْدُ لِلَّهِ زمین و آسمان کے درمیان کی وسعتوں کو بھر دیتے ہیں۔ نماز نور ہے، صدقہ دلیل و ثبوت ہے، صبر ضیاء (تیز روشنی) ہے، اور قرآن تمہارے حق میں حجت ہے یا تمہارے خلاف۔ ہر صبح تمام انسان نکلتے ہیں اور اپنے نفس کا سودا کرتے ہیں، پس کوئی اسے آزاد کر کے نجات دلا دیتا ہے اور کوئی اسے ہلاکت میں ڈال دیتا ہے۔'",
                translationHindi = "रसूलुल्लाह ﷺ ने फ़रमाया: 'पाकीज़गी आधा ईमान है। अल्हम्दुलिल्लाह तराज़ू को भर देता है। सुब्हानल्लाह और अल्हम्दुलिल्लाह आसमानों और ज़मीन के बीच की जगह को भर देते हैं। नमाज़ नूर है, सदक़ा दलील है, सब्र रौशनी है, और क़ुरआन तुम्हारे हक़ में या तुम्हारे ख़िलाफ़ हुज्जत है। हर इंसान सुबह निकलता है और अपनी जान का सौदा करता है, फिर या तो उसे आज़ाद कर लेता है या हलाक कर देता है।'",
                grade = "Sahih (Authentic)",
                reference = "Sahih Muslim 223, Book 2, Hadith 1",
                explanation = "Encapsulates physical purification, vocal remembrance of God, prayer, charity, patience, and the pivotal weight of the Holy Quran on the Day of Judgment."
            ),

            // --- CHAPTER 4 & 5: PRAYER & MOSQUES ---
            HadithItem(
                id = 204,
                hadithNumber = 482,
                bookName = "Sahih Muslim",
                bookNameArabic = "صحيح مسلم",
                bookNameUrdu = "صحیح مسلم",
                bookType = HadithBookType.SAHIH_MUSLIM,
                chapter = "The Book of Prayer (Kitab as-Salah)",
                chapterArabic = "كتاب الصلاة",
                chapterUrdu = "کتاب نماز",
                category = HadithCategory.DHIKR_DUA,
                narrator = narrators["abu_hurayrah"]!!,
                matnArabic = "قَالَ رَسُولُ اللَّهِ ﷺ: «أَقْرَبُ مَا يَكُونُ الْعَبْدُ مِنْ رَبِّهِ وَهُوَ سَاجِدٌ، فَأَكْثِرُوا الدُّعَاءَ».",
                translationEnglish = "The Messenger of Allah ﷺ said: 'The nearest a servant comes to his Lord is when he is in prostration (Sujud), so increase your supplications therein.'",
                translationUrdu = "رسول اللہ ﷺ نے فرمایا: 'بندہ اپنے رب کے سب سے زیادہ قریب اس وقت ہوتا ہے جب وہ سجدے کی حالت میں ہو، پس سجدے میں کثرت کے ساتھ دعائیں مانگا کرو۔'",
                translationHindi = "रसूलुल्लाह ﷺ ने फ़रमाया: 'बंदा अपने रब के सबसे ज़्यादा क़रीब उस वक़्त होता है जब वह सजदे की हालत में होता है, पस सजदे में कसरत से दुआएँ माँगा करो।'",
                grade = "Sahih (Authentic)",
                reference = "Sahih Muslim 482, Book 4, Hadith 245",
                explanation = "Directs believers to seize the profound intimacy of prostration in Salah to pour out their heartfelt supplications to Allah."
            ),

            HadithItem(
                id = 205,
                hadithNumber = 669,
                bookName = "Sahih Muslim",
                bookNameArabic = "صحيح مسلم",
                bookNameUrdu = "صحیح مسلم",
                bookType = HadithBookType.SAHIH_MUSLIM,
                chapter = "Mosques & Places of Prayer (Al-Masajid)",
                chapterArabic = "كتاب المساجد ومواضع الصلاة",
                chapterUrdu = "کتاب مساجد اور نماز کی جگہیں",
                category = HadithCategory.SALAH_WORSHIP,
                narrator = narrators["abu_hurayrah"]!!,
                matnArabic = "عَنِ النَّبِيِّ ﷺ قَالَ: «مَنْ غَدَا إِلَى الْمَسْجِدِ أَوْ رَاحَ، أَعَدَّ اللَّهُ لَهُ فِي الْجَنَّةِ نُزُلاً كُلَّمَا غَدَا أَوْ رَاحَ».",
                translationEnglish = "The Prophet ﷺ said: 'Whoever goes to the mosque in the morning or evening, Allah prepares for him an honorable hospitality and dwelling in Paradise every time he goes or returns.'",
                translationUrdu = "نبی کریم ﷺ نے فرمایا: 'جو شخص صبح یا شام کے وقت مسجد کی طرف چل کر جاتا ہے، اللہ تعالیٰ جنت میں اس کی ضیافت اور مہمان نوازی کا سامان تیار فرماتا ہے، جتنی بار بھی وہ صبح یا شام مسجد جاتا ہے۔'",
                translationHindi = "नबी करीम ﷺ ने फ़रमाया: 'जो शख़्स सुबह या शाम मस्जिद की तरफ़ जाता है, अल्लाह जन्नत में उसके लिए मेज़बानी का इंतज़ाम फ़रमाता है जितनी बार भी वह सुबह या शाम जाए।' ",
                grade = "Sahih (Authentic - Muttafaq 'Alayh)",
                reference = "Sahih Muslim 669, Book 5, Hadith 285",
                explanation = "Provides immense encouragement for walking to neighborhood mosques for congregational prayer throughout the day and night."
            ),

            // --- CHAPTER 12: ZAKAT ---
            HadithItem(
                id = 206,
                hadithNumber = 2588,
                bookName = "Sahih Muslim",
                bookNameArabic = "صحيح مسلم",
                bookNameUrdu = "صحیح مسلم",
                bookType = HadithBookType.SAHIH_MUSLIM,
                chapter = "The Book of Zakat (Kitab az-Zakat)",
                chapterArabic = "كتاب الزكاة",
                chapterUrdu = "کتاب زکوٰۃ",
                category = HadithCategory.CHARITY_SADAQAH,
                narrator = narrators["abu_hurayrah"]!!,
                matnArabic = "عَنْ رَسُولِ اللَّهِ ﷺ قَالَ: «مَا نَقَصَتْ صَدَقَةٌ مِنْ مَالٍ، وَمَا زَادَ اللَّهُ عَبْدًا بِعَفْوٍ إِلاَّ عِزًّا، وَمَا تَوَاضَعَ أَحَدٌ لِلَّهِ إِلاَّ رَفَعَهُ اللَّهُ».",
                translationEnglish = "The Messenger of Allah ﷺ said: 'Charity does not decrease wealth in any way. And Allah never increases a servant for forgiving others except in honor and dignity. And no one humbles himself for the sake of Allah except that Allah elevates him.'",
                translationUrdu = "رسول اللہ ﷺ نے فرمایا: 'صدقہ و خیرات کرنے سے مال میں ہرگز کوئی کمی واقع نہیں ہوتی، اور معاف کر دینے سے اللہ تعالیٰ بندے کی عزت ہی میں اضافہ فرماتا ہے، اور جو شخص بھی اللہ کی رضا کے لیے عاجزی اور انکساری اختیار کرتا ہے، اللہ تعالیٰ اس کا درجہ بلند فرما دیتا ہے۔'",
                translationHindi = "रसूलुल्लाह ﷺ ने फ़रमाया: 'सदक़ा करने से माल में कभी कमी नहीं आती, और माफ़ कर देने से अल्लाह बंदे की इज़्ज़त ही बढ़ाता है, और जो कोई अल्लाह की ख़ातिर आजिज़ी (विनम्रता) अपनाता है, अल्लाह उसका मर्तबा बुलंद कर देता है।' ",
                grade = "Sahih (Authentic)",
                reference = "Sahih Muslim 2588, Book 45, Hadith 90",
                explanation = "Dispels the fear of poverty in giving charity and celebrates the timeless virtues of forgiveness and humble character."
            ),

            // --- CHAPTER 13: FASTING (KITAB AS-SIYAM) ---
            HadithItem(
                id = 207,
                hadithNumber = 1164,
                bookName = "Sahih Muslim",
                bookNameArabic = "صحيح مسلم",
                bookNameUrdu = "صحیح مسلم",
                bookType = HadithBookType.SAHIH_MUSLIM,
                chapter = "The Book of Fasting (Kitab as-Siyam)",
                chapterArabic = "كتاب الصيام",
                chapterUrdu = "کتاب روزہ",
                category = HadithCategory.FASTING_RAMADAN,
                narrator = narrators["abu_ayyub_al_ansari"] ?: narrators["abu_hurayrah"]!!,
                matnArabic = "قَالَ رَسُولُ اللَّهِ ﷺ: «مَنْ صَامَ رَمَضَانَ ثُمَّ أَتْبَعَهُ سِتًّا مِنْ شَوَّالٍ، كَانَ كَصِيَامِ الدَّهْرِ».",
                translationEnglish = "The Messenger of Allah ﷺ said: 'Whoever fasts the month of Ramadan and then follows it with six voluntary days of fasting in Shawwal, it will be as if he fasted the entire year.'",
                translationUrdu = "رسول اللہ ﷺ نے فرمایا: 'جس نے رمضان کے روزے رکھے اور پھر اس کے بعد شوال کے چھ نفلی روزے رکھے، تو یہ ایسا ثواب پائے گا گویا اس نے پورے سال کے روزے رکھے۔'",
                translationHindi = "रसूलुल्लाह ﷺ ने फ़रमाया: 'जिसने रमज़ान के रोज़े रखे और फिर शव्वाल के छह नफ़्ली रोज़े भी रख लिए, तो यह पूरे साल रोज़ा रखने के बराबर है।' ",
                grade = "Sahih (Authentic)",
                reference = "Sahih Muslim 1164, Book 13, Hadith 204",
                explanation = "Reveals the boundless generosity of Allah wherein 30 days of Ramadan plus 6 days of Shawwal multiplied tenfold by divine grace equals 360 days of continuous fasting reward."
            ),

            // --- CHAPTER 32: PIETY, TIES & MANNERS ---
            HadithItem(
                id = 208,
                hadithNumber = 2564,
                bookName = "Sahih Muslim",
                bookNameArabic = "صحيح مسلم",
                bookNameUrdu = "صحیح مسلم",
                bookType = HadithBookType.SAHIH_MUSLIM,
                chapter = "Piety, Ties & Manners (Al-Birr wal-Silah)",
                chapterArabic = "كتاب البر والصلة والآداب",
                chapterUrdu = "کتاب حسن سلوک، صلہ رحمی اور آداب",
                category = HadithCategory.CHARACTER_MANNERS,
                narrator = narrators["abu_hurayrah"]!!,
                matnArabic = "قَالَ رَسُولُ اللَّهِ ﷺ: «لاَ تَحَاسَدُوا، وَلاَ تَنَاجَشُوا، وَلاَ تَبَاغَضُوا، وَلاَ تَدَابَرُوا، وَلاَ يَبِعْ بَعْضُكُمْ عَلَى بَيْعِ بَعْضٍ، وَكُونُوا عِبَادَ اللَّهِ إِخْوَانًا، الْمُسْلِمُ أَخُو الْمُسْلِمِ، لاَ يَظْلِمُهُ، وَلاَ يَخْذُلُهُ، وَلاَ يَحْقِرُهُ، التَّقْوَى هَاهُنَا - وَيُشِيرُ إِلَى صَدْرِهِ ثَلاَثَ مَرَّاتٍ - بِحَسْبِ امْرِئٍ مِنَ الشَّرِّ أَنْ يَحْقِرَ أَخَاهُ الْمُسْلِمَ، كُلُّ الْمُسْلِمِ عَلَى الْمُسْلِمِ حَرَامٌ: دَمُهُ، وَمَالُهُ، وَعِرْضُهُ».",
                translationEnglish = "The Messenger of Allah ﷺ said: 'Do not envy one another, do not outbid one another deceitfully, do not hate one another, do not turn away from one another, and do not undercut one another in sales. Be servants of Allah and brothers. The Muslim is the brother of a Muslim: he does not oppress him, nor abandon him, nor look down upon him. Taqwa (God-consciousness) is here — and he pointed to his chest three times. It is evil enough for a man to despise his Muslim brother. All of a Muslim is sacred to another Muslim: his blood, his wealth, and his honor.'",
                translationUrdu = "رسول اللہ ﷺ نے فرمایا: 'آپس میں حسد نہ کرو، دھوکے کی بولی نہ لگاؤ، ایک دوسرے سے بغض و کینہ نہ رکھو، ایک دوسرے سے منہ نہ موڑو، اور کوئی شخص دوسرے کے سودے پر سودا نہ کرے۔ اللہ کے بندے اور آپس میں بھائی بھائی بن جاؤ۔ مسلمان مسلمان کا بھائی ہے، وہ نہ اس پر ظلم کرتا ہے، نہ اسے بے یار و مددگار چھوڑتا ہے، اور نہ اسے حقیر جانتا ہے۔ تقویٰ یہاں ہے — اور آپ ﷺ نے اپنے سینہ مبارک کی طرف تین بار اشارہ فرمایا — کسی انسان کے برا ہونے کے لیے یہی کافی ہے کہ وہ اپنے مسلمان بھائی کو حقیر سمجھے۔ ہر مسلمان کا دوسرے مسلمان پر سب کچھ حرام اور مقدس ہے: اس کا خون، اس کا مال، اور اس کی عزت و آبرو۔'",
                translationHindi = "रसूलुल्लाह ﷺ ने फ़रमाया: 'आपस में हसद न करो, धोखेबाज़ी न करो, बुग़्ज़ न रखो, मुँह न मोड़ो... अल्लाह के बंदे और आपस में भाई-भाई बन जाओ। मुसलमान मुसलमान का भाई है, न उस पर ज़ुल्म करता है, न उसे बेसहारा छोड़ता है और न उसे हक़ीर समझता है। तक़वा यहाँ है (सीने की तरफ़ इशारा किया)... हर मुसलमान का ख़ून, माल और इज़्ज़त दूसरे मुसलमान पर हराम है।' ",
                grade = "Sahih (Authentic)",
                reference = "Sahih Muslim 2564, Book 45, Hadith 32",
                explanation = "The grand Islamic charter of human dignity, social solidarity, empathy, and absolute prohibition of malice, racism, and contempt."
            ),

            // --- CHAPTER 35: DHIKR, DUA & REPENTANCE ---
            HadithItem(
                id = 209,
                hadithNumber = 2699,
                bookName = "Sahih Muslim",
                bookNameArabic = "صحيح مسلم",
                bookNameUrdu = "صحیح مسلم",
                bookType = HadithBookType.SAHIH_MUSLIM,
                chapter = "Dhikr, Dua & Repentance (Adh-Dhikr wad-Dua)",
                chapterArabic = "كتاب الذكر والدعاء والتوبة",
                chapterUrdu = "کتاب ذکر، دعا، توبہ و استغفار",
                category = HadithCategory.KNOWLEDGE,
                narrator = narrators["abu_hurayrah"]!!,
                matnArabic = "قَالَ رَسُولُ اللَّهِ ﷺ: «مَنْ نَفَّسَ عَنْ مُؤْمِنٍ كُرْبَةً مِنْ كُرَبِ الدُّنْيَا نَفَّسَ اللَّهُ عَنْهُ كُرْبَةً مِنْ كُرَبِ يَوْمِ الْقِيَامَةِ، وَمَنْ يَسَّرَ عَلَى مُعْسِرٍ يَسَّرَ اللَّهُ عَلَيْهِ فِي الدُّنْيَا وَالآخِرَةِ، وَمَنْ سَتَرَ مُسْلِمًا سَتَرَهُ اللَّهُ فِي الدُّنْيَا وَالآخِرَةِ، وَاللَّهُ فِي عَوْنِ الْعَبْدِ مَا كَانَ الْعَبْدُ فِي عَوْنِ أَخِيهِ، وَمَنْ سَلَكَ طَرِيقًا يَلْتَمِسُ فِيهِ عِلْمًا سَهَّلَ اللَّهُ لَهُ بِهِ طَرِيقًا إِلَى الْجَنَّةِ».",
                translationEnglish = "The Messenger of Allah ﷺ said: 'Whoever relieves a believer of a distress from the distresses of this world, Allah will relieve him of a distress from the distresses of the Day of Resurrection. Whoever eases the hardship of an indebted person, Allah will ease his affairs in this world and the Hereafter. Whoever covers the faults of a Muslim, Allah will cover his faults in this world and the Hereafter. Allah remains in aid of the servant as long as the servant remains in aid of his brother. And whoever traverses a path seeking knowledge, Allah makes easy for him thereby a path to Paradise.'",
                translationUrdu = "رسول اللہ ﷺ نے فرمایا: 'جس نے کسی مومن کی دنیا کی تکلیفوں میں سے کوئی تکلیف دور کی، اللہ تعالیٰ قیامت کے دن کی تکلیفوں میں سے اس کی ایک بڑی تکلیف دور فرمائے گا۔ اور جس نے کسی تنگدست کے لیے آسانی پیدا کی، اللہ تعالیٰ دنیا اور آخرت میں اس کے لیے آسانی فرمائے گا۔ اور جس نے کسی مسلمان کے عیب کی پردہ پوشی کی، اللہ تعالیٰ دنیا اور آخرت میں اس کے عیوب پر پردہ ڈالے گا۔ اور اللہ تعالیٰ اپنے بندے کی مدد میں اس وقت تک رہتا ہے جب تک کہ بندہ اپنے بھائی کی مدد میں لگا رہتا ہے۔ اور جو شخص حصول علم کے راستے پر چلتا ہے، اللہ تعالیٰ اس کے بدلے اس کے لیے جنت کا راستہ آسان فرما دیتا ہے۔'",
                translationHindi = "रसूलुल्लाह ﷺ ने फ़रमाया: 'जिसने किसी मोमिन की दुनिया की तकलीफ़ दूर की, अल्लाह क़यामत के दिन उसकी तकलीफ़ दूर फ़रमाएगा... और जो कोई इल्म की तलाश के रास्ते पर चलता है, अल्लाह उसके लिए जन्नत का रास्ता आसान फ़रमा देता है।' ",
                grade = "Sahih (Authentic)",
                reference = "Sahih Muslim 2699, Book 48, Hadith 38",
                explanation = "Unites social service, mutual aid, forgiving debt, protecting privacy, and seeking Islamic knowledge into a single guarantee of entering Paradise."
            ),

            HadithItem(
                id = 210,
                hadithNumber = 2747,
                bookName = "Sahih Muslim",
                bookNameArabic = "صحيح مسلم",
                bookNameUrdu = "صحیح مسلم",
                bookType = HadithBookType.SAHIH_MUSLIM,
                chapter = "Dhikr, Dua & Repentance (Adh-Dhikr wad-Dua)",
                chapterArabic = "كتاب الذكر والدعاء والتوبة",
                chapterUrdu = "کتاب ذکر، دعا، توبہ و استغفار",
                category = HadithCategory.DHIKR_DUA,
                narrator = narrators["anas"]!!,
                matnArabic = "قَالَ رَسُولُ اللَّهِ ﷺ: «لَلَّهُ أَشَدُّ فَرَحًا بِتَوْبَةِ عَبْدِهِ حِينَ يَتُوبُ إِلَيْهِ، مِنْ أَحَدِكُمْ كَانَ عَلَى رَاحِلَتِهِ بِأَرْضِ فَلاَةٍ، فَانْفَلَتَتْ مِنْهُ وَعَلَيْهَا طَعَامُهُ وَشَرَابُهُ، فَأَيِسَ مِنْهَا، فَأَتَى شَجَرَةً فَاضْطَجَعَ فِي ظِلِّهَا، قَدْ أَيِسَ مِنْ رَاحِلَتِهِ، فَبَيْنَا هُوَ كَذَلِكَ إِذَا هُوَ بِهَا قَائِمَةً عِنْدَهُ، فَأَخَذَ بِخِطَامِهَا، ثُمَّ قَالَ مِنْ شِدَّةِ الْفَرَحِ: اللَّهُمَّ أَنْتَ عَبْدِي وَأَنَا رَبُّكَ، أَخْطَأَ مِنْ شِدَّةِ الْفَرَحِ».",
                translationEnglish = "The Messenger of Allah ﷺ said: 'Verily, Allah is more delighted with the repentance of His servant when he turns back to Him than one of you who was riding his camel in a barren desert, and it strayed away from him bearing his food and water. Having despaired of finding it, he came to a tree and lay down in its shade, hopeless of his mount. While in that state of despair, he suddenly found his camel standing right beside him! He seized its halter and cried out in overwhelming joy: O Allah, You are my servant and I am Your lord! — making a mistake from the sheer intensity of his joy.'",
                translationUrdu = "رسول اللہ ﷺ نے فرمایا: 'اللہ تعالیٰ اپنے بندے کی توبہ پر اس شخص سے بھی کہیں زیادہ خوش ہوتا ہے جو کسی سنسان چٹیل صحرا میں اپنی اونٹنی پر سوار ہو، اور وہ اونٹنی اچانک اس سے گم ہو جائے جس پر اس کا کھانا پینا لدا تھا، وہ اس کی تلاش سے مایوس ہو کر ایک درخت کے سائے میں آ کر لیٹ جائے، وہ اسی مایوسی کی حالت میں ہو کہ یکایک دیکھے کہ اس کی اونٹنی اس کے پاس سر پر کھڑی ہے! وہ فرطِ مسرت سے اس کی نکیل پکڑ کر خوشی کی شدت میں کہہ اٹھے: اے اللہ! تو میرا بندہ ہے اور میں تیرا رب! خوشی کی انتہا کے سبب وہ زبان کی خطا کر بیٹھا۔'",
                translationHindi = "रसूलुल्लाह ﷺ ने फ़रमाया: 'अल्लाह अपने बंदे की तौबा से उस इंसान से भी कहीं ज़्यादा ख़ुश होता है जिसकी ऊँटनी वीराने में खो जाए और फिर अचानक सामने आ जाए, और वह ख़ुशी की शिद्दत में कह बैठे: ऐ अल्लाह तू मेरा बंदा और मैं तेरा रब!' ",
                grade = "Sahih (Authentic)",
                reference = "Sahih Muslim 2747, Book 50, Hadith 7",
                explanation = "Vividly depicts the boundless, loving mercy of Allah when a fallen sinner turns back in sincere repentance and tearful humility."
            )
        )
    }
}
