package org.example.reservationservice.services

import jakarta.persistence.criteria.JoinType
import org.example.reservationservice.dtos.CreateVehicleDTO
import org.example.reservationservice.dtos.VehicleDTO
import org.example.reservationservice.entities.Vehicle
import org.example.reservationservice.exceptions.CarModelNotFound
import org.example.reservationservice.exceptions.VehicleNotFoundException
import org.example.reservationservice.repositories.CarModelRepository
import org.example.reservationservice.repositories.VehicleRepository
import org.springframework.data.domain.PageRequest
import org.springframework.data.jpa.domain.Specification
import jakarta.persistence.criteria.Predicate
import org.example.reservationservice.entities.CarModel
import org.example.reservationservice.enums.VehicleStatus
import org.example.reservationservice.exceptions.DuplicateVehicleException
import org.example.reservationservice.exceptions.IncorrectVehicleStatus
import org.slf4j.LoggerFactory
import org.springframework.data.domain.Page
import org.springframework.data.domain.Sort
import org.springframework.stereotype.Service

@Service
class VehicleServiceImpl(
    private val vehicleRepository: VehicleRepository,
    private val carModelRepository: CarModelRepository,
    private val reservationRepository: ReservationService
) : VehicleService {

    private val logger = LoggerFactory.getLogger(VehicleServiceImpl::class.java)

    fun filterVehicle(
        status: String?,
        needsCleaning: Boolean?,
        needsRepair: Boolean?,
        minKilometers: Int?,
        maxKilometers: Int?,
        carModelId: Long?
    ): Specification<Vehicle> {
        return Specification { root, query, criteriaBuilder ->
            val predicates = mutableListOf<Predicate>()

            status?.let {
                if (it.isNotBlank()) {
                    try {
                        val vehicleStatusEnum = VehicleStatus.valueOf(it.uppercase())
                        predicates.add(criteriaBuilder.equal(
                            root.get<VehicleStatus>("status"),
                            vehicleStatusEnum
                        ))
                    } catch (e: IllegalArgumentException) {
                        logger.error("Error parsing vehicle status: $it", e)
                        throw IncorrectVehicleStatus(it)
                    }
                }
            }

            needsCleaning?.let {
                predicates.add(criteriaBuilder.equal(
                    root.get<Boolean>("needsCleaning"),
                    it
                ))
            }

            needsRepair?.let {
                predicates.add(criteriaBuilder.equal(
                    root.get<Boolean>("needsRepair"),
                    it
                ))
            }

            minKilometers?.let {
                predicates.add(criteriaBuilder.greaterThanOrEqualTo(
                    root.get<Int>("kilometers"),
                    it
                ))
            }

            maxKilometers?.let {
                predicates.add(criteriaBuilder.lessThanOrEqualTo(
                    root.get<Int>("kilometers"),
                    it
                ))
            }

            carModelId?.let {
                val carModelJoin = root.join<Vehicle, CarModel>("carModel", JoinType.LEFT)
                predicates.add(criteriaBuilder.equal(carModelJoin.get<Long>("id"), it))
            }

            logger.debug("Created ${predicates.size} predicates for vehicle filtering")

            if (predicates.isEmpty()) {
                return@Specification criteriaBuilder.isTrue(criteriaBuilder.literal(true))
            } else {
                return@Specification criteriaBuilder.and(*predicates.toTypedArray())
            }
        }
    }

    override fun getAll(
        page: Int,
        limit: Int,
        sort: String,
        status: String?,
        needsCleaning: Boolean?,
        needsRepair: Boolean?,
        minKilometers: Int?,
        maxKilometers: Int?,
        carModelId: Long?
    ): Page<VehicleDTO> {
        logger.info("Retrieving vehicles with filters: status=$status, needsCleaning=$needsCleaning, needsRepair=$needsRepair, kmRange=$minKilometers-$maxKilometers, carModelId=$carModelId")
        logger.info("Pagination/Sort: page=$page, limit=$limit, sort=$sort")

        try {
            val parts = sort.split(",")

            val field = parts.getOrNull(0)?.takeIf { it.isNotBlank() } ?: "id"

            val direction = if (parts.getOrNull(1)?.lowercase() == "desc") Sort.Direction.DESC else Sort.Direction.ASC

            val pageable = PageRequest.of(page, limit, Sort.by(direction, field))

            val vehicleSpec = filterVehicle(
                status,
                needsCleaning,
                needsRepair,
                minKilometers,
                maxKilometers,
                carModelId
            )

            val result: Page<Vehicle> = vehicleRepository.findAll(vehicleSpec, pageable)
            logger.info("Found ${result.totalElements} vehicles after filtering, returning page ${result.number} of ${result.totalPages} with ${result.numberOfElements} elements")

            return result.map { it.toDTO() }

        } catch (e: IncorrectVehicleStatus) {
            logger.warn("Bad request during vehicle filtering: ${e.cause}", e)
            throw e
        }
    }

    override fun getById(id: Long): VehicleDTO {
        val vehicle = vehicleRepository.findById(id)
            .orElseThrow { VehicleNotFoundException(id) }
        return vehicle.toDTO()
    }

    override fun create(dto: CreateVehicleDTO): VehicleDTO {
        if (vehicleRepository.findByLicensePlate(dto.licensePlate) != null) {
            throw DuplicateVehicleException(dto.licensePlate)
        }

        val carModel = carModelRepository.findById(dto.modelId)
            .orElseThrow { CarModelNotFound(dto.modelId) }

        val vehicle = dto.toEntity(carModel)
        return vehicleRepository.save(vehicle).toDTO()
    }

    override fun update(id: Long, dto: CreateVehicleDTO): VehicleDTO {
        val existing = vehicleRepository.findById(id)
            .orElseThrow { VehicleNotFoundException(id) }

        existing.kilometers = dto.kilometers
        existing.status = dto.status
        existing.needsCleaning = dto.needsCleaning
        existing.needsRepair = dto.needsRepair
        existing.notes = dto.notes

        return vehicleRepository.save(existing).toDTO()
    }

    override fun delete(id: Long) {
        val existing = vehicleRepository.findById(id)
            .orElseThrow { VehicleNotFoundException(id) }

        val reservations = reservationRepository.getReservationsByVehicleId(id)
        if (reservations.isNotEmpty()) {
            val existingVehicle = vehicleRepository.findById(id)
                .orElseThrow { VehicleNotFoundException(id) }
            existingVehicle.status = VehicleStatus.DELETED
            vehicleRepository.save(existingVehicle)
            logger.warn("Attempt to delete vehicle with active reservations: $id. Status changed to DELETED.")
            throw IllegalStateException("Cannot delete vehicle with active reservations")
        } else {
            logger.info("Deleting vehicle with id: $id")
            vehicleRepository.delete(existing)
        }
    }
}
