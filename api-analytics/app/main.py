from fastapi import FastAPI
from fastapi.middleware.cors import CORSMiddleware

from app.routers import dashboard, ventas, rentabilidad, flujo_caja
from app.config import settings

app = FastAPI(
    title="ERP Analytics API",
    description="API de Analytics para el Sistema ERP 42N x Stratio",
    version="1.0.0",
    docs_url="/api/analytics/docs",
    openapi_url="/api/analytics/openapi.json"
)

app.add_middleware(
    CORSMiddleware,
    allow_origins=["http://localhost:3000", "http://localhost"],
    allow_credentials=True,
    allow_methods=["*"],
    allow_headers=["*"],
)

app.include_router(dashboard.router, prefix="/api/analytics", tags=["Dashboard"])
app.include_router(ventas.router, prefix="/api/analytics/ventas", tags=["Ventas"])
app.include_router(rentabilidad.router, prefix="/api/analytics/rentabilidad", tags=["Rentabilidad"])
app.include_router(flujo_caja.router, prefix="/api/analytics/flujo-caja", tags=["Flujo de Caja"])


@app.get("/api/analytics/health")
def health_check():
    return {"status": "healthy", "service": "api-analytics"}
