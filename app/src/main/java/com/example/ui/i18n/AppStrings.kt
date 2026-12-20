package com.example.ui.i18n

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import com.example.data.local.CategoryEntity
import com.example.data.model.AppLanguage
import com.example.util.DateUtils

enum class AuthErrorKey {
    USERNAME_EMPTY,
    USERNAME_SPACES,
    USERNAME_TOO_SHORT,
    USERNAME_TOO_LONG,
    USERNAME_INVALID_CHARS,
    EMAIL_EMPTY,
    EMAIL_INVALID,
    IDENTIFIER_EMPTY,
    PASSWORD_EMPTY,
    PASSWORD_TOO_SHORT,
    USERNAME_TAKEN,
    EMAIL_TAKEN,
    INVALID_CREDENTIALS,
    INVALID_FORMAT,
    NO_INTERNET,
    TOO_MANY_ATTEMPTS,
    CREATE_FAILED,
    LOGIN_FAILED,
    RESET_EMAIL_ONLY,
    RESET_FAILED,
    EMAIL_NOT_VERIFIED_YET,
    RESEND_FAILED,
    DELETE_WRONG_PASSWORD,
    DELETE_FAILED
}

/**
 * Zero-argument sealed base class (implemented by [EnglishStrings] and [BanglaStrings] singletons)
 * so localization stays 100% immutable and reactive without ever hitting the JVM/DEX 255-argument constructor limit.
 */
@Immutable
sealed class AppStrings {
    abstract val language: AppLanguage
    open val appName: String = "টাকার হিসাব"

    // Navigation
    abstract val navHome: String
    abstract val navStats: String
    abstract val navLoans: String
    abstract val navSettings: String

    // Common
    abstract val expenses: String
    abstract val income: String
    abstract val save: String
    abstract val cancel: String
    abstract val delete: String
    abstract val edit: String
    abstract val undo: String
    abstract val confirm: String
    abstract val apply: String
    abstract val today: String
    abstract val yesterday: String
    abstract val pickDate: String
    abstract val previousPeriod: String
    abstract val nextPeriod: String
    abstract val back: String
    abstract val optional: String
    abstract val full: String
    abstract val dateLabel: String
    abstract val dueDateLabel: String
    abstract val clearDueDate: String
    abstract val selectedLabel: String

    // Auth (Dual-Mode: Email Verified + Quick Username)
    abstract val authSubtitle: String
    abstract val authLogin: String
    abstract val authCreateAccount: String
    abstract val authUsernameOrEmailLabel: String
    abstract val authUsernameOrEmailPlaceholder: String
    abstract val authEmailLabel: String
    abstract val authEmailPlaceholder: String
    abstract val authUsernameLabel: String
    abstract val authUsernamePlaceholder: String
    abstract val authUsernameHint: String
    abstract val authPasswordLabel: String
    abstract val authPasswordPlaceholder: String
    abstract val authSigningIn: String
    abstract val authCreatingAccount: String
    abstract val authShowPassword: String
    abstract val authHidePassword: String
    abstract val authForgotPassword: String
    abstract val authResetDialogTitle: String
    abstract val authResetDialogSubtitle: String
    abstract val authSendResetLink: String
    abstract val authResetSentMessage: String
    abstract val authSignupModeEmail: String
    abstract val authSignupModeQuick: String
    abstract val authQuickAccountWarning: String
    abstract val authVerifyTitle: String
    abstract val authVerifySubtitle: String
    abstract val authVerifyContinueButton: String
    abstract val authVerifyChecking: String
    abstract val authResendEmail: String
    abstract val authResendSuccess: String
    abstract val authChangeAccount: String
    abstract val cloudOfflineTagline: String

    // Home, Sync & Search
    abstract val remainingBalance: String
    abstract val addExpense: String
    abstract val addIncome: String
    abstract val editExpense: String
    abstract val editIncome: String
    abstract val noIncomeLogged: String
    abstract val emptyExpensesTitle: String
    abstract val emptyExpensesSubtitle: String
    abstract val emptyIncomeTitle: String
    abstract val emptyIncomeSubtitle: String
    abstract val transactionDeleted: String
    abstract val noteHintExpense: String
    abstract val noteHintIncome: String
    abstract val categoryLabel: String
    abstract val newCategoryChip: String
    abstract val searchTransactionsAction: String
    abstract val searchPlaceholder: String
    abstract val searchCloseAction: String
    abstract val searchEmptyTitle: String
    abstract val searchEmptySubtitle: String
    abstract val syncStatusSynced: String
    abstract val syncStatusOffline: String

    // Stats
    abstract val statsTitle: String
    abstract val timeframeWeekly: String
    abstract val timeframeMonthly: String
    abstract val timeframeAnnual: String
    abstract val timeframeCustom: String
    abstract val netSavings: String
    abstract val savingsRate: String
    abstract val categoryBreakdown: String
    abstract val totalExpense: String
    abstract val totalIncome: String
    abstract val noStatsTitle: String
    abstract val noStatsSubtitle: String
    abstract val fromLabel: String
    abstract val toLabel: String

    // Loans & Statement Share
    abstract val loansTitle: String
    abstract val youWillGet: String
    abstract val youWillGive: String
    abstract val filterActive: String
    abstract val filterToGet: String
    abstract val filterToGive: String
    abstract val filterSettled: String
    abstract val addLoanEntry: String
    abstract val iLentLabel: String
    abstract val iBorrowedLabel: String
    abstract val personNameLabel: String
    abstract val personNameHint: String
    abstract val loanNoteHint: String
    abstract val recordRepayment: String
    abstract val markSettled: String
    abstract val settledLabel: String
    abstract val balanceSettled: String
    abstract val emptyLoansTitle: String
    abstract val emptyLoansSubtitle: String
    abstract val settleConfirmTitle: String
    abstract val timelineLabel: String
    abstract val youLent: String
    abstract val youBorrowed: String
    abstract val repaymentReceived: String
    abstract val repaymentPaid: String
    abstract val theyPaidMe: String
    abstract val iPaidThem: String
    abstract val repaymentNoteHint: String
    abstract val deleteEntryTitle: String
    abstract val ledgerFallbackTitle: String
    abstract val shareStatementAction: String
    abstract val shareStatementChooserTitle: String

    // Settings, Security (PIN), Account, Legal & About
    abstract val settingsTitle: String
    abstract val signedInAs: String
    abstract val accountBadgeVerifiedEmail: String
    abstract val accountBadgeQuick: String
    abstract val cloudSyncActive: String
    abstract val signOut: String
    abstract val signOutConfirmTitle: String
    abstract val deleteAccountButton: String
    abstract val deleteAccountStep1Title: String
    abstract val deleteAccountStep1Body: String
    abstract val deleteAccountStep2Title: String
    abstract val deleteAccountStep2Body: String
    abstract val deleteAccountContinue: String
    abstract val deleteAccountPermanentAction: String
    abstract val deleteAccountDeleting: String
    abstract val securitySection: String
    abstract val appLockPinTitle: String
    abstract val appLockPinSubtitleOn: String
    abstract val appLockPinSubtitleOff: String
    abstract val changePinAction: String
    abstract val pinEnterTitle: String
    abstract val pinEnterSubtitle: String
    abstract val pinCreateTitle: String
    abstract val pinCreateSubtitle: String
    abstract val pinConfirmTitle: String
    abstract val pinConfirmSubtitle: String
    abstract val pinDisableTitle: String
    abstract val pinDisableSubtitle: String
    abstract val pinIncorrectError: String
    abstract val pinMismatchError: String
    abstract val pinEnabledSnackbar: String
    abstract val pinDisabledSnackbar: String
    abstract val pinBackspaceAction: String
    abstract val manageCategories: String
    abstract val manageCategoriesSubtitle: String
    abstract val appearanceSection: String
    abstract val languageLabel: String
    abstract val themeLabel: String
    abstract val themeSystem: String
    abstract val themeLight: String
    abstract val themeDark: String
    abstract val themeColorLabel: String
    abstract val customColorTitle: String
    abstract val accentColorLabel: String
    abstract val accentTeal: String
    abstract val accentIndigo: String
    abstract val accentSky: String
    abstract val accentViolet: String
    abstract val customColorLabel: String
    abstract val customColorHint: String
    abstract val customColorDialogTitle: String
    abstract val customColorHexLabel: String
    abstract val customColorHexError: String
    abstract val customColorLivePreview: String
    abstract val customColorInvalidHex: String
    abstract val customColorExample: String
    abstract val currencyLabel: String
    abstract val customCurrencyLabel: String
    abstract val customCurrencyDialogTitle: String
    abstract val customCurrencyPlaceholder: String
    abstract val backupSection: String
    abstract val backupSectionSubtitle: String
    abstract val exportJson: String
    abstract val exportJsonSubtitle: String
    abstract val restoreJson: String
    abstract val restoreJsonSubtitle: String
    abstract val exportCsv: String
    abstract val exportCsvSubtitle: String
    abstract val restoreDialogTitle: String
    abstract val restoreDialogBody: String
    abstract val restoreButton: String
    abstract val addCategory: String
    abstract val editCategory: String
    abstract val categoryNameLabel: String
    abstract val categoryNamePlaceholder: String
    abstract val iconOrEmojiLabel: String
    abstract val iconsTab: String
    abstract val emojiTab: String
    abstract val emojiPlaceholder: String
    abstract val colorSwatchLabel: String
    abstract val deleteCategoryBody: String

    // Legal, Support & About
    abstract val aboutSection: String
    abstract val appVersionLabel: String
    abstract val developedByPrefix: String
    abstract val developerName: String
    abstract val offlineTagline: String
    abstract val followOnFacebookTitle: String
    abstract val followOnFacebookSubtitle: String
    abstract val contactSupportTitle: String
    abstract val contactSupportSubtitle: String
    abstract val shareAppTitle: String
    abstract val shareAppSubtitle: String
    abstract val shareAppText: String
    abstract val shareAppChooserTitle: String
    abstract val privacyPolicyTitle: String
    abstract val privacyPolicySubtitle: String
    abstract val privacyDisclaimerHeading: String
    abstract val privacyDisclaimerBody: String
    abstract val privacyDataHeading: String
    abstract val privacyDataBody: String
    abstract val privacyDeletionHeading: String
    abstract val privacyDeletionBody: String
    abstract val closeLabel: String
    abstract val externalAppUnavailable: String

    // Compact Settings Hub, Manage Account & Sync
    abstract val accountBadgeVerifiedShort: String
    abstract val accountBadgeQuickShort: String
    abstract val manageAccountTitle: String
    abstract val dangerZoneLabel: String
    abstract val syncNowAction: String
    abstract val syncingNowLabel: String
    abstract val syncResultUpToDate: String
    abstract val syncResultSynced: String
    abstract val syncResultOffline: String
    abstract val settingsGroupPreferences: String
    abstract val settingsGroupSecurityData: String
    abstract val settingsGroupInfoCommunity: String
    abstract val settingsRowCategoriesTitle: String
    abstract val settingsRowCategoriesSubtitle: String
    abstract val settingsRowAppearanceTitle: String
    abstract val settingsRowLanguageTitle: String
    abstract val settingsRowSecurityTitle: String
    abstract val securityStatusOff: String
    abstract val securityStatusPin: String
    abstract val securityStatusPinBiometric: String
    abstract val settingsRowBackupTitle: String
    abstract val settingsRowBackupSubtitle: String
    abstract val settingsRowAboutTitle: String
    abstract val settingsRowAboutSubtitle: String

    // Native Fingerprint / Biometric Lock
    abstract val biometricUnlockTitle: String
    abstract val biometricUnlockSubtitleOn: String
    abstract val biometricUnlockSubtitleOff: String
    abstract val biometricRequiresPinHint: String
    abstract val biometricEnabledSnackbar: String
    abstract val biometricDisabledSnackbar: String
    abstract val biometricPromptTitle: String
    abstract val biometricPromptSubtitle: String
    abstract val biometricPromptUsePin: String
    abstract val biometricKeypadAction: String

    fun spentOfIncome(percent: Int): String = when (language) {
        AppLanguage.EN -> "$percent% of monthly income spent"
        AppLanguage.BN -> "মাসিক আয়ের $percent% খরচ হয়েছে"
    }

    fun entriesCount(count: Int): String = when (language) {
        AppLanguage.EN -> "$count ${if (count == 1) "entry" else "entries"}"
        AppLanguage.BN -> "$count টি এন্ট্রি"
    }

    fun ledgerEntriesCount(count: Int): String = when (language) {
        AppLanguage.EN -> "$count ledger ${if (count == 1) "entry" else "entries"}"
        AppLanguage.BN -> "মোট $count টি লেনদেন"
    }

    fun owesYou(formattedAmount: String): String = when (language) {
        AppLanguage.EN -> "Owes you $formattedAmount"
        AppLanguage.BN -> "পাবো $formattedAmount"
    }

    fun youOwe(formattedAmount: String): String = when (language) {
        AppLanguage.EN -> "You owe $formattedAmount"
        AppLanguage.BN -> "দিবো $formattedAmount"
    }

    fun personOwesYouHeader(name: String): String = when (language) {
        AppLanguage.EN -> "$name owes you"
        AppLanguage.BN -> "$name এর কাছে পাবো"
    }

    fun youOwePersonHeader(name: String): String = when (language) {
        AppLanguage.EN -> "You owe $name"
        AppLanguage.BN -> "$name কে দিবো"
    }

    fun personCurrentlyOwes(name: String, formattedAmount: String): String = when (language) {
        AppLanguage.EN -> "$name currently owes you $formattedAmount"
        AppLanguage.BN -> "$name এর কাছে বর্তমানে $formattedAmount পাওনা আছে"
    }

    fun youCurrentlyOwe(name: String, formattedAmount: String): String = when (language) {
        AppLanguage.EN -> "You currently owe $name $formattedAmount"
        AppLanguage.BN -> "$name কে বর্তমানে $formattedAmount দিতে হবে"
    }

    fun updatedOn(shortDate: String): String = when (language) {
        AppLanguage.EN -> "Updated $shortDate"
        AppLanguage.BN -> "আপডেট $shortDate"
    }

    fun dueOn(shortDate: String): String = when (language) {
        AppLanguage.EN -> "• Due $shortDate"
        AppLanguage.BN -> "• তারিখ $shortDate"
    }

    fun dateWithValue(dateLabelValue: String): String = when (language) {
        AppLanguage.EN -> "Date: $dateLabelValue"
        AppLanguage.BN -> "তারিখ: $dateLabelValue"
    }

    fun settleConfirmBody(name: String, formattedAmount: String, theyOwe: Boolean): String = when (language) {
        AppLanguage.EN -> if (theyOwe) {
            "Record a full repayment of $formattedAmount received from $name to settle this balance?"
        } else {
            "Record a full repayment of $formattedAmount paid to $name to settle this balance?"
        }
        AppLanguage.BN -> if (theyOwe) {
            "$name এর কাছ থেকে $formattedAmount বুঝে নিয়ে হিসাব সম্পূর্ণ পরিশোধ করবেন?"
        } else {
            "$name কে $formattedAmount পরিশোধ করে হিসাব শেষ করবেন?"
        }
    }

    fun deletePersonTitle(name: String): String = when (language) {
        AppLanguage.EN -> "Delete $name's Ledger?"
        AppLanguage.BN -> "$name এর হিসাব মুছে ফেলবেন?"
    }

    fun deletePersonBody(name: String, count: Int): String = when (language) {
        AppLanguage.EN -> "This will permanently remove $name and all $count entries."
        AppLanguage.BN -> "$name এবং তার সকল $count টি লেনদেন স্থায়ীভাবে মুছে যাবে।"
    }

    fun deleteEntryBody(formattedAmount: String): String = when (language) {
        AppLanguage.EN -> "Remove this $formattedAmount entry from the timeline?"
        AppLanguage.BN -> "$formattedAmount টাকার এই এন্ট্রিটি মুছে ফেলবেন?"
    }

    fun deleteCategoryTitle(name: String): String = when (language) {
        AppLanguage.EN -> "Delete \"$name\"?"
        AppLanguage.BN -> "\"$name\" মুছে ফেলবেন?"
    }

    fun signOutConfirmBody(accountLabel: String): String = when (language) {
        AppLanguage.EN -> "Sign out of $accountLabel? Your synced data remains safely stored in the cloud and you can log in anytime or switch accounts."
        AppLanguage.BN -> "$accountLabel থেকে সাইন আউট করবেন? আপনার সব তথ্য ক্লাউডে নিরাপদে সংরক্ষিত থাকবে এবং যেকোনো সময় আবার লগইন করতে পারবেন।"
    }

    fun restoreCategoriesCount(count: Int): String = when (language) {
        AppLanguage.EN -> "• Categories: $count"
        AppLanguage.BN -> "• ক্যাটাগরি: $count টি"
    }

    fun restoreTransactionsCount(count: Int): String = when (language) {
        AppLanguage.EN -> "• Transactions: $count"
        AppLanguage.BN -> "• লেনদেন: $count টি"
    }

    fun restoreLoansCount(people: Int, entries: Int): String = when (language) {
        AppLanguage.EN -> "• Loan People: $people ($entries entries)"
        AppLanguage.BN -> "• ধার-দেনা: $people জন ($entries টি এন্ট্রি)"
    }

    fun restoreExportedAt(ts: String): String = when (language) {
        AppLanguage.EN -> "Exported: $ts"
        AppLanguage.BN -> "এক্সপোর্টের সময়: $ts"
    }

    fun backupExportedMsg(txCount: Int, loanCount: Int): String = when (language) {
        AppLanguage.EN -> "Backup exported ($txCount transactions, $loanCount loan ledgers)"
        AppLanguage.BN -> "ব্যাকআপ এক্সপোর্ট হয়েছে ($txCount টি লেনদেন, $loanCount জন ধার-দেনা)"
    }

    fun backupExportFailed(reason: String): String = when (language) {
        AppLanguage.EN -> "Export failed: $reason"
        AppLanguage.BN -> "এক্সপোর্ট ব্যর্থ হয়েছে: $reason"
    }

    fun csvExportedMsg(rows: Int): String = when (language) {
        AppLanguage.EN -> "Spreadsheet exported ($rows rows)"
        AppLanguage.BN -> "স্প্রেডশিট এক্সপোর্ট হয়েছে ($rows টি সারি)"
    }

    fun csvExportFailed(reason: String): String = when (language) {
        AppLanguage.EN -> "CSV export failed: $reason"
        AppLanguage.BN -> "CSV এক্সপোর্ট ব্যর্থ হয়েছে: $reason"
    }

    fun invalidBackupMsg(reason: String): String = when (language) {
        AppLanguage.EN -> "Invalid backup file: $reason"
        AppLanguage.BN -> "ব্যাকআপ ফাইলটি সঠিক নয়: $reason"
    }

    fun fileReadErrorMsg(reason: String): String = when (language) {
        AppLanguage.EN -> "Could not read file: $reason"
        AppLanguage.BN -> "ফাইলটি পড়া যায়নি: $reason"
    }

    fun restoredSuccessMsg(txCount: Int, loanCount: Int): String = when (language) {
        AppLanguage.EN -> "Restored $txCount transactions & $loanCount loan ledgers"
        AppLanguage.BN -> "$txCount টি লেনদেন ও $loanCount জন ধার-দেনার হিসাব রিস্টোর হয়েছে"
    }

    fun friendlyDateHeader(iso: String): String {
        if (iso == DateUtils.todayIso()) return today
        if (iso == DateUtils.yesterdayIso()) return yesterday
        return DateUtils.formatFriendlyDateHeader(iso)
    }

    fun categoryDisplayName(category: CategoryEntity?): String {
        if (category == null) return if (language == AppLanguage.BN) "অন্যান্য" else "Other"
        return categoryDisplayName(category.name, category.isDefault)
    }

    fun categoryDisplayName(name: String, isDefault: Boolean): String {
        if (language == AppLanguage.EN) return name
        if (!isDefault) return name
        return DEFAULT_CATEGORY_BN_MAP[name] ?: name
    }

    fun breakdownDisplayName(name: String): String {
        if (language == AppLanguage.EN) return name
        return DEFAULT_CATEGORY_BN_MAP[name] ?: name
    }

    fun resendCooldownLabel(seconds: Int): String = when (language) {
        AppLanguage.EN -> "Resend in ${seconds}s"
        AppLanguage.BN -> "আবার পাঠান (${seconds} সে.)"
    }

    fun searchResultsCount(count: Int): String = when (language) {
        AppLanguage.EN -> "$count ${if (count == 1) "match" else "matches"} across all months"
        AppLanguage.BN -> "সব মাস মিলিয়ে $count টি ফলাফল"
    }

    fun loanStatementTitle(personName: String): String = when (language) {
        AppLanguage.EN -> "Takar Hisab Loan Statement — $personName"
        AppLanguage.BN -> "টাকার হিসাব ধার-দেনার হিসাব — $personName"
    }

    fun loanStatementSummaryLine(personName: String, netBalance: Double, formattedAbs: String): String = when (language) {
        AppLanguage.EN -> when {
            netBalance >= 0.005 -> "Remaining Balance: $personName owes you $formattedAbs"
            netBalance <= -0.005 -> "Remaining Balance: You owe $personName $formattedAbs"
            else -> "Remaining Balance: Settled ($formattedAbs)"
        }
        AppLanguage.BN -> when {
            netBalance >= 0.005 -> "বাকি হিসাব: $personName এর কাছে পাবো $formattedAbs"
            netBalance <= -0.005 -> "বাকি হিসাব: $personName কে দিবো $formattedAbs"
            else -> "বাকি হিসাব: পরিশোধিত ($formattedAbs)"
        }
    }

    fun loanStatementRecentHeader(): String = when (language) {
        AppLanguage.EN -> "Recent Entries:"
        AppLanguage.BN -> "সাম্প্রতিক লেনদেন:"
    }

    fun loanStatementFooter(): String = when (language) {
        AppLanguage.EN -> "Tracked with Takar Hisab"
        AppLanguage.BN -> "টাকার হিসাব অ্যাপ থেকে শেয়ার করা হয়েছে"
    }

    fun authErrorMessage(key: AuthErrorKey): String = when (language) {
        AppLanguage.EN -> when (key) {
            AuthErrorKey.USERNAME_EMPTY -> "Please enter a username."
            AuthErrorKey.USERNAME_SPACES -> "Username cannot contain spaces."
            AuthErrorKey.USERNAME_TOO_SHORT -> "Username must be at least 3 characters."
            AuthErrorKey.USERNAME_TOO_LONG -> "Username must be 20 characters or fewer."
            AuthErrorKey.USERNAME_INVALID_CHARS -> "Use only lowercase letters, numbers, and underscores."
            AuthErrorKey.EMAIL_EMPTY -> "Please enter your email address."
            AuthErrorKey.EMAIL_INVALID -> "Please enter a valid email address."
            AuthErrorKey.IDENTIFIER_EMPTY -> "Please enter your username or email."
            AuthErrorKey.PASSWORD_EMPTY -> "Please enter a password."
            AuthErrorKey.PASSWORD_TOO_SHORT -> "Password must be at least 6 characters."
            AuthErrorKey.USERNAME_TAKEN -> "Username is already taken."
            AuthErrorKey.EMAIL_TAKEN -> "An account with this email already exists."
            AuthErrorKey.INVALID_CREDENTIALS -> "Incorrect username, email, or password."
            AuthErrorKey.INVALID_FORMAT -> "Invalid account or password format."
            AuthErrorKey.NO_INTERNET -> "No internet connection. Please check your network and try again."
            AuthErrorKey.TOO_MANY_ATTEMPTS -> "Too many attempts. Please wait a moment and try again."
            AuthErrorKey.CREATE_FAILED -> "Could not create account. Please try again."
            AuthErrorKey.LOGIN_FAILED -> "Could not sign in. Please try again."
            AuthErrorKey.RESET_EMAIL_ONLY -> "Password reset is only available for verified email accounts. Enter your email address to reset."
            AuthErrorKey.RESET_FAILED -> "Could not send password reset email. Please check the email and try again."
            AuthErrorKey.EMAIL_NOT_VERIFIED_YET -> "Your email is not verified yet. Please tap the link in your inbox (or spam folder) and try again."
            AuthErrorKey.RESEND_FAILED -> "Could not resend verification email right now. Please wait and try again."
            AuthErrorKey.DELETE_WRONG_PASSWORD -> "Incorrect password. Please re-enter your current password to confirm deletion."
            AuthErrorKey.DELETE_FAILED -> "Could not delete account right now. Check your internet connection and try again."
        }
        AppLanguage.BN -> when (key) {
            AuthErrorKey.USERNAME_EMPTY -> "অনুগ্রহ করে একটি ইউজারনেম লিখুন।"
            AuthErrorKey.USERNAME_SPACES -> "ইউজারনেমে কোনো স্পেস ব্যবহার করা যাবে না।"
            AuthErrorKey.USERNAME_TOO_SHORT -> "ইউজারনেম কমপক্ষে ৩ অক্ষরের হতে হবে।"
            AuthErrorKey.USERNAME_TOO_LONG -> "ইউজারনেম সর্বোচ্চ ২০ অক্ষরের হতে পারবে।"
            AuthErrorKey.USERNAME_INVALID_CHARS -> "শুধুমাত্র ছোট হাতের ইংরেজি অক্ষর, সংখ্যা ও আন্ডারস্কোর (_) ব্যবহার করুন।"
            AuthErrorKey.EMAIL_EMPTY -> "অনুগ্রহ করে আপনার ইমেইল ঠিকানা লিখুন।"
            AuthErrorKey.EMAIL_INVALID -> "সঠিক ইমেইল ঠিকানা লিখুন।"
            AuthErrorKey.IDENTIFIER_EMPTY -> "অনুগ্রহ করে ইউজারনেম বা ইমেইল লিখুন।"
            AuthErrorKey.PASSWORD_EMPTY -> "অনুগ্রহ করে পাসওয়ার্ড লিখুন।"
            AuthErrorKey.PASSWORD_TOO_SHORT -> "পাসওয়ার্ড কমপক্ষে ৬ অক্ষরের হতে হবে।"
            AuthErrorKey.USERNAME_TAKEN -> "এই ইউজারনেমটি ইতিমধ্যেই নেওয়া হয়েছে।"
            AuthErrorKey.EMAIL_TAKEN -> "এই ইমেইল দিয়ে ইতিমধ্যেই অ্যাকাউন্ট খোলা আছে।"
            AuthErrorKey.INVALID_CREDENTIALS -> "ইউজারনেম, ইমেইল বা পাসওয়ার্ড সঠিক নয়।"
            AuthErrorKey.INVALID_FORMAT -> "অ্যাকাউন্ট বা পাসওয়ার্ডের ফরম্যাট সঠিক নয়।"
            AuthErrorKey.NO_INTERNET -> "ইন্টারনেট সংযোগ নেই। নেটওয়ার্ক চেক করে আবার চেষ্টা করুন।"
            AuthErrorKey.TOO_MANY_ATTEMPTS -> "অনেকবার চেষ্টা করা হয়েছে। কিছুক্ষণ পর আবার চেষ্টা করুন।"
            AuthErrorKey.CREATE_FAILED -> "অ্যাকাউন্ট তৈরি করা যায়নি। আবার চেষ্টা করুন।"
            AuthErrorKey.LOGIN_FAILED -> "লগইন করা যায়নি। আবার চেষ্টা করুন।"
            AuthErrorKey.RESET_EMAIL_ONLY -> "পাসওয়ার্ড রিসেট শুধুমাত্র ইমেইল অ্যাকাউন্টের জন্য প্রযোজ্য। অনুগ্রহ করে আপনার ইমেইল লিখুন।"
            AuthErrorKey.RESET_FAILED -> "পাসওয়ার্ড রিসেট ইমেইল পাঠানো যায়নি। ইমেইল চেক করে আবার চেষ্টা করুন।"
            AuthErrorKey.EMAIL_NOT_VERIFIED_YET -> "আপনার ইমেইল এখনো ভেরিফাই হয়নি। ইনবক্স (বা স্প্যাম ফোল্ডার) থেকে লিংকে ট্যাপ করে আবার চেষ্টা করুন।"
            AuthErrorKey.RESEND_FAILED -> "ভেরিফিকেশন ইমেইল পাঠানো যায়নি। একটু পরে আবার চেষ্টা করুন।"
            AuthErrorKey.DELETE_WRONG_PASSWORD -> "পাসওয়ার্ড সঠিক নয়। অ্যাকাউন্ট ডিলিট করতে বর্তমান পাসওয়ার্ড দিন।"
            AuthErrorKey.DELETE_FAILED -> "অ্যাকাউন্ট ডিলিট করা যায়নি। ইন্টারনেট সংযোগ চেক করে আবার চেষ্টা করুন।"
        }
    }

    companion object {
        private val DEFAULT_CATEGORY_BN_MAP: Map<String, String> = mapOf(
            "Food" to "খাবার",
            "Transport" to "যাতায়াত",
            "Rent" to "বাসা ভাড়া",
            "Bills" to "বিল",
            "Shopping" to "শপিং",
            "Health" to "চিকিৎসা",
            "Mobile & Net" to "মোবাইল ও নেট",
            "Family" to "পরিবার",
            "Fun" to "বিনোদন",
            "Education" to "শিক্ষা",
            "Other" to "অন্যান্য",
            "Salary" to "বেতন",
            "Business" to "ব্যবসা",
            "Freelance" to "ফ্রিল্যান্সিং",
            "Gift" to "উপহার"
        )

        fun banglaNameForDefault(englishName: String): String? = DEFAULT_CATEGORY_BN_MAP[englishName]
    }
}

@Immutable
object EnglishStrings : AppStrings() {
    override val language = AppLanguage.EN
    override val appName = "Takar Hisab"
    override val navHome = "Home"
    override val navStats = "Stats"
    override val navLoans = "Loans"
    override val navSettings = "Settings"

    override val expenses = "Expenses"
    override val income = "Income"
    override val save = "Save"
    override val cancel = "Cancel"
    override val delete = "Delete"
    override val edit = "Edit"
    override val undo = "Undo"
    override val confirm = "Confirm"
    override val apply = "Apply"
    override val today = "Today"
    override val yesterday = "Yesterday"
    override val pickDate = "Pick Date"
    override val previousPeriod = "Previous period"
    override val nextPeriod = "Next period"
    override val back = "Back"
    override val optional = "Optional"
    override val full = "Full"
    override val dateLabel = "Date"
    override val dueDateLabel = "Due Date"
    override val clearDueDate = "Clear"
    override val selectedLabel = "Selected"

    override val authSubtitle = "Personal expense & loan ledger synced safely across devices"
    override val authLogin = "Login"
    override val authCreateAccount = "Create Account"
    override val authUsernameOrEmailLabel = "Username or Email"
    override val authUsernameOrEmailPlaceholder = "munna or you@example.com"
    override val authEmailLabel = "Email Address"
    override val authEmailPlaceholder = "you@example.com"
    override val authUsernameLabel = "Username"
    override val authUsernamePlaceholder = "e.g., munna"
    override val authUsernameHint = "3–20 chars: lowercase letters, numbers, underscores"
    override val authPasswordLabel = "Password"
    override val authPasswordPlaceholder = "Minimum 6 characters"
    override val authSigningIn = "Signing in..."
    override val authCreatingAccount = "Creating account..."
    override val authShowPassword = "Show password"
    override val authHidePassword = "Hide password"
    override val authForgotPassword = "Forgot Password?"
    override val authResetDialogTitle = "Reset Password"
    override val authResetDialogSubtitle = "Enter the email address linked to your account. We'll send a password reset link."
    override val authSendResetLink = "Send Reset Link"
    override val authResetSentMessage = "Password reset email sent! Check your inbox or spam folder."
    override val authSignupModeEmail = "Email (Verified)"
    override val authSignupModeQuick = "Quick (Username)"
    override val authQuickAccountWarning = "No email needed, but password cannot be recovered if forgotten."
    override val authVerifyTitle = "Verify Your Email"
    override val authVerifySubtitle = "We sent a verification link to your email. Tap the link in your inbox, then press Continue below."
    override val authVerifyContinueButton = "I've Verified — Continue"
    override val authVerifyChecking = "Checking verification..."
    override val authResendEmail = "Resend Email"
    override val authResendSuccess = "Verification email sent again! Check your inbox or spam folder."
    override val authChangeAccount = "Change Account"
    override val cloudOfflineTagline = "Works offline • Syncs securely to Cloud Firestore"

    override val remainingBalance = "Remaining Balance"
    override val addExpense = "Add Expense"
    override val addIncome = "Add Income"
    override val editExpense = "Edit Expense"
    override val editIncome = "Edit Income"
    override val noIncomeLogged = "No income logged this month"
    override val emptyExpensesTitle = "No expenses this month"
    override val emptyExpensesSubtitle = "Tap + Add Expense below to log your first spending entry."
    override val emptyIncomeTitle = "No income this month"
    override val emptyIncomeSubtitle = "Tap + Add Income below to log salary, business, or freelance income."
    override val transactionDeleted = "Transaction deleted"
    override val noteHintExpense = "What was this for?"
    override val noteHintIncome = "Source of income"
    override val categoryLabel = "Category"
    override val newCategoryChip = "+ New"
    override val searchTransactionsAction = "Search transactions"
    override val searchPlaceholder = "Search notes or categories (all months)..."
    override val searchCloseAction = "Close search"
    override val searchEmptyTitle = "No matching transactions"
    override val searchEmptySubtitle = "Try a different note or category keyword."
    override val syncStatusSynced = "Synced with cloud"
    override val syncStatusOffline = "Saved offline locally"

    override val statsTitle = "Analytics"
    override val timeframeWeekly = "Weekly"
    override val timeframeMonthly = "Monthly"
    override val timeframeAnnual = "Annual"
    override val timeframeCustom = "Custom"
    override val netSavings = "Net Savings"
    override val savingsRate = "Savings Rate"
    override val categoryBreakdown = "Category Breakdown"
    override val totalExpense = "Total Expense"
    override val totalIncome = "Total Income"
    override val noStatsTitle = "Nothing to chart yet"
    override val noStatsSubtitle = "Log income or expenses in this period to view charts."
    override val fromLabel = "From"
    override val toLabel = "To"

    override val loansTitle = "Lend & Borrow"
    override val youWillGet = "You'll Get"
    override val youWillGive = "You'll Give"
    override val filterActive = "Active"
    override val filterToGet = "To Get"
    override val filterToGive = "To Give"
    override val filterSettled = "Settled"
    override val addLoanEntry = "Add Entry"
    override val iLentLabel = "I Lent (You'll Get)"
    override val iBorrowedLabel = "I Borrowed (You'll Give)"
    override val personNameLabel = "Person's Name"
    override val personNameHint = "Select below or type a new name"
    override val loanNoteHint = "Optional note (e.g., Dinner split, Urgent cash)"
    override val recordRepayment = "Record Repayment"
    override val markSettled = "Mark Settled"
    override val settledLabel = "Settled"
    override val balanceSettled = "Balance Settled"
    override val emptyLoansTitle = "No loan records here"
    override val emptyLoansSubtitle = "Tap + Add Entry to keep a personal note of money lent or borrowed."
    override val settleConfirmTitle = "Mark as Settled?"
    override val timelineLabel = "Timeline"
    override val youLent = "You Lent"
    override val youBorrowed = "You Borrowed"
    override val repaymentReceived = "Repayment Received"
    override val repaymentPaid = "Repayment Paid"
    override val theyPaidMe = "They Paid Me"
    override val iPaidThem = "I Paid Them"
    override val repaymentNoteHint = "Note (e.g., Partial bKash transfer)"
    override val deleteEntryTitle = "Delete Entry?"
    override val ledgerFallbackTitle = "Ledger"
    override val shareStatementAction = "Share statement"
    override val shareStatementChooserTitle = "Share Loan Statement"

    override val settingsTitle = "Settings"
    override val signedInAs = "Signed in as"
    override val accountBadgeVerifiedEmail = "Verified Email"
    override val accountBadgeQuick = "Quick Account"
    override val cloudSyncActive = "Cloud Sync Active"
    override val signOut = "Sign Out"
    override val signOutConfirmTitle = "Sign Out?"
    override val deleteAccountButton = "Delete Account & All Data"
    override val deleteAccountStep1Title = "Delete Account Permanently?"
    override val deleteAccountStep1Body = "This will permanently erase your Takar Hisab account along with all transactions, categories, and loan records from the cloud and this device. This action cannot be undone."
    override val deleteAccountStep2Title = "Confirm Your Password"
    override val deleteAccountStep2Body = "For your security, re-enter your password to permanently delete your account and all data."
    override val deleteAccountContinue = "Continue"
    override val deleteAccountPermanentAction = "Delete Permanently"
    override val deleteAccountDeleting = "Deleting account..."
    override val securitySection = "Security"
    override val appLockPinTitle = "App Lock (4-Digit PIN)"
    override val appLockPinSubtitleOn = "PIN required on launch & resume"
    override val appLockPinSubtitleOff = "Protect your ledger with a 4-digit PIN"
    override val changePinAction = "Change PIN"
    override val pinEnterTitle = "Enter Takar Hisab PIN"
    override val pinEnterSubtitle = "Enter your 4-digit PIN to unlock"
    override val pinCreateTitle = "Set 4-Digit PIN"
    override val pinCreateSubtitle = "Choose a 4-digit PIN for quick privacy"
    override val pinConfirmTitle = "Confirm 4-Digit PIN"
    override val pinConfirmSubtitle = "Re-enter your 4-digit PIN to confirm"
    override val pinDisableTitle = "Disable App Lock"
    override val pinDisableSubtitle = "Enter your current 4-digit PIN to turn off lock"
    override val pinIncorrectError = "Incorrect PIN. Try again."
    override val pinMismatchError = "PINs didn't match. Try again."
    override val pinEnabledSnackbar = "4-Digit PIN lock enabled"
    override val pinDisabledSnackbar = "App Lock disabled"
    override val pinBackspaceAction = "Delete digit"
    override val manageCategories = "Manage Categories"
    override val manageCategoriesSubtitle = "Edit, reorder, or create custom icons & colors"
    override val appearanceSection = "Appearance & Preferences"
    override val languageLabel = "Language"
    override val themeLabel = "Theme"
    override val themeSystem = "System"
    override val themeLight = "Light"
    override val themeDark = "Dark"
    override val themeColorLabel = "Theme Color (Logo Inspired)"
    override val customColorTitle = "Custom Color"
    override val accentColorLabel = "Accent Color"
    override val accentTeal = "Teal"
    override val accentIndigo = "Indigo"
    override val accentSky = "Sky"
    override val accentViolet = "Violet"
    override val customColorLabel = "Custom Color"
    override val customColorHint = "Enter a 6-digit HEX code (e.g. #00D4AA)"
    override val customColorDialogTitle = "Custom Accent Color"
    override val customColorHexLabel = "6-Digit HEX Code"
    override val customColorHexError = "Enter a valid 6-digit HEX code (e.g., #00D4AA)"
    override val customColorLivePreview = "Live Preview"
    override val customColorInvalidHex = "Invalid HEX"
    override val customColorExample = "Example: #00D4AA, #F59E0B, #EC4899"
    override val currencyLabel = "Currency Symbol"
    override val customCurrencyLabel = "Custom"
    override val customCurrencyDialogTitle = "Custom Currency Symbol"
    override val customCurrencyPlaceholder = "e.g., ৳, Tk, AED"
    override val backupSection = "Local Backup & Export"
    override val backupSectionSubtitle = "Human-readable files ready for PC, Excel, or AI analysis."
    override val exportJson = "Export Full Backup (.json)"
    override val exportJsonSubtitle = "All categories, transactions & loans in clean JSON"
    override val restoreJson = "Restore from Backup (.json)"
    override val restoreJsonSubtitle = "Import and validate a previously exported backup"
    override val exportCsv = "Export Spreadsheet (.csv)"
    override val exportCsvSubtitle = "Open directly in Excel or Google Sheets"
    override val restoreDialogTitle = "Restore Backup?"
    override val restoreDialogBody = "This will replace your current data with this backup:"
    override val restoreButton = "Restore"
    override val addCategory = "Add Category"
    override val editCategory = "Edit Category"
    override val categoryNameLabel = "Category Name"
    override val categoryNamePlaceholder = "e.g., Groceries, Bonus"
    override val iconOrEmojiLabel = "Icon or Emoji"
    override val iconsTab = "Icons"
    override val emojiTab = "Emoji"
    override val emojiPlaceholder = "Type any emoji (e.g., 🧋)"
    override val colorSwatchLabel = "Color"
    override val deleteCategoryBody = "Existing transactions using this category will stay in your history as \"Other\"."

    override val aboutSection = "About & Community"
    override val appVersionLabel = "v1.0.0"
    override val developedByPrefix = "Developed by"
    override val developerName = "Munna Ahmed"
    override val offlineTagline = "Offline-First • Cloud Synced"
    override val followOnFacebookTitle = "Follow on Facebook"
    override val followOnFacebookSubtitle = "Connect with Munna Ahmed for updates & feedback"
    override val contactSupportTitle = "Contact Support"
    override val contactSupportSubtitle = "msdmunna77@gmail.com"
    override val shareAppTitle = "Share App"
    override val shareAppSubtitle = "Invite friends to track expenses cleanly with Takar Hisab"
    override val shareAppText = "Check out Takar Hisab — a fast, clean personal expense & loan ledger app with English & Bangla support!"
    override val shareAppChooserTitle = "Share Takar Hisab"
    override val privacyPolicyTitle = "Privacy Policy & Terms"
    override val privacyPolicySubtitle = "Personal ledger disclaimer & data privacy"
    override val privacyDisclaimerHeading = "1. Personal Ledger Only (Non-Fintech Disclaimer)"
    override val privacyDisclaimerBody = "Takar Hisab is strictly a personal expense tracker and manual note-taking ledger. It is NOT a bank, digital wallet, payment processor, or money-lending financial service. No real money transfers, loans, interest calculations, or financial transactions are ever processed through this app."
    override val privacyDataHeading = "2. Data Ownership & Privacy"
    override val privacyDataBody = "Your entries are stored locally on your device for instant offline access and synced privately under your isolated Firebase account. We never sell, rent, or share your personal financial notes with any third parties or advertisers. Your optional 4-digit PIN is stored only as a local cryptographic hash."
    override val privacyDeletionHeading = "3. Export & Permanent Deletion"
    override val privacyDeletionBody = "You remain in full control of your data at all times. You can export your entire history in JSON or CSV format anytime, or permanently delete your account and all cloud/local records directly from Settings > Account."
    override val closeLabel = "Close"
    override val externalAppUnavailable = "No app found to handle this link."

    override val accountBadgeVerifiedShort = "Verified"
    override val accountBadgeQuickShort = "Quick"
    override val manageAccountTitle = "Manage Account"
    override val dangerZoneLabel = "Danger Zone"
    override val syncNowAction = "Sync Now"
    override val syncingNowLabel = "Syncing..."
    override val syncResultUpToDate = "Already up to date"
    override val syncResultSynced = "Synced with cloud"
    override val syncResultOffline = "Offline — changes saved locally"
    override val settingsGroupPreferences = "Preferences"
    override val settingsGroupSecurityData = "Security & Data"
    override val settingsGroupInfoCommunity = "Info & Community"
    override val settingsRowCategoriesTitle = "Categories"
    override val settingsRowCategoriesSubtitle = "Manage expense & income categories"
    override val settingsRowAppearanceTitle = "Appearance"
    override val settingsRowLanguageTitle = "Language"
    override val settingsRowSecurityTitle = "Security & App Lock"
    override val securityStatusOff = "Off"
    override val securityStatusPin = "PIN"
    override val securityStatusPinBiometric = "PIN & Fingerprint"
    override val settingsRowBackupTitle = "Backup & Export"
    override val settingsRowBackupSubtitle = "JSON Backup, Restore & CSV"
    override val settingsRowAboutTitle = "About, Support & Socials"
    override val settingsRowAboutSubtitle = "v1.0.0 • Developer, Privacy & Contact"

    override val biometricUnlockTitle = "Unlock with Fingerprint"
    override val biometricUnlockSubtitleOn = "Use fingerprint with 4-digit PIN backup"
    override val biometricUnlockSubtitleOff = "Unlock faster using your device fingerprint"
    override val biometricRequiresPinHint = "Set a 4-digit backup PIN first to enable fingerprint unlock"
    override val biometricEnabledSnackbar = "Fingerprint unlock enabled"
    override val biometricDisabledSnackbar = "Fingerprint unlock disabled"
    override val biometricPromptTitle = "Unlock Takar Hisab"
    override val biometricPromptSubtitle = "Verify your fingerprint to view your finances"
    override val biometricPromptUsePin = "Use PIN"
    override val biometricKeypadAction = "Unlock with fingerprint"
}

@Immutable
object BanglaStrings : AppStrings() {
    override val language = AppLanguage.BN
    override val appName = "টাকার হিসাব"
    override val navHome = "হোম"
    override val navStats = "রিপোর্ট"
    override val navLoans = "ধার-দেনা"
    override val navSettings = "সেটিংস"

    override val expenses = "ব্যয়"
    override val income = "আয়"
    override val save = "সেভ করুন"
    override val cancel = "বাতিল"
    override val delete = "মুছে ফেলুন"
    override val edit = "এডিট"
    override val undo = "ফিরিয়ে আনুন"
    override val confirm = "নিশ্চিত করুন"
    override val apply = "প্রয়োগ করুন"
    override val today = "আজ"
    override val yesterday = "গতকাল"
    override val pickDate = "তারিখ বাছুন"
    override val previousPeriod = "আগের সময়কাল"
    override val nextPeriod = "পরের সময়কাল"
    override val back = "ফিরে যান"
    override val optional = "ঐচ্ছিক"
    override val full = "সম্পূর্ণ"
    override val dateLabel = "তারিখ"
    override val dueDateLabel = "পরিশোধের তারিখ"
    override val clearDueDate = "মুছুন"
    override val selectedLabel = "নির্বাচিত"

    override val authSubtitle = "সব ডিভাইসে আয়-ব্যয় ও ধার-দেনার হিসাব নিরাপদে সিঙ্ক রাখুন"
    override val authLogin = "লগইন"
    override val authCreateAccount = "নতুন অ্যাকাউন্ট"
    override val authUsernameOrEmailLabel = "ইউজারনেম বা ইমেইল"
    override val authUsernameOrEmailPlaceholder = "munna বা name@gmail.com"
    override val authEmailLabel = "ইমেইল ঠিকানা"
    override val authEmailPlaceholder = "you@example.com"
    override val authUsernameLabel = "ইউজারনেম"
    override val authUsernamePlaceholder = "যেমন: munna"
    override val authUsernameHint = "৩–২০ অক্ষর: ছোট হাতের ইংরেজি অক্ষর, সংখ্যা ও আন্ডারস্কোর"
    override val authPasswordLabel = "পাসওয়ার্ড"
    override val authPasswordPlaceholder = "কমপক্ষে ৬ অক্ষরের পাসওয়ার্ড"
    override val authSigningIn = "লগইন হচ্ছে..."
    override val authCreatingAccount = "অ্যাকাউন্ট তৈরি হচ্ছে..."
    override val authShowPassword = "পাসওয়ার্ড দেখুন"
    override val authHidePassword = "পাসওয়ার্ড লুকান"
    override val authForgotPassword = "পাসওয়ার্ড ভুলে গেছেন?"
    override val authResetDialogTitle = "পাসওয়ার্ড রিসেট করুন"
    override val authResetDialogSubtitle = "আপনার অ্যাকাউন্টের ইমেইল লিখুন। আমরা পাসওয়ার্ড রিসেট করার লিংক পাঠাবো।"
    override val authSendResetLink = "রিসেট লিংক পাঠান"
    override val authResetSentMessage = "পাসওয়ার্ড রিসেট ইমেইল পাঠানো হয়েছে! ইনবক্স বা স্প্যাম ফোল্ডার চেক করুন।"
    override val authSignupModeEmail = "ইমেইল (ভেরিফাইড)"
    override val authSignupModeQuick = "দ্রুত (ইউজারনেম)"
    override val authQuickAccountWarning = "ইমেইল লাগবে না, তবে পাসওয়ার্ড ভুলে গেলে পুনরুদ্ধার করা যাবে না।"
    override val authVerifyTitle = "ইমেইল ভেরিফাই করুন"
    override val authVerifySubtitle = "আপনার ইমেইলে একটি ভেরিফিকেশন লিংক পাঠানো হয়েছে। ইনবক্সে লিংকটিতে ট্যাপ করে নিচের বাটনে ক্লিক করুন।"
    override val authVerifyContinueButton = "ভেরিফাই করেছি — এগিয়ে যান"
    override val authVerifyChecking = "ভেরিফিকেশন যাচাই হচ্ছে..."
    override val authResendEmail = "আবার ইমেইল পাঠান"
    override val authResendSuccess = "ভেরিফিকেশন ইমেইল আবার পাঠানো হয়েছে! ইনবক্স বা স্প্যাম চেক করুন।"
    override val authChangeAccount = "অন্য অ্যাকাউন্ট ব্যবহার করুন"
    override val cloudOfflineTagline = "অফলাইনেও চলে • ক্লাউডে নিরাপদে সিঙ্ক হয়"

    override val remainingBalance = "অবশিষ্ট ব্যালেন্স"
    override val addExpense = "খরচ যোগ করুন"
    override val addIncome = "আয় যোগ করুন"
    override val editExpense = "খরচ এডিট করুন"
    override val editIncome = "আয় এডিট করুন"
    override val noIncomeLogged = "এই মাসে কোনো আয় যোগ করা হয়নি"
    override val emptyExpensesTitle = "এই মাসে কোনো খরচ নেই"
    override val emptyExpensesSubtitle = "প্রথম খরচ লিখতে নিচের + খরচ যোগ করুন বাটনে ট্যাপ করুন।"
    override val emptyIncomeTitle = "এই মাসে কোনো আয় নেই"
    override val emptyIncomeSubtitle = "বেতন, ব্যবসা বা ফ্রিল্যান্সিং আয় লিখতে + আয় যোগ করুন ট্যাপ করুন।"
    override val transactionDeleted = "লেনদেন মুছে ফেলা হয়েছে"
    override val noteHintExpense = "কিসের জন্য খরচ হলো?"
    override val noteHintIncome = "আয়ের উৎস লিখুন"
    override val categoryLabel = "ক্যাটাগরি"
    override val newCategoryChip = "+ নতুন"
    override val searchTransactionsAction = "লেনদেন খুঁজুন"
    override val searchPlaceholder = "নোট বা ক্যাটাগরি দিয়ে খুঁজুন (সব মাস)..."
    override val searchCloseAction = "সার্চ বন্ধ করুন"
    override val searchEmptyTitle = "কোনো মিল পাওয়া যায়নি"
    override val searchEmptySubtitle = "অন্য কোনো নোট বা ক্যাটাগরির নাম দিয়ে খুঁজে দেখুন।"
    override val syncStatusSynced = "ক্লাউডের সাথে সিঙ্ক আছে"
    override val syncStatusOffline = "অফলাইনে লোকালি সেভ আছে"

    override val statsTitle = "রিপোর্ট ও বিশ্লেষণ"
    override val timeframeWeekly = "সাপ্তাহিক"
    override val timeframeMonthly = "মাসিক"
    override val timeframeAnnual = "বার্ষিক"
    override val timeframeCustom = "কাস্টম"
    override val netSavings = "নিট সঞ্চয়"
    override val savingsRate = "সঞ্চয়ের হার"
    override val categoryBreakdown = "খাত অনুযায়ী হিসাব"
    override val totalExpense = "মোট ব্যয়"
    override val totalIncome = "মোট আয়"
    override val noStatsTitle = "এখনো কোনো রিপোর্ট নেই"
    override val noStatsSubtitle = "চার্ট দেখতে এই সময়কালে আয় বা খরচ যোগ করুন।"
    override val fromLabel = "শুরু"
    override val toLabel = "শেষ"

    override val loansTitle = "ধার-দেনা"
    override val youWillGet = "পাবো"
    override val youWillGive = "দিবো"
    override val filterActive = "চলমান"
    override val filterToGet = "পাবো"
    override val filterToGive = "দিবো"
    override val filterSettled = "পরিশোধিত"
    override val addLoanEntry = "নতুন হিসাব"
    override val iLentLabel = "ধার দিয়েছি (পাবো)"
    override val iBorrowedLabel = "ধার নিয়েছি (দিবো)"
    override val personNameLabel = "ব্যক্তির নাম"
    override val personNameHint = "নিচ থেকে বেছে নিন বা নতুন নাম লিখুন"
    override val loanNoteHint = "নোট লিখুন (যেমন: খাওয়ার বিল, জরুরি টাকা)"
    override val recordRepayment = "আংশিক পরিশোধ"
    override val markSettled = "সম্পূর্ণ পরিশোধ"
    override val settledLabel = "পরিশোধিত"
    override val balanceSettled = "হিসাব পরিশোধিত"
    override val emptyLoansTitle = "কোনো ধার-দেনার হিসাব নেই"
    override val emptyLoansSubtitle = "ব্যক্তিগত ধার-দেনার নোট রাখতে + নতুন হিসাব ট্যাপ করুন।"
    override val settleConfirmTitle = "হিসাব পরিশোধ করবেন?"
    override val timelineLabel = "লেনদেনের তালিকা"
    override val youLent = "ধার দিয়েছেন"
    override val youBorrowed = "ধার নিয়েছেন"
    override val repaymentReceived = "ফেরত পেয়েছেন"
    override val repaymentPaid = "ফেরত দিয়েছেন"
    override val theyPaidMe = "ফেরত পেয়েছি"
    override val iPaidThem = "ফেরত দিয়েছি"
    override val repaymentNoteHint = "নোট (যেমন: বিকাশে আংশিক পরিশোধ)"
    override val deleteEntryTitle = "এন্ট্রি মুছে ফেলবেন?"
    override val ledgerFallbackTitle = "হিসাবের খাতা"
    override val shareStatementAction = "হিসাব শেয়ার করুন"
    override val shareStatementChooserTitle = "ধার-দেনার হিসাব শেয়ার করুন"

    override val settingsTitle = "সেটিংস"
    override val signedInAs = "লগইন করা অ্যাকাউন্ট"
    override val accountBadgeVerifiedEmail = "ভেরিফাইড ইমেইল"
    override val accountBadgeQuick = "কুইক অ্যাকাউন্ট"
    override val cloudSyncActive = "ক্লাউড সিঙ্ক চালু আছে"
    override val signOut = "সাইন আউট"
    override val signOutConfirmTitle = "সাইন আউট করবেন?"
    override val deleteAccountButton = "অ্যাকাউন্ট ও সব ডেটা ডিলিট করুন"
    override val deleteAccountStep1Title = "অ্যাকাউন্ট স্থায়ীভাবে ডিলিট করবেন?"
    override val deleteAccountStep1Body = "এতে আপনার টাকার হিসাব অ্যাকাউন্টসহ সকল আয়-ব্যয়, ক্যাটাগরি এবং ধার-দেনার হিসাব ক্লাউড ও এই ডিভাইস থেকে স্থায়ীভাবে মুছে যাবে। এটি আর ফিরিয়ে আনা যাবে না।"
    override val deleteAccountStep2Title = "পাসওয়ার্ড নিশ্চিত করুন"
    override val deleteAccountStep2Body = "নিরাপত্তার স্বার্থে অ্যাকাউন্ট ও সব তথ্য স্থায়ীভাবে ডিলিট করতে আপনার বর্তমান পাসওয়ার্ড লিখুন।"
    override val deleteAccountContinue = "এগিয়ে যান"
    override val deleteAccountPermanentAction = "স্থায়ীভাবে ডিলিট করুন"
    override val deleteAccountDeleting = "অ্যাকাউন্ট ডিলিট হচ্ছে..."
    override val securitySection = "নিরাপত্তা (Security)"
    override val appLockPinTitle = "অ্যাপ লক (৪-সংখ্যার পিন)"
    override val appLockPinSubtitleOn = "অ্যাপ ওপেন করার সময় পিন লাগবে"
    override val appLockPinSubtitleOff = "আপনার হিসাব ৪-সংখ্যার পিন দিয়ে সুরক্ষিত রাখুন"
    override val changePinAction = "পিন পরিবর্তন করুন"
    override val pinEnterTitle = "টাকার হিসাব পিন দিন"
    override val pinEnterSubtitle = "আনলক করতে ৪-সংখ্যার পিন লিখুন"
    override val pinCreateTitle = "৪-সংখ্যার পিন সেট করুন"
    override val pinCreateSubtitle = "গোপনীয়তার জন্য নতুন ৪-সংখ্যার পিন বেছে নিন"
    override val pinConfirmTitle = "পিন নিশ্চিত করুন"
    override val pinConfirmSubtitle = "নিশ্চিত করতে পিনটি আবার লিখুন"
    override val pinDisableTitle = "অ্যাপ লক বন্ধ করুন"
    override val pinDisableSubtitle = "লক বন্ধ করতে বর্তমান ৪-সংখ্যার পিন দিন"
    override val pinIncorrectError = "পিন সঠিক নয়। আবার চেষ্টা করুন।"
    override val pinMismatchError = "পিন মেলেনি। আবার চেষ্টা করুন।"
    override val pinEnabledSnackbar = "৪-সংখ্যার পিন লক চালু হয়েছে"
    override val pinDisabledSnackbar = "অ্যাপ লক বন্ধ করা হয়েছে"
    override val pinBackspaceAction = "অঙ্ক মুছুন"
    override val manageCategories = "ক্যাটাগরি ম্যানেজ করুন"
    override val manageCategoriesSubtitle = "ক্যাটাগরি এডিট করুন বা নতুন আইকন ও রঙ যোগ করুন"
    override val appearanceSection = "ডিজাইন ও পছন্দসমূহ"
    override val languageLabel = "ভাষা (Language)"
    override val themeLabel = "থিম"
    override val themeSystem = "সিস্টেম"
    override val themeLight = "লাইট"
    override val themeDark = "ডার্ক"
    override val themeColorLabel = "থিম কালার (লোগো কালারসমূহ)"
    override val customColorTitle = "কাস্টম কালার"
    override val accentColorLabel = "মূল রঙ (Accent)"
    override val accentTeal = "টিল"
    override val accentIndigo = "ইন্ডিগো"
    override val accentSky = "আকাশি"
    override val accentViolet = "বেগুনি"
    override val customColorLabel = "কাস্টম রঙ (HEX)"
    override val customColorHint = "৬ অক্ষরের HEX কোড দিন (যেমন: #00D4AA)"
    override val customColorDialogTitle = "কাস্টম মূল রঙ"
    override val customColorHexLabel = "৬-অক্ষরের HEX কোড"
    override val customColorHexError = "সঠিক ৬ অক্ষরের HEX কোড দিন (যেমন: #00D4AA)"
    override val customColorLivePreview = "লাইভ প্রিভিউ"
    override val customColorInvalidHex = "সঠিক HEX নয়"
    override val customColorExample = "উদাহরণ: #00D4AA, #F59E0B, #EC4899"
    override val currencyLabel = "মুদ্রার চিহ্ন"
    override val customCurrencyLabel = "কাস্টম"
    override val customCurrencyDialogTitle = "কাস্টম মুদ্রার চিহ্ন"
    override val customCurrencyPlaceholder = "যেমন: ৳, Tk, AED"
    override val backupSection = "ব্যাকআপ ও এক্সপোর্ট"
    override val backupSectionSubtitle = "কম্পিউটার, এক্সেল বা AI বিশ্লেষণের জন্য উপযোগী ফাইল।"
    override val exportJson = "সম্পূর্ণ ব্যাকআপ এক্সপোর্ট (.json)"
    override val exportJsonSubtitle = "সব ক্যাটাগরি, লেনদেন ও ধার-দেনা JSON ফাইলে"
    override val restoreJson = "ব্যাকআপ থেকে রিস্টোর (.json)"
    override val restoreJsonSubtitle = "আগের এক্সপোর্ট করা ব্যাকআপ ফাইল ফিরিয়ে আনুন"
    override val exportCsv = "এক্সেল স্প্রেডশিট এক্সপোর্ট (.csv)"
    override val exportCsvSubtitle = "সরাসরি Excel বা Google Sheets-এ ওপেন করুন"
    override val restoreDialogTitle = "ব্যাকআপ রিস্টোর করবেন?"
    override val restoreDialogBody = "আপনার বর্তমান তথ্যের পরিবর্তে এই ব্যাকআপটি রিস্টোর হবে:"
    override val restoreButton = "রিস্টোর করুন"
    override val addCategory = "নতুন ক্যাটাগরি"
    override val editCategory = "ক্যাটাগরি এডিট"
    override val categoryNameLabel = "ক্যাটাগরির নাম"
    override val categoryNamePlaceholder = "যেমন: বাজার, বোনাস"
    override val iconOrEmojiLabel = "আইকন বা ইমোজি"
    override val iconsTab = "আইকন"
    override val emojiTab = "ইমোজি"
    override val emojiPlaceholder = "যেকোনো ইমোজি লিখুন (যেমন: 🧋)"
    override val colorSwatchLabel = "রঙ"
    override val deleteCategoryBody = "এই ক্যাটাগরির আগের লেনদেনগুলো \"অন্যান্য\" হিসেবে থেকে যাবে।"

    override val aboutSection = "অ্যাপ পরিচিতি ও কমিউনিটি"
    override val appVersionLabel = "v1.0.0"
    override val developedByPrefix = "Developed by"
    override val developerName = "Munna Ahmed"
    override val offlineTagline = "অফলাইন-ফার্স্ট • ক্লাউড সিঙ্ক"
    override val followOnFacebookTitle = "ফেসবুকে ফলো করুন"
    override val followOnFacebookSubtitle = "আপডেট ও মতামতের জন্য Munna Ahmed-এর সাথে যুক্ত হোন"
    override val contactSupportTitle = "সাপোর্টে যোগাযোগ করুন"
    override val contactSupportSubtitle = "msdmunna77@gmail.com"
    override val shareAppTitle = "অ্যাপ শেয়ার করুন"
    override val shareAppSubtitle = "বন্ধুদের সাথে টাকার হিসাব শেয়ার করুন"
    override val shareAppText = "টাকার হিসাব ব্যবহার করে দেখুন — বাংলা ও ইংরেজিতে সহজ এবং দ্রুত আয়-ব্যয় ও ধার-দেনার হিসাব রাখার অ্যাপ!"
    override val shareAppChooserTitle = "টাকার হিসাব শেয়ার করুন"
    override val privacyPolicyTitle = "প্রাইভেসি পলিসি ও শর্তাবলী"
    override val privacyPolicySubtitle = "ব্যক্তিগত হিসাবের ডিসক্লেইমার ও তথ্য সুরক্ষা"
    override val privacyDisclaimerHeading = "১. শুধুমাত্র ব্যক্তিগত হিসাবের খাতা (নন-ফিনটেক ডিসক্লেইমার)"
    override val privacyDisclaimerBody = "টাকার হিসাব শুধুমাত্র একটি ব্যক্তিগত আয়-ব্যয় ও নোট রাখার হিসাবের খাতা। এটি কোনো ব্যাংক, মোবাইল ওয়ালেট, পেমেন্ট গেটওয়ে বা ঋণ প্রদানকারী আর্থিক প্রতিষ্ঠান নয়। এই অ্যাপের মাধ্যমে কোনো আসল টাকা লেনদেন, ট্রান্সফার বা ঋণ আদান-প্রদান করা হয় না।"
    override val privacyDataHeading = "২. তথ্যের মালিকানা ও গোপনীয়তা"
    override val privacyDataBody = "আপনার সব হিসাব দ্রুত অফলাইন ব্যবহারের জন্য ডিভাইসে সেভ থাকে এবং আপনার নিজস্ব সুরক্ষিত Firebase অ্যাকাউন্টে প্রাইভেটভাবে সিঙ্ক হয়। আমরা কখনোই আপনার তথ্য কোনো তৃতীয় পক্ষ বা বিজ্ঞাপনদাতার কাছে বিক্রি বা শেয়ার করি না। ঐচ্ছিক ৪-সংখ্যার পিন শুধুমাত্র লোকাল ক্রিপ্টোগ্রাফিক হ্যাশ হিসেবে সংরক্ষিত থাকে।"
    override val privacyDeletionHeading = "৩. ডেটা এক্সপোর্ট ও স্থায়ী ডিলিট"
    override val privacyDeletionBody = "আপনার তথ্যের সম্পূর্ণ নিয়ন্ত্রণ আপনার হাতেই। আপনি যেকোনো সময় JSON বা CSV ফরম্যাটে সব ডেটা এক্সপোর্ট করতে পারবেন অথবা সেটিংস > অ্যাকাউন্ট থেকে আপনার অ্যাকাউন্ট ও সব ক্লাউড/লোকাল ডেটা স্থায়ীভাবে ডিলিট করতে পারবেন।"
    override val closeLabel = "বন্ধ করুন"
    override val externalAppUnavailable = "এই লিংকটি খোলার মতো কোনো অ্যাপ পাওয়া যায়নি।"

    override val accountBadgeVerifiedShort = "ভেরিফাইড"
    override val accountBadgeQuickShort = "কুইক"
    override val manageAccountTitle = "অ্যাকাউন্ট ম্যানেজ করুন"
    override val dangerZoneLabel = "ডেঞ্জার জোন"
    override val syncNowAction = "এখনই সিঙ্ক করুন"
    override val syncingNowLabel = "সিঙ্ক হচ্ছে..."
    override val syncResultUpToDate = "সব তথ্য আপডেট আছে"
    override val syncResultSynced = "ক্লাউডের সাথে সিঙ্ক হয়েছে"
    override val syncResultOffline = "অফলাইন — তথ্য লোকালি সেভ আছে"
    override val settingsGroupPreferences = "পছন্দসমূহ"
    override val settingsGroupSecurityData = "নিরাপত্তা ও ডেটা"
    override val settingsGroupInfoCommunity = "তথ্য ও কমিউনিটি"
    override val settingsRowCategoriesTitle = "ক্যাটাগরি"
    override val settingsRowCategoriesSubtitle = "আয় ও ব্যয়ের ক্যাটাগরি ম্যানেজ করুন"
    override val settingsRowAppearanceTitle = "ডিজাইন ও থিম"
    override val settingsRowLanguageTitle = "ভাষা"
    override val settingsRowSecurityTitle = "নিরাপত্তা ও অ্যাপ লক"
    override val securityStatusOff = "বন্ধ"
    override val securityStatusPin = "পিন"
    override val securityStatusPinBiometric = "পিন ও ফিঙ্গারপ্রিন্ট"
    override val settingsRowBackupTitle = "ব্যাকআপ ও এক্সপোর্ট"
    override val settingsRowBackupSubtitle = "JSON ব্যাকআপ, রিস্টোর ও CSV"
    override val settingsRowAboutTitle = "অ্যাপ পরিচিতি ও সাপোর্ট"
    override val settingsRowAboutSubtitle = "v1.0.0 • ডেভেলপার, প্রাইভেসি ও যোগাযোগ"

    override val biometricUnlockTitle = "ফিঙ্গারপ্রিন্ট লক"
    override val biometricUnlockSubtitleOn = "ফিঙ্গারপ্রিন্ট ও ৪-সংখ্যার ব্যাকআপ পিন চালু আছে"
    override val biometricUnlockSubtitleOff = "দ্রুত আনলক করতে ডিভাইসের ফিঙ্গারপ্রিন্ট ব্যবহার করুন"
    override val biometricRequiresPinHint = "ফিঙ্গারপ্রিন্ট চালু করতে আগে ৪-সংখ্যার ব্যাকআপ পিন সেট করুন"
    override val biometricEnabledSnackbar = "ফিঙ্গারপ্রিন্ট লক চালু হয়েছে"
    override val biometricDisabledSnackbar = "ফিঙ্গারপ্রিন্ট লক বন্ধ করা হয়েছে"
    override val biometricPromptTitle = "টাকার হিসাব আনলক করুন"
    override val biometricPromptSubtitle = "হিসাব দেখতে ফিঙ্গারপ্রিন্ট দিন"
    override val biometricPromptUsePin = "পিন ব্যবহার করুন"
    override val biometricKeypadAction = "ফিঙ্গারপ্রিন্ট দিয়ে আনলক করুন"
}

fun appStringsFor(language: AppLanguage): AppStrings = when (language) {
    AppLanguage.EN -> EnglishStrings
    AppLanguage.BN -> BanglaStrings
}

val LocalAppStrings = staticCompositionLocalOf<AppStrings> { EnglishStrings }
