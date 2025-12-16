from fastapi import APIRouter, Depends, Query
from sqlalchemy.orm import Session

from app.database import get_db
from app.models.schemas import FlujoCajaResponse
from app.services.flujo_caja_service import FlujoCajaService

router = APIRouter()


@router.get("", response_model=FlujoCajaResponse)
def get_flujo_caja(
    meses: int = Query(3, description="Meses a proyectar"),
    db: Session = Depends(get_db)
):
    service = FlujoCajaService(db)
    return service.get_flujo_caja(meses)
