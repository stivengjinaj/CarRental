package org.example.reservationservice.entities

import jakarta.persistence.*
import org.example.reservationservice.dtos.Drivetrain
import org.example.reservationservice.dtos.EngineType
import org.example.reservationservice.dtos.TransmissionType
import jakarta.validation.constraints.*
import org.springframework.validation.annotation.Validated

@Entity
@Validated
class CarModel {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Long? = null

    @field:NotBlank(message = "Brand is required")
    var brand: String = ""
    @field:NotBlank(message = "Model is required")
    var model: String = ""
    @field:Min(value = 1886, message = "Model year must be valid")
    var modelYear: Int = 0
    var segment: String? = null // Compact, SUV, etc.
    @field:Min(value = 2, message = "A car must have at least 2 doors")
    var numDoors: Int = 0
    @field:Min(value = 1, message = "A car must have at least 1 seat")
    var seatingCapacity: Int = 0
    @field:Min(value = 0, message = "Luggage capacity cannot be negative")
    var luggageCapacity: Int = 0
    var category: String? = null

    @Enumerated(EnumType.STRING)
    @field:NotNull(message = "Engine type is required")
    var engineType: EngineType = EngineType.PETROL

    @Enumerated(EnumType.STRING)
    @field:NotNull(message = "Engine type is required")
    var transmissionType: TransmissionType = TransmissionType.MANUAL

    @Enumerated(EnumType.STRING)
    @field:NotNull(message = "Drivetrain is required")
    var drivetrain: Drivetrain = Drivetrain.FWD

    @field:PositiveOrZero(message = "Motor displacement must be a positive number or zero")
    var motorDisplacement: Int? = null
    var airConditioning: Boolean = false

    @ElementCollection
    @CollectionTable(name = "car_model_infotainment", joinColumns = [JoinColumn(name = "car_model_id")])
    @Column(name = "infotainment_option")
    var infotainmentOptions: Set<String> = emptySet()

    @ElementCollection
    @CollectionTable(name = "car_model_safety", joinColumns = [JoinColumn(name = "car_model_id")])
    @Column(name = "safety_feature")
    var safetyFeatures: List<String> = emptyList()

    @field:Positive(message = "Rental price per day must be positive")
    var rentalPricePerDay: Double = 0.0

    @OneToMany(mappedBy = "carModel", cascade = [CascadeType.ALL], orphanRemoval = true)
    var vehicles: MutableList<Vehicle> = mutableListOf()
}
