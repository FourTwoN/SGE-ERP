from fastapi import APIRouter, Depends, Query
from sqlalchemy.orm import Session

from app.database import get_db
from app.models.schemas import RentabilidadResponse
from app.services.rentabilidad_service import RentabilidadService

router = APIRouter()


@router.get("", response_model=RentabilidadResponse)
def get_rentabilidad(
    periodo: str = Query("mensual", description="Período: mensual, trimestral, anual"),
    db: Session = Depends(get_db)
):
    service = RentabilidadService(db)
    return service.get_rentabilidad(periodo)
