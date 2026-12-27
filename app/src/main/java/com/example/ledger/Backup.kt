package com.example.ledger

import org.json.JSONArray
import org.json.JSONObject
import java.io.InputStream
import java.text.SimpleDateFormat
import java.time.LocalDate
import java.time.ZoneId
import java.util.Date
import java.util.Locale

/** Everything the app stores, exactly as it is in the database, plus the settings. */
data class Backup(
    val createdAt: Long,
    val persons: List<PersonEntity>,
    val entries: List<EntryEntity>,
    val trips: List<TripEntity>,
    val expenses: List<ExpenseEntity>,
    val shares: List<ShareEntity>,
    val settings: Settings,
    val money: MoneyData = MoneyData()
)

private const val BACKUP_APP = "nano-hisab"

/** Raise this only when the file layout changes; older files must stay readable. 2 = added pocket, savings, investments. */
private const val BACKUP_VERSION = 2
private const val MAX_BACKUP_BYTES = 20 * 1024 * 1024

fun backupToJson(b: Backup): String {
    fun <T> arr(list: List<T>, fill: JSONObject.(T) -> Unit) =
        JSONArray().also { a -> list.forEach { item -> a.put(JSONObject().apply { fill(item) }) } }

    return JSONObject().apply {
        put("app", BACKUP_APP)
        put("version", BACKUP_VERSION)
        put("createdAt", b.createdAt)
        put("persons", arr(b.persons) { put("id", it.id); put("name", it.name) })
        put("entries", arr(b.entries) {
            put("id", it.id); put("personId", it.personId); put("amount", it.amount)
            put("isCredit", it.isCredit); put("note", it.note); put("createdAt", it.createdAt)
        })
        put("trips", arr(b.trips) {
            put("id", it.id); put("name", it.name); put("archived", it.archived); put("createdAt", it.createdAt)
        })
        put("expenses", arr(b.expenses) {
            put("id", it.id); put("tripId", it.tripId); put("payerId", it.payerId)
            put("amount", it.amount); put("note", it.note); put("createdAt", it.createdAt)
        })
        put("shares", arr(b.shares) {
            put("expenseId", it.expenseId); put("memberId", it.memberId)
            put("active", it.active); put("removedAt", it.removedAt)
        })
        put("pocketMonths", arr(b.money.months) { put("month", it.month); put("amount", it.amount) })
        put("pocketExpenses", arr(b.money.expenses) {
            put("id", it.id); put("day", it.day); put("amount", it.amount); put("note", it.note)
        })
        put("savingLabels", arr(b.money.labels) {
            put("id", it.id); put("name", it.name); put("auto", it.auto)
            put("amount", it.amount); put("every", it.every); put("startDay", it.startDay)
        })
        put("savingItems", arr(b.money.items) {
            put("id", it.id); put("labelId", it.labelId); put("day", it.day)
            put("amount", it.amount); put("note", it.note)
        })
        put("investPlans", arr(b.money.plans) {
            put("id", it.id); put("type", it.type); put("name", it.name); put("createdAt", it.createdAt)
        })
        put("investTicks", arr(b.money.ticks) {
            put("planId", it.planId); put("step", it.step); put("doneAt", it.doneAt)
        })
        put("settings", JSONObject().apply {
            put("theme", b.settings.theme); put("mode", b.settings.mode); put("hide", b.settings.hide)
            put("name", b.settings.name); put("lang", b.settings.lang)
        })
    }.toString(1)
}

/** Reads a backup completely before anything is changed. Throws if the file is not a usable backup. */
fun backupFromJson(text: String): Backup {
    val o = JSONObject(text)
    require(o.optString("app") == BACKUP_APP) { "Not a Nano Hisab backup" }
    val version = o.getInt("version")
    require(version in 1..BACKUP_VERSION) { "Backup is from a newer app" }

    fun <T> list(key: String, read: (JSONObject) -> T): List<T> {
        val a = o.getJSONArray(key)
        return (0 until a.length()).map { read(a.getJSONObject(it)) }
    }

    val set = o.optJSONObject("settings") ?: JSONObject()
    val d = Settings()
    return Backup(
        createdAt = o.getLong("createdAt"),
        persons = list("persons") { PersonEntity(it.getLong("id"), it.getString("name")) },
        entries = list("entries") {
            EntryEntity(
                it.getLong("id"), it.getLong("personId"), it.getLong("amount"),
                it.getBoolean("isCredit"), it.getString("note"), it.getLong("createdAt")
            )
        },
        trips = list("trips") {
            TripEntity(it.getLong("id"), it.getString("name"), it.getBoolean("archived"), it.getLong("createdAt"))
        },
        expenses = list("expenses") {
            ExpenseEntity(
                it.getLong("id"), it.getLong("tripId"), it.getLong("payerId"),
                it.getLong("amount"), it.getString("note"), it.getLong("createdAt")
            )
        },
        shares = list("shares") {
            ShareEntity(it.getLong("expenseId"), it.getLong("memberId"), it.getBoolean("active"), it.getLong("removedAt"))
        },
        settings = Settings(
            theme = set.optInt("theme", d.theme).coerceIn(0, 5),
            mode = set.optInt("mode", d.mode).coerceIn(0, 2),
            hide = set.optBoolean("hide", d.hide),
            name = set.optString("name", d.name),
            lang = set.optInt("lang", d.lang).coerceIn(0, 2)
        ),
        money = if (version < 2) MoneyData() else MoneyData(
            months = list("pocketMonths") { PocketMonthEntity(it.getInt("month"), it.getLong("amount")) },
            expenses = list("pocketExpenses") {
                PocketExpenseEntity(it.getLong("id"), it.getLong("day"), it.getLong("amount"), it.getString("note"))
            },
            labels = list("savingLabels") {
                SavingLabelEntity(
                    it.getLong("id"), it.getString("name"), it.getBoolean("auto"),
                    it.getLong("amount"), it.getInt("every"), it.getLong("startDay")
                )
            },
            items = list("savingItems") {
                SavingItemEntity(
                    it.getLong("id"), it.getLong("labelId"), it.getLong("day"), it.getLong("amount"), it.getString("note")
                )
            },
            plans = list("investPlans") {
                InvestPlanEntity(it.getLong("id"), it.getInt("type"), it.getString("name"), it.getLong("createdAt"))
            },
            ticks = list("investTicks") { InvestTickEntity(it.getLong("planId"), it.getInt("step"), it.getLong("doneAt")) }
        )
    )
}

/** Reads text, refusing files far too large to be a backup (a video picked by mistake). */
fun readLimited(input: InputStream): String {
    val out = java.io.ByteArrayOutputStream()
    val buf = ByteArray(16 * 1024)
    while (true) {
        val n = input.read(buf)
        if (n < 0) break
        out.write(buf, 0, n)
        require(out.size() <= MAX_BACKUP_BYTES) { "File too large" }
    }
    return out.toString("UTF-8")
}

/** One row per entry, trip expense, pocket expense, saving and investment, oldest first, for Excel or Google Sheets. */
fun backupToCsv(b: Backup, s: Str): String {
    val names = b.persons.associate { it.id to it.name }
    val tripNames = b.trips.associate { it.id to it.name }
    val sharers = b.shares.filter { it.active }.groupBy { it.expenseId }
    val day = SimpleDateFormat("yyyy-MM-dd", Locale.US)
    fun nm(id: Long) = if (id == ME) s.you else names[id] ?: s.unknown

    val rows = b.entries.map {
        it.createdAt to listOf(
            day.format(Date(it.createdAt)), if (it.isCredit) s.credit else s.debit,
            nm(it.personId), "", it.note, plain(it.amount), "", ""
        )
    } + b.expenses.map { e ->
        e.createdAt to listOf(
            day.format(Date(e.createdAt)), s.expense, "", tripNames[e.tripId].orEmpty(), e.note,
            plain(e.amount), nm(e.payerId), sharers[e.id].orEmpty().joinToString("; ") { nm(it.memberId) }
        )
    }
    // Money rows only have a calendar day; its start in local time sorts them among the others.
    fun millis(d: Long) = LocalDate.ofEpochDay(d).atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli()
    val labelNames = b.money.labels.associate { it.id to it.name }
    val plans = b.money.plans.associateBy { it.id }
    val moneyRows = b.money.expenses.map {
        millis(it.day) to listOf(LocalDate.ofEpochDay(it.day).toString(), s.pocketTitle, "", "", it.note, plain(it.amount), "", "")
    } + b.money.items.map {
        val note = listOf(labelNames[it.labelId].orEmpty(), it.note).filter { t -> t.isNotBlank() }.joinToString(": ")
        millis(it.day) to listOf(LocalDate.ofEpochDay(it.day).toString(), s.savingsTitle, "", "", note, plain(it.amount), "", "")
    } + b.money.ticks.mapNotNull { t ->
        plans[t.planId]?.let { p ->
            t.doneAt to listOf(day.format(Date(t.doneAt)), s.investTitle, "", "", p.name, plain(PlanType.of(p.type).amount(t.step)), "", "")
        }
    }
    // The leading BOM makes Excel show Gujarati and Hindi correctly.
    return "\uFEFF" + (listOf(s.csvHeader) + (rows + moneyRows).sortedBy { it.first }.map { it.second })
        .joinToString("\r\n") { row -> row.joinToString(",") { csvCell(it) } } + "\r\n"
}

private fun csvCell(raw: String): String {
    // A cell starting with one of these would run as a formula in a spreadsheet.
    val v = if (raw.isNotEmpty() && raw[0] in "=+-@\t\r") "'$raw" else raw
    return if (v.any { it in ",\"\r\n" }) "\"" + v.replace("\"", "\"\"") + "\"" else v
}
