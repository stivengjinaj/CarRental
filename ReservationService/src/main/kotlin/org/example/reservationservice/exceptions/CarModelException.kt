package org.example.reservationservice.exceptions

class CarModelNotFound(id: Long) : RuntimeException("CarModel with ID $id not found")

class DuplicateCarModel(brand: String, model: String) : RuntimeException("CarModel with '$brand $model' already exists")

class IncorrectEngineType(engineType: String): RuntimeException("incorrect engine type: $engineType")

class IncorrectTransmissionType(transmissionType: String): RuntimeException("incorrect trasmission type: $transmissionType")