package org.example.reservationservice.dtos

import org.example.reservationservice.entities.CarModel

data class CarModelDTO(
    val id: Long?,
    val brand: String,
    val model: String,
    val modelYear: Int,
    val segment: String?, // Compact, SUV, etc.
    val numDoors: Int,
    val seatingCapacity: Int,
    val luggageCapacity: Int,
    val category: String?,
    val engineType: EngineType,
    val transmissionType: TransmissionType,
    val drivetrain: Drivetrain,
    val motorDisplacement: Int?,
    val airConditioning: Boolean,
    val infotainmentOptions: Set<String>,
    val safetyFeatures: List<String>,
    val rentalPricePerDay: Double
)

fun CarModel.toDTO() = CarModelDTO(
    id = this.id,
    brand = this.brand,
    model = this.model,
    modelYear = this.modelYear,
    segment = this.segment,
    numDoors = this.numDoors,
    seatingCapacity = this.seatingCapacity,
    luggageCapacity = this.luggageCapacity,
    category = this.category,
    engineType = this.engineType,
    transmissionType = this.transmissionType,
    drivetrain = this.drivetrain,
    motorDisplacement = this.motorDisplacement,
    airConditioning = this.airConditioning,
    infotainmentOptions = this.infotainmentOptions,
    safetyFeatures = this.safetyFeatures,
    rentalPricePerDay = this.rentalPricePerDay
)

fun CarModelDTO.toEntity(): CarModel {
    val carModel = CarModel()
    carModel.brand = this.brand
    carModel.model = this.model
    carModel.modelYear = this.modelYear
    carModel.segment = this.segment
    carModel.numDoors = this.numDoors
    carModel.seatingCapacity = this.seatingCapacity
    carModel.luggageCapacity = this.luggageCapacity
    carModel.category = this.category
    carModel.engineType = this.engineType
    carModel.transmissionType = this.transmissionType
    carModel.drivetrain = this.drivetrain
    carModel.motorDisplacement = this.motorDisplacement
    carModel.airConditioning = this.airConditioning
    carModel.infotainmentOptions = this.infotainmentOptions
    carModel.safetyFeatures = this.safetyFeatures
    carModel.rentalPricePerDay = this.rentalPricePerDay
    return carModel
}

enum class EngineType { PETROL, DIESEL, ELECTRIC, HYBRID }
enum class TransmissionType { MANUAL, AUTOMATIC }
enum class Drivetrain { FWD, RWD, AWD }

fun checkEngineType(v: String): Boolean{
    for(i in EngineType.entries){
        if(i.name == v) return true
    }
    return false
}

fun checkTransmissionType(v: String): Boolean{
    for(i in TransmissionType.entries){
        if(i.name == v) return true
    }
    return false
}


