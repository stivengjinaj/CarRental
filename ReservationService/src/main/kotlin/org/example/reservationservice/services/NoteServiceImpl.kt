package org.example.reservationservice.services

import org.example.reservationservice.dtos.CreateNoteDTO
import org.example.reservationservice.dtos.NoteDTO
import org.example.reservationservice.entities.Note
import org.example.reservationservice.exceptions.VehicleNotFoundException
import org.example.reservationservice.repositories.NoteRepository
import org.example.reservationservice.repositories.VehicleRepository
import org.slf4j.LoggerFactory
import jakarta.persistence.criteria.Predicate
import org.springframework.data.domain.Page
import org.springframework.data.domain.PageRequest
import org.springframework.data.domain.Sort
import org.springframework.data.jpa.domain.Specification
import org.springframework.stereotype.Service
import java.time.LocalDate
import java.time.LocalDateTime

@Service
class NoteServiceImpl(
    private val noteRepository: NoteRepository,
    private val vehicleRepository: VehicleRepository
) : NoteService {

    private val logger = LoggerFactory.getLogger(NoteServiceImpl::class.java)

    fun filterNotes(
        author: String?,
        startDate: LocalDate?,
        endDate: LocalDate?
    ): Specification<Note> {
        return Specification { root, query, criteriaBuilder ->
            val predicates = mutableListOf<Predicate>()

            author?.let {
                if (it.isNotBlank()) {
                    predicates.add(
                        criteriaBuilder.like(
                            criteriaBuilder.lower(root.get("author")),
                            "%${it.lowercase()}%"
                        )
                    )
                }
            }
            startDate?.let {
                predicates.add(
                    criteriaBuilder.greaterThanOrEqualTo(
                        root.get("date"),
                        it
                    )
                )
            }
            endDate?.let {
                val nextDay = it.plusDays(1)
                predicates.add(
                    criteriaBuilder.lessThan(
                        root.get("date"),
                        nextDay
                    )
                )
            }

            logger.debug("Created ${predicates.size} predicates for note filtering")

            if (predicates.isEmpty()) {
                return@Specification criteriaBuilder.isTrue(criteriaBuilder.literal(true))
            } else {
                return@Specification criteriaBuilder.and(*predicates.toTypedArray())
            }
        }
    }

    override fun getNotesForVehicle(
        vehicleId: Long,
        author: String?,
        startDate: LocalDate?,
        endDate: LocalDate?,
        sort: String?,
        page: Int?,
        limit: Int?
    ): Page<NoteDTO> {
        if (!vehicleRepository.existsById(vehicleId)) {
            logger.info("Vehicle not found for ID: $vehicleId")
            throw VehicleNotFoundException(vehicleId)
        }

        logger.info("Fetching notes for vehicle ID: $vehicleId with filters")

        val vehicleSpec = Specification<Note> { root, _, cb ->
            cb.equal(root.get<Any>("vehicle").get<Long>("id"), vehicleId)
        }

        val finalSpec = vehicleSpec.and(filterNotes(author, startDate, endDate))

        val sortOrder = if (sort.isNullOrBlank()) {
            Sort.by(Sort.Direction.DESC, "date")
        } else {
            val parts = sort.split(",")
            val field = parts[0]
            val direction = if (parts.size > 1 && parts[1].equals("asc", ignoreCase = true)) {
                Sort.Direction.ASC
            } else {
                Sort.Direction.DESC
            }
            Sort.by(direction, field)
        }

        val pageable = if (page != null && limit != null) {
            PageRequest.of(page, limit, sortOrder)
        } else {
            PageRequest.of(0, Int.MAX_VALUE, sortOrder)
        }

        return noteRepository.findAll(finalSpec, pageable).map { it.toDTO() }
    }

    override fun createNote(vehicleId: Long, dto: CreateNoteDTO): NoteDTO {
        val vehicle = vehicleRepository.findById(vehicleId)
            .orElseThrow {
                logger.info("Vehicles are not found for $vehicleId")
                VehicleNotFoundException(vehicleId)
            }

        val note = Note(
            content = dto.content,
            author = dto.author,
            date = LocalDateTime.now(),
            vehicle = vehicle
        )
        logger.info("Vehicles are found for $vehicleId")
        return noteRepository.save(note).toDTO()
    }
}
