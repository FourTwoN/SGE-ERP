from decimal import Decimal
from typing import List, Optional


def calculate_percentage(value: Decimal, total: Decimal) -> Decimal:
    """Calcula el porcentaje de un valor respecto al total."""
    if total == 0:
        return Decimal("0")
    return (value / total * 100).quantize(Decimal("0.01"))


def calculate_variation(current: Decimal, previous: Decimal) -> Optional[Decimal]:
    """Calcula la variación porcentual entre dos valores."""
    if previous == 0:
        return None
    return ((current - previous) / previous * 100).quantize(Decimal("0.01"))


def calculate_average(values: List[Decimal]) -> Decimal:
    """Calcula el promedio de una lista de valores."""
    if not values:
        return Decimal("0")
    return (sum(values) / len(values)).quantize(Decimal("0.01"))


def calculate_moving_average(values: List[Decimal], periods: int = 3) -> List[Decimal]:
    """Calcula el promedio móvil de una lista de valores."""
    if len(values) < periods:
        return values

    result = []
    for i in range(len(values)):
        if i < periods - 1:
            result.append(values[i])
        else:
            avg = sum(values[i - periods + 1:i + 1]) / periods
            result.append(avg.quantize(Decimal("0.01")))

    return result
