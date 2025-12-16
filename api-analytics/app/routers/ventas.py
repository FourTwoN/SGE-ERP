from fastapi import APIRouter, Depends, Query
from sqlalchemy.orm import Session
from typing import List

from app.database import get_db
from app.models.schemas import VentasResumen, TopProducto, TopCliente
from app.services.ventas_analytics import VentasAnalyticsService

router = APIRouter()


@router.get("/resumen", response_model=VentasResumen)
def get_ventas_resumen(
    periodo: str = Query("mensual", description="Período: diario, semanal, mensual, anual"),
    anio: int = Query(2025, description="Año a consultar"),
    db: Session = Depends(get_db)
):
    service = VentasAnalyticsService(db)
    return service.get_resumen(periodo, anio)


@router.get("/top-productos", response_model=List[TopProducto])
def get_top_productos(
    limit: int = Query(10, description="Cantidad de productos"),
    periodo: str = Query("mensual", description="Período: mensual, anual"),
    db: Session = Depends(get_db)
):
    service = VentasAnalyticsService(db)
    return service.get_top_productos(limit, periodo)


@router.get("/top-clientes", response_model=List[TopCliente])
def get_top_clientes(
    limit: int = Query(10, description="Cantidad de clientes"),
    periodo: str = Query("mensual", description="Período: mensual, anual"),
    db: Session = Depends(get_db)
):
    service = VentasAnalyticsService(db)
    return service.get_top_clientes(limit, periodo)
