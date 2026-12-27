package com.example.ui

import android.app.Application
import android.content.Context
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.BalanceStatus
import com.example.data.DashboardTotals
import com.example.data.HaolatDatabase
import com.example.data.HistoryFilter
import com.example.data.LedgerRepository
import com.example.data.PaymentMethod
import com.example.data.PeopleFilter
import com.example.data.PersonEntity
import com.example.data.PersonSummary
import com.example.data.TransactionEntity
import com.example.data.TransactionItem
import com.example.data.TransactionType
import com.example.util.BengaliFormatter
import com.example.util.ExportManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

enum class AppTab(val labelBn: String) {
    DASHBOARD("ড্যাশবোর্ড"),
    PEOPLE("ব্যক্তি"),
    HISTORY("হিস্ট্রি"),
    REPORTS("রিপোর্ট")
}

data class EntryFormRequest(
    val editingTransaction: TransactionItem? = null,
    val initialType: TransactionType = TransactionType.GIVEN,
    val prefillName: String = "",
    val prefillPhone: String = "",
    val prefillRemainingDue: Double? = null
)

data class LedgerUiState(
    val isLoading: Boolean = true,
    val currentTab: AppTab = AppTab.DASHBOARD,
    val selectedPersonId: Long? = null,
    val totals: DashboardTotals = DashboardTotals(),
    val allPeople: List<PersonSummary> = emptyList(),
    val filteredPeople: List<PersonSummary> = emptyList(),
    val overduePeople: List<PersonSummary> = emptyList(),
    val allTransactions: List<TransactionItem> = emptyList(),
    val filteredTransactions: List<TransactionItem> = emptyList(),
    val recentTransactions: List<TransactionItem> = emptyList(),
    val peopleSearchQuery: String = "",
    val peopleFilter: PeopleFilter = PeopleFilter.ALL,
    val historySearchQuery: String = "",
    val historyFilter: HistoryFilter = HistoryFilter.ALL,
    val entryFormRequest: EntryFormRequest? = null,
    val pendingRestoreRaw: String? = null
) {
    val selectedPerson: PersonSummary?
        get() = selectedPersonId?.let { id -> allPeople.firstOrNull { it.id == id } }

    val selectedPersonTransactions: List<TransactionItem>
        get() = selectedPersonId?.let { id -> allTransactions.filter { it.personId == id } } ?: emptyList()
}

private data class FilterState(
    val currentTab: AppTab = AppTab.DASHBOARD,
    val selectedPersonId: Long? = null,
    val peopleSearchQuery: String = "",
    val peopleFilter: PeopleFilter = PeopleFilter.ALL,
    val historySearchQuery: String = "",
    val historyFilter: HistoryFilter = HistoryFilter.ALL,
    val entryFormRequest: EntryFormRequest? = null,
    val pendingRestoreRaw: String? = null
)

class LedgerViewModel @JvmOverloads constructor(
    application: Application,
    private val repository: LedgerRepository = LedgerRepository(HaolatDatabase.getInstance(application))
) : AndroidViewModel(application) {

    private val filterState = MutableStateFlow(FilterState())
    private val _messages = MutableSharedFlow<String>(extraBufferCapacity = 4)
    val messages: SharedFlow<String> = _messages.asSharedFlow()

    val uiState: StateFlow<LedgerUiState> = combine(
        repository.peopleFlow,
        repository.transactionsFlow,
        filterState
    ) { peopleEntities, txEntities, filters ->
        computeUiState(peopleEntities, txEntities, filters)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = LedgerUiState(isLoading = true)
    )

    private fun computeUiState(
        peopleEntities: List<PersonEntity>,
        txEntities: List<TransactionEntity>,
        filters: FilterState
    ): LedgerUiState {
        val peopleById = peopleEntities.associateBy { it.id }
        val txByPerson = txEntities.groupBy { it.personId }
        val todayStart = BengaliFormatter.startOfDayMillis()

        val summaries = peopleEntities.map { person ->
            val pTxs = txByPerson[person.id].orEmpty()
            var given = 0.0
            var returned = 0.0
            var borrowed = 0.0
            var lastDate = person.createdAt
            var nearestDue: Long? = null

            for (tx in pTxs) {
                val txType = TransactionType.fromStored(tx.type)
                when (txType) {
                    TransactionType.GIVEN -> {
                        given += tx.amount
                        val d = tx.dueDateMillis
                        if (d != null && (nearestDue == null || d < nearestDue)) {
                            nearestDue = d
                        }
                    }
                    TransactionType.RETURNED -> returned += tx.amount
                    TransactionType.BORROWED -> borrowed += tx.amount
                }
                if (tx.dateMillis > lastDate) {
                    lastDate = tx.dateMillis
                }
            }

            // Matches user blueprint formula:
            // বাকি = (মোট দেওয়া) − (ফেরত পাওয়া) [and subtracting any borrowed amount if logged]
            val balance = given - returned - borrowed
            val effectiveDue = if (balance > 0.004) nearestDue else null
            val overdueDays = if (effectiveDue != null) {
                BengaliFormatter.daysBetweenStartOfDays(effectiveDue, todayStart).coerceAtLeast(0)
            } else {
                0
            }
            val isOverdue = balance > 0.004 && effectiveDue != null && effectiveDue < todayStart

            val status = when {
                isOverdue -> BalanceStatus.OVERDUE
                balance > 0.004 -> BalanceStatus.RECEIVABLE
                balance < -0.004 -> BalanceStatus.PAYABLE
                else -> BalanceStatus.SETTLED
            }

            PersonSummary(
                id = person.id,
                name = person.name,
                phone = person.phone,
                note = person.note,
                totalGiven = given,
                totalReturned = returned,
                totalBorrowed = borrowed,
                balance = balance,
                transactionCount = pTxs.size,
                lastTransactionMillis = lastDate,
                nearestDueDateMillis = effectiveDue,
                isOverdue = isOverdue,
                overdueDays = overdueDays,
                status = status
            )
        }.sortedWith(
            compareByDescending<PersonSummary> { it.isOverdue }
                .thenByDescending { it.balance > 0.004 }
                .thenByDescending { it.balance }
                .thenByDescending { it.lastTransactionMillis }
        )

        val transactionItems = txEntities.mapNotNull { tx ->
            val person = peopleById[tx.personId] ?: return@mapNotNull null
            TransactionItem(
                id = tx.id,
                personId = tx.personId,
                personName = person.name,
                personPhone = person.phone,
                type = TransactionType.fromStored(tx.type),
                amount = tx.amount,
                dateMillis = tx.dateMillis,
                method = PaymentMethod.fromStored(tx.method),
                note = tx.note,
                dueDateMillis = tx.dueDateMillis,
                createdAt = tx.createdAt
            )
        }

        val totalGiven = summaries.sumOf { it.totalGiven }
        val totalReturned = summaries.sumOf { it.totalReturned }
        val totalBorrowed = summaries.sumOf { it.totalBorrowed }
        val totalReceivable = summaries.filter { it.balance > 0.004 }.sumOf { it.balance }
        val totalPayable = summaries.filter { it.balance < -0.004 }.sumOf { -it.balance }
        val activePeopleCount = summaries.count { it.balance > 0.004 }
        val settledPeopleCount = summaries.count { it.status == BalanceStatus.SETTLED }
        val overduePeople = summaries.filter { it.isOverdue }

        val pQuery = filters.peopleSearchQuery.trim()
        val filteredPeople = summaries.filter { person ->
            val matchesFilter = when (filters.peopleFilter) {
                PeopleFilter.ALL -> true
                PeopleFilter.DUE -> person.balance > 0.004
                PeopleFilter.OVERDUE -> person.isOverdue
                PeopleFilter.SETTLED -> person.status == BalanceStatus.SETTLED
                PeopleFilter.PAYABLE -> person.status == BalanceStatus.PAYABLE
            }
            val matchesQuery = pQuery.isEmpty() ||
                person.name.contains(pQuery, ignoreCase = true) ||
                BengaliFormatter.toEnglishDigits(person.phone).contains(BengaliFormatter.toEnglishDigits(pQuery), ignoreCase = true) ||
                person.phone.contains(pQuery, ignoreCase = true)
            matchesFilter && matchesQuery
        }

        val hQuery = filters.historySearchQuery.trim()
        val filteredTransactions = transactionItems.filter { tx ->
            val matchesFilter = when (filters.historyFilter) {
                HistoryFilter.ALL -> true
                HistoryFilter.GIVEN -> tx.type == TransactionType.GIVEN
                HistoryFilter.RETURNED -> tx.type == TransactionType.RETURNED
                HistoryFilter.BORROWED -> tx.type == TransactionType.BORROWED
            }
            val matchesQuery = hQuery.isEmpty() ||
                tx.personName.contains(hQuery, ignoreCase = true) ||
                tx.note.contains(hQuery, ignoreCase = true) ||
                tx.method.labelBn.contains(hQuery, ignoreCase = true)
            matchesFilter && matchesQuery
        }

        val validSelectedId = filters.selectedPersonId?.takeIf { id -> summaries.any { it.id == id } }

        return LedgerUiState(
            isLoading = false,
            currentTab = filters.currentTab,
            selectedPersonId = validSelectedId,
            totals = DashboardTotals(
                totalGiven = totalGiven,
                totalReturned = totalReturned,
                totalBorrowed = totalBorrowed,
                totalReceivable = totalReceivable,
                totalPayable = totalPayable,
                activePeopleCount = activePeopleCount,
                settledPeopleCount = settledPeopleCount,
                overdueCount = overduePeople.size,
                transactionCount = transactionItems.size
            ),
            allPeople = summaries,
            filteredPeople = filteredPeople,
            overduePeople = overduePeople,
            allTransactions = transactionItems,
            filteredTransactions = filteredTransactions,
            recentTransactions = transactionItems.take(5),
            peopleSearchQuery = filters.peopleSearchQuery,
            peopleFilter = filters.peopleFilter,
            historySearchQuery = filters.historySearchQuery,
            historyFilter = filters.historyFilter,
            entryFormRequest = filters.entryFormRequest,
            pendingRestoreRaw = filters.pendingRestoreRaw
        )
    }

    fun selectTab(tab: AppTab) {
        filterState.value = filterState.value.copy(currentTab = tab, selectedPersonId = null)
    }

    fun openPersonDetail(personId: Long) {
        filterState.value = filterState.value.copy(selectedPersonId = personId)
    }

    fun closePersonDetail() {
        filterState.value = filterState.value.copy(selectedPersonId = null)
    }

    fun updatePeopleSearch(query: String) {
        filterState.value = filterState.value.copy(peopleSearchQuery = query)
    }

    fun updatePeopleFilter(filter: PeopleFilter) {
        filterState.value = filterState.value.copy(peopleFilter = filter)
    }

    fun updateHistorySearch(query: String) {
        filterState.value = filterState.value.copy(historySearchQuery = query)
    }

    fun updateHistoryFilter(filter: HistoryFilter) {
        filterState.value = filterState.value.copy(historyFilter = filter)
    }

    fun openAddEntry(
        type: TransactionType = TransactionType.GIVEN,
        person: PersonSummary? = null
    ) {
        filterState.value = filterState.value.copy(
            entryFormRequest = EntryFormRequest(
                editingTransaction = null,
                initialType = type,
                prefillName = person?.name.orEmpty(),
                prefillPhone = person?.phone.orEmpty(),
                prefillRemainingDue = if (person != null && person.balance > 0.004 && type == TransactionType.RETURNED) {
                    person.balance
                } else {
                    null
                }
            )
        )
    }

    fun openEditTransaction(transaction: TransactionItem) {
        filterState.value = filterState.value.copy(
            entryFormRequest = EntryFormRequest(
                editingTransaction = transaction,
                initialType = transaction.type,
                prefillName = transaction.personName,
                prefillPhone = transaction.personPhone
            )
        )
    }

    fun dismissEntryForm() {
        filterState.value = filterState.value.copy(entryFormRequest = null)
    }

    fun saveTransaction(
        existingTransactionId: Long?,
        personName: String,
        personPhone: String,
        type: TransactionType,
        amount: Double,
        dateMillis: Long,
        method: PaymentMethod,
        note: String,
        dueDateMillis: Long?
    ) {
        viewModelScope.launch {
            try {
                repository.saveTransaction(
                    existingTransactionId = existingTransactionId,
                    personName = personName,
                    personPhone = personPhone,
                    type = type,
                    amount = amount,
                    dateMillis = dateMillis,
                    method = method,
                    note = note,
                    dueDateMillis = dueDateMillis
                )
                dismissEntryForm()
                val msg = if (existingTransactionId != null) {
                    "লেনদেন আপডেট হয়েছে"
                } else {
                    "${type.labelBn} সংরক্ষিত হয়েছে (${BengaliFormatter.formatTaka(amount)})"
                }
                _messages.tryEmit(msg)
            } catch (_: Exception) {
                _messages.tryEmit("সংরক্ষণ করতে সমস্যা হয়েছে। আবার চেষ্টা করুন।")
            }
        }
    }

    fun deleteTransaction(id: Long) {
        viewModelScope.launch {
            try {
                repository.deleteTransaction(id)
                if (filterState.value.entryFormRequest?.editingTransaction?.id == id) {
                    dismissEntryForm()
                }
                _messages.tryEmit("লেনদেনটি মুছে ফেলা হয়েছে")
            } catch (_: Exception) {
                _messages.tryEmit("মুছে ফেলতে সমস্যা হয়েছে")
            }
        }
    }

    fun updatePersonDetails(id: Long, name: String, phone: String, note: String) {
        viewModelScope.launch {
            try {
                repository.updatePerson(id, name, phone, note)
                _messages.tryEmit("ব্যক্তির তথ্য আপডেট হয়েছে")
            } catch (_: Exception) {
                _messages.tryEmit("তথ্য আপডেট করতে সমস্যা হয়েছে")
            }
        }
    }

    fun deletePerson(id: Long) {
        viewModelScope.launch {
            try {
                repository.deletePerson(id)
                if (filterState.value.selectedPersonId == id) {
                    closePersonDetail()
                }
                _messages.tryEmit("ব্যক্তি ও তার সব হিসাব মুছে ফেলা হয়েছে")
            } catch (_: Exception) {
                _messages.tryEmit("মুছে ফেলতে সমস্যা হয়েছে")
            }
        }
    }

    fun exportCsv(context: Context) {
        viewModelScope.launch {
            try {
                val state = uiState.value
                withContext(Dispatchers.IO) {
                    ExportManager.exportCsv(context, state.allPeople, state.allTransactions)
                }
            } catch (_: Exception) {
                _messages.tryEmit("CSV ফাইল তৈরি করতে সমস্যা হয়েছে")
            }
        }
    }

    fun exportPdf(context: Context) {
        viewModelScope.launch {
            try {
                val state = uiState.value
                withContext(Dispatchers.IO) {
                    ExportManager.exportPdf(context, state.totals, state.allPeople)
                }
            } catch (_: Exception) {
                _messages.tryEmit("PDF রিপোর্ট তৈরি করতে সমস্যা হয়েছে")
            }
        }
    }

    fun exportJsonBackup(context: Context) {
        viewModelScope.launch {
            try {
                val (people, txs) = withContext(Dispatchers.IO) {
                    repository.getSnapshot()
                }
                withContext(Dispatchers.IO) {
                    ExportManager.exportJsonBackup(context, people, txs)
                }
            } catch (_: Exception) {
                _messages.tryEmit("ব্যাকআপ তৈরি করতে সমস্যা হয়েছে")
            }
        }
    }

    fun prepareRestoreFromUri(context: Context, uri: Uri) {
        viewModelScope.launch {
            try {
                val raw = withContext(Dispatchers.IO) {
                    context.contentResolver.openInputStream(uri)?.bufferedReader(Charsets.UTF_8)?.use { it.readText() }
                }
                if (raw.isNullOrBlank()) {
                    _messages.tryEmit("ব্যাকআপ ফাইলটি পড়া যায়নি")
                    return@launch
                }
                // Validate JSON structure before showing confirm dialog
                ExportManager.parseJsonBackup(raw)
                filterState.value = filterState.value.copy(pendingRestoreRaw = raw)
            } catch (_: Exception) {
                _messages.tryEmit("সঠিক ব্যাকআপ ফাইল (.json) নির্বাচন করুন")
            }
        }
    }

    fun cancelRestore() {
        filterState.value = filterState.value.copy(pendingRestoreRaw = null)
    }

    fun confirmRestore(replaceExisting: Boolean) {
        val raw = filterState.value.pendingRestoreRaw ?: return
        filterState.value = filterState.value.copy(pendingRestoreRaw = null)
        viewModelScope.launch {
            try {
                val payload = withContext(Dispatchers.IO) {
                    ExportManager.parseJsonBackup(raw)
                }
                repository.restoreSnapshot(payload.people, payload.transactions, replaceExisting)
                _messages.tryEmit("ব্যাকআপ সফলভাবে রিস্টোর হয়েছে")
            } catch (_: Exception) {
                _messages.tryEmit("রিস্টোর করতে সমস্যা হয়েছে")
            }
        }
    }
}
