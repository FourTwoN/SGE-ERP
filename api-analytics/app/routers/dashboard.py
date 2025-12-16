from fastapi import APIRouter, Depends
from sqlalchemy.orm import Session
from decimal import Decimal

from app.database import get_db
from app.models.schemas import DashboardResponse, CuentasCobrar, CuentasPagar, KPIsResponse
from app.services.kpi_service import KPIService

router = APIRouter()


@router.get("/dashboard", response_model=DashboardResponse)
def get_dashboard(db: Session = Depends(get_db)):
    kpi_service = KPIService(db)
    return kpi_service.get_dashboard()


@router.get("/cuentas-cobrar", response_model=CuentasCobrar)
def get_cuentas_cobrar(db: Session = Depends(get_db)):
    kpi_service = KPIService(db)
    return kpi_service.get_cuentas_cobrar()


@router.get("/cuentas-pagar", response_model=CuentasPagar)
def get_cuentas_pagar(db: Session = Depends(get_db)):
    kpi_service = KPIService(db)
    return kpi_service.get_cuentas_pagar()


@router.get("/kpis", response_model=KPIsResponse)
def get_kpis(db: Session = Depends(get_db)):
    kpi_service = KPIService(db)
    return kpi_service.get_kpis()
