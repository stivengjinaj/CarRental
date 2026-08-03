package org.example.reservationservice.entities

import jakarta.persistence.*
import org.example.reservationservice.dtos.VehicleDTO
import org.example.reservationservice.enums.VehicleStatus

@Entity
class Vehicle(
    @Column(unique = true)
    var licensePlate: String,

    @Column(unique = true)
    var vin: String,

    @Enumerated(EnumType.STRING)
    var status: VehicleStatus = VehicleStatus.AVAILABLE,

    var kilometers: Int = 0,
    var needsCleaning: Boolean = false,
    var needsRepair: Boolean = false,
    var notes: String? = null,

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "car_model_id")
    var carModel: CarModel
) {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Long? = null

    @OneToMany(mappedBy = "vehicle", cascade = [CascadeType.ALL], orphanRemoval = true)
    var maintenanceRecords: MutableList<MaintenanceRecord> = mutableListOf()

    @OneToMany(mappedBy = "vehicle", cascade = [CascadeType.ALL], orphanRemoval = true)
    var notesList: MutableList<Note> = mutableListOf()

    fun toDTO(): VehicleDTO = VehicleDTO(
        id = this.id,
        price = this.carModel.rentalPricePerDay,
        licensePlate = this.licensePlate,
        vin = this.vin,
        status = this.status,
        kilometers = this.kilometers,
        needsCleaning = this.needsCleaning,
        needsRepair = this.needsRepair,
        notes = this.notes,
        modelId = this.carModel.id,
        modelBrand = this.carModel.brand,
        modelName = this.carModel.model
    )
}




