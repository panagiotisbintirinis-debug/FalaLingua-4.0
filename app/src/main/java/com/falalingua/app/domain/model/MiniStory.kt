package com.falalingua.app.domain.model

data class MiniStory(
    val id: String,
    val language: TargetLanguage,
    val level: CefrLevel,
    val title: String,
    val greekTitle: String,
    val sentences: List<StorySentence>,
    val questions: List<StoryQuestion>
)

data class StorySentence(
    val targetText: String,
    val greekTranslation: String
)

data class StoryQuestion(
    val id: String,
    val questionGreek: String,
    val options: List<String>,
    val correctOptionIndex: Int
)

object MiniStoriesData {
    private val allStories: List<MiniStory> = listOf(
        // PORTUGUESE (pt-PT)
        MiniStory(
            id = "pt_morning_lisboa",
            language = TargetLanguage.PORTUGUESE_PT,
            level = CefrLevel.A1,
            title = "Uma manhã em Alfama",
            greekTitle = "Ένα πρωινό στην Αλφάμα",
            sentences = listOf(
                StorySentence(
                    "O João acorda cedo e abre a janela para ver o rio Tejo.",
                    "Ο Ζοάο ξυπνάει νωρίς και ανοίγει το παράθυρο για να δει τον ποταμό Τάγο."
                ),
                StorySentence(
                    "Ele vai à pastelaria da esquina tomar o pequeno-almoço.",
                    "Πηγαίνει στο ζαχαροπλαστείο της γωνίας για να φάει πρωινό."
                ),
                StorySentence(
                    "Pede uma bica bem quente e dois pastéis de nata com canela.",
                    "Παραγγέλνει έναν πολύ ζεστό εσπρέσο και δύο παστέλ ντε νάτα με κανέλα."
                ),
                StorySentence(
                    "Depois, apanha o elétrico vinte e oito para ir trabalhar no centro.",
                    "Μετά, παίρνει το τραμ 28 για να πάει στη δουλειά στο κέντρο."
                ),
                StorySentence(
                    "O sol brilha e o João sorri porque adora viver em Lisboa.",
                    "Ο ήλιος λάμπει και ο Ζοάο χαμογελάει γιατί λατρεύει να ζει στη Λισαβόνα."
                )
            ),
            questions = listOf(
                StoryQuestion(
                    "pt_q1",
                    "Τι παραγγέλνει ο Ζοάο στο ζαχαροπλαστείο;",
                    listOf("Τσάι και τοστ", "Έναν εσπρέσο (bica) και δύο παστέλ ντε νάτα", "Χυμό πορτοκάλι"),
                    1
                ),
                StoryQuestion(
                    "pt_q2",
                    "Με ποιο μέσο πηγαίνει στη δουλειά του;",
                    listOf("Με αυτοκίνητο", "Με το τραμ 28", "Με τρένο"),
                    1
                )
            )
        ),
        MiniStory(
            id = "pt_weekend_sintra",
            language = TargetLanguage.PORTUGUESE_PT,
            level = CefrLevel.A2,
            title = "Fim de semana em Sintra",
            greekTitle = "Σαββατοκύριακο στη Σίντρα",
            sentences = listOf(
                StorySentence(
                    "No sábado de manhã, a Maria comprou um bilhete de comboio na estação do Rossio.",
                    "Το Σάββατο το πρωί, η Μαρία αγόρασε ένα εισιτήριο τρένου στον σταθμό Ρόσιο."
                ),
                StorySentence(
                    "A viagem durou cerca de quarenta minutos até às montanhas verdes de Sintra.",
                    "Το ταξίδι διήρκεσε περίπου σαράντα λεπτά μέχρι τα πράσινα βουνά της Σίντρα."
                ),
                StorySentence(
                    "Ela visitou o Palácio da Pena e tirou muitas fotografias coloridas.",
                    "Επισκέφθηκε το Παλάτι της Πένα και έβγαλε πολλές πολύχρωμες φωτογραφίες."
                ),
                StorySentence(
                    "Ao almoço, comeu bacalhau assado num restaurante pequeno e acolhedor.",
                    "Το μεσημέρι έφαγε ψητό μπακαλιάρο σε ένα μικρό και φιλόξενο εστιατόριο."
                ),
                StorySentence(
                    "Regressou a casa cansada, mas muito feliz com o passeio.",
                    "Επέστρεψε στο σπίτι κουρασμένη, αλλά πολύ χαρούμενη με την εκδρομή."
                )
            ),
            questions = listOf(
                StoryQuestion(
                    "pt_q3",
                    "Πόση ώρα διήρκεσε το ταξίδι με το τρένο;",
                    listOf("Δέκα λεπτά", "Περίπου σαράντα λεπτά", "Δύο ώρες"),
                    1
                ),
                StoryQuestion(
                    "pt_q4",
                    "Τι έφαγε η Μαρία το μεσημέρι;",
                    listOf("Ψητό μπακαλιάρο", "Πίτσα", "Σούπα λαχανικών"),
                    0
                )
            )
        ),

        // FRENCH (fr-FR)
        MiniStory(
            id = "fr_boulangerie_paris",
            language = TargetLanguage.FRENCH_FR,
            level = CefrLevel.A1,
            title = "Un matin à Montmartre",
            greekTitle = "Ένα πρωινό στη Μονμάρτρη",
            sentences = listOf(
                StorySentence(
                    "Sophie descend dans la rue pour aller à sa boulangerie préférée.",
                    "Η Σοφί κατεβαίνει στον δρόμο για να πάει στον αγαπημένο της φούρνο."
                ),
                StorySentence(
                    "Elle dit bonjour au boulanger et demande une baguette bien cuite.",
                    "Λέει καλημέρα στον φούρναρη και ζητάει μια καλοψημένη μπαγκέτα."
                ),
                StorySentence(
                    "Elle achète aussi deux croissants chauds pour le petit-déjeuner.",
                    "Αγοράζει επίσης δύο ζεστά κρουασάν για το πρωινό."
                ),
                StorySentence(
                    "Ensuite, elle s'assoit en terrasse pour boire un café allongé.",
                    "Στη συνέχεια, κάθεται έξω για να πιει έναν lungo καφέ."
                ),
                StorySentence(
                    "Le quartier est calme et l'odeur du pain frais remplit l'air.",
                    "Η γειτονιά είναι ήσυχη και η μυρωδιά του φρέσκου ψωμιού γεμίζει τον αέρα."
                )
            ),
            questions = listOf(
                StoryQuestion(
                    "fr_q1",
                    "Τι αγοράζει η Σοφί από τον φούρνο;",
                    listOf("Μόνο καφέ", "Μια καλοψημένη μπαγκέτα και δύο κρουασάν", "Τυρί και κρασί"),
                    1
                ),
                StoryQuestion(
                    "fr_q2",
                    "Πού πίνει τον καφέ της;",
                    listOf("Στο σπίτι της", "Έξω (en terrasse)", "Στο μετρό"),
                    1
                )
            )
        ),
        MiniStory(
            id = "fr_train_lyon",
            language = TargetLanguage.FRENCH_FR,
            level = CefrLevel.A2,
            title = "Un voyage en TGV vers Lyon",
            greekTitle = "Ένα ταξίδι με TGV προς τη Λυών",
            sentences = listOf(
                StorySentence(
                    "Vendredi après-midi, Marc arrive à la gare de Lyon avec sa petite valise.",
                    "Την Παρασκευή το απόγευμα, ο Μαρκ φτάνει στον σταθμό Gare de Lyon με τη μικρή του βαλίτσα."
                ),
                StorySentence(
                    "Son train à grande vitesse part à quatorze heures du quai numéro six.",
                    "Το τρένο υψηλής ταχύτητας φεύγει στις 14:00 από την αποβάθρα 6."
                ),
                StorySentence(
                    "Pendant le trajet, il lit un livre et regarde les paysages par la fenêtre.",
                    "Κατά τη διαδρομή, διαβάζει ένα βιβλίο και κοιτάζει τα τοπία από το παράθυρο."
                ),
                StorySentence(
                    "Deux heures plus tard, il retrouve ses amis dans un bouchon traditionnel.",
                    "Δύο ώρες αργότερα, συναντά τους φίλους του σε ένα παραδοσιακό μπιστρό της Λυών."
                ),
                StorySentence(
                    "Ils passent une excellente soirée à discuter et à rire ensemble.",
                    "Περνούν ένα υπέροχο βράδυ συζητώντας και γελώντας μαζί."
                )
            ),
            questions = listOf(
                StoryQuestion(
                    "fr_q3",
                    "Από ποια αποβάθρα φεύγει το τρένο του Μαρκ;",
                    listOf("Αποβάθρα 2", "Αποβάθρα 6", "Αποβάθρα 10"),
                    1
                ),
                StoryQuestion(
                    "fr_q4",
                    "Τι κάνει ο Μαρκ κατά τη διάρκεια του ταξιδιού;",
                    listOf("Διαβάζει ένα βιβλίο και κοιτάζει από το παράθυρο", "Κοιμάται", "Δουλεύει στον υπολογιστή"),
                    0
                )
            )
        )
    )

    fun storiesFor(language: TargetLanguage): List<MiniStory> =
        allStories.filter { it.language == language }
}
