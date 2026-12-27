package com.example.data

enum class TransactionType(val labelBn: String, val shortLabelBn: String) {
    GIVEN("হাওলাত দেওয়া", "দেওয়া"),
    RETURNED("ফেরত পাওয়া", "ফেরত"),
    BORROWED("নেওয়া", "নেওয়া");

    companion object {
        fun fromStored(value: String): TransactionType =
            entries.firstOrNull { it.name == value } ?: GIVEN
    }
}

enum class PaymentMethod(val labelBn: String) {
    CASH("ক্যাশ"),
    BKASH("বিকাশ"),
    NAGAD("নগদ"),
    ROCKET("রকেট"),
    BANK("ব্যাংক");

    companion object {
        fun fromStored(value: String): PaymentMethod =
            entries.firstOrNull { it.name == value } ?: CASH
    }
}

enum class BalanceStatus(val labelBn: String) {
    OVERDUE("মেয়াদোত্তীর্ণ"),
    RECEIVABLE("পাবে"),
    SETTLED("পরিশোধিত"),
    PAYABLE("দিতে হবে")
}

enum class PeopleFilter(val labelBn: String) {
    ALL("সব"),
    DUE("বাকি আছে"),
    OVERDUE("মেয়াদোত্তীর্ণ"),
    SETTLED("পরিশোধিত"),
    PAYABLE("দিতে হবে")
}

enum class HistoryFilter(val labelBn: String) {
    ALL("সব"),
    GIVEN("হাওলাত দেওয়া"),
    RETURNED("ফেরত পাওয়া"),
    BORROWED("নেওয়া")
}

data class PersonSummary(
    val id: Long,
    val name: String,
    val phone: String,
    val note: String,
    val totalGiven: Double,
    val totalReturned: Double,
    val totalBorrowed: Double,
    val balance: Double,
    val transactionCount: Int,
    val lastTransactionMillis: Long,
    val nearestDueDateMillis: Long?,
    val isOverdue: Boolean,
    val overdueDays: Int,
    val status: BalanceStatus
)

data class TransactionItem(
    val id: Long,
    val personId: Long,
    val personName: String,
    val personPhone: String,
    val type: TransactionType,
    val amount: Double,
    val dateMillis: Long,
    val method: PaymentMethod,
    val note: String,
    val dueDateMillis: Long?,
    val createdAt: Long
)

data class DashboardTotals(
    val totalGiven: Double = 0.0,
    val totalReturned: Double = 0.0,
    val totalBorrowed: Double = 0.0,
    val totalReceivable: Double = 0.0,
    val totalPayable: Double = 0.0,
    val activePeopleCount: Int = 0,
    val settledPeopleCount: Int = 0,
    val overdueCount: Int = 0,
    val transactionCount: Int = 0
)
