package com.example.utils

object FoodEmojiUtils {
    /**
     * قاموس الأغذية والمنتجات والكلمات المفتاحية ومقابلها الإيموجي
     */
    val foodEmojiMap: Map<String, String> = mapOf(
        "حليب" to "🥛",
        "لبن" to "🥛",
        "خبز" to "🍞",
        "صمولي" to "🥖",
        "لحم" to "🥩",
        "لحمة" to "🥩",
        "دجاج" to "🍗",
        "ارز" to "🍚",
        "أرز" to "🍚",
        "تفاح" to "🍎",
        "تفاحة" to "🍎",
        "قهوة" to "☕",
        "شاي" to "🍵",
        "ماء" to "💧",
        "مياه" to "💧",
        "بيض" to "🥚",
        "زيت" to "🧴",
        "جبن" to "🧀",
        "جبنة" to "🧀",
        "خضار" to "🥗",
        "خضروات" to "🥗",
        "فاكهة" to "🍎",
        "فواكه" to "🍎",
        "سمك" to "🐟",
        "موز" to "🍌",
        "برتقال" to "🍊",
        "بطاطس" to "🥔",
        "بطاطا" to "🥔",
        "طماطم" to "🍅",
        "بصل" to "🧅",
        "ثوم" to "🧄",
        "سكر" to "🍬",
        "ملح" to "🧂",
        "شوكولاتة" to "🍫",
        "شوكولاته" to "🍫",
        "بسكويت" to "🍪",
        "بيتزا" to "🍕",
        "برجر" to "🍔",
        "همبرجر" to "🍔",
        "شاورما" to "🌯",
        "عسل" to "🍯",
        "تمر" to "🌴",
        "مكسرات" to "🥜",
        "بنزين" to "⛽",
        "دواء" to "💊",
        "علاج" to "💊",
        "عصير" to "🧃"
    )

    /**
     * البحث الفوري السريع داخل القاموس وإضافة الإيموجي الخاص بالكلمة تلقائياً في بداية النص
     */
    fun attachEmojiIfMatched(text: String): String {
        if (text.isBlank()) return text

        // إذا كان هناك إيموجي مطابق موجود بالفعل في النص، لا نكرره
        val existingEmojis = foodEmojiMap.values.toSet()
        if (existingEmojis.any { text.contains(it) }) {
            return text
        }

        // تقسيم النص إلى كلمات للبحث الفوري والدقيق
        val words = text.trim().split(Regex("\\s+"))
        for (word in words) {
            val cleanWord = normalizeArabic(word)

            val matchedEmoji = foodEmojiMap[word]
                ?: foodEmojiMap[cleanWord]
                ?: foodEmojiMap.entries.firstOrNull { (k, _) ->
                    normalizeArabic(k) == cleanWord
                }?.value

            if (matchedEmoji != null) {
                return "$matchedEmoji $text"
            }
        }

        return text
    }

    private fun normalizeArabic(text: String): String {
        return text.lowercase()
            .replace("أ", "ا")
            .replace("إ", "ا")
            .replace("آ", "ا")
            .replace("ة", "ه")
            .replace("ى", "ي")
    }
}
