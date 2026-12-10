package com.falalingua.app.domain.model

data class AlphabetSoundItem(
    val id: String,
    val language: TargetLanguage,
    val symbol: String,
    val titleGreek: String,
    val explanationGreek: String,
    val exampleWord: String,
    val examplePhonetic: String,
    val exampleGreek: String
)

object AlphabetSoundsData {
    private val items: List<AlphabetSoundItem> = listOf(
        // PORTUGUESE (pt-PT)
        AlphabetSoundItem("pt_ao", TargetLanguage.PORTUGUESE_PT, "Ã / ÃO", "Ρινικό «άουν»", "Η περισπωμένη (~) σημαίνει ρινική προφορά από τη μύτη.", "Pão", "Πάουν", "Ψωμί"),
        AlphabetSoundItem("pt_cedilha", TargetLanguage.PORTUGUESE_PT, "Ç", "Καθαρό «σ»", "Πάντα προφέρεται «σ» (ποτέ «κ»), όπως στο ελληνικό «σ».", "Maçã", "Μασάν", "Μήλο"),
        AlphabetSoundItem("pt_lh", TargetLanguage.PORTUGUESE_PT, "LH", "Παχύ «λι»", "Όπως το «λι» στη λέξη «ήλιος».", "Bilhete", "Μπιλιέτ", "Εισιτήριο"),
        AlphabetSoundItem("pt_nh", TargetLanguage.PORTUGUESE_PT, "NH", "Παχύ «νι»", "Όπως το «νι» στη λέξη «νιος».", "Vinho", "Βίνιου", "Κρασί"),
        AlphabetSoundItem("pt_ch", TargetLanguage.PORTUGUESE_PT, "CH", "Παχύ «σ» (sh)", "Πάντα ακούγεται «sh», ποτέ «τσ».", "Chave", "Σάβ", "Κλειδί"),
        AlphabetSoundItem("pt_s_end", TargetLanguage.PORTUGUESE_PT, "-S (τέλος)", "Παχύ «sh»", "Στο τέλος λέξης στα pt-PT το -s γίνεται παχύ «sh».", "Dois", "Ντόις (sh)", "Δύο"),
        AlphabetSoundItem("pt_o_end", TargetLanguage.PORTUGUESE_PT, "-O (άτονο)", "Κλειστό «ου»", "Άτονο τελικό -o προφέρεται σχεδόν «ου».", "Obrigado", "Ομπριγκάντου", "Ευχαριστώ"),
        AlphabetSoundItem("pt_e_open", TargetLanguage.PORTUGUESE_PT, "É / Ê", "Ανοιχτό vs Κλειστό Ε", "Το É είναι ανοιχτό «ε», ενώ το Ê πιο κλειστό.", "Café", "Καφέ", "Καφές"),
        AlphabetSoundItem("pt_r", TargetLanguage.PORTUGUESE_PT, "R- / -RR-", "Βαθύ λαρυγγικό «ρ»", "Στην αρχή λέξης ή διπλό -rr- προφέρεται βαθιά στον λαιμό.", "Rua", "Ρούα", "Δρόμος"),
        AlphabetSoundItem("pt_j", TargetLanguage.PORTUGUESE_PT, "J / GE / GI", "Παχύ «ζ» (zh)", "Προφέρεται απαλό παχύ «ζ», όπως το γαλλικό «j».", "Janela", "Ζανέλα", "Παράθυρο"),

        // FRENCH (fr-FR)
        AlphabetSoundItem("fr_e_aigu", TargetLanguage.FRENCH_FR, "É", "Καθαρό κλειστό «ε»", "Ο τόνος (accent aigu) κάνει το e να ακούγεται καθαρά «ε».", "Café", "Καφέ", "Καφές"),
        AlphabetSoundItem("fr_e_grave", TargetLanguage.FRENCH_FR, "È / Ê", "Ανοιχτό «ε»", "Ανοιχτός ήχος «ε», όπως στη λέξη «μέρα».", "Fenêtre", "Φενέτρ", "Παράθυρο"),
        AlphabetSoundItem("fr_cedille", TargetLanguage.FRENCH_FR, "Ç", "Καθαρό «σ»", "Πριν από a, o, u μετατρέπει το c σε «σ».", "Français", "Φρανσέ", "Γαλλικά"),
        AlphabetSoundItem("fr_ou", TargetLanguage.FRENCH_FR, "OU", "Καθαρό «ου»", "Ο συνδυασμός ou είναι πάντα ελληνικό «ου».", "Bonjour", "Μπονζούρ", "Καλημέρα"),
        AlphabetSoundItem("fr_u", TargetLanguage.FRENCH_FR, "U", "Στρογγυλό «ι»", "Χείλη σε σχήμα «ου», αλλά λες «ι».", "Rue", "Ρι", "Δρόμος"),
        AlphabetSoundItem("fr_oi", TargetLanguage.FRENCH_FR, "OI", "Δίφθογγος «ουά»", "Πάντα προφέρεται «ουά».", "Trois", "Τρουά", "Τρία"),
        AlphabetSoundItem("fr_eau", TargetLanguage.FRENCH_FR, "AU / EAU", "Καθαρό «ο»", "Και τα τρία γράμματα «eau» βγάζουν ένα απλό «ο».", "Eau", "Ο", "Νερό"),
        AlphabetSoundItem("fr_nasal_an", TargetLanguage.FRENCH_FR, "AN / EN", "Ρινικό «αν»", "Ρινικός ήχος χωρίς σκληρό «ν» στο τέλος.", "Dimanche", "Ντιμάνς", "Κυριακή"),
        AlphabetSoundItem("fr_nasal_on", TargetLanguage.FRENCH_FR, "ON", "Ρινικό «ον»", "Ρινικό «ο», απαλό χωρίς κλείσιμο γλώσσας.", "Maison", "Μεζόν", "Σπίτι"),
        AlphabetSoundItem("fr_ch", TargetLanguage.FRENCH_FR, "CH", "Παχύ «σ» (sh)", "Στα γαλλικά το ch είναι πάντα παχύ «sh».", "Chaud", "Σο", "Ζεστό")
    )

    fun itemsFor(language: TargetLanguage): List<AlphabetSoundItem> =
        items.filter { it.language == language }

    fun accentCharsFor(language: TargetLanguage): List<String> = when (language) {
        TargetLanguage.PORTUGUESE_PT -> listOf("á", "â", "ã", "à", "ç", "é", "ê", "í", "ó", "ô", "õ", "ú")
        TargetLanguage.FRENCH_FR -> listOf("à", "â", "ç", "é", "è", "ê", "î", "ï", "ô", "ù", "û", "œ")
    }
}
