package com.example.data.hadith

import com.example.data.model.HadithBookType
import com.example.data.model.HadithCategory
import com.example.data.model.HadithChapter
import com.example.data.model.HadithItem

object BukhariHadiths {

    val BUKHARI_CHAPTERS = BukhariChapters.CHAPTERS

    fun getHadiths(): List<HadithItem> {
        val narrators = HadithDataProvider.NARRATORS

        return listOf(
            // --- CHAPTER 1: REVELATION ---
            HadithItem(
                id = 101,
                hadithNumber = 1,
                bookName = "Sahih al-Bukhari",
                bookNameArabic = "صحيح البخاري",
                bookNameUrdu = "صحیح بخاری",
                bookType = HadithBookType.SAHIH_BUKHARI,
                chapter = "Revelation (Bad' al-Wahy)",
                chapterArabic = "كتاب بدء الوحي",
                chapterUrdu = "کتاب وحی کی ابتدا",
                category = HadithCategory.FAITH,
                narrator = narrators["umar"]!!,
                matnArabic = "سَمِعْتُ رَسُولَ اللَّهِ ﷺ يَقُولُ: «إِنَّمَا الأَعْمَالُ بِالنِّيَّاتِ، وَإِنَّمَا لِكُلِّ امْرِئٍ مَا نَوَى، فَمَنْ كَانَتْ هِجْرَتُهُ إِلَى دُنْيَا يُصِيبُهَا، أَوْ إِلَى امْرَأَةٍ يَنْكِحُهَا، فَهِجْرَتُهُ إِلَى مَا هَاجَرَ إِلَيْهِ».",
                translationEnglish = "I heard the Messenger of Allah ﷺ say: 'Actions are judged only by intentions, and every person will get the reward according to what he intended. So whoever emigrated for worldly gain or for a woman to marry, his emigration was for that to which he emigrated.'",
                translationUrdu = "میں نے رسول اللہ ﷺ کو فرماتے ہوئے سنا: 'اعمال کا دارومدار نیتوں پر ہے اور ہر شخص کو وہی ملے گا جس کی اس نے نیت کی۔ پس جس کی ہجرت دنیا حاصل کرنے کے لیے ہو یا کسی عورت سے نکاح کے لیے، تو اس کی ہجرت اسی مقصد کے لیے شمار ہوگی جس کے لیے اس نے ہجرت کی۔'",
                translationHindi = "मैंने अल्लाह के रसूल ﷺ को फ़रमाते सुना: 'अमलों का दारोमदार नीयतों पर है और हर इंसान को वही मिलेगा जिसकी उसने नीयत की। पस जिसकी हिजरत दुनिया कमाने या किसी औरत से निकाह के लिए हो, तो उसकी हिजरत उसी के लिए होगी जिसके लिए उसने की।'",
                grade = "Sahih (Authentic - Muttafaq 'Alayh)",
                reference = "Sahih al-Bukhari 1, Book 1, Hadith 1",
                explanation = "This foundational hadith governs all spiritual deeds in Islam. Imam al-Shafi'i stated that this single hadith constitutes one-third of all religious knowledge."
            ),

            // --- CHAPTER 2: BELIEF (AL-IMAAN) ---
            HadithItem(
                id = 102,
                hadithNumber = 8,
                bookName = "Sahih al-Bukhari",
                bookNameArabic = "صحيح البخاري",
                bookNameUrdu = "صحیح بخاری",
                bookType = HadithBookType.SAHIH_BUKHARI,
                chapter = "Belief (Al-Imaan)",
                chapterArabic = "كتاب الإيمان",
                chapterUrdu = "کتاب ایمان",
                category = HadithCategory.FAITH,
                narrator = narrators["ibn_umar"]!!,
                matnArabic = "قَالَ رَسُولُ اللَّهِ ﷺ: «بُنِيَ الإِسْلاَمُ عَلَى خَمْسٍ: شَهَادَةِ أَنْ لاَ إِلَهَ إِلاَّ اللَّهُ وَأَنَّ مُحَمَّدًا رَسُولُ اللَّهِ، وَإِقَامِ الصَّلاَةِ، وَإِيتَاءِ الزَّكَاةِ، وَالحَجِّ، وَصَوْمِ رَمَضَانَ».",
                translationEnglish = "The Messenger of Allah ﷺ said: 'Islam is built upon five pillars: Testifying that none has the right to be worshipped but Allah and that Muhammad is the Messenger of Allah, establishing the prayer, giving Zakat, performing Hajj, and fasting Ramadan.'",
                translationUrdu = "رسول اللہ ﷺ نے فرمایا: 'اسلام کی بنیاد پانچ ستونوں پر رکھی گئی ہے: اس بات کی گواہی دینا کہ اللہ کے سوا کوئی معبود نہیں اور محمد ﷺ اللہ کے رسول ہیں، نماز قائم کرنا، زکوٰۃ ادا کرنا، حج کرنا، اور رمضان کے روزے رکھنا۔'",
                translationHindi = "रसूलुल्लाह ﷺ ने फ़रमाया: 'इस्लाम की बुनियाद पाँच सुतूनों (स्तंभों) पर है: इस बात की गवाही देना कि अल्लाह के सिवा कोई माबूद नहीं और मुहम्मद ﷺ अल्लाह के रसूल हैं, नमाज़ क़ायم करना, ज़कात अदा करना, हज करना और रमज़ान के रोज़े रखना।'",
                grade = "Sahih (Authentic - Muttafaq 'Alayh)",
                reference = "Sahih al-Bukhari 8, Book 2, Hadith 1",
                explanation = "Outlines the definitive five practical pillars upholding the spiritual structure of a Muslim's entire life."
            ),

            HadithItem(
                id = 103,
                hadithNumber = 13,
                bookName = "Sahih al-Bukhari",
                bookNameArabic = "صحيح البخاري",
                bookNameUrdu = "صحیح بخاری",
                bookType = HadithBookType.SAHIH_BUKHARI,
                chapter = "Belief (Al-Imaan)",
                chapterArabic = "كتاب الإيمان",
                chapterUrdu = "کتاب ایمان",
                category = HadithCategory.FAMILY_SOCIETY,
                narrator = narrators["anas"]!!,
                matnArabic = "عَنِ النَّبِيِّ ﷺ قَالَ: «لاَ يُؤْمِنُ أَحَدُكُمْ حَتَّى يُحِبَّ لِأَخِيهِ مَا يُحِبُّ لِنَفْسِهِ».",
                translationEnglish = "The Prophet ﷺ said: 'None of you truly believes until he loves for his brother what he loves for himself.'",
                translationUrdu = "نبی کریم ﷺ نے فرمایا: 'تم میں سے کوئی شخص اس وقت تک کامل مومن نہیں ہو سکتا جب تک کہ وہ اپنے بھائی کے لیے وہی پسند نہ کرے جو وہ اپنی ذات کے لیے پسند کرتا ہے۔'",
                translationHindi = "नबी करीम ﷺ ने फ़रमाया: 'तुम में से कोई उस वक़्त तक मुकम्मल मोमिन नहीं हो सकता जब तक वह अपने भाई के लिए वही पसंद न करे जो वह अपने लिए पसंद करता है।'",
                grade = "Sahih (Authentic - Muttafaq 'Alayh)",
                reference = "Sahih al-Bukhari 13, Book 2, Hadith 6",
                explanation = "Expresses the pinnacle of Islamic brotherhood, mutual empathy, and eradication of envy from the heart."
            ),

            // --- CHAPTER 3: KNOWLEDGE (AL-ILM) ---
            HadithItem(
                id = 104,
                hadithNumber = 71,
                bookName = "Sahih al-Bukhari",
                bookNameArabic = "صحيح البخاري",
                bookNameUrdu = "صحیح بخاری",
                bookType = HadithBookType.SAHIH_BUKHARI,
                chapter = "Knowledge (Al-Ilm)",
                chapterArabic = "كتاب العلم",
                chapterUrdu = "کتاب علم",
                category = HadithCategory.KNOWLEDGE,
                narrator = narrators["abu_hurayrah"]!!,
                matnArabic = "قَالَ رَسُولُ اللَّهِ ﷺ: «مَنْ يُرِدِ اللَّهُ بِهِ خَيْرًا يُفَقِّهْهُ فِي الدِّينِ، وَإِنَّمَا أَنَا قَاسِمٌ وَاللَّهُ يُعْطِي».",
                translationEnglish = "The Messenger of Allah ﷺ said: 'Whoever Allah wills good for, He grants him deep comprehension and understanding of the Religion. I am only a distributor, and Allah is the Giver.'",
                translationUrdu = "رسول اللہ ﷺ نے فرمایا: 'اللہ جس کے ساتھ خیر اور بھلائی کا ارادہ فرماتا ہے، اسے دین کی گہری سمجھ عطا فرما دیتا ہے۔ اور میں تو صرف تقسیم کرنے والا ہوں، جبکہ دینے والی ذات صرف اللہ کی ہے۔'",
                translationHindi = "रसूलुल्लाह ﷺ ने फ़रमाया: 'अल्लाह जिसके साथ भलाई का इरादा फ़रमाता है, उसे दीन की गहरी समझ अता कर देता है। और मैं तो सिर्फ़ बाँटने वाला हूँ, जबकि देने वाला केवल अल्लाह है।'",
                grade = "Sahih (Authentic - Muttafaq 'Alayh)",
                reference = "Sahih al-Bukhari 71, Book 3, Hadith 13",
                explanation = "Highlights that the greatest divine blessing a servant can receive in this world is deep insight into the Holy Quran and Sunnah."
            ),

            // --- CHAPTER 4: ABLUTION (AL-WUDU) ---
            HadithItem(
                id = 105,
                hadithNumber = 135,
                bookName = "Sahih al-Bukhari",
                bookNameArabic = "صحيح البخاري",
                bookNameUrdu = "صحیح بخاری",
                bookType = HadithBookType.SAHIH_BUKHARI,
                chapter = "Ablution (Al-Wudu)",
                chapterArabic = "كتاب الوضوء",
                chapterUrdu = "کتاب وضو",
                category = HadithCategory.SALAH_WORSHIP,
                narrator = narrators["abu_hurayrah"]!!,
                matnArabic = "قَالَ رَسُولُ اللَّهِ ﷺ: «لاَ تُقْبَلُ صَلاَةُ مَنْ أَحْدَثَ حَتَّى يَتَوَضَّأَ».",
                translationEnglish = "The Messenger of Allah ﷺ said: 'The prayer of a person who does Hadath (ritual impurity) will not be accepted until he performs ablution.'",
                translationUrdu = "رسول اللہ ﷺ نے فرمایا: 'جب تم میں سے کسی کو بے وضو ہونے کی حالت پیش آ جائے، تو اس کی نماز اس وقت تک قبول نہیں کی جاتی جب تک کہ وہ دوبارہ وضو نہ کر لے۔'",
                translationHindi = "रसूलुल्लाह ﷺ ने फ़रमाया: 'जब तुम में से किसी का वुज़ू टूट जाए, तो उसकी नमाज़ उस वक़्त तक क़बूल नहीं होती जब तक वह दोबारा वुज़ू न कर ले।'",
                grade = "Sahih (Authentic - Muttafaq 'Alayh)",
                reference = "Sahih al-Bukhari 135, Book 4, Hadith 2",
                explanation = "Reiterates that ritual cleanliness (Taharah) is an indispensable prerequisite for standing before Allah in prayer."
            ),

            // --- CHAPTER 8 & 10: PRAYERS & ADHAN ---
            HadithItem(
                id = 106,
                hadithNumber = 528,
                bookName = "Sahih al-Bukhari",
                bookNameArabic = "صحيح البخاري",
                bookNameUrdu = "صحیح بخاری",
                bookType = HadithBookType.SAHIH_BUKHARI,
                chapter = "Prayers (As-Salah)",
                chapterArabic = "كتاب الصلاة",
                chapterUrdu = "کتاب نماز",
                category = HadithCategory.SALAH_WORSHIP,
                narrator = narrators["abu_hurayrah"]!!,
                matnArabic = "أَرَأَيْتُمْ لَوْ أَنَّ نَهْرًا بِبَابِ أَحَدِكُمْ يَغْتَسِلُ فِيهِ كُلَّ يَوْمٍ خَمْسًا، مَا تَقُولُونَ يَبْقَى مِنْ دَرَنِهِ؟ قَالُوا: لاَ يَبْقَى مِنْ دَرَنِهِ شَيْءٌ. قَالَ: «فَذَلِكَ مَثَلُ الصَّلَوَاتِ الخَمْسِ، يَمْحُو اللَّهُ بِهَا الخَطَايَا».",
                translationEnglish = "The Prophet ﷺ asked: 'If there was a river at the door of one of you in which he bathed five times every day, would any dirt remain on him?' They said: 'No dirt would remain.' He said: 'That is the parable of the five prayers by which Allah wipes away sins.'",
                translationUrdu = "نبی کریم ﷺ نے فرمایا: 'بھلا بتاؤ اگر تم میں سے کسی کے دروازے پر نہر بہتی ہو جس میں وہ روزانہ پانچ بار نہاتا ہو، تو کیا اس کے جسم پر کوئی میل باقی رہے گا؟' صحابہ نے عرض کیا: 'کچھ بھی میل باقی نہیں رہے گا۔' آپ ﷺ نے فرمایا: 'یہی مثال پانچوں نمازوں کی ہے، اللہ ان کے ذریعے گناہوں کو مٹا دیتا ہے۔'",
                translationHindi = "नबी करीم ﷺ ने पूछा: 'बताओ अगर तुम में से किसी के दरवाज़े पर नहर हो जिसमें वह रोज़ाना पाँच बार नहाता हो, तो क्या कोई मैल बाक़ी रहेगा?' सहाबा ने कहा: 'कोई मैल बाक़ी नहीं रहेगा।' फ़रमाया: 'यही मिसाल पाँचों नमाज़ों की है, अल्लाह इनके ज़रिए गुनाह मिटा देता है।'",
                grade = "Sahih (Authentic - Muttafaq 'Alayh)",
                reference = "Sahih al-Bukhari 528, Book 9, Hadith 6",
                explanation = "Illustrates the spiritual cleansing achieved through the regular observance of the five daily prayers."
            ),

            HadithItem(
                id = 107,
                hadithNumber = 645,
                bookName = "Sahih al-Bukhari",
                bookNameArabic = "صحيح البخاري",
                bookNameUrdu = "صحیح بخاری",
                bookType = HadithBookType.SAHIH_BUKHARI,
                chapter = "Call to Prayer (Al-Adhan)",
                chapterArabic = "كتاب الأذان",
                chapterUrdu = "کتاب اذان",
                category = HadithCategory.SALAH_WORSHIP,
                narrator = narrators["ibn_umar"]!!,
                matnArabic = "قَالَ رَسُولُ اللَّهِ ﷺ: «صَلاَةُ الجَمَاعَةِ تَفْضُلُ صَلاَةَ الفَذِّ بِسَبْعٍ وَعِشْرِينَ دَرَجَةً».",
                translationEnglish = "The Messenger of Allah ﷺ said: 'Prayer in congregation (Jama'ah) is twenty-seven degrees superior to prayer prayed alone.'",
                translationUrdu = "رسول اللہ ﷺ نے فرمایا: 'باجماعت نماز اکیلے پڑھی جانے والی نماز پر ستائیس درجے زیادہ فضیلت رکھتی ہے۔'",
                translationHindi = "रसूलुल्लाह ﷺ ने फ़रमाया: 'बा-जमाअत (सामूहिक) नमाज़ अकेले पढ़ी जाने والی नमाज़ से सत्ताईस गुना ज़्यादा फ़ज़ीलत रखती है।'",
                grade = "Sahih (Authentic - Muttafaq 'Alayh)",
                reference = "Sahih al-Bukhari 645, Book 10, Hadith 42",
                explanation = "Encourages praying in the local community mosque with the congregation to earn 27-fold spiritual rewards."
            ),

            // --- CHAPTER 24: ZAKAT ---
            HadithItem(
                id = 108,
                hadithNumber = 1417,
                bookName = "Sahih al-Bukhari",
                bookNameArabic = "صحيح البخاري",
                bookNameUrdu = "صحیح بخاری",
                bookType = HadithBookType.SAHIH_BUKHARI,
                chapter = "Obligatory Charity (Az-Zakat)",
                chapterArabic = "كتاب الزكاة",
                chapterUrdu = "کتاب زکوٰۃ",
                category = HadithCategory.CHARITY_SADAQAH,
                narrator = narrators["adi_ibn_hatim"] ?: narrators["abu_hurayrah"]!!,
                matnArabic = "قَالَ النَّبِيُّ ﷺ: «اتَّقُوا النَّارَ وَلَوْ بِشِقِّ تَمْرَةٍ، فَمَنْ لَمْ يَجِدْ فَبِكَلِمَةٍ طَيِّبَةٍ».",
                translationEnglish = "The Prophet ﷺ said: 'Guard yourselves against the Fire even with half a date in charity, and if you cannot find even that, then with a good and kind word.'",
                translationUrdu = "نبی کریم ﷺ نے فرمایا: 'جہنم کی آگ سے بچو خواہ کھجور کے ایک ٹکڑے ہی کے صدقے کے ذریعے ہو، اور جس کے پاس یہ بھی نہ ہو تو وہ اچھی اور شیریں بات کہہ کر آگ سے بچے۔'",
                translationHindi = "नबी करीम ﷺ ने फ़रमाया: 'जहन्नम की आग से बचो चाहे खजूर के आधे टुकड़े ही का सदक़ा देकर हो, और जिसे यह भी न मिले तो वह अच्छी बात बोलकर ही बच जाए।'",
                grade = "Sahih (Authentic - Muttafaq 'Alayh)",
                reference = "Sahih al-Bukhari 1417, Book 24, Hadith 21",
                explanation = "Teaches that no charitable act is trivial in the sight of Allah; even a smiling face or sincere comforting phrase shields from retribution."
            ),

            // --- CHAPTER 30: FASTING (AS-SAWM) ---
            HadithItem(
                id = 109,
                hadithNumber = 1901,
                bookName = "Sahih al-Bukhari",
                bookNameArabic = "صحيح البخاري",
                bookNameUrdu = "صحیح بخاری",
                bookType = HadithBookType.SAHIH_BUKHARI,
                chapter = "Fasting (As-Sawm)",
                chapterArabic = "كتاب الصوم",
                chapterUrdu = "کتاب روزہ",
                category = HadithCategory.FASTING_RAMADAN,
                narrator = narrators["abu_hurayrah"]!!,
                matnArabic = "قَالَ رَسُولُ اللَّهِ ﷺ: «مَنْ صَامَ رَمَضَانَ إِيمَانًا وَاحْتِسَابًا، غُفِرَ لَهُ مَا تَقَدَّمَ مِنْ ذَنْبِهِ».",
                translationEnglish = "The Messenger of Allah ﷺ said: 'Whoever fasts Ramadan out of sincere faith and in the hope of divine reward, all his previous sins will be forgiven.'",
                translationUrdu = "رسول اللہ ﷺ نے فرمایا: 'جس نے رمضان کا روزہ ایمان کے تقاضے اور ثواب کی خالص نیت کے ساتھ رکھا، اس کے پچھلے تمام گناہ معاف کر دیے جاتے ہیں۔'",
                translationHindi = "रसूलुल्लाह ﷺ ने फ़रमाया: 'जिसने रमज़ान के रोज़े ईमान और सवाब की ख़ालिस नीयत से रखे, उसके पिछले सारे गुनाह माफ़ कर दिए जाएँगे।'",
                grade = "Sahih (Authentic - Muttafaq 'Alayh)",
                reference = "Sahih al-Bukhari 1901, Book 30, Hadith 11",
                explanation = "Underlines that the transformative forgiveness of Ramadan is tied to steadfast faith and sincere expectation of Allah's pleasure."
            ),

            // --- CHAPTER 78: GOOD MANNERS (AL-ADAB) ---
            HadithItem(
                id = 110,
                hadithNumber = 6018,
                bookName = "Sahih al-Bukhari",
                bookNameArabic = "صحيح البخاري",
                bookNameUrdu = "صحیح بخاری",
                bookType = HadithBookType.SAHIH_BUKHARI,
                chapter = "Good Manners (Al-Adab)",
                chapterArabic = "كتاب الأدب",
                chapterUrdu = "کتاب حسن اخلاق و آداب",
                category = HadithCategory.FAMILY_SOCIETY,
                narrator = narrators["abu_hurayrah"]!!,
                matnArabic = "جَاءَ رَجُلٌ إِلَى رَسُولِ اللَّهِ ﷺ فَقَالَ: يَا رَسُولَ اللَّهِ، مَنْ أَحَقُّ النَّاسِ بِحُسْنِ صَحَابَتِي؟ قَالَ: «أُمُّكَ»، قَالَ: ثُمَّ مَنْ؟ قَالَ: «ثُمَّ أُمُّكَ»، قَالَ: ثُمَّ مَنْ؟ قَالَ: «ثُمَّ أُمُّكَ»، قَالَ: ثُمَّ مَنْ؟ قَالَ: «ثُمَّ أَبُوكَ».",
                translationEnglish = "A man came to the Messenger of Allah ﷺ and said: 'O Messenger of Allah, who among the people is most deserving of my good companionship and service?' He replied: 'Your mother.' The man asked: 'Then who?' He replied: 'Then your mother.' The man asked: 'Then who?' He replied: 'Then your mother.' The man asked: 'Then who?' He replied: 'Then your father.'",
                translationUrdu = "ایک شخص نے رسول اللہ ﷺ کی خدمت میں حاضر ہو کر عرض کیا: 'یا رسول اللہ! لوگوں میں میرے حسن سلوک کا سب سے زیادہ حق دار کون ہے؟' آپ ﷺ نے فرمایا: 'تمہاری ماں۔' اس نے پوچھا: 'پھر کون؟' فرمایا: 'تمہاری ماں۔' اس نے عرض کیا: 'پھر کون؟' فرمایا: 'تمہاری ماں۔' اس نے پوچھا: 'پھر کون؟' آپ ﷺ نے فرمایا: 'پھر تمہارا باپ۔'",
                translationHindi = "एक शख़्स ने रसूलुल्लाह ﷺ से पूछा: 'ऐ अल्लाह के रसूल! लोगों में मेरे अच्छे सुलूक का सबसे ज़्यादा हक़दार कौन है?' फ़रमाया: 'तुम्हारी माँ।' उसने पूछा: 'फिर कौन?' फ़रमाया: 'तुम्हारी माँ।' पूछा: 'फिर कौन?' फ़रमाया: 'तुम्हारी माँ।' फिर पूछा: 'फिर कौन?' फ़रमाया: 'फिर तुम्हारा बाप।'",
                grade = "Sahih (Authentic - Muttafaq 'Alayh)",
                reference = "Sahih al-Bukhari 5971, Book 78, Hadith 2",
                explanation = "Elevates the status of the mother threefold over anyone else, honoring the unmatched sacrifices of pregnancy, nursing, and nurturing."
            ),

            HadithItem(
                id = 111,
                hadithNumber = 6114,
                bookName = "Sahih al-Bukhari",
                bookNameArabic = "صحيح البخاري",
                bookNameUrdu = "صحیح بخاری",
                bookType = HadithBookType.SAHIH_BUKHARI,
                chapter = "Good Manners (Al-Adab)",
                chapterArabic = "كتاب الأدب",
                chapterUrdu = "کتاب حسن اخلاق و آداب",
                category = HadithCategory.CHARACTER_MANNERS,
                narrator = narrators["abu_hurayrah"]!!,
                matnArabic = "قَالَ رَسُولُ اللَّهِ ﷺ: «لَيْسَ الشَّدِيدُ بِالصُّرَعَةِ، إِنَّمَا الشَّدِيدُ الَّذِي يَمْلِكُ نَفْسَهُ عِنْدَ الغَضَبِ».",
                translationEnglish = "The Messenger of Allah ﷺ said: 'The strong man is not the one who wrestles others down; rather, the truly strong man is the one who controls himself in a fit of rage.'",
                translationUrdu = "رسول اللہ ﷺ نے فرمایا: 'طاقتور اور پہلوان وہ نہیں جو دوسروں کو پچھاڑ دے، بلکہ اصل طاقتور اور بہادر وہ ہے جو غصے کے وقت اپنے نفس پر مکمل قابو رکھے۔'",
                translationHindi = "रसूलुल्लाह ﷺ ने फ़रमाया: 'ताक़तवर वह नहीं है जो कुश्ती में लोगों को पछाड़ दे, बल्कि असली ताक़तवर वह है जो ग़ुस्से के वक़्त अपने आप पर क़ाबू रखे।'",
                grade = "Sahih (Authentic - Muttafaq 'Alayh)",
                reference = "Sahih al-Bukhari 6114, Book 78, Hadith 141",
                explanation = "Redefines true strength as self-mastery, patience, and emotional discipline rather than mere brute physical force."
            ),

            // --- CHAPTER 80: INVOCATIONS & SUPPLICATIONS ---
            HadithItem(
                id = 112,
                hadithNumber = 6306,
                bookName = "Sahih al-Bukhari",
                bookNameArabic = "صحيح البخاري",
                bookNameUrdu = "صحیح بخاری",
                bookType = HadithBookType.SAHIH_BUKHARI,
                chapter = "Invocations (Ad-Da'awat)",
                chapterArabic = "كتاب الدعوات",
                chapterUrdu = "کتاب دعائیں و اذکار",
                category = HadithCategory.DHIKR_DUA,
                narrator = narrators["shaddad_ibn_aws"] ?: narrators["abu_hurayrah"]!!,
                matnArabic = "قَالَ رَسُولُ اللَّهِ ﷺ: «سَيِّدُ الاِسْتِغْفَارِ أَنْ تَقُولَ: اللَّهُمَّ أَنْتَ رَبِّي لاَ إِلَهَ إِلاَّ أَنْتَ، خَلَقْتَنِي وَأَنَا عَبْدُكَ، وَأَنَا عَلَى عَهْدِكَ وَوَعْدِكَ مَا اسْتَطَعْتُ، أَعُوذُ بِكَ مِنْ شَرِّ مَا صَنَعْتُ، أَبُوءُ لَكَ بِنِعْمَتِكَ عَلَيَّ، وَأَبُوءُ لَكَ بِذَنْبِي، فَاغْفِرْ لِي فَإِنَّهُ لاَ يَغْفِرُ الذُّنُوبَ إِلاَّ أَنْتَ».",
                translationEnglish = "The Messenger of Allah ﷺ said: 'The master invocation for seeking forgiveness (Sayyid al-Istighfar) is to say: O Allah, You are my Lord, there is no deity worthy of worship except You. You created me and I am Your servant, and I uphold Your covenant and promise as much as I am able. I seek refuge in You from the evil of what I have done. I acknowledge Your grace upon me, and I confess my sin to You, so forgive me, for none can forgive sins except You.'",
                translationUrdu = "رسول اللہ ﷺ نے فرمایا: 'استغفار کا سردار (سید الاستغفار) یہ ہے کہ بندہ کہے: اے اللہ! تو ہی میرا رب ہے، تیرے سوا کوئی معبود نہیں، تو نے ہی مجھے پیدا کیا اور میں تیرا بندہ ہوں، اور میں اپنی استطاعت کے مطابق تیرے عہد اور وعدے پر قائم ہوں۔ میں اپنے کیے کے شر سے تیری پناہ مانگتا ہوں، میں اپنے اوپر تیری تمام نعمتوں کا اعتراف کرتا ہوں اور اپنے گناہوں کا اقرار کرتا ہوں، پس تو مجھے بخش دے، کیونکہ تیرے سوا کوئی گناہوں کو معاف نہیں کر سکتا۔'",
                translationHindi = "रसूलुल्लाह ﷺ ने फ़रमाया: 'सैय्यदुल इस्तिग़फ़ार (तौबा का सरदार) यह दुआ है: ऐ अल्लाह! तू ही मेरा रब है, तेरे सिवा कोई माबूद नहीं, तूने ही मुझे पैदा किया और मैं तेरा बंदा हूँ... پس تو مجھے بخش دے، کیونکہ تیرے سوا کوئی گناہوں کو معاف نہیں کر سکتا۔'",
                grade = "Sahih (Authentic)",
                reference = "Sahih al-Bukhari 6306, Book 80, Hadith 3",
                explanation = "The Prophet ﷺ guaranteed Paradise for whoever recites this with firm conviction during the day or night and dies therein."
            ),

            // --- CHAPTER 97: MONOTHEISM (AT-TAWHEED) ---
            HadithItem(
                id = 113,
                hadithNumber = 6407,
                bookName = "Sahih al-Bukhari",
                bookNameArabic = "صحيح البخاري",
                bookNameUrdu = "صحیح بخاری",
                bookType = HadithBookType.SAHIH_BUKHARI,
                chapter = "Softening the Heart (Ar-Riqaq)",
                chapterArabic = "كتاب الرقاق",
                chapterUrdu = "کتاب دل کو نرم کرنے والی باتیں",
                category = HadithCategory.DHIKR_DUA,
                narrator = narrators["abu_hurayrah"]!!,
                matnArabic = "قَالَ النَّبِيُّ ﷺ: «كَلِمَتَانِ حَبِيبَتَانِ إِلَى الرَّحْمَنِ، خَفِيفَتَانِ عَلَى اللِّسَانِ، ثَقِيلَتَانِ فِي المِيزَانِ: سُبْحَانَ اللَّهِ وَبِحَمْدِهِ، سُبْحَانَ اللَّهِ العَظِيمِ».",
                translationEnglish = "The Prophet ﷺ said: 'Two words are beloved to the Most Merciful (Ar-Rahman), light upon the tongue, and weighty upon the scale of good deeds: SubhanAllahi wa bihamdihi, SubhanAllahil-Azeem (Glory be to Allah and His is the praise; Glory be to Allah the Tremendous).' (The concluding hadith of Sahih al-Bukhari).",
                translationUrdu = "نبی کریم ﷺ نے فرمایا: 'دو کلمے ایسے ہیں جو رحمن کو بے حد پیارے ہیں، زبان پر انتہائی ہلکے پھلکے ہیں، مگر قیامت کے دن ترازو میں نہایت وزنی ہیں: سُبْحَانَ اللَّهِ وَبِحَمْدِهِ، سُبْحَانَ اللَّهِ العَظِيمِ (اللہ پاک ہے اپنی تعریف کے ساتھ، اللہ بڑی عظمت والا ہے پاک ہے)۔' (صحیح بخاری کی آخری حدیث)",
                translationHindi = "नबी करीम ﷺ ने फ़रमाया: 'दो कलिमे ऐसे हैं जो रहमान को बेहद प्यारे हैं, ज़बान पर हल्के हैं और मीज़ान (तराज़ू) में भारी हैं: सुब्हानल्लाहि व बि-हम्दिही, सुब्हानल्लाहिल अज़ीम।' (सहीह बुख़ारी की आख़िरी हदीस)।",
                grade = "Sahih (Authentic - Muttafaq 'Alayh)",
                reference = "Sahih al-Bukhari 7563, Book 97, Hadith 192",
                explanation = "Imam al-Bukhari deliberately placed this profound remembrance of Allah as the crowning conclusion of his entire life's masterpiece."
            )
        )
    }
}
