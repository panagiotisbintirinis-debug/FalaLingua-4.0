package com.falalingua.app.domain.model

data class DialogueScenario(
    val id: String,
    val language: TargetLanguage,
    val title: String,
    val subtitle: String,
    val level: CefrLevel,
    val npcRole: String,
    val turns: List<DialogueTurn>
)

data class DialogueTurn(
    val stepIndex: Int,
    val npcTargetText: String,
    val npcGreekTranslation: String,
    val userPromptGreek: String,
    val expectedUserTarget: String,
    val userPhoneticGuide: String,
    val alternativeAcceptedPhrases: List<String> = emptyList()
)

data class ChatMessage(
    val id: String,
    val isUser: Boolean,
    val targetText: String,
    val translationOrFeedback: String,
    val score: Int? = null
)

object DialogueScenariosData {
    private val allScenarios: List<DialogueScenario> = listOf(
        // PORTUGUESE (pt-PT)
        DialogueScenario(
            id = "pt_cafe_lisboa",
            language = TargetLanguage.PORTUGUESE_PT,
            title = "Καφέ στη Λισαβόνα",
            subtitle = "Παραγγελία bica, pastel de nata και πληρωμή",
            level = CefrLevel.A1,
            npcRole = "Empregado de Mesa (Σερβιτόρος)",
            turns = listOf(
                DialogueTurn(
                    0,
                    "Bom dia! Seja bem-vindo. O que deseja?",
                    "Καλημέρα! Καλώς ήρθατε. Τι θα επιθυμούσατε;",
                    "Ζήτα έναν εσπρέσο (bica) και ένα παστέλ ντε νάτα, παρακαλώ.",
                    "Queria uma bica e um pastel de nata, por favor.",
                    "Κερία ούμα μπίκα ι ουν παστέλ ντ νάτα, πουρ φαβόρ.",
                    listOf("Uma bica e um pastel de nata por favor")
                ),
                DialogueTurn(
                    1,
                    "Com certeza. Vai querer mais alguma coisa?",
                    "Βεβαίως. Θα θέλατε κάτι άλλο;",
                    "Απάντησε: «Όχι, ευχαριστώ. Μπορείτε να μου φέρετε τον λογαριασμό;»",
                    "Não, obrigado. Pode trazer-me a conta?",
                    "Νάουν, ομπριγκάντου. Πόντ τραζέρ-μ α κόντα;",
                    listOf("Não obrigada pode trazer-me a conta", "Não obrigado a conta por favor")
                ),
                DialogueTurn(
                    2,
                    "São dois euros e cinquenta cêntimos. Muito obrigado!",
                    "Είναι δύο ευρώ και πενήντα λεπτά. Ευχαριστώ πολύ!",
                    "Αποχαιρέτησε ευγενικά: «Ευχαριστώ, καλή συνέχεια!»",
                    "Obrigado, continuação de um bom dia!",
                    "Ομπριγκάντου, κοντινουασάουν ντ ουν μπον ντία!",
                    listOf("Obrigada continuação de um bom dia", "Muito obrigado bom dia")
                )
            )
        ),
        DialogueScenario(
            id = "pt_train_rossio",
            language = TargetLanguage.PORTUGUESE_PT,
            title = "Σταθμός Rossio",
            subtitle = "Αγορά εισιτηρίου τρένου για Σίντρα",
            level = CefrLevel.A1,
            npcRole = "Funcionária da Bilheteira (Ταμίας)",
            turns = listOf(
                DialogueTurn(
                    0,
                    "Boa tarde. Em que posso ajudar?",
                    "Καλό απόγευμα. Πώς μπορώ να βοηθήσω;",
                    "Ζήτα ένα εισιτήριο με επιστροφή για τη Σίντρα.",
                    "Queria um bilhete de ida e volta para Sintra.",
                    "Κερία ουν μπιλιέτ ντ ίντα ι βόλτα πάρα Σίντρα.",
                    listOf("Um bilhete de ida e volta para Sintra por favor")
                ),
                DialogueTurn(
                    1,
                    "Aqui tem. O comboio parte da linha dois daqui a dez minutos.",
                    "Ορίστε. Το τρένο φεύγει από τη γραμμή δύο σε δέκα λεπτά.",
                    "Ευχαρίστησε και ρώτησε πού είναι η γραμμή δύο.",
                    "Muito obrigado. Onde fica a linha dois?",
                    "Μούντου ομπριγκάντου. Όντ φίκα α λίνια ντόις;",
                    listOf("Muito obrigada onde fica a linha dois")
                )
            )
        ),
        DialogueScenario(
            id = "pt_restaurant_porto",
            language = TargetLanguage.PORTUGUESE_PT,
            title = "Εστιατόριο στο Πόρτο",
            subtitle = "Κράτηση τραπεζιού και παραγγελία μπακαλιάρου",
            level = CefrLevel.A2,
            npcRole = "Chefe de Sala (Υπεύθυνος Σάλας)",
            turns = listOf(
                DialogueTurn(
                    0,
                    "Boa noite! Têm reserva?",
                    "Καλησπέρα! Έχετε κράτηση;",
                    "Πες: «Όχι, έχετε τραπέζι για δύο άτομα, παρακαλώ;»",
                    "Não, tem uma mesa para duas pessoas, por favor?",
                    "Νάουν, τεν ούμα μέζα πάρα ντούας πεσόας, πουρ φαβόρ;",
                    listOf("Não queria uma mesa para duas pessoas por favor")
                ),
                DialogueTurn(
                    1,
                    "Sim, sigam-me por favor. Já escolheram o que vão comer?",
                    "Ναι, ακολουθήστε με παρακαλώ. Έχετε διαλέξει τι θα φάτε;",
                    "Παράγγειλε μπακαλιάρο (bacalhau à Brás) και ένα ποτήρι λευκό κρασί.",
                    "Queria bacalhau à Brás e um copo de vinho branco.",
                    "Κερία μπακαλιάου α Μπρας ι ουν κόπου ντ βίνιου μπράνκου.",
                    listOf("Para mim bacalhau a Bras e um copo de vinho branco")
                )
            )
        ),

        // FRENCH (fr-FR)
        DialogueScenario(
            id = "fr_cafe_paris",
            language = TargetLanguage.FRENCH_FR,
            title = "Καφέ στο Παρίσι",
            subtitle = "Παραγγελία καφέ, κρουασάν και λογαριασμού",
            level = CefrLevel.A1,
            npcRole = "Serveur (Σερβιτόρος)",
            turns = listOf(
                DialogueTurn(
                    0,
                    "Bonjour ! Qu'est-ce que je vous sers ?",
                    "Καλημέρα! Τι θα σας σερβίρω;",
                    "Ζήτα έναν καφέ allongé και ένα κρουασάν, παρακαλώ.",
                    "Bonjour, je voudrais un café allongé et un croissant, s'il vous plaît.",
                    "Μπονζούρ, ζε βουντρέ εν καφέ αλονζέ ε εν κρουασάν, σιλ βου πλε.",
                    listOf("Je voudrais un cafe allonge et un croissant s il vous plait", "Un cafe et un croissant s il vous plait")
                ),
                DialogueTurn(
                    1,
                    "Très bien. Vous désirez autre chose ?",
                    "Πολύ ωραία. Θα θέλατε κάτι άλλο;",
                    "Απάντησε: «Όχι, ευχαριστώ. Τον λογαριασμό, παρακαλώ.»",
                    "Non merci. L'addition, s'il vous plaît.",
                    "Νον μερσί. Λαντισιόν, σιλ βου πλε.",
                    listOf("Non merci l addition s il vous plait")
                ),
                DialogueTurn(
                    2,
                    "Ça fait quatre euros cinquante. Bonne journée !",
                    "Κάνει τέσσερα ευρώ και πενήντα. Καλή σας μέρα!",
                    "Ευχαρίστησε και ευχήσου καλή μέρα.",
                    "Merci beaucoup, bonne journée !",
                    "Μερσί μποκού, μπον ζουρνέ!",
                    listOf("Merci bonne journee")
                )
            )
        ),
        DialogueScenario(
            id = "fr_train_lyon",
            language = TargetLanguage.FRENCH_FR,
            title = "Σταθμός Gare de Lyon",
            subtitle = "Αγορά εισιτηρίου TGV για Λυών",
            level = CefrLevel.A1,
            npcRole = "Agent SNCF (Υπάλληλος Ταμείου)",
            turns = listOf(
                DialogueTurn(
                    0,
                    "Bonjour, comment puis-je vous aider ?",
                    "Καλημέρα, πώς μπορώ να σας βοηθήσω;",
                    "Ζήτα ένα εισιτήριο με επιστροφή για τη Λυών.",
                    "Je voudrais un billet aller-retour pour Lyon.",
                    "Ζε βουντρέ εν μπιγιέ αλέ-ρετούρ πουρ Λυόν.",
                    listOf("Un billet aller retour pour Lyon s il vous plait")
                ),
                DialogueTurn(
                    1,
                    "Voilà votre billet. Le train part du quai numéro quatre.",
                    "Ορίστε το εισιτήριό σας. Το τρένο φεύγει από την αποβάθρα τέσσερα.",
                    "Ευχαρίστησε και ρώτησε τι ώρα φεύγει το τρένο.",
                    "Merci beaucoup. À quelle heure part le train ?",
                    "Μερσί μποκού. Α κελ ερ παρ λε τρεν;",
                    listOf("Merci a quelle heure part le train")
                )
            )
        ),
        DialogueScenario(
            id = "fr_bistro_lyon",
            language = TargetLanguage.FRENCH_FR,
            title = "Μπιστρό στη Λυών",
            subtitle = "Τραπέζι έξω και επιλογή πιάτου ημέρας",
            level = CefrLevel.A2,
            npcRole = "Maître d'hôtel (Υπεύθυνος Σάλας)",
            turns = listOf(
                DialogueTurn(
                    0,
                    "Bonsoir ! Avez-vous une réservation ?",
                    "Καλησπέρα! Έχετε κράτηση;",
                    "Ρώτησε αν μπορείτε να έχετε ένα τραπέζι έξω (en terrasse).",
                    "Non, pouvons-nous avoir une table en terrasse ?",
                    "Νον, πουβόν-νου αβουάρ ιν ταμπλ αν τεράς;",
                    listOf("Non nous voudrions une table en terrasse")
                ),
                DialogueTurn(
                    1,
                    "Bien sûr, suivez-moi. Que souhaitez-vous commander ?",
                    "Βεβαίως, ακολουθήστε με. Τι θα θέλατε να παραγγείλετε;",
                    "Ρώτησε ποιο είναι το πιάτο ημέρας και ζήτα μια καράφα νερό.",
                    "Quel est le plat du jour ? Et une carafe d'eau, s'il vous plaît.",
                    "Κελ ε λε πλα ντι ζουρ; Ε ιν καράφ ντο, σιλ βου πλε.",
                    listOf("Quel est le plat du jour")
                )
            )
        )
    )

    fun scenariosFor(language: TargetLanguage): List<DialogueScenario> =
        allScenarios.filter { it.language == language }
}
