package org.example.reservationservice.services

import org.example.reservationservice.dtos.ReservationDTO
import org.example.reservationservice.dtos.VehicleDTO
import org.example.reservationservice.entities.Reservation
import org.example.reservationservice.enums.ReservationStatus
import org.example.reservationservice.exceptions.InvalidDateRange
import org.example.reservationservice.exceptions.InvalidPickupTimeException
import org.example.reservationservice.exceptions.ReservationForUserNotFoundException
import org.example.reservationservice.exceptions.ReservationNotFoundException
import org.example.reservationservice.exceptions.UserNotEligible
import org.example.reservationservice.exceptions.UserNotFound
import org.example.reservationservice.exceptions.VehicleNotAvailableException
import org.example.reservationservice.exceptions.VehicleNotFoundException
import org.example.reservationservice.integration.services.UserIntegrationService
import org.example.reservationservice.repositories.ReservationRepository
import org.example.reservationservice.repositories.VehicleRepository
import org.example.reservationservice.integration.dtos.CreateReservationRequestDTO
import org.example.reservationservice.integration.dtos.UpdateReservationRequestDTO
import org.slf4j.LoggerFactory
import org.springframework.data.repository.findByIdOrNull
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.time.LocalDate

@Service
class ReservationServiceImpl(
    private val reservationRepository: ReservationRepository,
    private val vehicleRepository: VehicleRepository,
    private val userIntegrationService: UserIntegrationService,
): ReservationService {

    private val logger = LoggerFactory.getLogger(ReservationServiceImpl::class.java)

    @Transactional
    override fun createReservation(request: CreateReservationRequestDTO, username: String, token: String): ReservationDTO {
        val user = userIntegrationService.getUser(username, token)

        val eligible = userIntegrationService.verifyEligibility(username, token)

        if(!eligible){
            throw UserNotEligible(username)
        }

        if(request.endDate.isBefore(request.startDate)){
            throw InvalidDateRange()
        }

        val availableVehicles = vehicleRepository.findAvailableVehicles(request.startDate, request.endDate)

        if (availableVehicles.isEmpty() || !availableVehicles.map { it.id }.contains(request.vehicleId)) {
            throw VehicleNotAvailableException(request.vehicleId)
        }

        val availableVehicle = availableVehicles.first { it.id == request.vehicleId }

        val carModelPricePerDay = availableVehicles.first().carModel.rentalPricePerDay
        val rentalDays = request.startDate.datesUntil(request.endDate).count()+1

        val totalPrice = carModelPricePerDay * rentalDays

        val reservation = Reservation(
            vehicle = availableVehicle,
            username = username,
            startDate = request.startDate,
            endDate = request.endDate,
            status = ReservationStatus.CREATED,
            totalPrice = totalPrice,
        )

        return reservationRepository.save(reservation).toDTO()
    }

    @Transactional
    override fun getReservation(id: Long): ReservationDTO {
        val reservation = reservationRepository.findByIdOrNull(id)
            ?: throw ReservationNotFoundException(id)
        return reservation.toDTO()
    }

    @Transactional
    override fun getReservationByUsername(username: String): List<ReservationDTO> {
        val userReservations = reservationRepository.getReservationByUsername(username)
        return userReservations.map { it.toDTO() }
    }

    @Transactional
    override fun updateReservation(id: Long, request: UpdateReservationRequestDTO): ReservationDTO {
        val reservation = reservationRepository.findByIdOrNull(id)
            ?: throw ReservationNotFoundException(id)

        if (request.startDate != null && request.endDate != null && request.endDate.isAfter(request.startDate)) {

            vehicleRepository.findByIdOrNull(reservation.vehicle.id)
                ?: throw VehicleNotFoundException(reservation.vehicle.id)

            val overlappingReservations = reservationRepository.findOverlappingReservations(
                vehicleId = reservation.vehicle.id!!,
                startDate = request.startDate,
                endDate = request.endDate,
                excludeReservationId = id
            )

            if (overlappingReservations.isNotEmpty()) {
                throw VehicleNotAvailableException(id)
            }

            reservation.startDate = request.startDate
            reservation.endDate = request.endDate

            return reservationRepository.save(reservation).toDTO()
        } else {
            throw InvalidDateRange()
        }
    }

    @Transactional
    override fun cancelReservation(id: Long) {
        val reservation = reservationRepository.findByIdOrNull(id)
            ?: throw ReservationNotFoundException(id)

        reservation.status = ReservationStatus.CANCELLED
        reservationRepository.save(reservation)
    }

    @Transactional
    override fun deleteReservationById(reservationId: Long) {
        val reservation = reservationRepository.findByIdOrNull(reservationId)
            ?: throw ReservationNotFoundException(reservationId)

        reservationRepository.delete(reservation)
    }

    @Transactional
    override fun getAvailableVehicles(startDate: LocalDate, endDate: LocalDate): List<VehicleDTO> {
        val availableVehicles = vehicleRepository.findAvailableVehicles(startDate, endDate)

        if(startDate.isAfter(endDate)){
            throw InvalidDateRange()
        }

        return availableVehicles.map {
            it.toDTO()
        }
    }

    @Transactional
    override fun pickupVehicle(username: String, reservationId: Long, token: String) {
        try {
            userIntegrationService.getUser(username, token)
        } catch (e: UserNotFound){
            throw UserNotFound()
        }

        val reservation = reservationRepository.findByIdOrNull(reservationId)
            ?: throw ReservationNotFoundException(reservationId)

        if (reservation.username != username) {
            throw ReservationForUserNotFoundException(username)
        }

        if(reservation.status != ReservationStatus.COMPLETED){
            throw ReservationNotFoundException(reservationId)
        }

        logger.info("Checking if reservation $reservationId is available for pickup: ${reservation.startDate}")

        val now = LocalDate.now()
        if (now.isBefore(reservation.startDate)) {
            throw InvalidPickupTimeException()
        }

        reservation.status = ReservationStatus.PICK_UP
        
        logger.info("Updating reservation status to ${reservation.status}")

        reservationRepository.save(reservation)
    }

    @Transactional
    override fun dropOffVehicle(username: String, reservationId: Long, token: String) {
        try {
            userIntegrationService.getUser(username, token)
        } catch (e: UserNotFound){
            throw UserNotFound()
        }

        val reservation = reservationRepository.findByIdOrNull(reservationId)
            ?: throw ReservationNotFoundException(reservationId)

        if (reservation.username != username) {
            throw ReservationForUserNotFoundException(username)
        }

        if (reservation.status != ReservationStatus.PICK_UP) {
            throw ReservationNotFoundException(reservationId)
        }

        reservation.status = ReservationStatus.DROPPED_OFF
        reservationRepository.save(reservation)
    }

    override fun getReservationsByVehicleId(vehicleId: Long): List<ReservationDTO> {
        val reservations = reservationRepository.getReservationsByVehicleId(vehicleId)
        return reservations.map { it.toDTO() }
    }


    fun updateReservationStatus(reservationId: Long): ReservationDTO {
        val reservation = reservationRepository.findByIdOrNull(reservationId)
            ?: throw ReservationNotFoundException(reservationId)

        reservation.status = ReservationStatus.COMPLETED
        reservationRepository.save(reservation)
        return reservation.toDTO()
    }
}