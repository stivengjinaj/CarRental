package org.example.reservationservice.services

import jakarta.persistence.criteria.Predicate
import org.example.reservationservice.dtos.*
import org.example.reservationservice.entities.CarModel
import org.example.reservationservice.exceptions.*
import org.example.reservationservice.repositories.CarModelRepository
import org.example.reservationservice.repositories.ReservationRepository
import org.example.reservationservice.repositories.VehicleRepository
import org.slf4j.LoggerFactory
import org.springframework.context.annotation.Primary
import org.springframework.data.domain.Page
import org.springframework.data.domain.PageRequest
import org.springframework.data.domain.Pageable
import org.springframework.data.domain.Sort
import org.springframework.data.jpa.domain.Specification
import org.springframework.data.repository.findByIdOrNull
import org.springframework.http.HttpStatus
import org.springframework.stereotype.Service
import org.springframework.web.server.ResponseStatusException

@Service
@Primary
class CarModelServiceImpl(
    private val carModelRepository: CarModelRepository,
    private val reservationRepository: ReservationRepository,
    private val vehicleRepository: VehicleRepository
): CarModelService {

    private val logger = LoggerFactory.getLogger(CarModelServiceImpl::class.java)

    fun filter(brand: String?, segment: String?, transmissionType: String?, engineType: String?,
               minPrice: Double?, maxPrice: Double?, year: Int?): Specification<CarModel> {
        return Specification { root, query, criteriaBuilder ->
            val predicates = mutableListOf<Predicate>()

            brand?.let {
                if (it.isNotBlank()) {
                    predicates.add(criteriaBuilder.equal(
                        criteriaBuilder.lower(root.get<String>("brand")),
                        it.lowercase()
                    ))
                }
            }

            year?.let {
                predicates.add(criteriaBuilder.equal(root.get<Int>("modelYear"), it))
            }

            segment?.let {
                if (it.isNotBlank()) {
                    predicates.add(criteriaBuilder.equal(root.get<String>("segment"), it))
                }
            }

            transmissionType?.let {
                if (it.isNotBlank() && checkTransmissionType(it)) {
                    try {
                        predicates.add(criteriaBuilder.equal(
                            root.get<TransmissionType>("transmissionType"),
                            TransmissionType.valueOf(it.uppercase())
                        ))
                    } catch (e: Exception) {
                        throw IncorrectTransmissionType(it)
                    }
                } else {
                    throw IncorrectTransmissionType(it)
                }
            }

            engineType?.let {
                if (it.isNotBlank() && checkEngineType(it)) {
                    try {
                        predicates.add(criteriaBuilder.equal(
                            root.get<EngineType>("engineType"),
                            EngineType.valueOf(it.uppercase())
                        ))
                    } catch (e: Exception) {
                        throw IncorrectEngineType(it)
                    }
                } else {
                    throw IncorrectEngineType(it)
                }
            }

            minPrice?.let {
                predicates.add(criteriaBuilder.greaterThanOrEqualTo(root.get<Double>("rentalPricePerDay"), it))
            }

            maxPrice?.let {
                predicates.add(criteriaBuilder.lessThanOrEqualTo(root.get<Double>("rentalPricePerDay"), it))
            }

            logger.debug("Created ${predicates.size} predicates for filtering")

            if (predicates.isEmpty()) {
                return@Specification criteriaBuilder.isTrue(criteriaBuilder.literal(true))
            } else {
                return@Specification criteriaBuilder.and(*predicates.toTypedArray())
            }
        }
    }

    override fun getAll(page: Int, limit: Int, sort: String, brand: String?, segment: String?,
                        transmissionType: String?, engineType: String?, minPrice: Double?,
                        maxPrice: Double?, year: Int?): Page<CarModelDTO> {
        logger.debug("Filters: page=$page, limit=$limit, sort=$sort, brand=$brand, segment=$segment, transmission=$transmissionType, engine=$engineType, price range=$minPrice-$maxPrice, year=$year")

        try {
            val parts = sort.split(",")
            val field = parts[0]
            val direction = if (parts.getOrNull(1)?.lowercase() == "desc") Sort.Direction.DESC else Sort.Direction.ASC

            val pageable: Pageable = PageRequest.of(page, limit, Sort.by(direction, field))

            val filtered = filter(brand, segment, transmissionType, engineType, minPrice, maxPrice, year)

            val totalCount = carModelRepository.count()
            logger.info("Total car models in database: $totalCount")

            val result = carModelRepository.findAll(filtered, pageable)
            logger.info("Found ${result.totalElements} car models after filtering, returning page ${result.number} of ${result.totalPages} with ${result.numberOfElements} elements")

            return result.map { it.toDTO() }
        } catch (e: Exception) {
            throw ResponseStatusException(HttpStatus.BAD_REQUEST, e.message, e)
        }
    }

    override fun getById(id: Long): CarModelDTO {
        logger.debug("searching car model with id: $id")
        val carModel = (carModelRepository.findByIdOrNull(id) ?:
        throw CarModelNotFound(id)).toDTO()
        logger.debug("car model found")
        return carModel
    }

    override fun create(carModel: CarModelDTO): CarModelDTO {
        logger.info("CarModelService create method invoked")
        //check duplicates
        if (!carModelRepository.existsByBrandAndModel(carModel.brand, carModel.model)) {
            val newCarModel = carModelRepository.save(carModel.toEntity()).toDTO()
            logger.info("car model created")
            return newCarModel
        }
        else{
            throw DuplicateCarModel(carModel.brand, carModel.model)
        }
    }

    override fun update(carModelDTO: CarModelDTO, carModelId: Long): CarModelDTO {
        val carModel = carModelRepository.findById(carModelId).orElseThrow {
            CarModelNotFound(carModelId)
        }

        logger.info("CarModelService update method invoked")

        carModelDTO.brand?.let { carModel.brand = it }
        carModelDTO.model?.let { carModel.model = it }
        carModelDTO.modelYear?.let { carModel.modelYear = it }
        carModelDTO.segment?.let { carModel.segment = it }
        carModelDTO.numDoors?.let { carModel.numDoors = it }
        carModelDTO.seatingCapacity?.let { carModel.seatingCapacity = it }
        carModelDTO.luggageCapacity?.let { carModel.luggageCapacity = it }
        carModelDTO.category?.let { carModel.category = it }
        carModelDTO.engineType?.let { carModel.engineType = it }
        carModelDTO.transmissionType?.let { carModel.transmissionType = it }
        carModelDTO.drivetrain?.let { carModel.drivetrain = it }
        carModelDTO.motorDisplacement?.let { carModel.motorDisplacement = it }
        carModelDTO.airConditioning?.let { carModel.airConditioning = it }
        carModelDTO.infotainmentOptions?.let { carModel.infotainmentOptions = it.toMutableSet() }
        carModelDTO.safetyFeatures?.let { carModel.safetyFeatures = it.toMutableList() }
        carModelDTO.rentalPricePerDay?.let { carModel.rentalPricePerDay = it }

        carModelRepository.save(carModel)
        logger.info("car model with id: $carModelId updated")
        return carModel.toDTO()
    }


    override fun delete(id: Long) {
        logger.info("CarModelService delete method invoked")
        carModelRepository.findById(id).orElseThrow {
            CarModelNotFound(id)
        }
        val vehicles = vehicleRepository.findVehicleByCarModelId(id)
        for (vehicle in vehicles) {
            val reservations = reservationRepository.getReservationsByVehicleId(vehicle.id!!)
            println(reservations)
            if (reservations.isNotEmpty()) {
                logger.warn("Attempt to delete car model with active reservations: car model id: $id.")
                throw IllegalStateException("Cannot delete car model with active reservations")
            }
        }
        carModelRepository.deleteById(id)
        logger.info("car model with id: $id deleted")

    }
}