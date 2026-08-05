package com.example.utils

import com.example.data.local.entities.PaymentMethod
import com.example.data.local.entities.TransactionEntity
import com.example.data.local.entities.TransactionType
import java.util.regex.Pattern

data class ParsedSmsTransaction(
    val title: String,
    val amount: Double,
    val type: TransactionType,
    val merchant: String,
    val dateEpochMs: Long,
    val categoryId: Int = 1, // Default category ID
    val sender: String = ""
)

object BankSmsParser {

    // Whitelisted approved financial senders (banks, digital wallets, local payment gateways)
    private val approvedSenders = listOf(
        "arabbank", "etihad", "jopacc", "cliq", "efawateercom", "reflect", "zaincash",
        "snbalahli", "alrajhibank", "alrajhi", "snb", "riyadbank", "alinma", "boj",
        "cab", "safwabank", "ajib", "jcb", "cbd", "enbd", "fab", "adcb", "stcpay",
        "orangemoney", "uwallet", "dinarak", "bayanpay", "urpay", "awwal", "bank",
        "wallet", "finance", "pay", "lahli", "blominvest", "housingbank", "investbank",
        "meab", "sgbl", "ebl", "arabi", "egbank", "cib", "bm", "nbk", "kfh", "boubyan",
        "burgan", "warba", "cbk", "adib", "dib", "mashreq", "rakbank"
    )

    // Keywords that MUST NOT be present in promo, OTP, or marketing spam
    private val ignoreKeywords = listOf(
        "خصم يصل إلى", "عرض خاص", "اشترك الآن", "كود التحقق", "رمز التأكيد",
        "رمز التفعيل", "رمز السر", "كلمة المرور", "OTP", "verification code",
        "passcode", "promo", "offer", "discount up to", "فرصة", "سحب على", "ربح",
        "مكافأة", "إعلانات", "تخفيضات", "اشترك", "حسم يصل"
    )

    // Strict transaction keywords confirming real financial movement
    private val expenseKeywords = listOf(
        "تم خصم", "خصم", "شراء عبر بطاقة", "شراء", "عملية شراء", "سحب آلي",
        "سحب نقدي", "دفع", "مشتريات", "حوالة صادرة", "تحويل إلى", "Purchase",
        "Debit", "Debited", "Paid", "POS", "Card purchase", "ATM Withdrawal", "Transferred to"
    )

    private val incomeKeywords = listOf(
        "إيداع بقيمة", "إيداع", "تحويل لك", "حوالة واردة", "استلام", "راتب",
        "إضافة", "Deposit", "Received", "Credit", "Credited", "Salary", "Transfer from"
    )

    // Precise Regex patterns for extracting amounts attached to currency or transaction prefixes
    private val amountRegexes = listOf(
        Pattern.compile("""(?:بـ|مبلغ|بقيمة|بقيمه|amount|for|paid|sum of)\s*:?\s*([\d,]+\.?\d*)\s*(?:SAR|JOD|AED|USD|EGP|QAR|KWD|OMR|BHD|EUR|ر\.س|د\.أ|دينار|ريال|جنيه|درهم|د\.ك|د\.إ|\$)?""", Pattern.CASE_INSENSITIVE),
        Pattern.compile("""([\d,]+\.?\d*)\s*(?:SAR|JOD|AED|USD|EGP|QAR|KWD|OMR|BHD|EUR|ر\.س|د\.أ|دينار|ريال|جنيه|درهم|د\.ك|د\.إ|\$)""", Pattern.CASE_INSENSITIVE),
        Pattern.compile("""(?:SAR|JOD|AED|USD|EGP|QAR|KWD|OMR|BHD|EUR|ر\.س|د\.أ|د\.ك|د\.إ|\$)\s*:?\s*([\d,]+\.?\d*)""", Pattern.CASE_INSENSITIVE)
    )

    // Patterns for extracting merchant name or source
    private val merchantRegexes = listOf(
        Pattern.compile("""(?:لدى|عند|في|من|at|merchant|to|store)\s*:?\s*([^\d\.\n,;،]+)""", Pattern.CASE_INSENSITIVE),
        Pattern.compile("""(?:Store|POS|Terminal)\s*:?\s*([^\d\.\n,;،]+)""", Pattern.CASE_INSENSITIVE)
    )

    /**
     * Checks if sender is a whitelisted bank/wallet or if sender name is valid.
     * Rejects personal phone numbers (+96279..., 079..., etc.)
     */
    fun isSenderApproved(sender: String): Boolean {
        if (sender.isBlank()) return true // Allow fallback if sender is unknown
        val cleanSender = sender.trim().lowercase()
        val isPhoneNumber = cleanSender.matches(Regex("""^\+?\d{7,15}$"""))
        if (isPhoneNumber) {
            return false // Reject raw personal numbers
        }
        return approvedSenders.any { cleanSender.contains(it) }
    }

    /**
     * Parses SMS body and returns ParsedSmsTransaction or null if invalid/marketing.
     */
    fun parseMessage(body: String, sender: String = "", timestampMs: Long = System.currentTimeMillis()): ParsedSmsTransaction? {
        if (body.isBlank()) return null

        // 1. Validate Sender
        if (sender.isNotBlank() && !isSenderApproved(sender)) {
            return null
        }

        // 2. Reject Promotional / Marketing / OTP Messages
        if (ignoreKeywords.any { body.contains(it, ignoreCase = true) }) {
            return null
        }

        // 3. Strict Keyword Validation
        val isExpense = expenseKeywords.any { body.contains(it, ignoreCase = true) }
        val isIncome = incomeKeywords.any { body.contains(it, ignoreCase = true) }

        if (!isExpense && !isIncome) return null // Not a valid bank transaction

        val type = if (isIncome && !isExpense) TransactionType.INCOME else TransactionType.EXPENSE

        // 4. Clean text from date patterns and card numbers to prevent false amount matching
        val cleanedBody = body
            .replace(Regex("""\d{4}/\d{2}/\d{2}"""), "")
            .replace(Regex("""\d{2}/\d{2}/\d{4}"""), "")
            .replace(Regex("""\*+\d{4}"""), "")

        // Extract Amount
        var amount: Double? = null
        for (regex in amountRegexes) {
            val matcher = regex.matcher(cleanedBody)
            if (matcher.find()) {
                val rawAmountStr = matcher.group(1)?.replace(",", "")
                val candidate = rawAmountStr?.toDoubleOrNull()
                if (candidate != null && candidate > 0 && candidate < 1000000) {
                    amount = candidate
                    break
                }
            }
        }

        if (amount == null || amount <= 0) return null

        // Extract Merchant
        var merchant = ""
        for (regex in merchantRegexes) {
            val matcher = regex.matcher(cleanedBody)
            if (matcher.find()) {
                val candidate = matcher.group(1)?.trim() ?: ""
                if (candidate.length >= 2 && !candidate.contains("SAR") && !candidate.contains("JOD") && !candidate.contains("USD")) {
                    merchant = candidate.take(30)
                    break
                }
            }
        }

        if (merchant.isBlank()) {
            merchant = if (sender.isNotBlank()) "بنك ($sender)" else "رسالة بنكية"
        }

        val title = if (type == TransactionType.INCOME) "إيداع بنكي: $merchant" else "مصروف: $merchant"
        val categoryId = guessCategoryId(body + " " + merchant)

        return ParsedSmsTransaction(
            title = title,
            amount = amount,
            type = type,
            merchant = merchant,
            dateEpochMs = timestampMs,
            categoryId = categoryId,
            sender = sender
        )
    }

    private fun guessCategoryId(text: String): Int {
        val lower = text.lowercase()
        return when {
            listOf("كارفور", "بندة", "لولو", "سامح", "سوبرماركت", "مخبز", "بقالة", "carrefour", "panda", "supermarket", "grocery").any { lower.contains(it) } -> 2
            listOf("مطعم", "كافيه", "ماكدونالدز", "بيك", "قهوة", "mcdonald", "starbucks", "restaurant", "cafe").any { lower.contains(it) } -> 3
            listOf("محطة", "بنزين", "وقود", "أوبر", "كريم", "تكسي", "gas", "shell", "manaseer", "uber", "careem", "taxi").any { lower.contains(it) } -> 4
            listOf("صيدلية", "مستشفى", "طبيب", "عيادة", "دواء", "pharmacy", "hospital", "clinic", "health").any { lower.contains(it) } -> 5
            listOf("كهرباء", "ماء", "فاتورة", "إنترنت", "زين", "أورانج", "أمنية", "stc", "bill", "electricity", "water").any { lower.contains(it) } -> 6
            else -> 1 // General / Default
        }
    }

    fun toTransactionEntity(parsed: ParsedSmsTransaction): TransactionEntity {
        return TransactionEntity(
            title = parsed.title,
            amount = parsed.amount,
            categoryId = parsed.categoryId,
            dateEpochMs = parsed.dateEpochMs,
            type = parsed.type,
            paymentMethod = PaymentMethod.SMS_BANK,
            notes = "غير مؤكد - تم الالتقاط تلقائياً عبر SMS (${parsed.merchant}) - يرجى المراجعة",
            isSmsAutoImported = true,
            isConfirmed = false
        )
    }
}

