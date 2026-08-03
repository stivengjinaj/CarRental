package org.example.reservationservice.repositories

import org.example.reservationservice.entities.MaintenanceRecord
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.JpaSpecificationExecutor
import org.springframework.stereotype.Repository

@Repository
interface MaintenanceRecordRepository :
    JpaRepository<MaintenanceRecord, Long>,
    JpaSpecificationExecutor<MaintenanceRecord>
