package org.example.trackingservice

import org.springframework.data.jpa.repository.JpaRepository

interface TripStartPointRepository : JpaRepository<TripStartPoint, Long>
