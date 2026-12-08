package com.falalingua.app.domain.model

data class PhoneticRule(
    val id: String,
    val language: TargetLanguage,
    val symbolTitle: String,
    val ruleSummary: String,
    val detail: String,
    val exampleTarget: String,
    val examplePhonetic: String,
    val exampleGreek: String
)

object MultiLanguagePhoneticsData {
    private val allRules: List<PhoneticRule> = listOf(
        // PORTUGUESE (pt-PT)
        PhoneticRule(
            id = "pt_final_s",
            language = TargetLanguage.PORTUGUESE_PT,
            symbolTitle = "Τελικό -s / -z → «σ» (παχύ sh)",
            ruleSummary = "Στο τέλος λέξης ή πριν από άηχο σύμφωνο προφέρεται παχύ «sh».",
            detail = "Χαρακτηριστικό γνώρισμα της Πορτογαλίας. Πριν από φωνήεν της επόμενης λέξης γίνεται «ζ».",
            exampleTarget = "Dois cafés portugueses, por favor.",
            examplePhonetic = "Ντόις (sh) καφές (sh) πουρτουγκέζες (sh), πουρ φαβόρ.",
            exampleGreek = "Δύο πορτογαλικούς καφέδες, παρακαλώ."
        ),
        PhoneticRule(
            id = "pt_nasal_ao",
            language = TargetLanguage.PORTUGUESE_PT,
            symbolTitle = "Ρινικά -ão / -õe / -ãe",
            ruleSummary = "Η περισπωμένη (~) σημαίνει ότι ο αέρας βγαίνει και από τη μύτη.",
            detail = "Μην προφέρεις καθαρό «ν» στο τέλος. Άφησε το φωνήεν να ηχήσει ρινικά.",
            exampleTarget = "Não há pão nem limões na estação.",
            examplePhonetic = "Νάουν α πάουν νεϊν λιμόινς να ιστασάουν.",
            exampleGreek = "Δεν υπάρχει ψωμί ούτε λεμόνια στον σταθμό."
        ),
        PhoneticRule(
            id = "pt_final_o",
            language = TargetLanguage.PORTUGUESE_PT,
            symbolTitle = "Άτονο τελικό -o → «ου»",
            ruleSummary = "Όταν το «o» δεν τονίζεται στο τέλος λέξης, προφέρεται κλειστό «ου».",
            detail = "Έτσι το «obrigado» ακούγεται «ομπριγκάντου».",
            exampleTarget = "Muito obrigado pelo pequeno-almoço.",
            examplePhonetic = "Μούντου ομπριγκάντου πέλου πεκένου-αλμόσου.",
            exampleGreek = "Ευχαριστώ πολύ για το πρωινό."
        ),
        PhoneticRule(
            id = "pt_lh_nh",
            language = TargetLanguage.PORTUGUESE_PT,
            symbolTitle = "Δίφθογγοι lh («λι») & nh («νι»)",
            ruleSummary = "Το «lh» προφέρεται παχύ «λι» και το «nh» παχύ «νι».",
            detail = "Όπως στις ελληνικές λέξεις «ήλιος» και «νιος».",
            exampleTarget = "O bilhete para o Minho custa dinheiro.",
            examplePhonetic = "Ου μπιλιέτ πάρα ου Μίνιου κούστα ντινιέιρου.",
            exampleGreek = "Το εισιτήριο για το Μίνιο κοστίζει χρήματα."
        ),

        // FRENCH (fr-FR)
        PhoneticRule(
            id = "fr_silent_endings",
            language = TargetLanguage.FRENCH_FR,
            symbolTitle = "Άφωνα τελικά σύμφωνα (s, t, d, x, p, z)",
            ruleSummary = "Στα γαλλικά τα περισσότερα τελικά σύμφωνα δεν προφέρονται.",
            detail = "Εξαίρεση αποτελούν συνήθως τα C, R, F, L (μνημονικός κανόνας «CaReFuL»).",
            exampleTarget = "Les petits croissants sont très bons.",
            examplePhonetic = "Λε πετί κρουασάν σον τρε μπον.",
            exampleGreek = "Τα μικρά κρουασάν είναι πολύ καλά."
        ),
        PhoneticRule(
            id = "fr_nasal_vowels",
            language = TargetLanguage.FRENCH_FR,
            symbolTitle = "Ρινικά φωνήεντα (an/en, on, in/un)",
            ruleSummary = "Όταν φωνήεν ακολουθείται από n/m στο τέλος συλλαβής, γίνεται ρινικό.",
            detail = "Μην αγγίζεις τη γλώσσα στον ουρανίσκο για να πεις «ν» — άφησε τον ήχο να αντηχήσει ρινικά.",
            exampleTarget = "Un bon vin blanc dans un grand restaurant.",
            examplePhonetic = "Εν μπον βεν μπλαν ντανζ εν γκραν ρεστοράν.",
            exampleGreek = "Ένα καλό λευκό κρασί σε ένα μεγάλο εστιατόριο."
        ),
        PhoneticRule(
            id = "fr_u_vs_ou",
            language = TargetLanguage.FRENCH_FR,
            symbolTitle = "Διαφορά u («ι» με στρογγυλά χείλη) vs ou («ου»)",
            ruleSummary = "Το «ou» είναι καθαρό ελληνικό «ου», ενώ το «u» είναι στρογγυλεμένο «ι».",
            detail = "Για το γαλλικό «u», σχημάτισε τα χείλη σου σαν να πεις «ου» αλλά προσπάθησε να πεις «ι».",
            exampleTarget = "Tu veux du jus ou beaucoup de soupe ?",
            examplePhonetic = "Τι βε ντι ζι ου μποκού ντε σουπ;",
            exampleGreek = "Θέλεις χυμό ή πολλή σούπα;"
        ),
        PhoneticRule(
            id = "fr_liaison",
            language = TargetLanguage.FRENCH_FR,
            symbolTitle = "Σύνδεση λέξεων (La Liaison)",
            ruleSummary = "Ένα άφωνο τελικό σύμφωνο προφέρεται όταν η επόμενη λέξη αρχίζει από φωνήεν.",
            detail = "Το «vous avez» ακούγεται «βουζ αβέ» και το «les amis» ακούγεται «λεζ αμί».",
            exampleTarget = "Nous avons deux amis à Paris.",
            examplePhonetic = "Νουζ αβόν ντεζ αμί α Παρί.",
            exampleGreek = "Έχουμε δύο φίλους στο Παρίσι."
        )
    )

    fun rulesFor(language: TargetLanguage): List<PhoneticRule> =
        allRules.filter { it.language == language }
}
