package org.example.trackingservice

interface TrackingService {
    fun track(gpsData: GPSdataDTO): GPSdataDTO
}