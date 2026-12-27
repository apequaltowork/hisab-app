package com.example.ledger

import androidx.compose.runtime.staticCompositionLocalOf

/**
 * Every piece of text the app shows. Each language must define all of them,
 * so a missing translation is a build error instead of a blank on screen.
 * Languages: 0 = English (default), 1 = Gujarati, 2 = Hindi.
 */
interface Str {
    val tag: String

    // general
    val appName: String
    val brandFirst: String
    val brandSecond: String
    val tagline: String
    val settings: String
    val back: String
    val cancel: String
    val delete: String
    val you: String
    val unknown: String
    val settled: String
    fun needToPay(a: String): String
    fun willGet(a: String): String
    val overallOwe: String
    val overallOwed: String
    val allSettled: String
    val iNeedToPay: String
    val iWillGet: String

    // home
    val people: String
    val trips: String
    val addEntry: String
    val newTrip: String
    val noEntries: String
    val everyoneSettled: String
    fun archiveSettled(n: Int): String
    val noTrips: String
    val noActiveTrips: String
    fun archivedTrips(n: Int): String
    val noBalance: String
    fun expenseCount(n: Int): String
    val youPayShort: String
    val youGetShort: String

    // person
    val entriesAndTrips: String
    val markSettled: String
    val shownInArchive: String
    val entriesTapEdit: String
    val noSeparateEntries: String
    val credit: String
    val debit: String
    val entryDeleted: String
    val undo: String
    val deleteEntry: String
    val fromTrips: String
    val archivedTag: String

    // entry
    val editEntry: String
    val personName: String
    val amount: String
    val type: String
    val creditCaption: String
    val debitCaption: String
    val noteWhat: String
    val afterSaving: String
    val enterNameAmount: String
    val update: String
    val save: String
    fun didYouMean(name: String): String
    val similarExists: String
    fun useName(name: String): String
    val createNew: String

    // settings
    val language: String
    val appearance: String
    val mode: String
    val modes: List<String>
    fun followsPhone(dark: Boolean): String
    fun always(dark: Boolean): String
    val colorTheme: String
    val privacy: String
    val hideAmounts: String
    val hideAmountsDesc: String
    val sharing: String
    val yourName: String

    // trips
    val tripName: String
    val tripPlaceholder: String
    val addPeopleLater: String
    val giveTripName: String
    val createTrip: String
    val tripArchivedMsg: String
    val shareSummary: String
    val tripActiveAgain: String
    val unarchive: String
    val archive: String
    val deleteTrip: String
    val addExpense: String
    val archivedReadOnly: String
    val balancesStillCount: String
    val totalSpent: String
    val expenses: String
    val status: String
    val youPay: String
    val youGet: String
    val expensesTapOpen: String
    val noExpenses: String
    val expense: String
    fun sharedByPaidBy(n: Int, payer: String): String
    fun removedCount(n: Int): String
    val peopleInTrip: String
    fun archiveTitle(name: String): String
    fun archiveBody(n: Int): String
    fun deleteTripTitle(name: String): String
    val deleteTripBody: String
    val whoShares: String
    fun stepOf(step: Int): String
    val whatFor: String
    val whatForPlaceholder: String
    val whoPaid: String
    val enterAmountFirst: String
    val nextWhoShares: String
    fun paidByChange(name: String): String
    val sharedBetweenMany: String
    val inThisTrip: String
    fun eachTimes(each: String, n: Int): String
    fun leftoverTo(a: String, name: String): String
    val pickOne: String
    val someoneElse: String
    val searchOrType: String
    fun createName(q: String): String
    val noPeopleYet: String
    val okAlreadyAdded: String
    val deleteExpense: String
    val archivedReadOnlyShort: String
    val paidBy: String
    fun sharedBetweenN(n: Int): String
    val addPerson: String
    fun shareOf(a: String): String
    val atLeastOneShare: String
    val removeFromSplit: String
    fun removedOn(date: String): String
    val addBack: String
    val enterAmount: String
    val saveChanges: String
    val addPeople: String
    val choosePeople: String
    val removedEarlier: String
    fun addCount(n: Int): String
    val deleteExpenseTitle: String
    val deleteExpenseBody: String

    // backup
    val backup: String
    val backupDesc: String
    val backupNow: String
    val restore: String
    val exportCsv: String
    val neverBackedUp: String
    val backupSaved: String
    val csvSaved: String
    val fileFailed: String
    val badBackup: String
    val restoreTitle: String
    val restored: String
    val undoRestore: String
    val undoRestoreTitle: String
    val undoRestoreBody: String
    val remindBackup: String
    val remindBackupDesc: String
    fun lastBackup(date: String): String
    fun restoreBody(date: String, people: Int, entries: Int, trips: Int, others: Int): String
    val csvHeader: List<String>

    // pocket, savings, investments
    val ok: String
    val date: String
    val previous: String
    val next: String
    val itemDeleted: String
    val noNote: String
    val tabHisab: String
    val tabPocket: String
    val tabSavings: String
    val tabInvest: String
    val pocketTitle: String
    val savingsTitle: String
    val investTitle: String
    val month: String
    val report: String
    val setPocket: String
    val editPocket: String
    val pocketAmount: String
    val pocket: String
    val spent: String
    val leftToSpend: String
    val overspent: String
    val expensesTapEdit: String
    val editExpense: String
    val noPocketExpenses: String
    val byMonth: String
    val noReport: String
    val totalSaved: String
    val newLabel: String
    val editLabel: String
    val labelName: String
    val normal: String
    val auto: String
    val normalDesc: String
    val autoDesc: String
    val startDate: String
    val noLabels: String
    val addSaving: String
    val editSaving: String
    val noSavings: String
    val saved: String
    val notSaved: String
    val deleteLabelBody: String
    val totalInvested: String
    val invested: String
    val toInvest: String
    val remaining: String
    val target: String
    val addPlan: String
    val choosePlan: String
    val startPlan: String
    val planNameLabel: String
    val noPlans: String
    val planDone: String
    val noneInvested: String
    val deletePlanBody: String
    val everyNames: List<String>
    fun spendMost(name: String, percent: Int): String
    fun notSavedCount(n: Int): String
    fun nextOn(date: String): String
    fun investAsk(a: String): String
    fun investBody(time: String): String
    fun uninvestAsk(a: String): String
    fun uninvestBody(time: String): String
    fun planName(type: PlanType): String
    fun planDesc(type: PlanType): String

    // WhatsApp summary
    fun sumTotal(total: String, n: Int): String
    val sumPaid: String
    val sumNothingYet: String
    val sumAllSettled: String
    val sumToSettle: String
    val sumSentFrom: String
}

/** Names shown in the language picker, always in their own script. */
val LanguageNames = listOf("English", "ગુજરાતી", "हिन्दी")

fun strings(lang: Int): Str = when (lang) {
    1 -> Gu
    2 -> Hi
    else -> En
}

val LocalStr = staticCompositionLocalOf<Str> { En }

// =====================================================================
// English
// =====================================================================

object En : Str {
    override val tag = "en-IN"

    override val appName = "Nano Hisab"
    override val brandFirst = "nano"
    override val brandSecond = "hisab"
    override val tagline = "Your credit & debit book"
    override val settings = "Settings"
    override val back = "Back"
    override val cancel = "Cancel"
    override val delete = "Delete"
    override val you = "You"
    override val unknown = "Unknown"
    override val settled = "Settled"
    override fun needToPay(a: String) = "You need to pay $a"
    override fun willGet(a: String) = "You will get $a"
    override val overallOwe = "Overall, you owe"
    override val overallOwed = "Overall, you are owed"
    override val allSettled = "All settled"
    override val iNeedToPay = "I need to pay"
    override val iWillGet = "I will get"

    override val people = "People"
    override val trips = "Trips"
    override val addEntry = "Add entry"
    override val newTrip = "New trip"
    override val noEntries = "No entries yet. Tap “Add entry”."
    override val everyoneSettled = "Everyone is settled."
    override fun archiveSettled(n: Int) = "Archive · $n settled"
    override val noTrips = "No trips yet. Tap “New trip”."
    override val noActiveTrips = "No active trips."
    override fun archivedTrips(n: Int) = "Archived trips · $n"
    override val noBalance = "No balance"
    override fun expenseCount(n: Int) = if (n == 1) "1 expense" else "$n expenses"
    override val youPayShort = "you pay"
    override val youGetShort = "you get"

    override val entriesAndTrips = "Entries and trips together"
    override val markSettled = "Mark as settled"
    override val shownInArchive = "Shown in Archive until a new entry is added"
    override val entriesTapEdit = "Entries · tap to edit"
    override val noSeparateEntries = "No separate entries."
    override val credit = "Credit"
    override val debit = "Debit"
    override val entryDeleted = "Entry deleted"
    override val undo = "Undo"
    override val deleteEntry = "Delete entry"
    override val fromTrips = "From trips"
    override val archivedTag = "archived"

    override val editEntry = "Edit entry"
    override val personName = "Person name"
    override val amount = "Amount"
    override val type = "Type"
    override val creditCaption = "I owe more"
    override val debitCaption = "I owe less / they owe me"
    override val noteWhat = "Note (what was this for?)"
    override val afterSaving = "After saving"
    override val enterNameAmount = "Enter a name and an amount."
    override val update = "Update"
    override val save = "Save"
    override fun didYouMean(name: String) = "Did you mean “$name”?"
    override val similarExists = "A person with a similar name is already in your book."
    override fun useName(name: String) = "Use $name"
    override val createNew = "Create new"

    override val language = "Language"
    override val appearance = "Appearance"
    override val mode = "Mode"
    override val modes = listOf("System", "Light", "Dark")
    override fun followsPhone(dark: Boolean) = "Follows your phone. Right now: ${if (dark) "dark" else "light"}."
    override fun always(dark: Boolean) = "Always ${if (dark) "dark" else "light"}, whatever the phone says."
    override val colorTheme = "Color theme"
    override val privacy = "Privacy"
    override val hideAmounts = "Hide amounts"
    override val hideAmountsDesc = "Show ₹••• instead of amounts on screen"
    override val sharing = "Sharing"
    override val yourName = "Your name in shared trip summaries"

    override val tripName = "Trip name"
    override val tripPlaceholder = "Goa trip"
    override val addPeopleLater = "You add people later, while adding each expense."
    override val giveTripName = "Give the trip a name."
    override val createTrip = "Create trip"
    override val tripArchivedMsg = "Trip archived. Balances still count in your totals."
    override val shareSummary = "Share summary"
    override val tripActiveAgain = "Trip is active again"
    override val unarchive = "Unarchive"
    override val archive = "Archive"
    override val deleteTrip = "Delete trip"
    override val addExpense = "Add expense"
    override val archivedReadOnly = "Archived · read only"
    override val balancesStillCount = "Balances still count on the dashboard until they are settled."
    override val totalSpent = "Total spent"
    override val expenses = "Expenses"
    override val status = "Status"
    override val youPay = "You pay"
    override val youGet = "You get"
    override val expensesTapOpen = "Expenses · tap to open"
    override val noExpenses = "No expenses yet. Tap “Add expense”."
    override val expense = "Expense"
    override fun sharedByPaidBy(n: Int, payer: String) = "Shared by $n · Paid by $payer"
    override fun removedCount(n: Int) = " · $n removed"
    override val peopleInTrip = "People in this trip"
    override fun archiveTitle(name: String) = "Archive $name?"
    override fun archiveBody(n: Int) =
        "$n ${if (n == 1) "person still has" else "people still have"} a balance. " +
            "Archiving does not remove it. Their totals stay on the dashboard."
    override fun deleteTripTitle(name: String) = "Delete $name?"
    override val deleteTripBody = "This deletes the trip and all its expenses. Balances from this trip will disappear."
    override val whoShares = "Who shares it?"
    override fun stepOf(step: Int) = "step $step of 2"
    override val whatFor = "What for (note)"
    override val whatForPlaceholder = "Hotel, fuel, dinner…"
    override val whoPaid = "Who paid?"
    override val enterAmountFirst = "Enter the amount first."
    override val nextWhoShares = "Next: who shares?"
    override fun paidByChange(name: String) = "Paid by $name · change in step 1"
    override val sharedBetweenMany = "Shared between (one or many)"
    override val inThisTrip = "In this trip"
    override fun eachTimes(each: String, n: Int) = "$each each × $n ${if (n > 1) "people" else "person"}"
    override fun leftoverTo(a: String, name: String) = "$a left over goes to $name"
    override val pickOne = "Pick at least one person."
    override val someoneElse = "Someone else"
    override val searchOrType = "Search or type a new name"
    override fun createName(q: String) = "Create “$q”"
    override val noPeopleYet = "No people yet. Type a name to add one."
    override val okAlreadyAdded = "OK, already added"
    override val deleteExpense = "Delete expense"
    override val archivedReadOnlyShort = "archived, read only"
    override val paidBy = "Paid by"
    override fun sharedBetweenN(n: Int) = "Shared between · $n"
    override val addPerson = "Add person"
    override fun shareOf(a: String) = "Share $a"
    override val atLeastOneShare = "At least one person must share this expense."
    override val removeFromSplit = "Remove from split"
    override fun removedOn(date: String) = "Removed $date · not in this split"
    override val addBack = "Add back"
    override val enterAmount = "Enter the amount."
    override val saveChanges = "Save changes"
    override val addPeople = "Add people"
    override val choosePeople = "Choose one or more people to share this expense."
    override val removedEarlier = "Removed earlier"
    override fun addCount(n: Int) = if (n == 0) "Add" else "Add $n ${if (n > 1) "people" else "person"}"
    override val deleteExpenseTitle = "Delete this expense?"
    override val deleteExpenseBody = "Balances in your People tab will update."

    override fun sumTotal(total: String, n: Int) = "Total $total · ${expenseCount(n)}"
    override val sumPaid = "Paid: "
    override val sumNothingYet = "nothing yet"
    override val sumAllSettled = "All settled ✅"
    override val sumToSettle = "To settle:"
    override val sumSentFrom = "— sent from Nano Hisab"

    override val backup = "Backup"
    override val backupDesc = "Save a file with all your data to Google Drive or your phone. Keep it somewhere safe: anyone who opens the file can read it."
    override val backupNow = "Back up now"
    override val restore = "Restore"
    override val exportCsv = "Export to Excel (CSV)"
    override val neverBackedUp = "No backup saved yet"
    override val backupSaved = "Backup saved"
    override val csvSaved = "CSV file saved"
    override val fileFailed = "Couldn't save the file. Try again."
    override val badBackup = "This file isn't a Nano Hisab backup, or it's damaged. Nothing was changed."
    override val restoreTitle = "Replace all data?"
    override val restored = "Data restored"
    override val undoRestore = "Undo last restore"
    override val undoRestoreTitle = "Undo last restore?"
    override val undoRestoreBody = "Your data goes back to how it was before the restore. Anything added since then is removed."
    override val remindBackup = "Back up your data"
    override val remindBackupDesc = "If this phone is lost, your entries are lost too."
    override fun lastBackup(date: String) = "Last backup: $date"
    override fun restoreBody(date: String, people: Int, entries: Int, trips: Int, others: Int) =
        "The backup from $date has $people people, $entries entries, $trips trips and $others pocket, savings and investment records. It replaces everything in the app now. You can undo this in Settings."
    override val csvHeader = listOf("Date", "Type", "Person", "Trip", "Note", "Amount", "Paid by", "Shared by")

    override val ok = "OK"
    override val date = "Date"
    override val previous = "Previous"
    override val next = "Next"
    override val itemDeleted = "Deleted"
    override val noNote = "No note"
    override val tabHisab = "Hisab"
    override val tabPocket = "Pocket"
    override val tabSavings = "Savings"
    override val tabInvest = "Invest"
    override val pocketTitle = "My pocket"
    override val savingsTitle = "My savings"
    override val investTitle = "My investments"
    override val month = "Month"
    override val report = "Report"
    override val setPocket = "Set pocket amount"
    override val editPocket = "Change pocket amount"
    override val pocketAmount = "Pocket amount for this month"
    override val pocket = "Pocket"
    override val spent = "Spent"
    override val leftToSpend = "Left in pocket"
    override val overspent = "Spent more than pocket"
    override val expensesTapEdit = "Expenses · tap to edit"
    override val editExpense = "Edit expense"
    override val noPocketExpenses = "No expenses in this month."
    override val byMonth = "Month by month · tap to open"
    override val noReport = "Nothing in this year yet."
    override val totalSaved = "Total saved"
    override val newLabel = "New label"
    override val editLabel = "Edit label"
    override val labelName = "Label name"
    override val normal = "Normal"
    override val auto = "Auto"
    override val normalDesc = "You add each saving yourself with a date, note and amount."
    override val autoDesc = "The same amount is listed automatically each time. You only switch on whether you saved it."
    override val startDate = "Starts on"
    override val noLabels = "No savings yet. Tap “New label”."
    override val addSaving = "Add saving"
    override val editSaving = "Edit saving"
    override val noSavings = "Nothing saved here yet."
    override val saved = "Saved"
    override val notSaved = "Not saved yet"
    override val deleteLabelBody = "This deletes the label and all savings in it."
    override val totalInvested = "Total invested"
    override val invested = "Invested"
    override val toInvest = "To invest"
    override val remaining = "Remaining"
    override val target = "Target"
    override val addPlan = "Add plan"
    override val choosePlan = "Choose a plan"
    override val startPlan = "Start plan"
    override val planNameLabel = "Name for this plan"
    override val noPlans = "No plans yet. Tap “Add plan”."
    override val planDone = "Plan complete. Every amount is invested 🎉"
    override val noneInvested = "Nothing invested yet. Tap an amount in the first tab."
    override val deletePlanBody = "This deletes the plan and its whole investment record. You cannot undo this."
    override val everyNames = listOf("Daily", "Weekly", "Monthly")
    override fun spendMost(name: String, percent: Int) = "You spend most on $name: $percent%"
    override fun notSavedCount(n: Int) = "$n not saved yet"
    override fun nextOn(date: String) = "Next on $date"
    override fun investAsk(a: String) = "Invested $a?"
    override fun investBody(time: String) = "It turns green with $time, adds to your total and moves to the Invested tab."
    override fun uninvestAsk(a: String) = "Remove $a from invested?"
    override fun uninvestBody(time: String) = "You invested it on $time. OK removes it from your total. Cancel keeps it."
    override fun planName(type: PlanType) = when (type) {
        PlanType.DAILY_365 -> "365-Day Daily Incremental Investment Challenge"
    }
    override fun planDesc(type: PlanType) = when (type) {
        PlanType.DAILY_365 -> "365 amounts from ₹1 to ₹365. Invest one each day, in any order."
    }
}

// =====================================================================
// Gujarati
// =====================================================================

object Gu : Str {
    override val tag = "gu-IN"

    override val appName = "નેનો હિસાબ"
    override val brandFirst = "નેનો"
    override val brandSecond = "હિસાબ"
    override val tagline = "તમારી લેણ-દેણની ચોપડી"
    override val settings = "સેટિંગ્સ"
    override val back = "પાછા"
    override val cancel = "રદ કરો"
    override val delete = "કાઢી નાખો"
    override val you = "તમે"
    override val unknown = "અજાણ્યું"
    override val settled = "ચૂકતે"
    override fun needToPay(a: String) = "તમારે $a આપવાના છે"
    override fun willGet(a: String) = "તમને $a મળશે"
    override val overallOwe = "કુલ, તમારે આપવાના છે"
    override val overallOwed = "કુલ, તમને મળવાના છે"
    override val allSettled = "બધું ચૂકતે"
    override val iNeedToPay = "મારે આપવાના"
    override val iWillGet = "મને મળશે"

    override val people = "લોકો"
    override val trips = "ટ્રિપ્સ"
    override val addEntry = "એન્ટ્રી ઉમેરો"
    override val newTrip = "નવી ટ્રિપ"
    override val noEntries = "હજી કોઈ એન્ટ્રી નથી. “એન્ટ્રી ઉમેરો” દબાવો."
    override val everyoneSettled = "બધાનો હિસાબ ચૂકતે છે."
    override fun archiveSettled(n: Int) = "આર્કાઇવ · $n ચૂકતે"
    override val noTrips = "હજી કોઈ ટ્રિપ નથી. “નવી ટ્રિપ” દબાવો."
    override val noActiveTrips = "કોઈ ચાલુ ટ્રિપ નથી."
    override fun archivedTrips(n: Int) = "આર્કાઇવ ટ્રિપ્સ · $n"
    override val noBalance = "કોઈ બાકી નથી"
    override fun expenseCount(n: Int) = "$n ખર્ચ"
    override val youPayShort = "તમે આપો"
    override val youGetShort = "તમને મળે"

    override val entriesAndTrips = "એન્ટ્રી અને ટ્રિપ મળીને"
    override val markSettled = "ચૂકતે કરો"
    override val shownInArchive = "નવી એન્ટ્રી ઉમેરાય ત્યાં સુધી આર્કાઇવમાં દેખાશે"
    override val entriesTapEdit = "એન્ટ્રી · બદલવા ટેપ કરો"
    override val noSeparateEntries = "કોઈ અલગ એન્ટ્રી નથી."
    override val credit = "જમા"
    override val debit = "ઉધાર"
    override val entryDeleted = "એન્ટ્રી કાઢી નાખી"
    override val undo = "પાછું લાવો"
    override val deleteEntry = "એન્ટ્રી કાઢો"
    override val fromTrips = "ટ્રિપમાંથી"
    override val archivedTag = "આર્કાઇવ"

    override val editEntry = "એન્ટ્રી બદલો"
    override val personName = "વ્યક્તિનું નામ"
    override val amount = "રકમ"
    override val type = "પ્રકાર"
    override val creditCaption = "મારે વધુ આપવાના"
    override val debitCaption = "મારે ઓછા આપવાના / મને મળશે"
    override val noteWhat = "નોંધ (શેના માટે?)"
    override val afterSaving = "સેવ કર્યા પછી"
    override val enterNameAmount = "નામ અને રકમ લખો."
    override val update = "અપડેટ કરો"
    override val save = "સેવ કરો"
    override fun didYouMean(name: String) = "શું તમે “$name” કહેવા માગો છો?"
    override val similarExists = "આવા જ નામની વ્યક્તિ તમારી ચોપડીમાં પહેલેથી છે."
    override fun useName(name: String) = "$name પસંદ કરો"
    override val createNew = "નવું બનાવો"

    override val language = "ભાષા"
    override val appearance = "દેખાવ"
    override val mode = "મોડ"
    override val modes = listOf("સિસ્ટમ", "લાઇટ", "ડાર્ક")
    override fun followsPhone(dark: Boolean) = "ફોન મુજબ. અત્યારે: ${if (dark) "ડાર્ક" else "લાઇટ"}."
    override fun always(dark: Boolean) = "હંમેશા ${if (dark) "ડાર્ક" else "લાઇટ"}, ફોનમાં ગમે તે હોય."
    override val colorTheme = "રંગ થીમ"
    override val privacy = "ગોપનીયતા"
    override val hideAmounts = "રકમ છુપાવો"
    override val hideAmountsDesc = "સ્ક્રીન પર રકમને બદલે ₹••• બતાવો"
    override val sharing = "શેર"
    override val yourName = "શેર કરેલા ટ્રિપ સારાંશમાં તમારું નામ"

    override val tripName = "ટ્રિપનું નામ"
    override val tripPlaceholder = "ગોવા ટ્રિપ"
    override val addPeopleLater = "દરેક ખર્ચ ઉમેરતી વખતે લોકો ઉમેરી શકાય છે."
    override val giveTripName = "ટ્રિપને નામ આપો."
    override val createTrip = "ટ્રિપ બનાવો"
    override val tripArchivedMsg = "ટ્રિપ આર્કાઇવ થઈ. બાકી રકમ કુલમાં ગણાય છે."
    override val shareSummary = "સારાંશ શેર કરો"
    override val tripActiveAgain = "ટ્રિપ ફરી ચાલુ છે"
    override val unarchive = "ફરી ચાલુ કરો"
    override val archive = "આર્કાઇવ"
    override val deleteTrip = "ટ્રિપ કાઢો"
    override val addExpense = "ખર્ચ ઉમેરો"
    override val archivedReadOnly = "આર્કાઇવ · ફક્ત જોવા માટે"
    override val balancesStillCount = "ચૂકતે ન થાય ત્યાં સુધી બાકી રકમ ડેશબોર્ડ પર ગણાય છે."
    override val totalSpent = "કુલ ખર્ચ"
    override val expenses = "ખર્ચ"
    override val status = "સ્થિતિ"
    override val youPay = "તમે આપો"
    override val youGet = "તમને મળે"
    override val expensesTapOpen = "ખર્ચ · ખોલવા ટેપ કરો"
    override val noExpenses = "હજી કોઈ ખર્ચ નથી. “ખર્ચ ઉમેરો” દબાવો."
    override val expense = "ખર્ચ"
    override fun sharedByPaidBy(n: Int, payer: String) = "$n વચ્ચે · ચૂકવનાર $payer"
    override fun removedCount(n: Int) = " · $n કાઢ્યા"
    override val peopleInTrip = "આ ટ્રિપના લોકો"
    override fun archiveTitle(name: String) = "$name આર્કાઇવ કરવી છે?"
    override fun archiveBody(n: Int) =
        "$n વ્યક્તિની રકમ હજી બાકી છે. આર્કાઇવ કરવાથી તે દૂર થતી નથી. તેમની કુલ રકમ ડેશબોર્ડ પર રહેશે."
    override fun deleteTripTitle(name: String) = "$name કાઢી નાખવી છે?"
    override val deleteTripBody = "આ ટ્રિપ અને તેના બધા ખર્ચ કાઢી નાખશે. આ ટ્રિપની બાકી રકમ દૂર થઈ જશે."
    override val whoShares = "કોણ ભાગીદાર છે?"
    override fun stepOf(step: Int) = "પગલું $step / 2"
    override val whatFor = "શેના માટે (નોંધ)"
    override val whatForPlaceholder = "હોટેલ, પેટ્રોલ, જમણ…"
    override val whoPaid = "કોણે ચૂકવ્યા?"
    override val enterAmountFirst = "પહેલા રકમ લખો."
    override val nextWhoShares = "આગળ: કોણ ભાગીદાર?"
    override fun paidByChange(name: String) = "ચૂકવનાર $name · પગલું 1 માં બદલો"
    override val sharedBetweenMany = "કોની વચ્ચે વહેંચવું (એક કે વધુ)"
    override val inThisTrip = "આ ટ્રિપમાં"
    override fun eachTimes(each: String, n: Int) = "દરેકના $each × $n લોકો"
    override fun leftoverTo(a: String, name: String) = "બાકીના $a, $name ને"
    override val pickOne = "ઓછામાં ઓછી એક વ્યક્તિ પસંદ કરો."
    override val someoneElse = "બીજું કોઈ"
    override val searchOrType = "શોધો અથવા નવું નામ લખો"
    override fun createName(q: String) = "“$q” ઉમેરો"
    override val noPeopleYet = "હજી કોઈ નથી. ઉમેરવા માટે નામ લખો."
    override val okAlreadyAdded = "બરાબર, પહેલેથી ઉમેર્યા છે"
    override val deleteExpense = "ખર્ચ કાઢો"
    override val archivedReadOnlyShort = "આર્કાઇવ, ફક્ત જોવા માટે"
    override val paidBy = "ચૂકવનાર"
    override fun sharedBetweenN(n: Int) = "ભાગીદાર · $n"
    override val addPerson = "વ્યક્તિ ઉમેરો"
    override fun shareOf(a: String) = "ભાગ $a"
    override val atLeastOneShare = "આ ખર્ચમાં ઓછામાં ઓછી એક વ્યક્તિ હોવી જોઈએ."
    override val removeFromSplit = "ભાગમાંથી કાઢો"
    override fun removedOn(date: String) = "$date એ કાઢ્યા · આ ભાગમાં નથી"
    override val addBack = "પાછા ઉમેરો"
    override val enterAmount = "રકમ લખો."
    override val saveChanges = "ફેરફાર સેવ કરો"
    override val addPeople = "લોકો ઉમેરો"
    override val choosePeople = "આ ખર્ચના ભાગીદાર તરીકે એક કે વધુ લોકો પસંદ કરો."
    override val removedEarlier = "પહેલા કાઢ્યા હતા"
    override fun addCount(n: Int) = if (n == 0) "ઉમેરો" else "$n ઉમેરો"
    override val deleteExpenseTitle = "આ ખર્ચ કાઢી નાખવો છે?"
    override val deleteExpenseBody = "લોકો ટેબમાં બાકી રકમ બદલાશે."

    override fun sumTotal(total: String, n: Int) = "કુલ $total · $n ખર્ચ"
    override val sumPaid = "ચૂકવ્યા: "
    override val sumNothingYet = "હજી કંઈ નહીં"
    override val sumAllSettled = "બધું ચૂકતે ✅"
    override val sumToSettle = "ચૂકતે કરવા:"
    override val sumSentFrom = "— નેનો હિસાબ એપમાંથી"

    override val backup = "બેકઅપ"
    override val backupDesc = "તમારો બધો ડેટા એક ફાઇલમાં Google Drive અથવા ફોનમાં સેવ કરો. ફાઇલ સાચવીને રાખો: જે ખોલે તે વાંચી શકે છે."
    override val backupNow = "બેકઅપ લો"
    override val restore = "રિસ્ટોર કરો"
    override val exportCsv = "Excel (CSV) માં કાઢો"
    override val neverBackedUp = "હજી કોઈ બેકઅપ નથી"
    override val backupSaved = "બેકઅપ સેવ થયું"
    override val csvSaved = "CSV ફાઇલ સેવ થઈ"
    override val fileFailed = "ફાઇલ સેવ ન થઈ. ફરી પ્રયાસ કરો."
    override val badBackup = "આ નેનો હિસાબનું બેકઅપ નથી, અથવા ફાઇલ બગડેલી છે. કંઈ બદલાયું નથી."
    override val restoreTitle = "બધો ડેટા બદલવો છે?"
    override val restored = "ડેટા રિસ્ટોર થયો"
    override val undoRestore = "છેલ્લું રિસ્ટોર પાછું ખેંચો"
    override val undoRestoreTitle = "છેલ્લું રિસ્ટોર પાછું ખેંચવું છે?"
    override val undoRestoreBody = "તમારો ડેટા રિસ્ટોર પહેલાં જેવો થઈ જશે. ત્યાર પછી ઉમેરેલું બધું દૂર થશે."
    override val remindBackup = "તમારા ડેટાનું બેકઅપ લો"
    override val remindBackupDesc = "ફોન ખોવાઈ જાય તો તમારી એન્ટ્રી પણ જતી રહેશે."
    override fun lastBackup(date: String) = "છેલ્લું બેકઅપ: $date"
    override fun restoreBody(date: String, people: Int, entries: Int, trips: Int, others: Int) =
        "$date ના બેકઅપમાં $people લોકો, $entries એન્ટ્રી, $trips ટ્રિપ અને પોકેટ, બચત તથા રોકાણના $others રેકોર્ડ છે. તે એપનો હાલનો બધો ડેટા બદલી નાખશે. સેટિંગ્સમાંથી આ પાછું ખેંચી શકાય છે."
    override val csvHeader = listOf("તારીખ", "પ્રકાર", "વ્યક્તિ", "ટ્રિપ", "નોંધ", "રકમ", "ચૂકવનાર", "ભાગીદાર")

    override val ok = "ઓકે"
    override val date = "તારીખ"
    override val previous = "પાછલું"
    override val next = "આગલું"
    override val itemDeleted = "કાઢી નાખ્યું"
    override val noNote = "નોંધ નથી"
    override val tabHisab = "હિસાબ"
    override val tabPocket = "પોકેટ"
    override val tabSavings = "બચત"
    override val tabInvest = "રોકાણ"
    override val pocketTitle = "મારું પોકેટ"
    override val savingsTitle = "મારી બચત"
    override val investTitle = "મારું રોકાણ"
    override val month = "મહિનો"
    override val report = "રિપોર્ટ"
    override val setPocket = "પોકેટની રકમ નક્કી કરો"
    override val editPocket = "પોકેટની રકમ બદલો"
    override val pocketAmount = "આ મહિનાની પોકેટ રકમ"
    override val pocket = "પોકેટ"
    override val spent = "ખર્ચ"
    override val leftToSpend = "પોકેટમાં બાકી"
    override val overspent = "પોકેટ કરતાં વધુ ખર્ચ"
    override val expensesTapEdit = "ખર્ચ · બદલવા ટેપ કરો"
    override val editExpense = "ખર્ચ બદલો"
    override val noPocketExpenses = "આ મહિનામાં કોઈ ખર્ચ નથી."
    override val byMonth = "મહિના પ્રમાણે · ખોલવા ટેપ કરો"
    override val noReport = "આ વર્ષમાં હજી કંઈ નથી."
    override val totalSaved = "કુલ બચત"
    override val newLabel = "નવું લેબલ"
    override val editLabel = "લેબલ બદલો"
    override val labelName = "લેબલનું નામ"
    override val normal = "સામાન્ય"
    override val auto = "ઓટો"
    override val normalDesc = "તારીખ, નોંધ અને રકમ સાથે દરેક બચત તમે જાતે ઉમેરો છો."
    override val autoDesc = "દર વખતે એ જ રકમ આપમેળે આવે છે. તમારે ફક્ત બચત કરી કે નહીં તે ચાલુ કરવાનું છે."
    override val startDate = "શરૂઆત"
    override val noLabels = "હજી કોઈ બચત નથી. “નવું લેબલ” ટેપ કરો."
    override val addSaving = "બચત ઉમેરો"
    override val editSaving = "બચત બદલો"
    override val noSavings = "અહીં હજી કોઈ બચત નથી."
    override val saved = "બચત કરી"
    override val notSaved = "હજી બચત નથી કરી"
    override val deleteLabelBody = "આ લેબલ અને તેની બધી બચત કાઢી નાખશે."
    override val totalInvested = "કુલ રોકાણ"
    override val invested = "રોકાણ કર્યું"
    override val toInvest = "બાકી"
    override val remaining = "બાકી રકમ"
    override val target = "લક્ષ્ય"
    override val addPlan = "પ્લાન ઉમેરો"
    override val choosePlan = "પ્લાન પસંદ કરો"
    override val startPlan = "પ્લાન શરૂ કરો"
    override val planNameLabel = "આ પ્લાનનું નામ"
    override val noPlans = "હજી કોઈ પ્લાન નથી. “પ્લાન ઉમેરો” ટેપ કરો."
    override val planDone = "પ્લાન પૂરો. બધી રકમનું રોકાણ થયું 🎉"
    override val noneInvested = "હજી કોઈ રોકાણ નથી. પહેલા ટેબમાં રકમ ટેપ કરો."
    override val deletePlanBody = "આ પ્લાન અને તેનો રોકાણનો બધો રેકોર્ડ કાઢી નાખશે. આ પાછું નહીં આવે."
    override val everyNames = listOf("દરરોજ", "દર અઠવાડિયે", "દર મહિને")
    override fun spendMost(name: String, percent: Int) = "તમે સૌથી વધુ ખર્ચ કરો છો: $name, $percent%"
    override fun notSavedCount(n: Int) = "$n બચત બાકી"
    override fun nextOn(date: String) = "આગલી તારીખ $date"
    override fun investAsk(a: String) = "$a નું રોકાણ કર્યું?"
    override fun investBody(time: String) = "તે $time સાથે લીલું થશે, કુલમાં ઉમેરાશે અને “રોકાણ કર્યું” ટેબમાં જશે."
    override fun uninvestAsk(a: String) = "$a રોકાણમાંથી કાઢવું છે?"
    override fun uninvestBody(time: String) = "તમે $time ના રોજ રોકાણ કર્યું હતું. ઓકે કરવાથી કુલમાંથી નીકળી જશે. રદ કરવાથી રહેશે."
    override fun planName(type: PlanType) = when (type) {
        PlanType.DAILY_365 -> "365 દિવસનો રોજ વધતો રોકાણ ચેલેન્જ"
    }
    override fun planDesc(type: PlanType) = when (type) {
        PlanType.DAILY_365 -> "₹1 થી ₹365 સુધીની 365 રકમ. રોજ એક રકમનું રોકાણ કરો, કોઈપણ ક્રમમાં."
    }
}

// =====================================================================
// Hindi
// =====================================================================

object Hi : Str {
    override val tag = "hi-IN"

    override val appName = "नैनो हिसाब"
    override val brandFirst = "नैनो"
    override val brandSecond = "हिसाब"
    override val tagline = "आपकी लेन-देन की बही"
    override val settings = "सेटिंग्स"
    override val back = "वापस"
    override val cancel = "रद्द करें"
    override val delete = "हटाएँ"
    override val you = "आप"
    override val unknown = "अज्ञात"
    override val settled = "चुकता"
    override fun needToPay(a: String) = "आपको $a देने हैं"
    override fun willGet(a: String) = "आपको $a मिलेंगे"
    override val overallOwe = "कुल मिलाकर, आपको देने हैं"
    override val overallOwed = "कुल मिलाकर, आपको मिलने हैं"
    override val allSettled = "सब चुकता"
    override val iNeedToPay = "मुझे देने हैं"
    override val iWillGet = "मुझे मिलेंगे"

    override val people = "लोग"
    override val trips = "ट्रिप"
    override val addEntry = "एंट्री जोड़ें"
    override val newTrip = "नई ट्रिप"
    override val noEntries = "अभी कोई एंट्री नहीं. “एंट्री जोड़ें” दबाएँ."
    override val everyoneSettled = "सबका हिसाब चुकता है."
    override fun archiveSettled(n: Int) = "आर्काइव · $n चुकता"
    override val noTrips = "अभी कोई ट्रिप नहीं. “नई ट्रिप” दबाएँ."
    override val noActiveTrips = "कोई चालू ट्रिप नहीं."
    override fun archivedTrips(n: Int) = "आर्काइव ट्रिप · $n"
    override val noBalance = "कोई बकाया नहीं"
    override fun expenseCount(n: Int) = "$n खर्च"
    override val youPayShort = "आप दें"
    override val youGetShort = "आपको मिले"

    override val entriesAndTrips = "एंट्री और ट्रिप मिलाकर"
    override val markSettled = "चुकता करें"
    override val shownInArchive = "नई एंट्री जुड़ने तक आर्काइव में दिखेगा"
    override val entriesTapEdit = "एंट्री · बदलने के लिए टैप करें"
    override val noSeparateEntries = "कोई अलग एंट्री नहीं."
    override val credit = "जमा"
    override val debit = "उधार"
    override val entryDeleted = "एंट्री हटा दी"
    override val undo = "वापस लाएँ"
    override val deleteEntry = "एंट्री हटाएँ"
    override val fromTrips = "ट्रिप से"
    override val archivedTag = "आर्काइव"

    override val editEntry = "एंट्री बदलें"
    override val personName = "व्यक्ति का नाम"
    override val amount = "रकम"
    override val type = "प्रकार"
    override val creditCaption = "मुझे और देने हैं"
    override val debitCaption = "मुझे कम देने हैं / मुझे मिलेंगे"
    override val noteWhat = "नोट (किसलिए?)"
    override val afterSaving = "सेव करने के बाद"
    override val enterNameAmount = "नाम और रकम लिखें."
    override val update = "अपडेट करें"
    override val save = "सेव करें"
    override fun didYouMean(name: String) = "क्या आपका मतलब “$name” है?"
    override val similarExists = "इसी तरह के नाम का व्यक्ति आपकी बही में पहले से है."
    override fun useName(name: String) = "$name चुनें"
    override val createNew = "नया बनाएँ"

    override val language = "भाषा"
    override val appearance = "रूप-रंग"
    override val mode = "मोड"
    override val modes = listOf("सिस्टम", "लाइट", "डार्क")
    override fun followsPhone(dark: Boolean) = "फ़ोन के अनुसार. अभी: ${if (dark) "डार्क" else "लाइट"}."
    override fun always(dark: Boolean) = "हमेशा ${if (dark) "डार्क" else "लाइट"}, फ़ोन में चाहे जो हो."
    override val colorTheme = "रंग थीम"
    override val privacy = "गोपनीयता"
    override val hideAmounts = "रकम छिपाएँ"
    override val hideAmountsDesc = "स्क्रीन पर रकम की जगह ₹••• दिखाएँ"
    override val sharing = "शेयर"
    override val yourName = "शेयर किए गए ट्रिप सारांश में आपका नाम"

    override val tripName = "ट्रिप का नाम"
    override val tripPlaceholder = "गोवा ट्रिप"
    override val addPeopleLater = "हर खर्च जोड़ते समय लोग जोड़े जा सकते हैं."
    override val giveTripName = "ट्रिप को नाम दें."
    override val createTrip = "ट्रिप बनाएँ"
    override val tripArchivedMsg = "ट्रिप आर्काइव हुई. बकाया रकम कुल में गिनी जाती है."
    override val shareSummary = "सारांश शेयर करें"
    override val tripActiveAgain = "ट्रिप फिर से चालू है"
    override val unarchive = "फिर से चालू करें"
    override val archive = "आर्काइव"
    override val deleteTrip = "ट्रिप हटाएँ"
    override val addExpense = "खर्च जोड़ें"
    override val archivedReadOnly = "आर्काइव · केवल देखने के लिए"
    override val balancesStillCount = "चुकता होने तक बकाया रकम डैशबोर्ड पर गिनी जाती है."
    override val totalSpent = "कुल खर्च"
    override val expenses = "खर्च"
    override val status = "स्थिति"
    override val youPay = "आप दें"
    override val youGet = "आपको मिले"
    override val expensesTapOpen = "खर्च · खोलने के लिए टैप करें"
    override val noExpenses = "अभी कोई खर्च नहीं. “खर्च जोड़ें” दबाएँ."
    override val expense = "खर्च"
    override fun sharedByPaidBy(n: Int, payer: String) = "$n में बँटा · भुगतान $payer"
    override fun removedCount(n: Int) = " · $n हटाए"
    override val peopleInTrip = "इस ट्रिप के लोग"
    override fun archiveTitle(name: String) = "$name आर्काइव करें?"
    override fun archiveBody(n: Int) =
        "$n व्यक्तियों का बकाया अभी बाकी है. आर्काइव करने से यह हटता नहीं. उनकी कुल रकम डैशबोर्ड पर रहेगी."
    override fun deleteTripTitle(name: String) = "$name हटाएँ?"
    override val deleteTripBody = "इससे ट्रिप और उसके सारे खर्च हट जाएँगे. इस ट्रिप का बकाया भी हट जाएगा."
    override val whoShares = "किसमें बँटेगा?"
    override fun stepOf(step: Int) = "चरण $step / 2"
    override val whatFor = "किसलिए (नोट)"
    override val whatForPlaceholder = "होटल, पेट्रोल, खाना…"
    override val whoPaid = "किसने भुगतान किया?"
    override val enterAmountFirst = "पहले रकम लिखें."
    override val nextWhoShares = "आगे: किसमें बँटेगा?"
    override fun paidByChange(name: String) = "भुगतान $name · चरण 1 में बदलें"
    override val sharedBetweenMany = "किनमें बाँटें (एक या अधिक)"
    override val inThisTrip = "इस ट्रिप में"
    override fun eachTimes(each: String, n: Int) = "हर एक के $each × $n लोग"
    override fun leftoverTo(a: String, name: String) = "बचे हुए $a, $name को"
    override val pickOne = "कम से कम एक व्यक्ति चुनें."
    override val someoneElse = "कोई और"
    override val searchOrType = "खोजें या नया नाम लिखें"
    override fun createName(q: String) = "“$q” जोड़ें"
    override val noPeopleYet = "अभी कोई नहीं. जोड़ने के लिए नाम लिखें."
    override val okAlreadyAdded = "ठीक है, पहले से जुड़े हैं"
    override val deleteExpense = "खर्च हटाएँ"
    override val archivedReadOnlyShort = "आर्काइव, केवल देखने के लिए"
    override val paidBy = "भुगतान करने वाले"
    override fun sharedBetweenN(n: Int) = "हिस्सेदार · $n"
    override val addPerson = "व्यक्ति जोड़ें"
    override fun shareOf(a: String) = "हिस्सा $a"
    override val atLeastOneShare = "इस खर्च में कम से कम एक व्यक्ति होना चाहिए."
    override val removeFromSplit = "हिस्से से हटाएँ"
    override fun removedOn(date: String) = "$date को हटाए · इस हिस्से में नहीं"
    override val addBack = "वापस जोड़ें"
    override val enterAmount = "रकम लिखें."
    override val saveChanges = "बदलाव सेव करें"
    override val addPeople = "लोग जोड़ें"
    override val choosePeople = "इस खर्च के हिस्सेदार के रूप में एक या अधिक लोग चुनें."
    override val removedEarlier = "पहले हटाए गए"
    override fun addCount(n: Int) = if (n == 0) "जोड़ें" else "$n जोड़ें"
    override val deleteExpenseTitle = "यह खर्च हटाएँ?"
    override val deleteExpenseBody = "लोग टैब में बकाया रकम बदल जाएगी."

    override fun sumTotal(total: String, n: Int) = "कुल $total · $n खर्च"
    override val sumPaid = "भुगतान: "
    override val sumNothingYet = "अभी कुछ नहीं"
    override val sumAllSettled = "सब चुकता ✅"
    override val sumToSettle = "चुकता करने के लिए:"
    override val sumSentFrom = "— नैनो हिसाब ऐप से"

    override val backup = "बैकअप"
    override val backupDesc = "अपना सारा डेटा एक फ़ाइल में Google Drive या फ़ोन में सेव करें. फ़ाइल संभालकर रखें: जो खोलेगा वह पढ़ सकता है."
    override val backupNow = "बैकअप लें"
    override val restore = "रिस्टोर करें"
    override val exportCsv = "Excel (CSV) में निकालें"
    override val neverBackedUp = "अभी कोई बैकअप नहीं"
    override val backupSaved = "बैकअप सेव हो गया"
    override val csvSaved = "CSV फ़ाइल सेव हो गई"
    override val fileFailed = "फ़ाइल सेव नहीं हुई. फिर कोशिश करें."
    override val badBackup = "यह नैनो हिसाब का बैकअप नहीं है, या फ़ाइल खराब है. कुछ नहीं बदला."
    override val restoreTitle = "सारा डेटा बदलें?"
    override val restored = "डेटा रिस्टोर हो गया"
    override val undoRestore = "पिछला रिस्टोर वापस लें"
    override val undoRestoreTitle = "पिछला रिस्टोर वापस लें?"
    override val undoRestoreBody = "आपका डेटा रिस्टोर से पहले जैसा हो जाएगा. उसके बाद जोड़ा गया सब हट जाएगा."
    override val remindBackup = "अपने डेटा का बैकअप लें"
    override val remindBackupDesc = "फ़ोन खो गया तो आपकी एंट्री भी चली जाएँगी."
    override fun lastBackup(date: String) = "पिछला बैकअप: $date"
    override fun restoreBody(date: String, people: Int, entries: Int, trips: Int, others: Int) =
        "$date के बैकअप में $people लोग, $entries एंट्री, $trips ट्रिप और पॉकेट, बचत व निवेश के $others रिकॉर्ड हैं. यह ऐप का मौजूदा सारा डेटा बदल देगा. सेटिंग्स से इसे वापस लिया जा सकता है."
    override val csvHeader = listOf("तारीख", "प्रकार", "व्यक्ति", "ट्रिप", "नोट", "रकम", "भुगतान", "हिस्सेदार")

    override val ok = "ठीक है"
    override val date = "तारीख"
    override val previous = "पिछला"
    override val next = "अगला"
    override val itemDeleted = "हटा दिया"
    override val noNote = "कोई नोट नहीं"
    override val tabHisab = "हिसाब"
    override val tabPocket = "पॉकेट"
    override val tabSavings = "बचत"
    override val tabInvest = "निवेश"
    override val pocketTitle = "मेरा पॉकेट"
    override val savingsTitle = "मेरी बचत"
    override val investTitle = "मेरा निवेश"
    override val month = "महीना"
    override val report = "रिपोर्ट"
    override val setPocket = "पॉकेट की रकम तय करें"
    override val editPocket = "पॉकेट की रकम बदलें"
    override val pocketAmount = "इस महीने की पॉकेट रकम"
    override val pocket = "पॉकेट"
    override val spent = "खर्च"
    override val leftToSpend = "पॉकेट में बाकी"
    override val overspent = "पॉकेट से ज़्यादा खर्च"
    override val expensesTapEdit = "खर्च · बदलने के लिए टैप करें"
    override val editExpense = "खर्च बदलें"
    override val noPocketExpenses = "इस महीने कोई खर्च नहीं."
    override val byMonth = "महीने के हिसाब से · खोलने के लिए टैप करें"
    override val noReport = "इस साल अभी कुछ नहीं."
    override val totalSaved = "कुल बचत"
    override val newLabel = "नया लेबल"
    override val editLabel = "लेबल बदलें"
    override val labelName = "लेबल का नाम"
    override val normal = "सामान्य"
    override val auto = "ऑटो"
    override val normalDesc = "तारीख, नोट और रकम के साथ हर बचत आप खुद जोड़ते हैं."
    override val autoDesc = "हर बार वही रकम अपने आप आती है. आपको बस बताना है कि बचत की या नहीं."
    override val startDate = "शुरुआत"
    override val noLabels = "अभी कोई बचत नहीं. “नया लेबल” टैप करें."
    override val addSaving = "बचत जोड़ें"
    override val editSaving = "बचत बदलें"
    override val noSavings = "यहाँ अभी कोई बचत नहीं."
    override val saved = "बचत की"
    override val notSaved = "अभी बचत नहीं की"
    override val deleteLabelBody = "यह लेबल और उसकी सारी बचत हट जाएगी."
    override val totalInvested = "कुल निवेश"
    override val invested = "निवेश किया"
    override val toInvest = "बाकी"
    override val remaining = "बाकी रकम"
    override val target = "लक्ष्य"
    override val addPlan = "प्लान जोड़ें"
    override val choosePlan = "प्लान चुनें"
    override val startPlan = "प्लान शुरू करें"
    override val planNameLabel = "इस प्लान का नाम"
    override val noPlans = "अभी कोई प्लान नहीं. “प्लान जोड़ें” टैप करें."
    override val planDone = "प्लान पूरा. हर रकम का निवेश हो गया 🎉"
    override val noneInvested = "अभी कोई निवेश नहीं. पहले टैब में रकम टैप करें."
    override val deletePlanBody = "यह प्लान और उसके निवेश का सारा रिकॉर्ड हट जाएगा. यह वापस नहीं आएगा."
    override val everyNames = listOf("रोज़", "हर हफ़्ते", "हर महीने")
    override fun spendMost(name: String, percent: Int) = "आप सबसे ज़्यादा खर्च करते हैं: $name, $percent%"
    override fun notSavedCount(n: Int) = "$n बचत बाकी"
    override fun nextOn(date: String) = "अगली तारीख $date"
    override fun investAsk(a: String) = "$a का निवेश किया?"
    override fun investBody(time: String) = "यह $time के साथ हरा होगा, कुल में जुड़ेगा और “निवेश किया” टैब में जाएगा."
    override fun uninvestAsk(a: String) = "$a को निवेश से हटाएँ?"
    override fun uninvestBody(time: String) = "आपने $time को निवेश किया था. ठीक है दबाने से कुल से हट जाएगा. रद्द करने से रहेगा."
    override fun planName(type: PlanType) = when (type) {
        PlanType.DAILY_365 -> "365 दिन का रोज़ बढ़ता निवेश चैलेंज"
    }
    override fun planDesc(type: PlanType) = when (type) {
        PlanType.DAILY_365 -> "₹1 से ₹365 तक 365 रकम. रोज़ एक रकम निवेश करें, किसी भी क्रम में."
    }
}
