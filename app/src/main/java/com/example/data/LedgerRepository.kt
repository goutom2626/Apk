package com.example.data

import androidx.room.withTransaction
import kotlinx.coroutines.flow.Flow
import java.util.Locale

class LedgerRepository(
    private val database: HaolatDatabase,
    private val dao: LedgerDao = database.ledgerDao()
) {
    val peopleFlow: Flow<List<PersonEntity>> = dao.observePeople()
    val transactionsFlow: Flow<List<TransactionEntity>> = dao.observeTransactions()

    suspend fun saveTransaction(
        existingTransactionId: Long?,
        personName: String,
        personPhone: String,
        type: TransactionType,
        amount: Double,
        dateMillis: Long,
        method: PaymentMethod,
        note: String,
        dueDateMillis: Long?
    ): Long = database.withTransaction {
        val trimmedName = personName.trim()
        val trimmedPhone = personPhone.trim()
        val trimmedNote = note.trim()
        val normalized = normalizeName(trimmedName)

        val existingPerson = dao.findPersonByNormalizedName(normalized)
        val personId = if (existingPerson != null) {
            if (trimmedPhone.isNotBlank() && trimmedPhone != existingPerson.phone) {
                dao.updatePerson(existingPerson.copy(phone = trimmedPhone, name = trimmedName))
            }
            existingPerson.id
        } else {
            dao.insertPerson(
                PersonEntity(
                    name = trimmedName,
                    normalizedName = normalized,
                    phone = trimmedPhone
                )
            )
        }

        val effectiveDueDate = if (type == TransactionType.RETURNED) null else dueDateMillis

        if (existingTransactionId != null) {
            dao.updateTransaction(
                TransactionEntity(
                    id = existingTransactionId,
                    personId = personId,
                    type = type.name,
                    amount = amount,
                    dateMillis = dateMillis,
                    method = method.name,
                    note = trimmedNote,
                    dueDateMillis = effectiveDueDate
                )
            )
            existingTransactionId
        } else {
            dao.insertTransaction(
                TransactionEntity(
                    personId = personId,
                    type = type.name,
                    amount = amount,
                    dateMillis = dateMillis,
                    method = method.name,
                    note = trimmedNote,
                    dueDateMillis = effectiveDueDate
                )
            )
        }
    }

    suspend fun updatePerson(id: Long, name: String, phone: String, note: String) {
        database.withTransaction {
            val existing = dao.getPersonById(id) ?: return@withTransaction
            val trimmedName = name.trim()
            val normalized = normalizeName(trimmedName)
            val conflict = dao.findPersonByNormalizedName(normalized)
            val targetName = if (conflict != null && conflict.id != id) existing.name else trimmedName
            val targetNormalized = if (conflict != null && conflict.id != id) existing.normalizedName else normalized
            dao.updatePerson(
                existing.copy(
                    name = targetName,
                    normalizedName = targetNormalized,
                    phone = phone.trim(),
                    note = note.trim()
                )
            )
        }
    }

    suspend fun deleteTransaction(id: Long) {
        dao.deleteTransactionById(id)
    }

    suspend fun deletePerson(id: Long) {
        dao.deletePersonById(id)
    }

    suspend fun getSnapshot(): Pair<List<PersonEntity>, List<TransactionEntity>> =
        dao.getAllPeople() to dao.getAllTransactions()

    suspend fun restoreSnapshot(
        people: List<PersonEntity>,
        transactions: List<TransactionEntity>,
        replaceExisting: Boolean
    ) = database.withTransaction {
        if (replaceExisting) {
            dao.deleteAllTransactions()
            dao.deleteAllPeople()
        }
        val idMap = mutableMapOf<Long, Long>()
        for (p in people) {
            val norm = normalizeName(p.name)
            val existing = dao.findPersonByNormalizedName(norm)
            val newId = if (existing != null) {
                if (p.phone.isNotBlank() && existing.phone.isBlank()) {
                    dao.updatePerson(existing.copy(phone = p.phone))
                }
                existing.id
            } else {
                dao.insertPerson(
                    PersonEntity(
                        name = p.name.trim(),
                        normalizedName = norm,
                        phone = p.phone.trim(),
                        note = p.note.trim(),
                        createdAt = p.createdAt
                    )
                )
            }
            idMap[p.id] = newId
        }
        for (t in transactions) {
            val mappedPersonId = idMap[t.personId] ?: continue
            dao.insertTransaction(
                TransactionEntity(
                    personId = mappedPersonId,
                    type = TransactionType.fromStored(t.type).name,
                    amount = t.amount,
                    dateMillis = t.dateMillis,
                    method = PaymentMethod.fromStored(t.method).name,
                    note = t.note,
                    dueDateMillis = t.dueDateMillis,
                    createdAt = t.createdAt
                )
            )
        }
    }

    private fun normalizeName(name: String): String =
        name.trim().replace(Regex("\\s+"), " ").lowercase(Locale.ROOT)
}
