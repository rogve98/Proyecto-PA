import csv
from pathlib import Path 
from itertools import islice

origen = Path("../data/tedsa_puf_2006_2023.csv")

destino = Path("../data")
destino.mkdir(exist_ok=True)

def extraer_muestra(origen, destino, n):

    with open(origen, "r", encoding="utf-8", newline="") as entrada:

        lector = csv.reader(entrada)
        encabezado = next(lector)

        with open(destino, "w", encoding="utf-8", newline="") as salida:

            escritor = csv.writer(salida)

            escritor.writerow(encabezado)
            escritor.writerows(islice(lector, n))


extraer_muestra(
    origen, destino / "teds_test.csv", 100
)

extraer_muestra(
    origen, destino / "teds_small.csv", 10_000
)

extraer_muestra(
    origen, destino / "teds_medium.csv", 1_000_000
)