package org.example.trackingservice

import com.fasterxml.jackson.databind.ObjectMapper
import org.apache.kafka.common.serialization.Serdes
import org.apache.kafka.streams.StreamsBuilder
import org.apache.kafka.streams.StreamsConfig
import org.apache.kafka.streams.kstream.KStream
import org.apache.kafka.streams.state.KeyValueStore
import org.apache.kafka.streams.state.StoreBuilder
import org.apache.kafka.streams.state.Stores
import org.slf4j.LoggerFactory
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.kafka.annotation.EnableKafkaStreams
import org.springframework.kafka.annotation.KafkaListener
import org.springframework.kafka.config.KafkaStreamsConfiguration
import org.springframework.stereotype.Component
import kotlin.math.*


import org.apache.kafka.common.serialization.Deserializer
import org.apache.kafka.common.serialization.Serde
import org.apache.kafka.common.serialization.Serializer
import org.apache.kafka.streams.TopologyDescription
import org.apache.kafka.streams.kstream.Named
import org.apache.kafka.streams.processor.AbstractProcessor
import org.apache.kafka.streams.processor.ProcessorContext
import org.apache.kafka.streams.processor.ProcessorSupplier


class GPSdataSerde : Serde<GPSdata> {
    private val objectMapper = ObjectMapper()

    override fun serializer(): Serializer<GPSdata> = Serializer { _, data ->
        objectMapper.writeValueAsBytes(data)
        }

    override fun deserializer(): Deserializer<GPSdata> = Deserializer { _, bytes ->
        objectMapper.readValue(bytes, GPSdata::class.java)
        }
}


/*
@Component
class GPSConsumerAnalysis(private val trackingRepository: TrackingRepository) {

    private val logger = LoggerFactory.getLogger(this::class.java)

    @KafkaListener(topics = ["tracking-data-analytics"], groupId = "gps-tracker")
    fun listen(message: String) {
        logger.info("📥 Ricevuto messaggio: $message")
        val gpsData = ObjectMapper().readValue(message, GPSdata::class.java)



    }
}*/

@Configuration
@EnableKafkaStreams
class KafkaStreamsConfig {

    private val logger = LoggerFactory.getLogger(this::class.java)

    @Bean(name = ["defaultKafkaStreamsConfig"])
    fun defaultKafkaStreamsConfig(): KafkaStreamsConfiguration {
        val props = mapOf(
            StreamsConfig.APPLICATION_ID_CONFIG to "gps-stream-analytics",
            StreamsConfig.BOOTSTRAP_SERVERS_CONFIG to "localhost:9091",
            StreamsConfig.DEFAULT_KEY_SERDE_CLASS_CONFIG to Serdes.String()::class.java.name,
            StreamsConfig.DEFAULT_VALUE_SERDE_CLASS_CONFIG to Serdes.String()::class.java.name ,
            StreamsConfig.STATE_DIR_CONFIG to "C:/kafka-streams-state"
        )
        return KafkaStreamsConfiguration(props)
    }

    /*@Bean
    fun streamProcessing(builder: StreamsBuilder): KStream<String, String> {
        val stream = builder.stream<String, String>("gps-tracking")
        stream.foreach { key, value ->
            val gpsData = ObjectMapper().readValue(value, GPSdata::class.java)

            logger.info("Vehicle: ${gpsData.vehicleId} is at latitude: ${gpsData.latitude}, longitude: ${gpsData.longitude}")

            if(gpsData.latitude != null && gpsData.longitude != null) {

                val distance = haversine(
                    gpsData.latitude, gpsData.longitude,
                    45.0705, 7.6868// Coordinate di Torino
                )
                // checking if the vehicle is more than 200 km away from Torino
                if(distance > 200.0) {
                    logger.warn("Il veicolo ${gpsData.vehicleId} si trova a una distanza di $distance km da Torino")
                }

            } else {
                logger.warn("Dati GPS incompleti per il veicolo ${gpsData.vehicleId}")
            }
        }
        return stream
    }*/


    @Bean
    fun streamProcessing(builder: StreamsBuilder): KStream<String, String> {
        val storeName = "first-gps-store"

        val storeBuilder: StoreBuilder<KeyValueStore<String, GPSdata>> =
            Stores.keyValueStoreBuilder(
                Stores.persistentKeyValueStore(storeName),
                Serdes.String(),
                GPSdataSerde()
            )
        builder.addStateStore(storeBuilder)

        val stream = builder.stream<String, String>("tracking-data-analytics")

        stream.process(
            ProcessorSupplier {
                object : AbstractProcessor<String, String>() {
                    private lateinit var store: KeyValueStore<String, GPSdata>

                    override fun init(context: ProcessorContext) {
                        super.init(context)
                        store = context.getStateStore(storeName) as KeyValueStore<String, GPSdata>
                    }

                    override fun process(key: String?, value: String) {
                        if (key == null) {
                            logger.warn("Ricevuto un record con chiave nulla. Ignorato.")
                            return
                        }
                        val gpsData = ObjectMapper().readValue(value, GPSdata::class.java)
                        val reservationId = gpsData.reservationId

                        if (reservationId == null) {
                            logger.warn("Record con chiave '$key' non contiene reservationId. Ignorato.")
                            return
                        }

                        val existing = store.get(reservationId.toString())

                        if (existing == null && gpsData.latitude != null && gpsData.longitude != null) {
                            store.put(reservationId.toString(), gpsData)
                            logger.info("Salvato primo dato GPS per reservation $reservationId: Lat=${gpsData.latitude}, Lon=${gpsData.longitude}")
                        }

                        logger.info("Vehicle: ${gpsData.vehicleId} is at latitude: ${gpsData.latitude}, longitude: ${gpsData.longitude}")

                        if (gpsData.latitude != null && gpsData.longitude != null) {
                            val distance = haversine(gpsData.latitude, gpsData.longitude, 45.0705, 7.6868)
                            if (distance > 200.0) {
                                logger.warn("Veicolo ${gpsData.vehicleId} è a $distance km da Torino")
                            }
                        } else {
                            logger.warn("Dati GPS incompleti per veicolo ${gpsData.vehicleId}")
                        }
                    }
                }
            },
            Named.`as`("gps-processor"),
            storeName
        )

        return stream
    }

}



fun haversine(lat1: Double, lon1: Double, lat2: Double, lon2: Double): Double {
    val R = 6371
    val dLat = Math.toRadians(lat2 - lat1)
    val dLon = Math.toRadians(lon2 - lon1)
    val a = sin(dLat / 2).pow(2.0) + cos(Math.toRadians(lat1)) * cos(Math.toRadians(lat2)) * sin(dLon / 2).pow(2.0)
    return 2 * R * atan2(sqrt(a), sqrt(1 - a))
}








