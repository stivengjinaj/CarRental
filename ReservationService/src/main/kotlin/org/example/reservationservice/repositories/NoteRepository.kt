package org.example.reservationservice.repositories

import org.example.reservationservice.entities.Note
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.JpaSpecificationExecutor
import org.springframework.stereotype.Repository

@Repository
interface NoteRepository : JpaRepository<Note, Long>, JpaSpecificationExecutor<Note>
