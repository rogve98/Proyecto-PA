# Diccionario de datos — TEDS-A 2006-2023

Fuente: SAMHSA, *Treatment Episode Data Set — Admissions (TEDS-A): Combined Public Use File (2006-2023)*, archivo `tedsa_puf_2006_2023.csv` y su codebook (`teds-a-2006_2023-ds0001-info-codebook_v1.pdf`).

- **Registros:** 32,947,133 admisiones (más el encabezado); 62 columnas; separador coma; sin comillas; fin de línea CRLF.
- **Unidad de análisis:** la *admisión* a tratamiento, no la persona. Alguien que ingresa dos veces cuenta dos veces.
- **Faltantes:** el código `-9` significa dato faltante, desconocido, no recolectado o inválido. El estadígrafo lo excluye de las frecuencias.
- **Columnas en los criterios:** el programa numera las columnas desde 1. Por ejemplo, `col25 = 2` filtra `SUB1` = alcohol.
- **Frecuencias de referencia:** la última columna de cada tabla es la frecuencia que reporta el codebook para el archivo completo. Sirve para verificar los resultados del programa: por ejemplo, `col25 = 2` debe aceptar exactamente 11,526,593 registros.

## Columnas

| N.º (`colN`) | Columna | Descripción | Tipo |
|---:|---|---|---|
| 1 | `ADMYR` | Año de admisión | Año |
| 2 | `CASEID` | Identificador del caso (único por registro) | Identificador |
| 3 | `STFIPS` | Estado (código FIPS del censo) | Categórica (códigos) |
| 4 | `EDUC` | Escolaridad | Categórica (códigos) |
| 5 | `MARSTAT` | Estado civil | Categórica (códigos) |
| 6 | `SERVICES` | Tipo de servicio o modalidad de tratamiento | Categórica (códigos) |
| 7 | `DETCRIM` | Detalle de la referencia del sistema de justicia | Categórica (códigos) |
| 8 | `NOPRIOR` | Tratamientos previos por consumo de sustancias | Categórica (códigos) |
| 9 | `PSOURCE` | Fuente de referencia | Categórica (códigos) |
| 10 | `ARRESTS` | Arrestos en los últimos 30 días | Categórica (códigos) |
| 11 | `EMPLOY` | Situación laboral | Categórica (códigos) |
| 12 | `METHUSE` | Terapia de opioides asistida con medicamento | Categórica (códigos) |
| 13 | `PSYPROB` | Trastorno mental concurrente con el de consumo | Categórica (códigos) |
| 14 | `PREG` | Embarazada al ingresar | Categórica (códigos) |
| 15 | `SEX` | Sexo | Categórica (códigos) |
| 16 | `VET` | Veterano de las fuerzas armadas | Categórica (códigos) |
| 17 | `LIVARAG` | Situación de vivienda | Categórica (códigos) |
| 18 | `DAYWAIT` | Días de espera para ingresar al tratamiento | Categórica (códigos) |
| 19 | `DSMCRIT` | Diagnóstico DSM | Categórica (códigos) |
| 20 | `AGE` | Edad al ingresar (rangos) | Categórica (códigos) |
| 21 | `RACE` | Raza | Categórica (códigos) |
| 22 | `ETHNIC` | Origen hispano o latino | Categórica (códigos) |
| 23 | `DETNLF` | Detalle de quienes no están en la fuerza laboral | Categórica (códigos) |
| 24 | `PRIMINC` | Fuente principal de ingresos | Categórica (códigos) |
| 25 | `SUB1` | Sustancia primaria | Categórica (códigos) |
| 26 | `SUB2` | Sustancia secundaria | Categórica (códigos) |
| 27 | `SUB3` | Sustancia terciaria | Categórica (códigos) |
| 28 | `ROUTE1` | Vía de administración de la sustancia primaria | Categórica (códigos) |
| 29 | `ROUTE2` | Vía de administración de la secundaria | Categórica (códigos) |
| 30 | `ROUTE3` | Vía de administración de la terciaria | Categórica (códigos) |
| 31 | `FREQ1` | Frecuencia de uso de la sustancia primaria | Categórica (códigos) |
| 32 | `FREQ2` | Frecuencia de uso de la secundaria | Categórica (códigos) |
| 33 | `FREQ3` | Frecuencia de uso de la terciaria | Categórica (códigos) |
| 34 | `FRSTUSE1` | Edad de primer uso de la sustancia primaria | Categórica (códigos) |
| 35 | `FRSTUSE2` | Edad de primer uso de la secundaria | Categórica (códigos) |
| 36 | `FRSTUSE3` | Edad de primer uso de la terciaria | Categórica (códigos) |
| 37 | `HLTHINS` | Seguro de salud | Categórica (códigos) |
| 38 | `PRIMPAY` | Fuente principal de pago | Categórica (códigos) |
| 39 | `FREQ_ATND_SELF_HELP` | Asistencia a grupos de autoayuda en los últimos 30 días | Categórica (códigos) |
| 40 | `ALCFLG` | Alcohol reportado | Bandera 0/1 |
| 41 | `COKEFLG` | Cocaína/crack reportada | Bandera 0/1 |
| 42 | `MARFLG` | Marihuana/hachís reportada | Bandera 0/1 |
| 43 | `HERFLG` | Heroína reportada | Bandera 0/1 |
| 44 | `METHFLG` | Metadona sin receta reportada | Bandera 0/1 |
| 45 | `OPSYNFLG` | Otros opiáceos/sintéticos reportados | Bandera 0/1 |
| 46 | `PCPFLG` | PCP reportado | Bandera 0/1 |
| 47 | `HALLFLG` | Alucinógenos reportados | Bandera 0/1 |
| 48 | `MTHAMFLG` | Metanfetamina reportada | Bandera 0/1 |
| 49 | `AMPHFLG` | Otras anfetaminas reportadas | Bandera 0/1 |
| 50 | `STIMFLG` | Otros estimulantes reportados | Bandera 0/1 |
| 51 | `BENZFLG` | Benzodiacepinas reportadas | Bandera 0/1 |
| 52 | `TRNQFLG` | Otros tranquilizantes reportados | Bandera 0/1 |
| 53 | `BARBFLG` | Barbitúricos reportados | Bandera 0/1 |
| 54 | `SEDHPFLG` | Otros sedantes/hipnóticos reportados | Bandera 0/1 |
| 55 | `INHFLG` | Inhalantes reportados | Bandera 0/1 |
| 56 | `OTCFLG` | Medicamentos de venta libre reportados | Bandera 0/1 |
| 57 | `OTHERFLG` | Otra droga reportada | Bandera 0/1 |
| 58 | `DIVISION` | División censal | Categórica (códigos) |
| 59 | `REGION` | Región censal | Categórica (códigos) |
| 60 | `IDU` | Uso de drogas inyectadas reportado | Categórica (códigos) |
| 61 | `ALCDRUG` | Tipo de consumo (alcohol, drogas o ambos) | Categórica (códigos) |
| 62 | `CBSA2020` | Área estadística metropolitana o micropolitana (CBSA 2020) | Código de área |

## Códigos de las variables

Las etiquetas están traducidas para las variables principales del análisis. Para las demás se conserva la etiqueta original del codebook en inglés.

### 1. `ADMYR` — Año de admisión

| Código | Significado | Frecuencia en el codebook |
|---:|---|---:|
| 2006 | 2006 | 1,957,268 |
| 2007 | 2007 | 1,968,125 |
| 2008 | 2008 | 2,066,268 |
| 2009 | 2009 | 2,046,708 |
| 2010 | 2010 | 1,924,778 |
| 2011 | 2011 | 1,919,677 |
| 2012 | 2012 | 1,826,724 |
| 2013 | 2013 | 1,760,737 |
| 2014 | 2014 | 1,649,166 |
| 2015 | 2015 | 1,695,844 |
| 2016 | 2016 | 1,821,647 |
| 2017 | 2017 | 1,984,928 |
| 2018 | 2018 | 2,071,675 |
| 2019 | 2019 | 1,922,767 |
| 2020 | 2020 | 1,594,347 |
| 2021 | 2021 | 1,565,139 |
| 2022 | 2022 | 1,545,502 |
| 2023 | 2023 | 1,625,833 |

### 3. `STFIPS` — Estado (código FIPS del censo)

| Código | Significado | Frecuencia en el codebook |
|---:|---|---:|
| 1 | Alabama | 237,086 |
| 2 | Alaska | 107,703 |
| 4 | Arizona | 1,287,148 |
| 5 | Arkansas | 248,443 |
| 6 | California | 2,816,882 |
| 8 | Colorado | 1,443,757 |
| 9 | Connecticut | 1,025,114 |
| 10 | Delaware | 163,320 |
| 11 | District of Columbia | 72,796 |
| 12 | Florida | 1,068,891 |
| 13 | Georgia | 724,043 |
| 15 | Hawaii | 90,129 |
| 16 | Idaho | 63,590 |
| 17 | Illinois | 849,701 |
| 18 | Indiana | 484,467 |
| 19 | Iowa | 491,857 |
| 20 | Kansas | 227,184 |
| 21 | Kentucky | 351,057 |
| 22 | Louisiana | 314,041 |
| 23 | Maine | 218,222 |
| 24 | Maryland | 1,652,192 |
| 25 | Massachusetts | 1,402,320 |
| 26 | Michigan | 1,197,915 |
| 27 | Minnesota | 1,001,367 |
| 28 | Mississippi | 103,035 |
| 29 | Missouri | 708,344 |
| 30 | Montana | 92,401 |
| 31 | Nebraska | 222,783 |
| 32 | Nevada | 190,475 |
| 33 | New Hampshire | 72,648 |
| 34 | New Jersey | 1,376,823 |
| 35 | New Mexico | 143,101 |
| 36 | New York | 4,877,183 |
| 37 | North Carolina | 934,659 |
| 38 | North Dakota | 60,778 |
| 39 | Ohio | 1,075,155 |
| 40 | Oklahoma | 266,052 |
| 41 | Oregon | 493,340 |
| 42 | Pennsylvania | 759,880 |
| 44 | Rhode Island | 207,060 |
| 45 | South Carolina | 409,390 |
| 46 | South Dakota | 261,194 |
| 47 | Tennessee | 268,570 |
| 48 | Texas | 704,997 |
| 49 | Utah | 237,832 |
| 50 | Vermont | 150,250 |
| 51 | Virginia | 454,974 |
| 53 | Washington | 685,485 |
| 54 | West Virginia | 83,666 |
| 55 | Wisconsin | 426,975 |
| 56 | Wyoming | 90,756 |
| 72 | Puerto Rico | 50,102 |

### 4. `EDUC` — Escolaridad

| Código | Significado | Frecuencia en el codebook |
|---:|---|---:|
| 1 | Hasta 8.º grado (incluye sin escolaridad) | 2,206,750 |
| 2 | Grados 9 a 11 | 7,437,523 |
| 3 | Grado 12 o equivalente (GED) | 13,599,053 |
| 4 | 1 a 3 años de universidad o escuela técnica | 5,622,474 |
| 5 | 4 años de universidad o más | 1,721,380 |
| -9 | Faltante / desconocido | 2,359,953 |

### 5. `MARSTAT` — Estado civil

| Código | Significado | Frecuencia en el codebook |
|---:|---|---:|
| 1 | Nunca casado | 16,612,340 |
| 2 | Casado o en unión | 3,543,750 |
| 3 | Separado | 1,441,909 |
| 4 | Divorciado o viudo | 3,963,402 |
| -9 | Faltante / desconocido | 7,385,732 |

### 6. `SERVICES` — Tipo de servicio o modalidad de tratamiento

| Código | Significado | Frecuencia en el codebook |
|---:|---|---:|
| 1 | Desintoxicación 24 h, hospital | 1,029,744 |
| 2 | Desintoxicación 24 h, residencial | 5,308,540 |
| 3 | Rehabilitación residencial, hospital | 121,084 |
| 4 | Rehabilitación residencial, corto plazo (≤ 30 días) | 3,172,856 |
| 5 | Rehabilitación residencial, largo plazo (> 30 días) | 2,432,670 |
| 6 | Ambulatorio intensivo | 3,883,141 |
| 7 | Ambulatorio no intensivo | 16,582,878 |
| 8 | Desintoxicación ambulatoria | 416,220 |

### 7. `DETCRIM` — Detalle de la referencia del sistema de justicia

| Código | Significado | Frecuencia en el codebook |
|---:|---|---:|
| 1 | State/federal court | 1,081,456 |
| 2 | Formal adjudication process | 773,795 |
| 3 | Probation/parole | 2,643,359 |
| 4 | Other recognized legal entity | 540,849 |
| 5 | Diversionary program | 244,394 |
| 6 | Prison | 190,089 |
| 7 | DUI/DWI | 649,755 |
| 8 | Other | 918,606 |
| -9 | Faltante / desconocido | 25,904,830 |

### 8. `NOPRIOR` — Tratamientos previos por consumo de sustancias

| Código | Significado | Frecuencia en el codebook |
|---:|---|---:|
| 0 | Ninguno | 11,495,668 |
| 1 | Uno | 6,404,047 |
| 2 | Dos | 3,666,625 |
| 3 | Tres | 2,210,970 |
| 4 | Cuatro | 1,317,740 |
| 5 | Cinco o más | 4,239,137 |
| -9 | Faltante / desconocido | 3,612,946 |

### 9. `PSOURCE` — Fuente de referencia

| Código | Significado | Frecuencia en el codebook |
|---:|---|---:|
| 1 | Individual (incluye autorreferencia) | 12,049,968 |
| 2 | Proveedor de atención de adicciones | 3,098,055 |
| 3 | Otro proveedor de salud | 2,169,569 |
| 4 | Escuela | 245,941 |
| 5 | Empleador / programa de asistencia | 160,323 |
| 6 | Otra referencia comunitaria | 3,494,128 |
| 7 | Tribunal / justicia penal / conducir ebrio | 9,771,997 |
| -9 | Faltante / desconocido | 1,957,152 |

### 10. `ARRESTS` — Arrestos en los últimos 30 días

| Código | Significado | Frecuencia en el codebook |
|---:|---|---:|
| 0 | Ninguno | 25,298,982 |
| 1 | Uno | 2,156,082 |
| 2 | Dos o más | 451,261 |
| -9 | Faltante / desconocido | 5,040,808 |

### 11. `EMPLOY` — Situación laboral

| Código | Significado | Frecuencia en el codebook |
|---:|---|---:|
| 1 | Tiempo completo | 5,435,350 |
| 2 | Medio tiempo | 2,245,016 |
| 3 | Desempleado | 11,664,012 |
| 4 | Fuera de la fuerza laboral | 11,490,992 |
| -9 | Faltante / desconocido | 2,111,763 |

### 12. `METHUSE` — Terapia de opioides asistida con medicamento

| Código | Significado | Frecuencia en el codebook |
|---:|---|---:|
| 1 | Sí | 3,252,516 |
| 2 | No | 27,241,717 |
| -9 | Faltante / desconocido | 2,452,900 |

### 13. `PSYPROB` — Trastorno mental concurrente con el de consumo

| Código | Significado | Frecuencia en el codebook |
|---:|---|---:|
| 1 | Sí | 9,277,693 |
| 2 | No | 16,106,491 |
| -9 | Faltante / desconocido | 7,562,949 |

### 14. `PREG` — Embarazada al ingresar

| Código | Significado | Frecuencia en el codebook |
|---:|---|---:|
| 1 | Sí | 390,230 |
| 2 | No | 9,948,905 |
| -9 | Faltante / desconocido | 22,607,998 |

### 15. `SEX` — Sexo

| Código | Significado | Frecuencia en el codebook |
|---:|---|---:|
| 1 | Hombre | 21,735,304 |
| 2 | Mujer | 11,190,881 |
| -9 | Faltante / desconocido | 20,948 |

### 16. `VET` — Veterano de las fuerzas armadas

| Código | Significado | Frecuencia en el codebook |
|---:|---|---:|
| 1 | Sí | 992,518 |
| 2 | No | 27,512,403 |
| -9 | Faltante / desconocido | 4,442,212 |

### 17. `LIVARAG` — Situación de vivienda

| Código | Significado | Frecuencia en el codebook |
|---:|---|---:|
| 1 | Sin hogar | 4,429,766 |
| 2 | Vivienda dependiente (supervisada) | 5,962,164 |
| 3 | Vivienda independiente | 19,639,515 |
| -9 | Faltante / desconocido | 2,915,688 |

### 18. `DAYWAIT` — Días de espera para ingresar al tratamiento

| Código | Significado | Frecuencia en el codebook |
|---:|---|---:|
| 0 | 0 días | 11,197,211 |
| 1 | 1–7 días | 3,488,869 |
| 2 | 8–14 días | 951,095 |
| 3 | 15–30 días | 780,796 |
| 4 | 31 días o más | 579,919 |
| -9 | Faltante / desconocido | 15,949,243 |

### 19. `DSMCRIT` — Diagnóstico DSM

| Código | Significado | Frecuencia en el codebook |
|---:|---|---:|
| 1 | Alcohol-induced disorder | 173,782 |
| 2 | Substance-induced disorder | 507,212 |
| 3 | Alcohol intoxication | 826,811 |
| 4 | Alcohol dependence | 3,864,061 |
| 5 | Opioid dependence | 4,275,116 |
| 6 | Cocaine dependence | 949,064 |
| 7 | Cannabis dependence | 1,325,972 |
| 8 | Other substance dependence | 1,833,915 |
| 9 | Alcohol abuse | 1,053,122 |
| 10 | Cannabis abuse | 852,041 |
| 11 | Other substance abuse | 320,883 |
| 12 | Opioid abuse | 221,005 |
| 13 | Cocaine abuse | 186,101 |
| 14 | Anxiety disorders | 39,038 |
| 15 | Depressive disorders | 120,778 |
| 16 | Schizophrenia/other psychotic disorders | 36,746 |
| 17 | Bipolar disorders | 80,027 |
| 18 | Attention deficit/disruptive behavior disorders | 10,117 |
| 19 | Other mental health condition | 2,268,956 |
| -9 | Faltante / desconocido | 14,002,386 |

### 20. `AGE` — Edad al ingresar (rangos)

| Código | Significado | Frecuencia en el codebook |
|---:|---|---:|
| 1 | 12–14 años | 291,781 |
| 2 | 15–17 años | 1,399,844 |
| 3 | 18–20 años | 1,549,263 |
| 4 | 21–24 años | 3,352,256 |
| 5 | 25–29 años | 5,186,982 |
| 6 | 30–34 años | 4,853,478 |
| 7 | 35–39 años | 4,126,976 |
| 8 | 40–44 años | 3,602,267 |
| 9 | 45–49 años | 3,225,031 |
| 10 | 50–54 años | 2,576,493 |
| 11 | 55–64 años | 2,407,546 |
| 12 | 65 o más años | 375,216 |

### 21. `RACE` — Raza

| Código | Significado | Frecuencia en el codebook |
|---:|---|---:|
| 1 | Nativo de Alaska (aleuta, esquimal) | 65,382 |
| 2 | Indígena americano (no de Alaska) | 825,563 |
| 3 | Asiático o isleño del Pacífico | 21,185 |
| 4 | Negro o afroamericano | 6,439,943 |
| 5 | Blanco | 21,166,362 |
| 6 | Asiático | 202,387 |
| 7 | Otra raza única | 2,569,047 |
| 8 | Dos o más razas | 535,472 |
| 9 | Nativo de Hawái u otra isla del Pacífico | 130,718 |
| -9 | Faltante / desconocido | 991,074 |

### 22. `ETHNIC` — Origen hispano o latino

| Código | Significado | Frecuencia en el codebook |
|---:|---|---:|
| 1 | Puertorriqueño | 1,165,318 |
| 2 | Mexicano | 1,529,033 |
| 3 | Cubano u otro origen hispano específico | 993,299 |
| 4 | No hispano ni latino | 27,151,641 |
| 5 | Hispano o latino, origen no especificado | 862,704 |
| -9 | Faltante / desconocido | 1,245,138 |

### 23. `DETNLF` — Detalle de quienes no están en la fuerza laboral

| Código | Significado | Frecuencia en el codebook |
|---:|---|---:|
| 1 | Homemaker | 274,369 |
| 2 | Student | 1,309,559 |
| 3 | Retired, disabled | 2,287,118 |
| 4 | Resident of institution | 608,276 |
| 5 | Other | 5,171,823 |
| -9 | Faltante / desconocido | 23,295,988 |

### 24. `PRIMINC` — Fuente principal de ingresos

| Código | Significado | Frecuencia en el codebook |
|---:|---|---:|
| 1 | Wages/salary | 6,274,453 |
| 2 | Public assistance | 1,800,695 |
| 3 | Retirement/pension, disability | 1,490,063 |
| 4 | Other | 3,821,326 |
| 5 | None | 7,374,782 |
| -9 | Faltante / desconocido | 12,185,814 |

### 25. `SUB1` — Sustancia primaria

| Código | Significado | Frecuencia en el codebook |
|---:|---|---:|
| 1 | Ninguna | 535,729 |
| 2 | Alcohol | 11,526,593 |
| 3 | Cocaína/crack | 2,427,901 |
| 4 | Marihuana/hachís | 4,666,279 |
| 5 | Heroína | 6,051,662 |
| 6 | Metadona sin receta | 76,199 |
| 7 | Otros opiáceos y sintéticos | 2,535,078 |
| 8 | PCP | 80,337 |
| 9 | Alucinógenos | 36,372 |
| 10 | Metanfetamina | 2,798,194 |
| 11 | Otras anfetaminas | 161,337 |
| 12 | Otros estimulantes | 33,391 |
| 13 | Benzodiacepinas | 278,142 |
| 14 | Otros tranquilizantes | 5,532 |
| 15 | Barbitúricos | 18,373 |
| 16 | Otros sedantes o hipnóticos | 44,047 |
| 17 | Inhalantes | 18,134 |
| 18 | Medicamentos de venta libre | 18,029 |
| 19 | Otras drogas | 182,649 |
| -9 | Faltante / desconocido | 1,453,155 |

### 26. `SUB2` — Sustancia secundaria

| Código | Significado | Frecuencia en el codebook |
|---:|---|---:|
| 1 | Ninguna | 14,485,025 |
| 2 | Alcohol | 3,728,609 |
| 3 | Cocaína/crack | 3,413,922 |
| 4 | Marihuana/hachís | 4,607,919 |
| 5 | Heroína | 898,318 |
| 6 | Metadona sin receta | 67,048 |
| 7 | Otros opiáceos y sintéticos | 1,169,969 |
| 8 | PCP | 54,632 |
| 9 | Alucinógenos | 64,203 |
| 10 | Metanfetamina | 1,345,761 |
| 11 | Otras anfetaminas | 150,944 |
| 12 | Otros estimulantes | 48,900 |
| 13 | Benzodiacepinas | 810,804 |
| 14 | Otros tranquilizantes | 11,358 |
| 15 | Barbitúricos | 15,759 |
| 16 | Otros sedantes o hipnóticos | 82,542 |
| 17 | Inhalantes | 15,429 |
| 18 | Medicamentos de venta libre | 22,371 |
| 19 | Otras drogas | 441,974 |
| -9 | Faltante / desconocido | 1,511,646 |

### 27. `SUB3` — Sustancia terciaria

| Código | Significado | Frecuencia en el codebook |
|---:|---|---:|
| 1 | Ninguna | 22,774,737 |
| 2 | Alcohol | 1,234,041 |
| 3 | Cocaína/crack | 1,096,768 |
| 4 | Marihuana/hachís | 1,657,467 |
| 5 | Heroína | 262,329 |
| 6 | Metadona sin receta | 30,388 |
| 7 | Otros opiáceos y sintéticos | 450,571 |
| 8 | PCP | 32,269 |
| 9 | Alucinógenos | 82,907 |
| 10 | Metanfetamina | 369,396 |
| 11 | Otras anfetaminas | 105,018 |
| 12 | Otros estimulantes | 39,382 |
| 13 | Benzodiacepinas | 461,611 |
| 14 | Otros tranquilizantes | 8,373 |
| 15 | Barbitúricos | 10,665 |
| 16 | Otros sedantes o hipnóticos | 50,658 |
| 17 | Inhalantes | 14,166 |
| 18 | Medicamentos de venta libre | 17,423 |
| 19 | Otras drogas | 344,042 |
| -9 | Faltante / desconocido | 3,904,922 |

### 28. `ROUTE1` — Vía de administración de la sustancia primaria

| Código | Significado | Frecuencia en el codebook |
|---:|---|---:|
| 1 | Oral | 13,625,749 |
| 2 | Fumada | 8,509,143 |
| 3 | Inhalada | 3,205,139 |
| 4 | Inyectada | 5,113,728 |
| 5 | Otra | 238,950 |
| -9 | Faltante / desconocido | 2,254,424 |

### 29. `ROUTE2` — Vía de administración de la secundaria

| Código | Significado | Frecuencia en el codebook |
|---:|---|---:|
| 1 | Oral | 5,749,322 |
| 2 | Fumada | 7,476,309 |
| 3 | Inhalada | 1,972,848 |
| 4 | Inyectada | 1,524,111 |
| 5 | Otra | 122,793 |
| -9 | Faltante / desconocido | 16,101,750 |

### 30. `ROUTE3` — Vía de administración de la terciaria

| Código | Significado | Frecuencia en el codebook |
|---:|---|---:|
| 1 | Oral | 2,385,417 |
| 2 | Fumada | 2,653,727 |
| 3 | Inhalada | 850,084 |
| 4 | Inyectada | 438,455 |
| 5 | Otra | 59,419 |
| -9 | Faltante / desconocido | 26,560,031 |

### 31. `FREQ1` — Frecuencia de uso de la sustancia primaria

| Código | Significado | Frecuencia en el codebook |
|---:|---|---:|
| 1 | Sin uso en el último mes | 8,553,240 |
| 2 | Algún uso | 9,420,019 |
| 3 | Uso diario | 12,545,444 |
| -9 | Faltante / desconocido | 2,428,430 |

### 32. `FREQ2` — Frecuencia de uso de la secundaria

| Código | Significado | Frecuencia en el codebook |
|---:|---|---:|
| 1 | Sin uso en el último mes | 5,856,718 |
| 2 | Algún uso | 5,983,120 |
| 3 | Uso diario | 4,982,496 |
| -9 | Faltante / desconocido | 16,124,799 |

### 33. `FREQ3` — Frecuencia de uso de la terciaria

| Código | Significado | Frecuencia en el codebook |
|---:|---|---:|
| 1 | Sin uso en el último mes | 2,563,312 |
| 2 | Algún uso | 2,152,278 |
| 3 | Uso diario | 1,717,675 |
| -9 | Faltante / desconocido | 26,513,868 |

### 34. `FRSTUSE1` — Edad de primer uso de la sustancia primaria

| Código | Significado | Frecuencia en el codebook |
|---:|---|---:|
| 1 | 11 años o menos | 1,972,332 |
| 2 | 12–14 años | 6,144,731 |
| 3 | 15–17 años | 8,209,875 |
| 4 | 18–20 años | 5,485,354 |
| 5 | 21–24 años | 3,327,924 |
| 6 | 25–29 años | 2,343,129 |
| 7 | 30 años o más | 2,946,898 |
| -9 | Faltante / desconocido | 2,516,890 |

### 35. `FRSTUSE2` — Edad de primer uso de la secundaria

| Código | Significado | Frecuencia en el codebook |
|---:|---|---:|
| 1 | 11 años o menos | 1,089,205 |
| 2 | 12–14 años | 3,638,555 |
| 3 | 15–17 años | 4,604,521 |
| 4 | 18–20 años | 2,814,141 |
| 5 | 21–24 años | 1,628,568 |
| 6 | 25–29 años | 1,255,612 |
| 7 | 30 años o más | 1,670,908 |
| -9 | Faltante / desconocido | 16,245,623 |

### 36. `FRSTUSE3` — Edad de primer uso de la terciaria

| Código | Significado | Frecuencia en el codebook |
|---:|---|---:|
| 1 | 11 años o menos | 470,058 |
| 2 | 12–14 años | 1,502,052 |
| 3 | 15–17 años | 1,793,564 |
| 4 | 18–20 años | 1,052,859 |
| 5 | 21–24 años | 575,754 |
| 6 | 25–29 años | 432,732 |
| 7 | 30 años o más | 582,461 |
| -9 | Faltante / desconocido | 26,537,653 |

### 37. `HLTHINS` — Seguro de salud

| Código | Significado | Frecuencia en el codebook |
|---:|---|---:|
| 1 | Private insurance, Blue Cross/Blue Shield, HMO | 1,634,369 |
| 2 | Medicaid | 5,889,080 |
| 3 | Medicare, other (e.g., TRICARE, CHAMPUS) | 1,326,960 |
| 4 | None | 6,671,183 |
| -9 | Faltante / desconocido | 17,425,541 |

### 38. `PRIMPAY` — Fuente principal de pago

| Código | Significado | Frecuencia en el codebook |
|---:|---|---:|
| 1 | Self-pay | 1,614,382 |
| 2 | Private insurance (Blue Cross/Blue Shield, other health insurance, | 793,521 |
| 3 | Medicare | 202,041 |
| 4 | Medicaid | 4,485,035 |
| 5 | Other government payments | 3,864,705 |
| 6 | No charge (free, charity, special research, teaching) | 671,838 |
| 7 | Other | 992,945 |
| -9 | Faltante / desconocido | 20,322,666 |

### 39. `FREQ_ATND_SELF_HELP` — Asistencia a grupos de autoayuda en los últimos 30 días

| Código | Significado | Frecuencia en el codebook |
|---:|---|---:|
| 1 | Sin asistencia | 14,030,326 |
| 2 | 1–3 veces en el mes | 1,169,794 |
| 3 | 4–7 veces en el mes | 745,859 |
| 4 | 8–30 veces en el mes | 1,526,021 |
| 5 | Alguna asistencia, frecuencia desconocida | 993,232 |
| -9 | Faltante / desconocido | 14,481,901 |

### 40. `ALCFLG` — Alcohol reportado

| Código | Significado | Frecuencia en el codebook |
|---:|---|---:|
| 0 | No reportada | 16,457,890 |
| 1 | Reportada | 16,489,243 |

### 41. `COKEFLG` — Cocaína/crack reportada

| Código | Significado | Frecuencia en el codebook |
|---:|---|---:|
| 0 | No reportada | 26,008,542 |
| 1 | Reportada | 6,938,591 |

### 42. `MARFLG` — Marihuana/hachís reportada

| Código | Significado | Frecuencia en el codebook |
|---:|---|---:|
| 0 | No reportada | 22,015,468 |
| 1 | Reportada | 10,931,665 |

### 43. `HERFLG` — Heroína reportada

| Código | Significado | Frecuencia en el codebook |
|---:|---|---:|
| 0 | No reportada | 25,734,824 |
| 1 | Reportada | 7,212,309 |

### 44. `METHFLG` — Metadona sin receta reportada

| Código | Significado | Frecuencia en el codebook |
|---:|---|---:|
| 0 | No reportada | 32,773,498 |
| 1 | Reportada | 173,635 |

### 45. `OPSYNFLG` — Otros opiáceos/sintéticos reportados

| Código | Significado | Frecuencia en el codebook |
|---:|---|---:|
| 0 | No reportada | 28,791,515 |
| 1 | Reportada | 4,155,618 |

### 46. `PCPFLG` — PCP reportado

| Código | Significado | Frecuencia en el codebook |
|---:|---|---:|
| 0 | No reportada | 32,779,895 |
| 1 | Reportada | 167,238 |

### 47. `HALLFLG` — Alucinógenos reportados

| Código | Significado | Frecuencia en el codebook |
|---:|---|---:|
| 0 | No reportada | 32,763,651 |
| 1 | Reportada | 183,482 |

### 48. `MTHAMFLG` — Metanfetamina reportada

| Código | Significado | Frecuencia en el codebook |
|---:|---|---:|
| 0 | No reportada | 28,433,782 |
| 1 | Reportada | 4,513,351 |

### 49. `AMPHFLG` — Otras anfetaminas reportadas

| Código | Significado | Frecuencia en el codebook |
|---:|---|---:|
| 0 | No reportada | 32,529,834 |
| 1 | Reportada | 417,299 |

### 50. `STIMFLG` — Otros estimulantes reportados

| Código | Significado | Frecuencia en el codebook |
|---:|---|---:|
| 0 | No reportada | 32,825,460 |
| 1 | Reportada | 121,673 |

### 51. `BENZFLG` — Benzodiacepinas reportadas

| Código | Significado | Frecuencia en el codebook |
|---:|---|---:|
| 0 | No reportada | 31,396,576 |
| 1 | Reportada | 1,550,557 |

### 52. `TRNQFLG` — Otros tranquilizantes reportados

| Código | Significado | Frecuencia en el codebook |
|---:|---|---:|
| 0 | No reportada | 32,921,870 |
| 1 | Reportada | 25,263 |

### 53. `BARBFLG` — Barbitúricos reportados

| Código | Significado | Frecuencia en el codebook |
|---:|---|---:|
| 0 | No reportada | 32,902,336 |
| 1 | Reportada | 44,797 |

### 54. `SEDHPFLG` — Otros sedantes/hipnóticos reportados

| Código | Significado | Frecuencia en el codebook |
|---:|---|---:|
| 0 | No reportada | 32,769,886 |
| 1 | Reportada | 177,247 |

### 55. `INHFLG` — Inhalantes reportados

| Código | Significado | Frecuencia en el codebook |
|---:|---|---:|
| 0 | No reportada | 32,899,404 |
| 1 | Reportada | 47,729 |

### 56. `OTCFLG` — Medicamentos de venta libre reportados

| Código | Significado | Frecuencia en el codebook |
|---:|---|---:|
| 0 | No reportada | 32,889,310 |
| 1 | Reportada | 57,823 |

### 57. `OTHERFLG` — Otra droga reportada

| Código | Significado | Frecuencia en el codebook |
|---:|---|---:|
| 0 | No reportada | 31,978,468 |
| 1 | Reportada | 968,665 |

### 58. `DIVISION` — División censal

| Código | Significado | Frecuencia en el codebook |
|---:|---|---:|
| 0 | U.S. territories | 50,102 |
| 1 | New England | 3,075,614 |
| 2 | Middle Atlantic | 7,013,886 |
| 3 | East North Central | 4,034,213 |
| 4 | West North Central | 2,973,507 |
| 5 | South Atlantic | 5,563,931 |
| 6 | East South Central | 959,748 |
| 7 | West South Central | 1,533,533 |
| 8 | Mountain | 3,549,060 |
| 9 | Pacific | 4,193,539 |

### 59. `REGION` — Región censal

| Código | Significado | Frecuencia en el codebook |
|---:|---|---:|
| 0 | Territorios (Puerto Rico) | 50,102 |
| 1 | Noreste | 10,089,500 |
| 2 | Medio Oeste | 7,007,720 |
| 3 | Sur | 8,057,212 |
| 4 | Oeste | 7,742,599 |

### 60. `IDU` — Uso de drogas inyectadas reportado

| Código | Significado | Frecuencia en el codebook |
|---:|---|---:|
| 0 | No reportado | 25,077,831 |
| 1 | Reportado | 5,880,776 |
| -9 | Sin sustancias reportadas | 1,988,526 |

### 61. `ALCDRUG` — Tipo de consumo (alcohol, drogas o ambos)

| Código | Significado | Frecuencia en el codebook |
|---:|---|---:|
| 0 | Ninguna | 1,988,526 |
| 1 | Solo alcohol | 6,431,391 |
| 2 | Solo otras drogas | 14,469,364 |
| 3 | Alcohol y otras drogas | 10,057,852 |

### Columnas sin tabla de códigos

- **2. `CASEID`:** identificador único de cada registro; no tiene categorías.
- **62. `CBSA2020`:** código numérico del área metropolitana o micropolitana; el codebook no publica sus frecuencias (`-9` = faltante).

## Variables más útiles para la pregunta de investigación

*¿Cuáles son los patrones de consumo de sustancias más comunes?*

- **Sustancia:** `SUB1` (col25), `SUB2` (col26) y `SUB3` (col27), con los mismos códigos. Las banderas `ALCFLG` (col40) a `OTHERFLG` (col57) valen 1 si la sustancia se reportó en cualquiera de las tres posiciones.
- **Tiempo:** `ADMYR` (col1).
- **Perfil:** `AGE` (col20), `SEX` (col15), `RACE` (col21), `ETHNIC` (col22), `EDUC` (col4) y `EMPLOY` (col11).
- **Forma de consumo:** `ROUTE1` (col28), `FREQ1` (col31), `FRSTUSE1` (col34), `IDU` (col60) y `ALCDRUG` (col61).
- **Geografía:** `REGION` (col59), `DIVISION` (col58) y `STFIPS` (col3).
