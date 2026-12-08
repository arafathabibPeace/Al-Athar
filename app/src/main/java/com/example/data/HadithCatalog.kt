package com.example.data

import java.util.Calendar

/**
 * Curated collection of strictly authentic (Sahih / Muttafaqun 'Alayh) narrations
 * verified from Sahih al-Bukhari and Sahih Muslim.
 */
object HadithCatalog {

    val topics: List<String> = listOf(
        "All",
        "Qur'an",
        "Sincerity",
        "Knowledge",
        "Character",
        "Remembrance",
        "Faith"
    )

    val hadiths: List<AuthenticHadith> = listOf(
        AuthenticHadith(
            key = "bukhari_5027",
            arabicText = "خَيْرُكُمْ مَنْ تَعَلَّمَ الْقُرْآنَ وَعَلَّمَهُ",
            translation = "The best of you are those who learn the Qur'an and teach it.",
            narrator = "'Uthman ibn 'Affan (may Allah be pleased with him)",
            source = "Sahih al-Bukhari 5027",
            grading = "Sahih",
            topic = "Qur'an",
            benefit = "Includes learning its recitation, meanings according to the Salaf, and acting upon it before teaching others."
        ),
        AuthenticHadith(
            key = "bukhari_1",
            arabicText = "إِنَّمَا الأَعْمَالُ بِالنِّيَّاتِ، وَإِنَّمَا لِكُلِّ امْرِئٍ مَا نَوَى",
            translation = "Actions are judged only by intentions, and every person will have only what they intended.",
            narrator = "'Umar ibn al-Khattab (may Allah be pleased with him)",
            source = "Sahih al-Bukhari 1 · Sahih Muslim 1907",
            grading = "Muttafaqun 'Alayh",
            topic = "Sincerity",
            benefit = "The Salaf would renew their intention before every session of recitation, memorization, and seeking knowledge."
        ),
        AuthenticHadith(
            key = "muslim_2699",
            arabicText = "مَنْ سَلَكَ طَرِيقًا يَلْتَمِسُ فِيهِ عِلْمًا، سَهَّلَ اللَّهُ لَهُ بِهِ طَرِيقًا إِلَى الْجَنَّةِ",
            translation = "Whoever travels a path in search of knowledge, Allah will make easy for him a path to Paradise.",
            narrator = "Abu Hurayrah (may Allah be pleased with him)",
            source = "Sahih Muslim 2699",
            grading = "Sahih",
            topic = "Knowledge",
            benefit = "Beneficial knowledge is that which brings a servant closer to Allah through the Book and authentic Sunnah."
        ),
        AuthenticHadith(
            key = "bukhari_6464",
            arabicText = "أَحَبُّ الأَعْمَالِ إِلَى اللَّهِ تَعَالَى أَدْوَمُهَا وَإِنْ قَلَّ",
            translation = "The most beloved deeds to Allah are those that are most consistent, even if they are small.",
            narrator = "'A'ishah (may Allah be pleased with her)",
            source = "Sahih al-Bukhari 6464 · Sahih Muslim 782",
            grading = "Muttafaqun 'Alayh",
            topic = "Sincerity",
            benefit = "A small daily portion of Qur'an with sincere Tadabbur outweighs sporadic bursts followed by abandonment."
        ),
        AuthenticHadith(
            key = "muslim_804",
            arabicText = "اقْرَءُوا الْقُرْآنَ فَإِنَّهُ يَأْتِي يَوْمَ الْقِيَامَةِ شَفِيعًا لِأَصْحَابِهِ",
            translation = "Recite the Qur'an, for indeed it will come on the Day of Resurrection as an intercessor for its companions.",
            narrator = "Abu Umamah al-Bahili (may Allah be pleased with him)",
            source = "Sahih Muslim 804",
            grading = "Sahih",
            topic = "Qur'an",
            benefit = "The companions of the Qur'an are those who recite it regularly, reflect on its guidance, and live by its rulings."
        ),
        AuthenticHadith(
            key = "muslim_798",
            arabicText = "الْمَاهِرُ بِالْقُرْآنِ مَعَ السَّفَرَةِ الْكِرَامِ الْبَرَرَةِ، وَالَّذِي يَقْرَأُ الْقُرْآنَ وَيَتَتَعْتَعُ فِيهِ وَهُوَ عَلَيْهِ شَاقٌّ لَهُ أَجْرَانِ",
            translation = "The one who is proficient in reciting the Qur'an will be with the noble, obedient scribes (angels); and the one who recites it with hesitation and difficulty will have a double reward.",
            narrator = "'A'ishah (may Allah be pleased with her)",
            source = "Sahih Muslim 798 · Sahih al-Bukhari 4937",
            grading = "Muttafaqun 'Alayh",
            topic = "Qur'an",
            benefit = "Encouragement for both the diligent student mastering Tajwid and the beginner striving through difficulty."
        ),
        AuthenticHadith(
            key = "bukhari_71",
            arabicText = "مَنْ يُرِدِ اللَّهُ بِهِ خَيْرًا يُفَقِّهْهُ فِي الدِّينِ",
            translation = "Whomever Allah intends good for, He grants him sound understanding of the religion.",
            narrator = "Mu'awiyah ibn Abi Sufyan (may Allah be pleased with him)",
            source = "Sahih al-Bukhari 71 · Sahih Muslim 1037",
            grading = "Muttafaqun 'Alayh",
            topic = "Knowledge",
            benefit = "True fiqh of the religion pairs accurate textual understanding with reverence (khashyah) and obedience."
        ),
        AuthenticHadith(
            key = "muslim_55",
            arabicText = "الدِّينُ النَّصِيحَةُ. قُلْنَا: لِمَنْ؟ قَالَ: لِلَّهِ وَلِكِتَابِهِ وَلِرَسُولِهِ وَلِأَئِمَّةِ الْمُسْلِمِينَ وَعَامَّتِهِمْ",
            translation = "The religion is sincerity (nasihah). We asked: To whom? He said: To Allah, to His Book, to His Messenger, to the leaders of the Muslims, and to their common folk.",
            narrator = "Tamim ad-Dari (may Allah be pleased with him)",
            source = "Sahih Muslim 55",
            grading = "Sahih",
            topic = "Sincerity",
            benefit = "Sincerity to Allah's Book means believing in it, honoring it, reciting it rightly, contemplating it, and applying it."
        ),
        AuthenticHadith(
            key = "bukhari_6407",
            arabicText = "مَثَلُ الَّذِي يَذْكُرُ رَبَّهُ وَالَّذِي لاَ يَذْكُرُ رَبَّهُ مَثَلُ الْحَيِّ وَالْمَيِّتِ",
            translation = "The likeness of the one who remembers his Lord and the one who does not remember his Lord is like that of the living and the dead.",
            narrator = "Abu Musa al-Ash'ari (may Allah be pleased with him)",
            source = "Sahih al-Bukhari 6407",
            grading = "Sahih",
            topic = "Remembrance",
            benefit = "The greatest form of dhikr is the recitation of the Noble Qur'an, followed by authentic Prophetic remembrances."
        ),
        AuthenticHadith(
            key = "muslim_2564",
            arabicText = "إِنَّ اللَّهَ لاَ يَنْظُرُ إِلَى صُوَرِكُمْ وَأَمْوَالِكُمْ، وَلَكِنْ يَنْظُرُ إِلَى قُلُوبِكُمْ وَأَعْمَالِكُمْ",
            translation = "Indeed, Allah does not look at your appearances or your wealth, rather He looks at your hearts and your deeds.",
            narrator = "Abu Hurayrah (may Allah be pleased with him)",
            source = "Sahih Muslim 2564",
            grading = "Sahih",
            topic = "Sincerity",
            benefit = "Guards the student of knowledge against showing off (riya') and centers reform on the soundness of the heart."
        ),
        AuthenticHadith(
            key = "bukhari_6018",
            arabicText = "مَنْ كَانَ يُؤْمِنُ بِاللَّهِ وَالْيَوْمِ الآخِرِ فَلْيَقُلْ خَيْرًا أَوْ لِيَصْمُتْ",
            translation = "Whoever believes in Allah and the Last Day, let him speak good or remain silent.",
            narrator = "Abu Hurayrah (may Allah be pleased with him)",
            source = "Sahih al-Bukhari 6018 · Sahih Muslim 47",
            grading = "Muttafaqun 'Alayh",
            topic = "Character",
            benefit = "Preserving the tongue is a hallmark of true Iman and protects the heart's clarity for reflection."
        ),
        AuthenticHadith(
            key = "muslim_2999",
            arabicText = "عَجَبًا لِأَمْرِ الْمُؤْمِنِ، إِنَّ أَمْرَهُ كُلَّهُ خَيْرٌ، وَلَيْسَ ذَاكَ لِأَحَدٍ إِلَّا لِلْمُؤْمِنِ؛ إِنْ أَصَابَتْهُ سَرَّاءُ شَكَرَ فَكَانَ خَيْرًا لَهُ، وَإِنْ أَصَابَتْهُ ضَرَّاءُ صَبَرَ فَكَانَ خَيْرًا لَهُ",
            translation = "How wondrous is the affair of the believer! All of his affairs are good, and that is for none except the believer: if ease befalls him, he is grateful and that is good for him; if hardship befalls him, he is patient and that is good for him.",
            narrator = "Suhayb ar-Rumi (may Allah be pleased with him)",
            source = "Sahih Muslim 2999",
            grading = "Sahih",
            topic = "Faith",
            benefit = "Faith rests upon two noble pillars: gratitude (shukr) in prosperity and patience (sabr) in trial."
        ),
        AuthenticHadith(
            key = "bukhari_6116",
            arabicText = "لاَ تَغْضَبْ",
            translation = "A man said to the Prophet ﷺ: 'Advise me.' He said: 'Do not get angry.' The man repeated his request several times, and he said: 'Do not get angry.'",
            narrator = "Abu Hurayrah (may Allah be pleased with him)",
            source = "Sahih al-Bukhari 6116",
            grading = "Sahih",
            topic = "Character",
            benefit = "Restraining anger preserves dignity, justice, and brotherhood—seeking refuge in Allah cools the heart."
        ),
        AuthenticHadith(
            key = "bukhari_13",
            arabicText = "لاَ يُؤْمِنُ أَحَدُكُمْ حَتَّى يُحِبَّ لأَخِيهِ مَا يُحِبُّ لِنَفْسِهِ",
            translation = "None of you truly believes until he loves for his brother what he loves for himself.",
            narrator = "Anas ibn Malik (may Allah be pleased with him)",
            source = "Sahih al-Bukhari 13 · Sahih Muslim 45",
            grading = "Muttafaqun 'Alayh",
            topic = "Faith",
            benefit = "Purifies the heart from envy and inspires sharing beneficial knowledge and sincere du'a."
        ),
        AuthenticHadith(
            key = "muslim_223",
            arabicText = "الطُّهُورُ شَطْرُ الْإِيمَانِ، وَالْحَمْدُ لِلَّهِ تَمْلَأُ الْمِيزَانَ، وَسُبْحَانَ اللَّهِ وَالْحَمْدُ لِلَّهِ تَمْلَآَنِ مَا بَيْنَ السَّمَاوَاتِ وَالْأَرْضِ، وَالْقُرْآنُ حُجَّةٌ لَكَ أَوْ عَلَيْكَ",
            translation = "Purity is half of faith. Al-hamdulillah fills the scales. SubhanAllah and Al-hamdulillah fill what is between the heavens and the earth... and the Qur'an is a proof for you or against you.",
            narrator = "Abu Malik al-Ash'ari (may Allah be pleased with him)",
            source = "Sahih Muslim 223",
            grading = "Sahih",
            topic = "Remembrance",
            benefit = "A sobering reminder to act upon what we read so the Qur'an stands as a proof in our favor."
        ),
        AuthenticHadith(
            key = "bukhari_52",
            arabicText = "أَلاَ وَإِنَّ فِي الْجَسَدِ مُضْغَةً إِذَا صَلَحَتْ صَلَحَ الْجَسَدُ كُلُّهُ، وَإِذَا فَسَدَتْ فَسَدَ الْجَسَدُ كُلُّهُ، أَلاَ وَهِيَ الْقَلْبُ",
            translation = "Truly, in the body there is a morsel of flesh; if it is sound, the entire body is sound, and if it is corrupt, the entire body is corrupt. Truly, it is the heart.",
            narrator = "An-Nu'man ibn Bashir (may Allah be pleased with him)",
            source = "Sahih al-Bukhari 52 · Sahih Muslim 1599",
            grading = "Muttafaqun 'Alayh",
            topic = "Faith",
            benefit = "Daily Tadabbur of Allah's speech is the foremost medicine for softening and rectifying the heart."
        ),
        AuthenticHadith(
            key = "bukhari_6406",
            arabicText = "كَلِمَتَانِ خَفِيفَتَانِ عَلَى اللِّسَانِ، ثَقِيلَتَانِ فِي الْمِيزَانِ، حَبِيبَتَانِ إِلَى الرَّحْمَنِ: سُبْحَانَ اللَّهِ الْعَظِيمِ، سُبْحَانَ اللَّهِ وَبِحَمْدِهِ",
            translation = "Two phrases are light on the tongue, heavy on the Scale, and beloved to the Most Merciful: SubhanAllahi wa bihamdihi, SubhanAllahil-'Azim.",
            narrator = "Abu Hurayrah (may Allah be pleased with him)",
            source = "Sahih al-Bukhari 6406 · Sahih Muslim 2694",
            grading = "Muttafaqun 'Alayh",
            topic = "Remembrance",
            benefit = "Establishes the immense mercy of Allah and the weight of effortless, authentic remembrance."
        ),
        AuthenticHadith(
            key = "bukhari_6416",
            arabicText = "كُنْ فِي الدُّنْيَا كَأَنَّكَ غَرِيبٌ أَوْ عَابِرُ سَبِيلٍ",
            translation = "Be in this world as though you were a stranger or a traveler passing along a path.",
            narrator = "'Abdullah ibn 'Umar (may Allah be pleased with him)",
            source = "Sahih al-Bukhari 6416",
            grading = "Sahih",
            topic = "Faith",
            benefit = "Ibn 'Umar would follow this by saying: 'When evening comes, do not expect morning; when morning comes, do not expect evening.'"
        ),
        AuthenticHadith(
            key = "muslim_2588",
            arabicText = "مَا نَقَصَتْ صَدَقَةٌ مِنْ مَالٍ، وَمَا زَادَ اللَّهُ عَبْدًا بِعَفْوٍ إِلَّا عِزًّا، وَمَا تَوَاضَعَ أَحَدٌ لِلَّهِ إِلَّا رَفَعَهُ اللَّهُ",
            translation = "Charity does not decrease wealth; Allah only increases a servant in honor when he pardons; and no one humbles himself for Allah except that Allah elevates him.",
            narrator = "Abu Hurayrah (may Allah be pleased with him)",
            source = "Sahih Muslim 2588",
            grading = "Sahih",
            topic = "Character",
            benefit = "Three timeless realities guaranteed by revelation: generosity, pardoning others, and humility before Allah."
        ),
        AuthenticHadith(
            key = "muslim_2699b",
            arabicText = "وَمَا اجْتَمَعَ قَوْمٌ فِي بَيْتٍ مِنْ بُيُوتِ اللَّهِ يَتْلُونَ كِتَابَ اللَّهِ وَيَتَدَارَسُونَهُ بَيْنَهُمْ، إِلَّا نَزَلَتْ عَلَيْهِمُ السَّكِينَةُ، وَغَشِيَتْهُمُ الرَّحْمَةُ، وَحَفَّتْهُمُ الْمَلَائِكَةُ، وَذَكَرَهُمُ اللَّهُ فِيمَنْ عِنْدَهُ",
            translation = "No people gather in a house among the houses of Allah reciting the Book of Allah and studying it together except that tranquility descends upon them, mercy covers them, the angels surround them, and Allah mentions them to those in His presence.",
            narrator = "Abu Hurayrah (may Allah be pleased with him)",
            source = "Sahih Muslim 2699",
            grading = "Sahih",
            topic = "Qur'an",
            benefit = "Four incomparable honors bestowed upon gatherings devoted to reciting and studying the Qur'an."
        )
    )

    fun hadithForToday(): AuthenticHadith {
        val dayOfYear = Calendar.getInstance().get(Calendar.DAY_OF_YEAR)
        return hadiths[dayOfYear % hadiths.size]
    }

    fun getByKey(key: String): AuthenticHadith? =
        hadiths.firstOrNull { it.key == key }
}
