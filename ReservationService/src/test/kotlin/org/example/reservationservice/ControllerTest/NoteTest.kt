package org.example.reservationservice.ControllerTest

import com.fasterxml.jackson.module.kotlin.jacksonObjectMapper
import org.example.reservationservice.IntegrationTest
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.http.MediaType
import org.springframework.test.web.servlet.MockMvc
import org.springframework.test.web.servlet.get
import org.springframework.test.web.servlet.post
import org.example.reservationservice.dtos.CreateNoteDTO
import org.springframework.transaction.annotation.Transactional

@Transactional
@SpringBootTest
@AutoConfigureMockMvc
class MockNoteIntegrationTest: IntegrationTest()
{
    @Autowired
    private lateinit var mockMvc: MockMvc

    @Test
    fun getNotesOk() {
        val vehicleId = 1L
        mockMvc.get("/api/v1/vehicles/$vehicleId/notes/") {
            accept = MediaType.APPLICATION_JSON
            param("author","Alice")
        }.andExpect {
            status { isOk() }
            content { contentType(MediaType.APPLICATION_JSON) }
            content { jsonPath("$.content.length()") {
                value(1)
            } }
        }
    }
    @Test
    fun filterByDate() {
        val vehicleId = 1L
        mockMvc.get("/api/v1/vehicles/$vehicleId/notes/") {
            accept = MediaType.APPLICATION_JSON
            param("startDate","2024-12-02")
            param("endDate","2024-12-06")
        }.andExpect {
            status { isOk() }
            content { contentType(MediaType.APPLICATION_JSON) }
            content { jsonPath("$.content.length()") {
                value(1)
            } }
        }
    }
    @Test
    fun createNotesOk() {
        val vehicleId = 1L
        val cont = "this is a new note"
        val author = "pippo"
        val note = CreateNoteDTO(cont, author)
        val json = jacksonObjectMapper().writeValueAsString(note)
        mockMvc.post("/api/v1/vehicles/$vehicleId/notes/") {
            accept = MediaType.APPLICATION_JSON
            contentType = MediaType.APPLICATION_JSON
            content = json
        }.andExpect {
            status { isCreated() }
            content { contentType(MediaType.APPLICATION_JSON) }
            content { jsonPath("$.author") { value(author) } }
            content { jsonPath("$.content") { value(cont) } }
        }
    }
    @Test
    fun createNoteWithEmptyContentFails() {
        val vehicleId = 1L
        val note = CreateNoteDTO("", "pippo")
        val json = jacksonObjectMapper().writeValueAsString(note)
        mockMvc.post("/api/v1/vehicles/$vehicleId/notes/") {
            contentType = MediaType.APPLICATION_JSON
            content = json
        }.andExpect {
            status { isBadRequest() }
        }
    }
    @Test
    fun createNoteForNonexistentVehicleFails() {
        val vehicleId = 999L
        val note = CreateNoteDTO("some text", "pippo")
        val json = jacksonObjectMapper().writeValueAsString(note)
        mockMvc.post("/api/v1/vehicles/$vehicleId/notes/") {
            contentType = MediaType.APPLICATION_JSON
            content = json
        }.andExpect {
            status { isNotFound() }
        }
    }
}