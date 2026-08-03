import org.example.reservationservice.entities.MaintenanceRecord
import org.springframework.data.jpa.domain.Specification
import jakarta.persistence.criteria.Predicate
import java.time.LocalDate

object MaintenanceSpecifications {

    fun withFilters(vehicleId: Long, type: String?, fromDate: LocalDate?, toDate: LocalDate?): Specification<MaintenanceRecord> {
        return Specification { root, _, cb ->
            val predicates = mutableListOf<Predicate>()

            predicates.add(cb.equal(root.get<Long>("vehicle").get<Long>("id"), vehicleId))

            type?.let {
                predicates.add(cb.like(cb.lower(root.get("type")), "%${it.lowercase()}%"))
            }

            fromDate?.let {
                predicates.add(cb.greaterThanOrEqualTo(root.get("date"), it))
            }

            toDate?.let {
                predicates.add(cb.lessThanOrEqualTo(root.get("date"), it))
            }

            cb.and(*predicates.toTypedArray())
        }
    }
}
