"""Pruebas automaticas de la carga. Ejecutar:  pytest -v"""
import os
import sys
from collections import Counter
from datetime import datetime

import pandas as pd

sys.path.insert(0, os.path.join(os.path.dirname(__file__), ".."))
import carga  # noqa: E402

ZONAS = {f"Z{i:02d}" for i in range(1, 13)}
CONDUCTORES = {"CD0001", "CD0002"}
RAIZ = os.path.join(os.path.dirname(__file__), "..", "datos_cliente")


def solicitud(**cambios):
    base = {"id_viaje": "V1", "fecha_hora_solicitud": datetime(2026, 3, 2, 10, 0), "zona_origen": "Z01",
            "zona_destino": "Z02", "km_estimados": 5.0, "tarifa_sugerida": 10000, "tarifa_propuesta": 9500,
            "ofertas_recibidas": 2, "tarifa_acordada": 9800, "id_conductor": "CD0001", "minutos_espera": 4.0,
            "estado": "Completado", "calificacion": 5}
    base.update(cambios)
    return base


def revisar(fila):
    corr = Counter()
    return carga.revisar_solicitud(fila, corr, zonas=ZONAS, conductores=CONDUCTORES), corr


def rechazo_de(fila):
    try:
        revisar(fila)
    except carga.Rechazo as e:
        return str(e)
    return None


def test_fila_sin_fecha_se_rechaza():
    assert "vacía" in rechazo_de(solicitud(fecha_hora_solicitud=None))


def test_fecha_como_texto_se_corrige():
    fila, corr = revisar(solicitud(fecha_hora_solicitud="18/12/2025"))
    assert fila["fecha_hora_solicitud"] == datetime(2025, 12, 18)
    assert corr["fecha como texto dd/mm/aaaa → fecha (sin hora)"] == 1


def test_estados_con_variantes_se_normalizan():
    for escrito in ["Completádo", " Completado", "COMPLETADO", "completado "]:
        fila, _ = revisar(solicitud(estado=escrito))
        assert fila["estado"] == "COMPLETADO"
    fila, _ = revisar(solicitud(estado="cancelado por pasajero ", id_conductor=None))
    assert fila["estado"] == "CANCELADO_PASAJERO"
    assert "no reconocido" in rechazo_de(solicitud(estado="Perdido"))


def test_zona_inexistente_se_rechaza_y_minuscula_se_corrige():
    assert "inexistente" in rechazo_de(solicitud(zona_origen="Z13"))
    assert "inexistente" in rechazo_de(solicitud(zona_origen="Z00"))
    fila, _ = revisar(solicitud(zona_origen="z05"))
    assert fila["zona_origen"] == "Z05"


def test_tarifa_propuesta_texto_guion_y_negativa():
    fila, _ = revisar(solicitud(tarifa_propuesta="13.900,0"))
    assert fila["tarifa_propuesta"] == 13900.0
    for malo in ["-", None, -500, 0]:
        fila, _ = revisar(solicitud(tarifa_propuesta=malo))
        assert fila["tarifa_propuesta"] is None      # el viaje se conserva, la tarifa queda vacia


def test_leer_numero():
    assert carga.leer_numero("26,1", "x") == (26.1, True)
    assert carga.leer_numero(7, "x") == (7.0, False)
    for malo in ["-", "N/A", "", None]:
        try:
            carga.leer_numero(malo, "x")
            assert False, "debia rechazar"
        except carga.Rechazo:
            pass


def test_filas_duplicadas_y_cuadre():
    df = pd.DataFrame([solicitud(), solicitud(), solicitud(id_viaje="V2", fecha_hora_solicitud=None)])
    res = carga.procesar_df("solicitudes", df, 6, ZONAS, CONDUCTORES)
    assert res.leidas == 3 and res.cargadas == 1 and len(res.rechazadas) == 2
    assert res.cuadra()                                   # leidas = cargadas + rechazadas
    assert [n for n, _, _ in res.rechazadas] == [7, 8]    # numeros de fila como en Excel
    assert res.motivos()["Fila duplicada"] == 1


def test_conexiones_subtotal_y_horas_imposibles():
    def fila(**c):
        b = {"semana": datetime(2026, 1, 5), "id_conductor": "CD0001", "horas_conectado": 20.0, "horas_en_viaje": 10.0}
        b.update(c)
        return b
    df = pd.DataFrame([fila(), fila(semana="SUBTOTAL", id_conductor=None, horas_conectado=999),
                       fila(semana=datetime(2026, 1, 12), horas_conectado=-3),
                       fila(semana=datetime(2026, 1, 19), horas_conectado=200),
                       fila(semana=datetime(2026, 1, 26), horas_en_viaje=30),
                       fila(semana="02/02/2026", horas_conectado="26,1")])
    res = carga.procesar_df("conexiones", df, 2, ZONAS, CONDUCTORES)
    assert res.cargadas == 2 and res.cuadra()
    assert res.motivos()["Fila SUBTOTAL"] == 1
    assert res.motivos()["horas_en_viaje mayor que horas_conectado"] == 1
    assert [f["horas_conectado"] for f in res.buenas] == [20.0, 26.1]


def test_conductor_variantes_y_modelo_invalido():
    corr = Counter()
    base = {"id_conductor": "CD0001", "fecha_registro": None, "tipo_vehiculo": " Carro",
            "modelo_vehiculo": "2.022,0", "zona_habitual": "Z05"}
    f = carga.revisar_conductor(base, corr, zonas=ZONAS)
    assert f["tipo_vehiculo"] == "carro" and f["modelo_vehiculo"] == 2022 and f["fecha_registro"] is None
    for malo in ["-", -2024, None]:
        assert carga.revisar_conductor({**base, "modelo_vehiculo": malo}, corr, zonas=ZONAS)["modelo_vehiculo"] is None


def test_detectar_tipo_por_nombre():
    assert carga.detectar_tipo("conexiones_conductores.xlsx") == "conexiones"
    assert carga.detectar_tipo("conductores.xlsx") == "conductores"
    assert carga.detectar_tipo("solicitudes_viaje.xlsx") == "solicitudes"
    assert carga.detectar_tipo("zonas.csv") == "zonas"


def test_archivos_reales_cuadran():
    """Con los 4 archivos reales del cliente: leidas = cargadas + rechazadas en cada uno."""
    if not os.path.exists(os.path.join(RAIZ, "zonas.csv")):
        return
    d, p = carga.leer_archivo("zonas", os.path.join(RAIZ, "zonas.csv"))
    rz = carga.procesar_df("zonas", d, p)
    zonas = {f["cod_zona"] for f in rz.buenas}
    d, p = carga.leer_archivo("conductores", os.path.join(RAIZ, "conductores.xlsx"))
    rc = carga.procesar_df("conductores", d, p, zonas)
    conds = {f["id_conductor"] for f in rc.buenas}
    d, p = carga.leer_archivo("solicitudes", os.path.join(RAIZ, "solicitudes_viaje.xlsx"))
    rs = carga.procesar_df("solicitudes", d, p, zonas, conds)
    d, p = carga.leer_archivo("conexiones", os.path.join(RAIZ, "conexiones_conductores.xlsx"))
    rx = carga.procesar_df("conexiones", d, p, zonas, conds)
    for r in (rz, rc, rs, rx):
        assert r.cuadra()
    assert (rc.cargadas, len(rc.rechazadas)) == (300, 3)
    assert (rs.cargadas, len(rs.rechazadas)) == (79669, 731)
    assert (rx.cargadas, len(rx.rechazadas)) == (11092, 148)
