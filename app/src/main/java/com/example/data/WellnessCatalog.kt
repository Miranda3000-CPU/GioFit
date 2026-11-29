package com.example.data

import com.example.model.ExerciseAnimationType
import com.example.model.ExerciseTemplate
import com.example.model.MoodOption
import com.example.model.ScientificArticle
import com.example.model.WorkoutEnvironment
import com.example.model.WorkoutProgram

object WellnessCatalog {

    val moodOptions: List<MoodOption> = listOf(
        MoodOption(1, "Esgotada", "Dia pesado, pedindo pausa e acolhimento"),
        MoodOption(2, "Ansiosa", "Mente agitada ou tensao corporal"),
        MoodOption(3, "Neutra", "Estavel, seguindo o ritmo do dia"),
        MoodOption(4, "Tranquila", "Equilibrada, com clareza e leveza"),
        MoodOption(5, "Radiante", "Confiante, energizada e motivada")
    )

    val workoutPrograms: List<WorkoutProgram> = listOf(
        WorkoutProgram(
            id = "gym_gluteos",
            title = "Gluteos & Posteriores",
            subtitle = "Foco em hipertrofia segura, estabilidade pelvica e forca",
            environment = WorkoutEnvironment.GYM,
            estimatedMinutes = 45,
            focusTag = "Inferiores",
            level = "Intermediario",
            exercises = listOf(
                ExerciseTemplate(
                    id = "gym_hip_thrust",
                    name = "Elevacao Pelvica na Barra",
                    muscleGroup = "Gluteo Maximo",
                    sets = 4,
                    repsDescription = "10 a 12 reps",
                    restSeconds = 60,
                    animationType = ExerciseAnimationType.HIP_THRUST,
                    inhaleCue = "Inspire ao descer o quadril com controle",
                    exhaleCue = "Expire contraindo os gluteos no topo por 1s",
                    postureCues = listOf(
                        "Apoie a borda inferior das escapulas no banco",
                        "Mantenha o queixo levemente recolhido olhando a frente",
                        "Tornozelos alinhados abaixo dos joelhos no ponto mais alto"
                    ),
                    safetyTip = "Evite hiperextensao da lombar no topo; neutralize a pelve em retroversao suave."
                ),
                ExerciseTemplate(
                    id = "gym_rdl",
                    name = "Stiff com Halteres",
                    muscleGroup = "Posteriores & Gluteos",
                    sets = 3,
                    repsDescription = "10 a 12 reps",
                    restSeconds = 60,
                    animationType = ExerciseAnimationType.ROMANIAN_DEADLIFT,
                    inhaleCue = "Inspire deslizando os halteres rente as coxas",
                    exhaleCue = "Expire empurrando o quadril para frente ao subir",
                    postureCues = listOf(
                        "Coluna neutra e ombros encaixados longe das orelhas",
                        "Joelhos semi-flexionados e estaveis durante toda a descida",
                        "Desca apenas ate sentir alongar os posteriores sem arredondar a lombar"
                    ),
                    safetyTip = "Se sentir tensao lombar, reduza a amplitude e aproxime o peso do centro de gravidade."
                ),
                ExerciseTemplate(
                    id = "gym_sumo_squat",
                    name = "Agachamento Sumo com Halter",
                    muscleGroup = "Gluteos & Adutores",
                    sets = 3,
                    repsDescription = "12 reps",
                    restSeconds = 60,
                    animationType = ExerciseAnimationType.SQUAT,
                    inhaleCue = "Inspire descendo o quadril entre os calcanhares",
                    exhaleCue = "Expire pressionando o chao com toda a planta do pe",
                    postureCues = listOf(
                        "Pes mais afastados que os ombros, pontas abertas a 35 graus",
                        "Joelhos acompanham exatamente a direcao das pontas dos pes",
                        "Peito aberto e abdome ativado protegendo a coluna"
                    ),
                    safetyTip = "Nao deixe os joelhos cairem para dentro na subida."
                ),
                ExerciseTemplate(
                    id = "gym_kickback",
                    name = "Gluteo Coice na Polia ou Caneleira",
                    muscleGroup = "Gluteo Maximo & Medio",
                    sets = 3,
                    repsDescription = "15 reps cada lado",
                    restSeconds = 45,
                    animationType = ExerciseAnimationType.GLUTE_KICKBACK,
                    inhaleCue = "Inspire trazendo a perna de volta devagar",
                    exhaleCue = "Expire estendendo a perna sem balancar o tronco",
                    postureCues = listOf(
                        "Tronco estavel levemente inclinado e core firme",
                        "Movimento nasce exclusivamente do quadril, nao da lombar",
                        "Controle a fase de retorno por 2 segundos"
                    ),
                    safetyTip = "Evite girar o quadril ou arquear as costas para ganhar altura."
                )
            )
        ),
        WorkoutProgram(
            id = "gym_superiores",
            title = "Superiores & Postura Elegante",
            subtitle = "Costas fortes, ombros definidos e alivio de tensao cervical",
            environment = WorkoutEnvironment.GYM,
            estimatedMinutes = 40,
            focusTag = "Superiores",
            level = "Todos os niveis",
            exercises = listOf(
                ExerciseTemplate(
                    id = "gym_row",
                    name = "Remada Curvada com Halteres",
                    muscleGroup = "Costas & Postura",
                    sets = 4,
                    repsDescription = "12 reps",
                    restSeconds = 50,
                    animationType = ExerciseAnimationType.ROW,
                    inhaleCue = "Inspire estendendo os bracos com controle",
                    exhaleCue = "Expire puxando os cotovelos em direcao ao quadril",
                    postureCues = listOf(
                        "Incline o tronco mantendo a coluna longa e neutra",
                        "Junte as escapulas no final da puxada sem encolher os ombros",
                        "Pescoco alinhado com a coluna olhando para o chao a frente"
                    ),
                    safetyTip = "Fortalecer a musculatura dorsal reduz sobrecarga no trapezio e melhora a postura diaria."
                ),
                ExerciseTemplate(
                    id = "gym_press",
                    name = "Desenvolvimento com Halteres",
                    muscleGroup = "Ombros & Estabilidade",
                    sets = 3,
                    repsDescription = "10 a 12 reps",
                    restSeconds = 60,
                    animationType = ExerciseAnimationType.SHOULDER_PRESS,
                    inhaleCue = "Inspire descendo os halteres na linha das orelhas",
                    exhaleCue = "Expire elevando os bracos sem travar os cotovelos",
                    postureCues = listOf(
                        "Cotovelos levemente a frente da linha dos ombros (plano escapular)",
                        "Costelas fechadas e gluteos contraidos para nao arquear a lombar",
                        "Movimento fluido e simetrico"
                    ),
                    safetyTip = "Prefira carga moderada para preservar as articulacoes dos ombros."
                ),
                ExerciseTemplate(
                    id = "gym_pushup_inclined",
                    name = "Flexao Inclinada no Banco",
                    muscleGroup = "Peitoral, Triceps & Core",
                    sets = 3,
                    repsDescription = "10 a 14 reps",
                    restSeconds = 45,
                    animationType = ExerciseAnimationType.PUSH_UP,
                    inhaleCue = "Inspire aproximando o peito do apoio",
                    exhaleCue = "Expire empurrando o banco mantendo o corpo em prancha",
                    postureCues = listOf(
                        "Maos alinhadas abaixo dos ombros, dedos bem abertos",
                        "Cotovelos apontam a 45 graus para tras, nunca abertos a 90",
                        "Quadril na mesma linha dos ombros e tornozelos"
                    ),
                    safetyTip = "Mantenha o quadril firme sem deixar a barriga ceder."
                ),
                ExerciseTemplate(
                    id = "gym_plank",
                    name = "Prancha Abdominal Estabilizadora",
                    muscleGroup = "Core Profundo",
                    sets = 3,
                    repsDescription = "35 a 45 seg",
                    restSeconds = 40,
                    animationType = ExerciseAnimationType.PLANK,
                    inhaleCue = "Inspire pelo nariz expandindo as costelas",
                    exhaleCue = "Expire pela boca ativando o assoalho pelvico e umbigo",
                    postureCues = listOf(
                        "Cotovelos exatamente abaixo dos ombros",
                        "Gluteos ativos e calcanhares empurrando para tras",
                        "Respiracao continua sem prender o ar"
                    ),
                    safetyTip = "Interrompa a serie caso sinta desconforto lombar antes de completar o tempo."
                )
            )
        ),
        WorkoutProgram(
            id = "gym_pernas_core",
            title = "Pernas Completas & Core",
            subtitle = "Equilibrio entre quadriceps, gluteos e estabilidade central",
            environment = WorkoutEnvironment.GYM,
            estimatedMinutes = 45,
            focusTag = "Inferiores & Core",
            level = "Intermediario",
            exercises = listOf(
                ExerciseTemplate(
                    id = "gym_squat_goblet",
                    name = "Agachamento Goblet com Halter",
                    muscleGroup = "Quadriceps & Gluteos",
                    sets = 4,
                    repsDescription = "12 reps",
                    restSeconds = 60,
                    animationType = ExerciseAnimationType.SQUAT,
                    inhaleCue = "Inspire descendo com o tronco ereto",
                    exhaleCue = "Expire subindo com energia pelos calcanhares",
                    postureCues = listOf(
                        "Segure o halter verticalmente proximo ao esterno",
                        "Mantenha os tres pontos de apoio do pe firmes no chao",
                        "Controle 2 segundos na descida"
                    ),
                    safetyTip = "Use anilhas baixas sob os calcanhares apenas se houver pouca mobilidade de tornozelo."
                ),
                ExerciseTemplate(
                    id = "gym_lunge_dumbbell",
                    name = "Afundo Estacionario com Halteres",
                    muscleGroup = "Quadriceps & Gluteo Medio",
                    sets = 3,
                    repsDescription = "10 reps cada perna",
                    restSeconds = 60,
                    animationType = ExerciseAnimationType.LUNGE,
                    inhaleCue = "Inspire flexionando ambos os joelhos a 90 graus",
                    exhaleCue = "Expire empurrando o chao com a perna da frente",
                    postureCues = listOf(
                        "Distancia dos pes na largura do quadril para maior equilibrio",
                        "Tronco levemente inclinado a frente mantendo coluna reta",
                        "Joelho da frente alinhado com o segundo dedo do pe"
                    ),
                    safetyTip = "Desca na vertical como um elevador, evitando projetar o joelho alem do confortavel."
                ),
                ExerciseTemplate(
                    id = "gym_rdl_2",
                    name = "Stiff Unilateral ou Bilateral",
                    muscleGroup = "Posteriores de Coxa",
                    sets = 3,
                    repsDescription = "12 reps",
                    restSeconds = 50,
                    animationType = ExerciseAnimationType.ROMANIAN_DEADLIFT,
                    inhaleCue = "Inspire levando o quadril para tras",
                    exhaleCue = "Expire retornando a postura ereta",
                    postureCues = listOf(
                        "Escapulas conectadas desde antes de iniciar o movimento",
                        "Pes paralelos na largura do quadril",
                        "Peso proximo a linha media dos pes"
                    ),
                    safetyTip = "Priorize a sensacao de alongamento atras da coxa."
                ),
                ExerciseTemplate(
                    id = "gym_cat_cow_cooldown",
                    name = "Mobilidade Gato-Camelo Pos-Treino",
                    muscleGroup = "Coluna & Sistema Nervoso",
                    sets = 2,
                    repsDescription = "8 ciclos lentos",
                    restSeconds = 30,
                    animationType = ExerciseAnimationType.CAT_COW,
                    inhaleCue = "Inspire abrindo o peito suavemente",
                    exhaleCue = "Expire arredondando a coluna e relaxando o pescoco",
                    postureCues = listOf(
                        "Maos sob os ombros e joelhos sob os quadris",
                        "Movimento sincronizado com respiracao lenta",
                        "Sem forcar extremos articulares"
                    ),
                    safetyTip = "Ajuda a desacelerar a frequencia cardiaca e reduzir o cortisol pos-treino."
                )
            )
        ),
        WorkoutProgram(
            id = "home_gluteos_tapete",
            title = "Bumbum & Pernas no Tapete",
            subtitle = "Treino eficiente em casa usando apenas o peso do corpo",
            environment = WorkoutEnvironment.HOME,
            estimatedMinutes = 30,
            focusTag = "Em Casa • Gluteos",
            level = "Iniciante / Intermediario",
            exercises = listOf(
                ExerciseTemplate(
                    id = "home_glute_bridge",
                    name = "Ponte de Gluteos Unilateral ou Bilateral",
                    muscleGroup = "Gluteos & Core",
                    sets = 4,
                    repsDescription = "15 reps",
                    restSeconds = 40,
                    animationType = ExerciseAnimationType.HIP_THRUST,
                    inhaleCue = "Inspire apoiando o quadril suavemente no tapete",
                    exhaleCue = "Expire elevando a pelve e contraindo no topo",
                    postureCues = listOf(
                        "Calcanhares proximos aos gluteos e pes firmes",
                        "Costelas alinhadas sem estufar a caixa toracica",
                        "Segure 2 segundos no ponto mais alto"
                    ),
                    safetyTip = "Excelente para ativacao muscular sem impacto nos joelhos."
                ),
                ExerciseTemplate(
                    id = "home_reverse_lunge",
                    name = "Afundo Reverso Controlado",
                    muscleGroup = "Gluteos & Coxas",
                    sets = 3,
                    repsDescription = "12 reps cada lado",
                    restSeconds = 45,
                    animationType = ExerciseAnimationType.LUNGE,
                    inhaleCue = "Inspire dando um passo atras e descendo o joelho",
                    exhaleCue = "Expire retornando a posicao inicial",
                    postureCues = listOf(
                        "Peso concentrado na perna da frente",
                        "Maos na cintura ou unidas a frente do peito para equilibrio",
                        "Olhar fixo em um ponto a frente"
                    ),
                    safetyTip = "O passo para tras protege mais os joelhos do que o passo a frente."
                ),
                ExerciseTemplate(
                    id = "home_squat_pulse",
                    name = "Agachamento com Pausa em Baixo",
                    muscleGroup = "Pernas & Gluteos",
                    sets = 3,
                    repsDescription = "12 a 15 reps",
                    restSeconds = 45,
                    animationType = ExerciseAnimationType.SQUAT,
                    inhaleCue = "Inspire descendo em 3 segundos",
                    exhaleCue = "Expire subindo apos 1 segundo de pausa",
                    postureCues = listOf(
                        "Pes na largura dos ombros",
                        "Coluna neutra sem inclinar demais o tronco",
                        "Joelhos sempre acompanhando os pes"
                    ),
                    safetyTip = "A cadencia lenta aumenta o estimulo muscular mesmo sem pesos extras."
                ),
                ExerciseTemplate(
                    id = "home_kickback_mat",
                    name = "Coice em 4 Apoios no Tapete",
                    muscleGroup = "Gluteos",
                    sets = 3,
                    repsDescription = "15 reps cada lado",
                    restSeconds = 35,
                    animationType = ExerciseAnimationType.GLUTE_KICKBACK,
                    inhaleCue = "Inspire aproximando o joelho sem tocar o chao",
                    exhaleCue = "Expire empurrando o calcanhar para o teto",
                    postureCues = listOf(
                        "Antebracos ou maos apoiados mantendo o tronco paralelo ao chao",
                        "Pe flexionado em 90 graus empurrando o teto",
                        "Abdome firme para nao balancar a lombar"
                    ),
                    safetyTip = "Use um colchonete dobrado caso os joelhos sintam pressao."
                )
            )
        ),
        WorkoutProgram(
            id = "home_fullbody_energy",
            title = "Full Body Energizante 25 min",
            subtitle = "Circuito equilibrado para elevar disposicao e aliviar estresse",
            environment = WorkoutEnvironment.HOME,
            estimatedMinutes = 25,
            focusTag = "Em Casa • Energia",
            level = "Todos os niveis",
            exercises = listOf(
                ExerciseTemplate(
                    id = "home_fb_squat",
                    name = "Agachamento Livre Ritmado",
                    muscleGroup = "Corpo Inferior",
                    sets = 3,
                    repsDescription = "15 reps",
                    restSeconds = 40,
                    animationType = ExerciseAnimationType.SQUAT,
                    inhaleCue = "Inspire ao flexionar os quadris e joelhos",
                    exhaleCue = "Expire ao retornar a posicao ereta",
                    postureCues = listOf(
                        "Ritmo continuo e respiracao coordenada",
                        "Calcanhares totalmente apoiados no solo",
                        "Ombros relaxados"
                    ),
                    safetyTip = "Excelente para ativar a circulacao e melhorar o foco mental."
                ),
                ExerciseTemplate(
                    id = "home_fb_pushup",
                    name = "Flexao com Joelhos Apoiados",
                    muscleGroup = "Superiores & Core",
                    sets = 3,
                    repsDescription = "10 a 12 reps",
                    restSeconds = 45,
                    animationType = ExerciseAnimationType.PUSH_UP,
                    inhaleCue = "Inspire levando o peito em direcao as maos",
                    exhaleCue = "Expire estendendo os bracos",
                    postureCues = listOf(
                        "Joelhos apoiados no tapete mantendo linha reta ate os ombros",
                        "Cotovelos voltados levemente para tras",
                        "Gluteos levemente contraidos"
                    ),
                    safetyTip = "Nao force o pescoco olhando para cima; olhe entre as maos."
                ),
                ExerciseTemplate(
                    id = "home_fb_plank",
                    name = "Prancha com Respiracao Profunda",
                    muscleGroup = "Abdomen & Lombar",
                    sets = 3,
                    repsDescription = "30 a 40 seg",
                    restSeconds = 40,
                    animationType = ExerciseAnimationType.PLANK,
                    inhaleCue = "Inspire suave pelo nariz durante 3 segundos",
                    exhaleCue = "Expire longo pela boca ativando o core",
                    postureCues = listOf(
                        "Ombros afastados das orelhas empurrando o chao",
                        "Quadril estavel sem cair ou subir demais",
                        "Olhar voltado para o espaco entre os antebracos"
                    ),
                    safetyTip = "Respirar devagar transforma o esforco isometrico em regulacao emocional."
                ),
                ExerciseTemplate(
                    id = "home_fb_catcow",
                    name = "Fluxo Gato-Camelo & Alongamento",
                    muscleGroup = "Mobilidade & Relaxamento",
                    sets = 2,
                    repsDescription = "10 ciclos",
                    restSeconds = 30,
                    animationType = ExerciseAnimationType.CAT_COW,
                    inhaleCue = "Inspire elevando o olhar e abrindo o torax",
                    exhaleCue = "Expire curvando a coluna e soltando o ar",
                    postureCues = listOf(
                        "Movimento lento e consciente",
                        "Alivia rigidez da lombar e pescoco",
                        "Sinta cada vertebra se mover"
                    ),
                    safetyTip = "Fechamento perfeito para reduzir tensao acumulada ao longo do dia."
                )
            )
        ),
        WorkoutProgram(
            id = "home_mobility_calm",
            title = "Mobilidade, Core & Descompressao",
            subtitle = "Para dias cansativos, TPM ou busca por serenidade fisica",
            environment = WorkoutEnvironment.HOME,
            estimatedMinutes = 20,
            focusTag = "Em Casa • Leveza",
            level = "Restaurativo",
            exercises = listOf(
                ExerciseTemplate(
                    id = "calm_catcow",
                    name = "Respiracao & Gato-Camelo Fluido",
                    muscleGroup = "Coluna & Sistema Nervoso",
                    sets = 3,
                    repsDescription = "8 respiracoes lentas",
                    restSeconds = 30,
                    animationType = ExerciseAnimationType.CAT_COW,
                    inhaleCue = "Inspire por 4 segundos abrindo o peito",
                    exhaleCue = "Expire por 6 segundos curvando suavemente",
                    postureCues = listOf(
                        "Apoie os punhos confortavelmente sob os ombros",
                        "Exalacao mais longa estimula o nervo vago",
                        "Sem pressa entre as repeticoes"
                    ),
                    safetyTip = "Ideal para dias de ansiedade elevada ou cansaco mental."
                ),
                ExerciseTemplate(
                    id = "calm_bridge",
                    name = "Ponte Restaurativa com Pausa",
                    muscleGroup = "Gluteos & Estabilidade Pelvica",
                    sets = 3,
                    repsDescription = "12 reps suaves",
                    restSeconds = 35,
                    animationType = ExerciseAnimationType.HIP_THRUST,
                    inhaleCue = "Inspire preparando o abdome no chao",
                    exhaleCue = "Expire subindo o quadril vertebra por vertebra",
                    postureCues = listOf(
                        "Bracos relaxados ao lado do corpo no tapete",
                        "Movimento articulado na descida",
                        "Pes bem apoiados sem tensao nos dedos"
                    ),
                    safetyTip = "Ajuda a aliviar desconfortos lombares causados por longas horas sentada."
                ),
                ExerciseTemplate(
                    id = "calm_plank",
                    name = "Prancha Suave de Ativacao",
                    muscleGroup = "Core & Postura",
                    sets = 2,
                    repsDescription = "25 seg",
                    restSeconds = 35,
                    animationType = ExerciseAnimationType.PLANK,
                    inhaleCue = "Inspire mantendo as costelas estaveis",
                    exhaleCue = "Expire sentindo o centro do corpo firme",
                    postureCues = listOf(
                        "Pode apoiar os joelhos se preferir menor intensidade",
                        "Mantenha o alinhamento cervical",
                        "Sorria ou relaxe a mandibula durante a isometria"
                    ),
                    safetyTip = "Consistencia suave supera treinos extremos esporadicos."
                )
            )
        )
    )

    val scientificArticles: List<ScientificArticle> = listOf(
        ScientificArticle(
            id = "gordon_2018",
            title = "Treino de Forca e Reducao de Sintomas Depressivos",
            authorsAndJournal = "Gordon et al. • JAMA Psychiatry",
            year = 2018,
            category = "Musculacao & Mente",
            summary = "Meta-analise de 33 ensaios clinicos randomizados (1.877 participantes) avaliando o impacto do treinamento resistido sobre o humor e sintomas depressivos.",
            keyFinding = "O treino de forca reduziu significativamente os sintomas depressivos (tamanho de efeito medio 0,66), independentemente do ganho maximo de carga ou volume total.",
            practicalTip = "Nao e preciso levantar cargas extremas para sentir melhora emocional: comparecer a sessao e executar seus movimentos com seguranca ja gera beneficio real.",
            referenceCitation = "Gordon BR, McDowell CP, Hallgren M, Meyer JD, Lyons M, Herring MP. JAMA Psychiatry. 2018;75(6):566-576."
        ),
        ScientificArticle(
            id = "chekroud_2018",
            title = "A Dose Ideal de Exercicio para a Saude Emocional",
            authorsAndJournal = "Chekroud et al. • The Lancet Psychiatry",
            year = 2018,
            category = "Frequencia & Equilibrio",
            summary = "Estudo observacional com 1,2 milhao de adultos analisando a relacao entre tipos, duracao e frequencia de exercicio e dias de saude mental fragil por mes.",
            keyFinding = "Quem pratica atividade fisica relata cerca de 1,5 dias a menos de sofrimento mental por mes. A zona ideal ficou entre 30 e 60 minutos (pico em 45 min), de 3 a 5 vezes por semana.",
            practicalTip = "Consistencia moderada vence o excesso: treinos de 25 a 45 minutos, 3 a 5 vezes na semana, protegem mais o bem-estar do que rotinas exaustivas.",
            referenceCitation = "Chekroud SR, Gueorguieva R, Zheutlin AB, et al. The Lancet Psychiatry. 2018;5(9):739-746."
        ),
        ScientificArticle(
            id = "singh_2023",
            title = "Atividade Fisica como Pilar para Ansiedade e Estresse",
            authorsAndJournal = "Singh et al. • British Journal of Sports Medicine",
            year = 2023,
            category = "Ansiedade & Estresse",
            summary = "Revisao guarda-chuva abrangendo 97 revisoes sistematicas (1.039 ensaios clinicos e 128.119 pessoas) sobre exercicio para depressao, ansiedade e angustia.",
            keyFinding = "Todas as modalidades (forca, aerobio, mobilidade e praticas mente-corpo) promoveram melhorias medias a grandes em sintomas de ansiedade (-0,42), depressao (-0,43) e estresse (-0,60).",
            practicalTip = "Nos dias mais tensos, ate uma sessao curta de 20 minutos em casa ou mobilidade respiratoria traz alivio mensuravel.",
            referenceCitation = "Singh B, Olds T, Curtis R, et al. Br J Sports Med. 2023;57(18):1203-1209."
        ),
        ScientificArticle(
            id = "who_2020",
            title = "Diretrizes da OMS: Movimento, Sono e Saude Feminina",
            authorsAndJournal = "OMS / Bull et al. • Br J Sports Medicine",
            year = 2020,
            category = "Diretrizes & Sono",
            summary = "Recomendacoes globais da Organizacao Mundial da Saude integrando desfechos de saude mental, qualidade do sono e especificidades femininas.",
            keyFinding = "Combinar fortalecimento muscular em 2 ou mais dias da semana com 150-300 min semanais de atividade moderada melhora o sono, reduz ansiedade e fortalece ossos e articulacoes.",
            practicalTip = "Qualquer movimento conta: nos dias sem energia para academia, um treino leve no tapete ainda soma para sua saude integral.",
            referenceCitation = "Bull FC, Al-Ansari SS, Biddle S, et al. World Health Organization 2020 Guidelines. Br J Sports Med. 2020;54(24):1451-1462."
        )
    )
}
