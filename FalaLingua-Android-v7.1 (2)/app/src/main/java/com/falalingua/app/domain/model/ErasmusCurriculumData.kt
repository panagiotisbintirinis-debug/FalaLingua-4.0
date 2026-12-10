package com.falalingua.app.domain.model

data class CurriculumUnit(
    val unitNumber: Int,
    val language: TargetLanguage,
    val level: CefrLevel,
    val title: String,
    val subtitle: String,
    val phoneticFocusTitle: String,
    val phoneticFocusExplanation: String,
    val bridgeRuleTip: String,
    val dialogueScenario: DialogueScenario
)

object ErasmusCurriculumData {

    private val portugueseUnits: List<CurriculumUnit> = listOf(
        CurriculumUnit(
            unitNumber = 1,
            language = TargetLanguage.PORTUGUESE_PT,
            level = CefrLevel.A1,
            title = "1. Ο Κώδικας Ήχων pt-PT & Αντιδράσεις",
            subtitle = "Γιατί τα Πορτογαλικά ακούγονται κοφτά + χαιρετισμοί",
            phoneticFocusTitle = "Άτονα φωνήεντα, -o = «ου», -s = «sh», ρινικό -ão",
            phoneticFocusExplanation = "Στην Πορτογαλία τα άτονα 'e' και 'o' καταπίνονται (Desculpe → Ντσκούλπ, Obrigado → Ομπριγκάντου) και το τελικό -s γίνεται παχύ 'sh' (Dois → Ντόις-sh).",
            bridgeRuleTip = "Αγγλικός συνειρμός: Όπως το 'comfortable' ακούγεται 'comf-tuh-bl', έτσι και το pt-PT τονίζει δυνατά μία συλλαβή και «καταπίνει» τις άτονες.",
            dialogueScenario = DialogueScenario(
                id = "unit_pt_1",
                language = TargetLanguage.PORTUGUESE_PT,
                title = "Πρώτη επαφή & Ευγένεια",
                subtitle = "Χαιρετισμός και αίτημα για επανάληψη",
                level = CefrLevel.A1,
                npcRole = "Colega Português (Πορτογάλος φοιτητής)",
                turns = listOf(
                    DialogueTurn(0, "Olá! Bom dia, tudo bem?", "Γεια σου! Καλημέρα, όλα καλά;", "Απάντησε: «Καλημέρα, όλα καλά, ευχαριστώ!»", "Bom dia, tudo bem, obrigado!", "Μπον ντία, τούντου μπέιν, ομπριγκάντου!", listOf("Bom dia tudo bem obrigada", "Olá tudo bem obrigado")),
                    DialogueTurn(1, "Seja bem-vindo a Portugal! Precisa de ajuda?", "Καλώς ήρθατε στην Πορτογαλία! Χρειάζεστε βοήθεια;", "Πες: «Συγγνώμη, μπορείτε να επαναλάβετε παρακαλώ;»", "Desculpe, pode repetir por favor?", "Ντσκούλπ, πόντ ρεπετίρ πουρ φαβόρ;", listOf("Desculpe pode repetir"))
                )
            )
        ),
        CurriculumUnit(
            unitNumber = 2,
            language = TargetLanguage.PORTUGUESE_PT,
            level = CefrLevel.A1,
            title = "2. Γνωριμίες & Επικοινωνία",
            subtitle = "Προέλευση, σπουδές και «μιλάτε πιο αργά»",
            phoneticFocusTitle = "Δίφθογγοι lh («λι»), nh («νι»), ch («σ») & j («ζ»)",
            phoneticFocusExplanation = "Το 'nh' προφέρεται παχύ «νι» (amanhã → αμανιάν), το 'lh' παχύ «λι» (trabalho → τραμπάλιου), το 'ch' παχύ «σ» και το 'j' απαλό «ζ».",
            bridgeRuleTip = "Συνειρμός: Grécia = Greece, Estudante = Student, Pronúncia = Pronunciation, Frase = Phrase.",
            dialogueScenario = DialogueScenario(
                id = "unit_pt_2",
                language = TargetLanguage.PORTUGUESE_PT,
                title = "Γνωριμία στο Campus",
                subtitle = "Παρουσίαση και ρυθμός ομιλίας",
                level = CefrLevel.A1,
                npcRole = "Estudante Local (Φοιτήτρια)",
                turns = listOf(
                    DialogueTurn(0, "Olá! Como te chamas e de onde és?", "Γεια! Πώς σε λένε και από πού είσαι;", "Πες: «Είμαι από την Ελλάδα και ήρθα με Erasmus.»", "Sou da Grécia e vim de Erasmus.", "Σόου ντα Γκρέσια ι βιν ντ Εράσμους.", listOf("Sou da Grécia", "Vim de Erasmus da Grécia")),
                    DialogueTurn(1, "Que fixe! Já falas português há muito tempo?", "Τι τέλεια! Μιλάς πορτογαλικά πολύ καιρό;", "Πες: «Μιλάω λίγα πορτογαλικά. Μπορείτε να μιλάτε πιο αργά;»", "Falo um pouco de português. Pode falar mais devagar?", "Φάλου ουν πόκου ντ πουρτουγκές. Πόντ φαλάρ μάις ντβαγκάρ;", listOf("Pode falar mais devagar por favor", "Falo um pouco de português"))
                )
            )
        ),
        CurriculumUnit(
            unitNumber = 3,
            language = TargetLanguage.PORTUGUESE_PT,
            level = CefrLevel.A1,
            title = "3. Πανεπιστήμιο & Γραμματεία Erasmus",
            subtitle = "Μαθήματα (cadeiras), πρόγραμμα, σφραγίδες & κάρτα",
            phoneticFocusTitle = "Κατάληξη -ção → ρινικό «σάουν» (Inscrição, Identificação)",
            phoneticFocusExplanation = "Κάθε αγγλική λέξη σε -tion γίνεται -ção στα Πορτογαλικά και προφέρεται ρινικά «σάουν» από τη μύτη.",
            bridgeRuleTip = "Παγίδες Erasmus: Cadeira = μάθημα σχολής (όχι μόνο καρέκλα!), Assinatura = υπογραφή, Horário = ωράριο.",
            dialogueScenario = DialogueScenario(
                id = "unit_pt_3",
                language = TargetLanguage.PORTUGUESE_PT,
                title = "Στη Γραμματεία Erasmus",
                subtitle = "Εγγραφή σε μαθήματα και φοιτητική κάρτα",
                level = CefrLevel.A1,
                npcRole = "Funcionária da Secretaria (Γραμματέας)",
                turns = listOf(
                    DialogueTurn(0, "Bom dia! Em que posso ajudar?", "Καλημέρα! Πώς μπορώ να βοηθήσω;", "Πες: «Θέλω να κάνω εγγραφή στα μαθήματα.»", "Quero fazer a inscrição nas cadeiras.", "Κέρου φαζέρ α ινσκρισάουν νας καντέιρας.", listOf("Queria fazer a inscrição", "Inscrição nas cadeiras por favor")),
                    DialogueTurn(1, "Com certeza. Precisa de mais algum documento?", "Βεβαίως. Χρειάζεστε κάποιο άλλο έγγραφο;", "Πες: «Χρειάζομαι την υπογραφή και τη σφραγίδα.»", "Preciso da assinatura e do carimbo.", "Πρεσίζου ντα ασινατούρα ι ντου καρίμπου.", listOf("Preciso do carimbo e da assinatura"))
                )
            )
        ),
        CurriculumUnit(
            unitNumber = 4,
            language = TargetLanguage.PORTUGUESE_PT,
            level = CefrLevel.A1,
            title = "4. Μετακινήσεις στην Πόλη",
            subtitle = "Τρένο (comboio), λεωφορείο (autocarro), τραμ & κάρτες",
            phoneticFocusTitle = "Αρχικό es- → άφωνο «e» (Estação → Στασάουν)",
            phoneticFocusExplanation = "Όταν μια λέξη αρχίζει από es + σύμφωνο (estação, estudante, esquerda), το αρχικό 'e' σχεδόν δεν ακούγεται.",
            bridgeRuleTip = "Λέξεις-κλειδιά Πορτογαλίας: Comboio = τρένο (από Αγγλ. convoy), Autocarro = λεωφορείο, Elétrico = τραμ.",
            dialogueScenario = DialogueScenario(
                id = "unit_pt_4",
                language = TargetLanguage.PORTUGUESE_PT,
                title = "Στον Σταθμό Τρένων",
                subtitle = "Αγορά εισιτηρίου και γραμμή αναχώρησης",
                level = CefrLevel.A1,
                npcRole = "Bilheteira CP (Ταμείο Τρένων)",
                turns = listOf(
                    DialogueTurn(0, "Boa tarde, para onde deseja viajar?", "Καλό απόγευμα, πού θέλετε να ταξιδέψετε;", "Ζήτα ένα εισιτήριο με επιστροφή για Σίντρα.", "Queria um bilhete de ida e volta para Sintra.", "Κερία ουν μπιλιέτ ντ ίντα ι βόλτα πάρα Σίντρα.", listOf("Um bilhete de ida e volta para Sintra")),
                    DialogueTurn(1, "Aqui tem. Valide sempre o bilhete antes de entrar.", "Ορίστε. Να επικυρώνετε πάντα το εισιτήριο πριν μπείτε.", "Ευχαρίστησε και ρώτησε από ποια γραμμή φεύγει.", "Obrigado! De que linha parte o comboio?", "Ομπριγκάντου! Ντ κε λίνια παρτ ου κονμπόιου;", listOf("Obrigado onde fica a linha"))
                )
            )
        ),
        CurriculumUnit(
            unitNumber = 5,
            language = TargetLanguage.PORTUGUESE_PT,
            level = CefrLevel.A1,
            title = "5. Σπίτι, Ενοίκιο & Συγκατοίκηση",
            subtitle = "Δωμάτιο, λογαριασμοί (despesas), εγγύηση & Wi-Fi",
            phoneticFocusTitle = "Το 's' ανάμεσα σε φωνήεντα → «ζ» (Casa → Κάζα, Despesas → Ντσεπέζας)",
            phoneticFocusExplanation = "Ένα μονό 's' ανάμεσα σε δύο φωνήεντα προφέρεται πάντα καθαρό «ζ» (casa, mesa, piso, despesas).",
            bridgeRuleTip = "Παγίδα: Renda = ενοίκιο σπιτιού, Casa de banho = μπάνιο/τουαλέτα, Palavra-passe = κωδικός Wi-Fi.",
            dialogueScenario = DialogueScenario(
                id = "unit_pt_5",
                language = TargetLanguage.PORTUGUESE_PT,
                title = "Επίσκεψη σε Διαμέρισμα",
                subtitle = "Ερώτηση για ενοίκιο και λογαριασμούς",
                level = CefrLevel.A1,
                npcRole = "Senhorio (Ιδιοκτήτης)",
                turns = listOf(
                    DialogueTurn(0, "Olá! Este é o quarto disponível no apartamento.", "Γεια! Αυτό είναι το διαθέσιμο δωμάτιο στο διαμέρισμα.", "Ρώτησε: «Πόσο είναι το ενοίκιο τον μήνα;»", "Quanto é a renda por mês?", "Κουάντου ε α ρεντα πουρ μες;", listOf("Qual é a renda por mês")),
                    DialogueTurn(1, "São quatrocentos euros por mês.", "Είναι τετρακόσια ευρώ τον μήνα.", "Ρώτησε: «Οι λογαριασμοί νερού και ρεύματος περιλαμβάνονται;»", "As despesas de água e luz estão incluídas?", "Ας ντσεπέζας ντ άγκουα ι λους στάουν ινκλουΐντας;", listOf("As despesas estão incluídas"))
                )
            )
        ),
        CurriculumUnit(
            unitNumber = 6,
            language = TargetLanguage.PORTUGUESE_PT,
            level = CefrLevel.A1,
            title = "6. Καφέ, Ζαχαροπλαστείο & Εστιατόριο",
            subtitle = "Bica, galão, pastel de nata, πιάτο ημέρας & λογαριασμός",
            phoneticFocusTitle = "Το γράμμα 'x' → «σ» (Peixe → Πέις, Caixa → Κάισα)",
            phoneticFocusExplanation = "Στα Πορτογαλικά το 'x' σε λέξεις όπως peixe, caixa, baixo, lixo προφέρεται παχύ «σ» (sh).",
            bridgeRuleTip = "Κουλτούρα: Στη Λισαβόνα ο εσπρέσο λέγεται 'bica', το μενού 'ementa' και ο λογαριασμός 'conta'.",
            dialogueScenario = DialogueScenario(
                id = "unit_pt_6",
                language = TargetLanguage.PORTUGUESE_PT,
                title = "Στην Pastelaria & Ταβέρνα",
                subtitle = "Παραγγελία καφέ, γλυκού και λογαριασμού",
                level = CefrLevel.A1,
                npcRole = "Empregado (Σερβιτόρος)",
                turns = listOf(
                    DialogueTurn(0, "Bom dia! O que vai querer tomar?", "Καλημέρα! Τι θα θέλατε να πάρετε;", "Ζήτα έναν εσπρέσο (bica) και ένα παστέλ ντε νάτα.", "Queria uma bica e um pastel de nata, por favor.", "Κερία ούμα μπίκα ι ουν παστέλ ντ νάτα, πουρ φαβόρ.", listOf("Uma bica e um pastel de nata")),
                    DialogueTurn(1, "Com certeza! Mais alguma coisa?", "Βεβαίως! Κάτι άλλο;", "Ζήτα τον λογαριασμό: «Μπορείτε να μου φέρετε τον λογαριασμό;»", "Pode trazer-me a conta, por favor?", "Πόντ τραζέρ-μ α κόντα, πουρ φαβόρ;", listOf("A conta por favor"))
                )
            )
        ),
        CurriculumUnit(
            unitNumber = 7,
            language = TargetLanguage.PORTUGUESE_PT,
            level = CefrLevel.A1,
            title = "7. Σούπερ Μάρκετ, Αγορές & ΑΦΜ (NIF)",
            subtitle = "Τιμές, Multibanco, απόδειξη & «número de contribuinte»",
            phoneticFocusTitle = "Το 'qu' πριν από e/i → καθαρό «κ» (Queijo → Κέιζου, Quilo → Κίλου)",
            phoneticFocusExplanation = "Το 'u' δεν ακούγεται στους συνδυασμούς que/qui (quero = κέρου, queijo = κέιζου, aqui = ακί).",
            bridgeRuleTip = "Μυστικό ταμείου: Όλοι ρωτάνε 'Quer contribuinte?' (= Θέλετε ΑΦΜ;). Απαντάς 'Não preciso de contribuinte, obrigado'.",
            dialogueScenario = DialogueScenario(
                id = "unit_pt_7",
                language = TargetLanguage.PORTUGUESE_PT,
                title = "Στο Ταμείο του Σούπερ Μάρκετ",
                subtitle = "Πληρωμή με κάρτα και ερώτηση για ΑΦΜ",
                level = CefrLevel.A1,
                npcRole = "Caixa (Ταμίας)",
                turns = listOf(
                    DialogueTurn(0, "Olá! Quer número de contribuinte na fatura?", "Γεια! Θέλετε ΑΦΜ στην απόδειξη;", "Απάντησε: «Δεν χρειάζομαι ΑΦΜ, ευχαριστώ.»", "Não preciso de contribuinte, obrigado.", "Νάουν πρεσίζου ντ κοντριμπουίντ, ομπριγκάντου.", listOf("Não obrigado sem contribuinte")),
                    DialogueTurn(1, "São doze euros. Vai pagar em dinheiro ou cartão?", "Είναι δώδεκα ευρώ. Θα πληρώσετε με μετρητά ή κάρτα;", "Πες: «Μπορώ να πληρώσω με κάρτα Multibanco;»", "Posso pagar com cartão Multibanco?", "Πόσου παγκάρ κον καρτάουν Μουλτιμπάνκου;", listOf("Com cartão por favor"))
                )
            )
        ),
        CurriculumUnit(
            unitNumber = 8,
            language = TargetLanguage.PORTUGUESE_PT,
            level = CefrLevel.A1,
            title = "8. Υγεία, Φαρμακείο & Έκτακτη Ανάγκη",
            subtitle = "Συμπτώματα, φάρμακα & Ευρωπαϊκή Κάρτα Ασφάλισης",
            phoneticFocusTitle = "Άφωνο αρχικό 'h' (Hospital → Οσπιτάλ, Hoje → Οζ, Hora → Όρα)",
            phoneticFocusExplanation = "Το γράμμα 'h' στην αρχή των λέξεων δεν προφέρεται ποτέ στα Πορτογαλικά.",
            bridgeRuleTip = "Μεγάλη παγίδα: Στην Πορτογαλία 'constipação' σημαίνει απλό κρυολόγημα! Και το 112 είναι ο αριθμός έκτακτης ανάγκης.",
            dialogueScenario = DialogueScenario(
                id = "unit_pt_8",
                language = TargetLanguage.PORTUGUESE_PT,
                title = "Στο Φαρμακείο",
                subtitle = "Περιγραφή κρυολογήματος και ζήτηση φαρμάκου",
                level = CefrLevel.A1,
                npcRole = "Farmacêutica (Φαρμακοποιός)",
                turns = listOf(
                    DialogueTurn(0, "Boa tarde, o que sente?", "Καλό απόγευμα, τι αισθάνεστε;", "Πες: «Έχω πυρετό και πονοκέφαλο.»", "Tenho febre e dor de cabeça.", "Τένιου φεμπρ ι ντορ ντ καμπέσα.", listOf("Tenho dor de cabeça e febre")),
                    DialogueTurn(1, "Tome estes comprimidos de oito em oito horas.", "Πάρτε αυτά τα χάπια κάθε οκτώ ώρες.", "Ρώτησε: «Αυτό το φάρμακο χρειάζεται ιατρική συνταγή;»", "Este medicamento precisa de receita médica?", "Εστ μεντικαμέντου πρεσίζα ντ ρεσέιτα μέντικα;", listOf("Precisa de receita"))
                )
            )
        ),
        CurriculumUnit(
            unitNumber = 9,
            language = TargetLanguage.PORTUGUESE_PT,
            level = CefrLevel.A2,
            title = "9. Τα 10 Ρήματα «Κόλλα» & Χρόνος",
            subtitle = "Ser vs Estar, Ter, Ir, Querer, Poder & ημέρες εβδομάδας",
            phoneticFocusTitle = "Ρινική κατάληξη -em → «έιν» (Tem → Τέιν, Bem → Μπέιν, Ontem → Όντεν)",
            phoneticFocusExplanation = "Όταν μια λέξη τελειώνει σε -em, το 'm' δεν κλείνει τα χείλη — παράγει ρινικό δίφθογγο «έιν».",
            bridgeRuleTip = "Δομή: Sou grego (μόνιμο) vs Estou em Lisboa (τόπος). Οι ημέρες Δευτέρα–Παρασκευή αριθμούνται (Segunda a Sexta-feira).",
            dialogueScenario = DialogueScenario(
                id = "unit_pt_9",
                language = TargetLanguage.PORTUGUESE_PT,
                title = "Κανονίζοντας την Εβδομάδα",
                subtitle = "Χρήση ρημάτων και ημερών",
                level = CefrLevel.A2,
                npcRole = "Colega de Turma (Συμφοιτητής)",
                turns = listOf(
                    DialogueTurn(0, "Tens aulas amanhã de manhã?", "Έχεις μαθήματα αύριο το πρωί;", "Πες: «Σήμερα έχω μαθήματα, αλλά αύριο θα πάω στο Πόρτο.»", "Hoje tenho aulas, mas amanhã vou ao Porto.", "Οζ τένιου άουλας, μας αμανιάν βόου άου Πόρτου.", listOf("Amanhã vou ao Porto")),
                    DialogueTurn(1, "Que bom! A que horas parte o teu comboio?", "Τι ωραία! Τι ώρα φεύγει το τρένο σου;", "Πες: «Δεν ξέρω τι ώρα φεύγει το λεωφορείο.»", "Não sei a que horas parte o autocarro.", "Νάουν σέι α κε όρας παρτ ου αουτουκάρου.", listOf("Não sei a que horas parte"))
                )
            )
        ),
        CurriculumUnit(
            unitNumber = 10,
            language = TargetLanguage.PORTUGUESE_PT,
            level = CefrLevel.A2,
            title = "10. Προσανατολισμός & Πόλη",
            subtitle = "Αριστερά, δεξιά, ευθεία, σημεία θέας (miradouros) & αποστάσεις",
            phoneticFocusTitle = "Συμπλέγματα br, pr, tr, cr, gr (Praça, Frente, Direita, Esquerda)",
            phoneticFocusExplanation = "Στα συμπλέγματα με 'r', το 'r' χτυπάει ελαφρά στον ουρανίσκο (πράσα, ντιρέιτα, φρεντ).",
            bridgeRuleTip = "Συνειρμοί πόλης: Praça = Plaza/Πλατεία, Museu = Μουσείο, Parque = Park, Norte/Sul = North/South.",
            dialogueScenario = DialogueScenario(
                id = "unit_pt_10",
                language = TargetLanguage.PORTUGUESE_PT,
                title = "Οδηγίες στη Λισαβόνα",
                subtitle = "Πώς να φτάσεις στην πλατεία και στον σταθμό",
                level = CefrLevel.A2,
                npcRole = "Morador Local (Κάτοικος)",
                turns = listOf(
                    DialogueTurn(0, "Bom dia! Procura alguma rua?", "Καλημέρα! Ψάχνετε κάποιον δρόμο;", "Ρώτησε: «Συγγνώμη, πώς φτάνω στην Πλατεία Εμπορίου;»", "Desculpe, como chego à Praça do Comércio?", "Ντσκούλπ, κόμου σέγκου α Πράσα ντου Κουμέρσιου;", listOf("Onde fica a Praça do Comércio")),
                    DialogueTurn(1, "Siga sempre em frente e vire à esquerda.", "Πηγαίνετε όλο ευθεία και στρίψτε αριστερά.", "Ρώτησε: «Είναι κοντά με τα πόδια;»", "Fica perto a pé?", "Φίκα πέρτου α πε;", listOf("Fica perto daqui"))
                )
            )
        ),
        CurriculumUnit(
            unitNumber = 11,
            language = TargetLanguage.PORTUGUESE_PT,
            level = CefrLevel.A2,
            title = "11. Φοιτητική Ζωή, Έξοδος & Φίλοι",
            subtitle = "Bora lá, fixe, giro, saudade, παραλία & καιρός",
            phoneticFocusTitle = "Σύνδεση λέξεων (Liaison) σε γρήγορη ομιλία (Vamos_à praia, Os_amigos)",
            phoneticFocusExplanation = "Όταν μια λέξη τελειώνει σε -s και η επόμενη αρχίζει από φωνήεν, το -s ακούγεται «ζ» (vamos_à → βάμουζ α).",
            bridgeRuleTip = "Φοιτητική αργκό: 'Bora lá!' = Πάμε!, 'Que fixe!' = Τι τέλεια!, 'Muito giro' = Πολύ ωραίο.",
            dialogueScenario = DialogueScenario(
                id = "unit_pt_11",
                language = TargetLanguage.PORTUGUESE_PT,
                title = "Πρόταση Εξόδου με Φίλους",
                subtitle = "Καφές, πάρτι Erasmus και παραλία",
                level = CefrLevel.A2,
                npcRole = "Amigo Erasmus",
                turns = listOf(
                    DialogueTurn(0, "Hoje está um dia de sol incrível!", "Σήμερα έχει μια απίστευτη ηλιόλουστη μέρα!", "Πες: «Πάμε για έναν καφέ μετά το μάθημα!»", "Bora lá tomar um café depois da aula!", "Μπόρα λα τουμάρ ουν καφέ ντπόις ντα άουλα!", listOf("Vamos tomar um café")),
                    DialogueTurn(1, "Boa ideia! E à noite há festa de Erasmus.", "Καλή ιδέα! Και το βράδυ έχει πάρτι Erasmus.", "Πες: «Τι τέλεια! Θα πάω κι εγώ σε αυτό το πάρτι.»", "Que fixe! Também vou a essa festa.", "Κε φις! Τανμπέιν βόου α έσα φέστα.", listOf("Que fixe eu também vou"))
                )
            )
        ),
        CurriculumUnit(
            unitNumber = 12,
            language = TargetLanguage.PORTUGUESE_PT,
            level = CefrLevel.B1,
            title = "12. Ταχύτητα Ντόπιων & Πραγματικά Απρόοπτα",
            subtitle = "Χαμένα κλειδιά, απεργίες (greve), ακυρώσεις & επείγοντα",
            phoneticFocusTitle = "Κατανόηση σε φυσική ταχύτητα ντόπιων (1.0x – 1.15x)",
            phoneticFocusExplanation = "Εξάσκηση σε πλήρεις προτάσεις με αντωνυμίες (esqueci-me, ajudar-me, mostrar-me) χωρίς επιβράδυνση.",
            bridgeRuleTip = "Συνειρμοί έκτακτης ανάγκης: Urgente = Urgent, Possível = Possible, Confirmar = Confirm, Solução = Solution.",
            dialogueScenario = DialogueScenario(
                id = "unit_pt_12",
                language = TargetLanguage.PORTUGUESE_PT,
                title = "Επίλυση Απρόοπτου",
                subtitle = "Απεργία στο μετρό και χαμένα κλειδιά",
                level = CefrLevel.B1,
                npcRole = "Apoio ao Estudante (Υποστήριξη Φοιτητών)",
                turns = listOf(
                    DialogueTurn(0, "Boa tarde, parece preocupado. O que aconteceu?", "Καλό απόγευμα, φαίνεστε ανήσυχος. Τι συνέβη;", "Πες: «Ξέχασα τα κλειδιά μου μέσα στο σπίτι!»", "Esqueci-me das chaves dentro de casa!", "Σκεσί-μ ντας σάβς ντέντρου ντ κάζα!", listOf("Esqueci-me das chaves")),
                    DialogueTurn(1, "Calma, vamos ligar ao senhorio para resolver isso.", "Ηρεμήστε, θα καλέσουμε τον ιδιοκτήτη για να το λύσουμε.", "Πες: «Όλα λύθηκαν, ευχαριστώ για την υπομονή!»", "Está tudo resolvido, obrigado pela paciência!", "Στά τούντου ρεζολβίντου, ομπριγκάντου πέλα πασιένσια!", listOf("Muito obrigado pela ajuda"))
                )
            )
        )
    )

    private val frenchUnits: List<CurriculumUnit> = listOf(
        CurriculumUnit(
            unitNumber = 1,
            language = TargetLanguage.FRENCH_FR,
            level = CefrLevel.A1,
            title = "1. Οι Βασικοί Ήχοι & Χαιρετισμοί",
            subtitle = "Άφωνα τελικά σύμφωνα, ou («ου») & ευγένεια",
            phoneticFocusTitle = "Άφωνα τελικά -s, -t, -d, -x (CaReFuL rule)",
            phoneticFocusExplanation = "Στα γαλλικά τα τελικά σύμφωνα συνήθως δεν προφέρονται (Bonjour → Μπονζούρ, Merci → Μερσί, S'il vous plaît → Σιλ βου πλε).",
            bridgeRuleTip = "Συνειρμός: Bonjour = Καλή μέρα, Enchanté = Enchanted (χάρηκα).",
            dialogueScenario = DialogueScenariosData.scenariosFor(TargetLanguage.FRENCH_FR).first()
        ),
        CurriculumUnit(
            unitNumber = 2,
            language = TargetLanguage.FRENCH_FR,
            level = CefrLevel.A1,
            title = "2. Πανεπιστήμιο & Γνωριμίες",
            subtitle = "Σπουδές, liaison & επικοινωνία",
            phoneticFocusTitle = "La Liaison: σύνδεση τελικού -s με φωνήεν (suis_étudiant)",
            phoneticFocusExplanation = "Όταν μια λέξη τελειώνει σε άφωνο -s και η επόμενη αρχίζει από φωνήεν, ακούγεται «ζ».",
            bridgeRuleTip = "Συνειρμός: Université = University, Étudiant = Student, Bibliothèque = Βιβλιοθήκη.",
            dialogueScenario = DialogueScenariosData.scenariosFor(TargetLanguage.FRENCH_FR).first()
        ),
        CurriculumUnit(
            unitNumber = 3,
            language = TargetLanguage.FRENCH_FR,
            level = CefrLevel.A1,
            title = "3. Μετακινήσεις & Σταθμοί",
            subtitle = "Gare, métro, billet & κατευθύνσεις",
            phoneticFocusTitle = "Δίφθογγοι oi («ουά») και au/eau («ο»)",
            phoneticFocusExplanation = "Το 'oi' προφέρεται πάντα «ουά» (trois, droite) και το 'eau' προφέρεται απλό «ο» (eau).",
            bridgeRuleTip = "Συνειρμός: Billet = Εισιτήριο, Métro = Μετρό, Place = Πλατεία.",
            dialogueScenario = DialogueScenariosData.scenariosFor(TargetLanguage.FRENCH_FR).getOrElse(1) {
                DialogueScenariosData.scenariosFor(TargetLanguage.FRENCH_FR).first()
            }
        ),
        CurriculumUnit(
            unitNumber = 4,
            language = TargetLanguage.FRENCH_FR,
            level = CefrLevel.A1,
            title = "4. Καφέ & Μπιστρό",
            subtitle = "Παραγγελία, φαγητό & λογαριασμός",
            phoneticFocusTitle = "Ρινικά φωνήεντα an/en, on, in",
            phoneticFocusExplanation = "Τα φωνήεντα πριν από n/m βγαίνουν ρινικά χωρίς να ακουμπά η γλώσσα στον ουρανίσκο.",
            bridgeRuleTip = "Συνειρμός: Addition = Λογαριασμός, Fromage = Τυρί, Poisson = Ψάρι.",
            dialogueScenario = DialogueScenariosData.scenariosFor(TargetLanguage.FRENCH_FR).last()
        ),
        CurriculumUnit(
            unitNumber = 5,
            language = TargetLanguage.FRENCH_FR,
            level = CefrLevel.A2,
            title = "5. Σπίτι & Καθημερινότητα",
            subtitle = "Διαμέρισμα, Wi-Fi & ρήματα κίνησης",
            phoneticFocusTitle = "Στρογγυλό 'u' («ι» με χείλη για «ου») vs 'ou' («ου»)",
            phoneticFocusExplanation = "Διαφορά ανάμεσα στο rue («ρι») και στο roue («ρου»).",
            bridgeRuleTip = "Συνειρμός: Appartement = Apartment, Clé = Κλειδί.",
            dialogueScenario = DialogueScenariosData.scenariosFor(TargetLanguage.FRENCH_FR).first()
        ),
        CurriculumUnit(
            unitNumber = 6,
            language = TargetLanguage.FRENCH_FR,
            level = CefrLevel.A2,
            title = "6. Αγορές, Υγεία & Έξοδος",
            subtitle = "Φαρμακείο, τιμές & κοινωνική ζωή",
            phoneticFocusTitle = "Κατάληξη -er / -ez → καθαρό «ε»",
            phoneticFocusExplanation = "Στα ρήματα πρώτης συζυγίας το -er προφέρεται πάντα «ε» (parler → παρλέ).",
            bridgeRuleTip = "Συνειρμός: Pharmacie = Φαρμακείο, Prix = Price, Voyage = Ταξίδι.",
            dialogueScenario = DialogueScenariosData.scenariosFor(TargetLanguage.FRENCH_FR).last()
        )
    )

    fun unitsFor(language: TargetLanguage): List<CurriculumUnit> = when (language) {
        TargetLanguage.PORTUGUESE_PT -> portugueseUnits
        TargetLanguage.FRENCH_FR -> frenchUnits
    }

    fun unitByNumber(language: TargetLanguage, unitNumber: Int): CurriculumUnit? =
        unitsFor(language).find { it.unitNumber == unitNumber }
}
