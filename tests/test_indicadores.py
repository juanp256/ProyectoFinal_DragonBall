"""Pruebas del Momento 3. Ejecutar:  python -m pytest -v
Las dos ultimas comparan la consulta SQL con el calculo hecho a mano (calculadora)."""
import os
import sys

sys.path.insert(0, os.path.dirname(os.path.dirname(os.path.abspath(__file__))))

from semaforo import semaforo          # noqa: E402
from calculos import indicadores       # noqa: E402


def test_semaforo_completados():
    assert semaforo("completados", 85) == "verde"       # el valor exacto de la meta es verde
    assert semaforo("completados", 80) == "amarillo"
    assert semaforo("completados", 62.1) == "rojo"


def test_semaforo_cancelacion_estricta():
    assert semaforo("cancelacion", 9.9) == "verde"
    assert semaforo("cancelacion", 10) == "amarillo"    # la meta es < 10 %
    assert semaforo("cancelacion", 15.1) == "rojo"


def test_semaforo_espera_y_sin_conductor():
    assert semaforo("espera", 8) == "verde"
    assert semaforo("espera", 9) == "amarillo"
    assert semaforo("sin_conductor", 26.9) == "rojo"


def test_semaforo_sin_datos():
    assert semaforo("utilizacion", None) == "gris"


def test_sin_conductor_igual_al_calculo_a_mano():
    # 21.422 / 79.669 x 100 = 26,89 %
    assert round(indicadores()["sin_conductor"], 1) == 26.9


def test_utilizacion_igual_al_calculo_a_mano():
    # 105.131,3 / 199.552,7 x 100 = 52,68 %
    assert round(indicadores()["utilizacion"], 1) == 52.7
