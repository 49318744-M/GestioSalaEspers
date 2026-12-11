# Jocs de proves – Pràctica 3 (Sala d'espera d'urgències)

Tots els fitxers de dades són a l'arrel del projecte (Eclipse els busca allà).

| Fitxer | Per a què serveix |
|---|---|
| `pacients.txt` | 20 pacients correctes de les 4 especialitats (inclou els exemples de l'enunciat) |
| `pacients_error.txt` | La línia 3 té l'edat en lletres → `FormatFitxer` |
| `pacients_sala_plena.txt` | 32 pacients → a partir del 31è salta `SalaPlena` |

## 1. Càlcul del grau (F2) amb `pacients.txt`

Carregar el fitxer (opció 6) i assignar el grau a tots (opció 2, codi 0).

| Codi | Pacient | Càlcul | Grau esperat |
|---|---|---|---|
| 1 | Marta Puig, gine, 30, 2n fill, diabetis | 1.5 + 0.5 | **2.00** (exemple de l'enunciat) |
| 2 | Joan Roca, trauma, 66 | 3.3 | **3.30** (exemple de l'enunciat) |
| 3 | Pere Vidal, cardio, 50, 22 min | 2.5 + 4·0.1 | **2.90** (exemple de l'enunciat) |
| 5 | Núria Soler, gine, 28, 1r fill, diabetis | 1.4 + 0.3 + 0.5 | **2.20** |
| 6 | Anna Martí, gine, 35, 1r fill | 1.75 + 0.3 | **2.05** |
| 7 | Jordi Pons, trauma, 17 | 0.85 | **0.85** (exemple de l'enunciat) |
| 8 | Carme Vila, trauma, 81 | 4.05 | **4.05** (exemple de l'enunciat) |
| 9 | Josep Mas, cardio, 72, 45 min | 3.6 + 9·0.1 | **4.50** |
| 10 | Rosa Font, cardio, 60, 4 min | 3.0 + 0 (menys de 5 min) | **3.00** |
| 11 | Miquel Serra, cardio, 85, 90 min | 4.25 + 1.8 = 6.05 → màxim | **5.00** |
| 13 | Montse Camps, altres, 46 | 2.3 | **2.30** (exemple de l'enunciat) |
| 19 | Èric Costa, altres, 0 | 0 | **0.00** (límit inferior) |

## 2. Consultes (F9) amb els 20 pacients carregats

| Consulta | Resultat esperat |
|---|---|
| Pacients de cardiologia | 5 |
| Pacients de ginecologia | 5 |
| Grau més alt de cardiologia (amb cribratge fet) | 5.00 |
| Grau més alt d'una especialitat sense cribratge | Missatge "no hi ha pacients … amb grau assignat" |
| Pacients amb al·lèrgies | 6 |
| Dones amb diabetis gestacional | 3 |
| Cardiologia amb més de 20 minuts | 3 (22, 45 i 90 min) |
| Cardiologia amb més de 90 minuts | 0 (és "més de", no "igual o més") |

## 3. Atendre i incrementar (F3, F4)

| Pas | Resultat esperat |
|---|---|
| Atendre (opció 4) | Surt Miquel Serra (5.00) i s'afegeix a `pacients_atesos.txt` |
| Atendre altra vegada | Surt Josep Mas (4.50); empata amb Teresa Gil però va arribar abans |
| Incrementar 0.5 a tothom (opció 3) | Teresa Gil passa a 5.00 (no supera el màxim), Joan Roca a 3.80 |
| Atendre amb la sala buida o sense cap cribratge fet | Missatge "no hi ha cap pacient amb grau assignat" |

## 4. Errors i excepcions

| Prova | Resultat esperat |
|---|---|
| Lletres a "Opció", "Edat" o "Minuts" | "Cal escriure un número enter" i torna a preguntar (`NumberFormatException`) |
| Opció 12 al menú | "El valor ha d'estar entre 0 i 9" |
| Resposta "X" a una pregunta S/N | "Respon S o N" |
| Assignar grau al codi 999 | `PacientNoTrobat` → missatge |
| Carregar `noexisteix.txt` | `FileNotFoundException` → "No s'ha trobat el fitxer" |
| Carregar `pacients_error.txt` | `FormatFitxer` a la línia 3; queda carregat 1 pacient |
| Carregar `pacients_sala_plena.txt` | `SalaPlena`; queden 30 pacients |
| Registrar un pacient amb la sala plena (opció 1) | Avisa abans de demanar les dades |
| Recuperar la sala sense haver-la guardat | "No hi ha cap sala guardada" |

## 5. Guardar i recuperar (F7, F8)

1. Carregar `pacients.txt`, assignar graus, atendre 2 pacients.
2. Guardar (opció 7) → es crea `sala.ser`.
3. Registrar un pacient nou (rep el codi 21).
4. Recuperar (opció 8) → tornen a ser 18 pacients, sense el nou, i amb els mateixos graus.
5. Registrar un pacient → rep el codi 21 (el comptador de codis també es guarda).
