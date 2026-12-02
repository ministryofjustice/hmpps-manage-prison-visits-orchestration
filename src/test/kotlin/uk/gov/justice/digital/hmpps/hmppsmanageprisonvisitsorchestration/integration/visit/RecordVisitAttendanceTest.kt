package uk.gov.justice.digital.hmpps.hmppsmanageprisonvisitsorchestration.integration.visit

import com.github.tomakehurst.wiremock.client.WireMock.equalToJson
import com.github.tomakehurst.wiremock.client.WireMock.jsonResponse
import com.github.tomakehurst.wiremock.client.WireMock.put
import com.github.tomakehurst.wiremock.client.WireMock.putRequestedFor
import com.github.tomakehurst.wiremock.client.WireMock.urlEqualTo
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.ValueSource
import org.springframework.http.HttpHeaders
import org.springframework.http.MediaType
import uk.gov.justice.digital.hmpps.hmppsmanageprisonvisitsorchestration.dto.visit.scheduler.VisitAttendanceDetailsDto
import uk.gov.justice.digital.hmpps.hmppsmanageprisonvisitsorchestration.dto.visit.scheduler.VisitSearchDto
import uk.gov.justice.digital.hmpps.hmppsmanageprisonvisitsorchestration.dto.visit.scheduler.VisitSearchSubject.PRISONER
import uk.gov.justice.digital.hmpps.hmppsmanageprisonvisitsorchestration.dto.visit.scheduler.VisitSearchType.RUBDOWN_LEVEL_A
import uk.gov.justice.digital.hmpps.hmppsmanageprisonvisitsorchestration.dto.visit.scheduler.VisitSubStatus.CONDUCTED
import uk.gov.justice.digital.hmpps.hmppsmanageprisonvisitsorchestration.dto.visit.scheduler.VisitSubStatus.NOT_CONDUCTED
import uk.gov.justice.digital.hmpps.hmppsmanageprisonvisitsorchestration.dto.visit.scheduler.VisitVisitorDto
import uk.gov.justice.digital.hmpps.hmppsmanageprisonvisitsorchestration.dto.visit.scheduler.enums.OutcomeStatus.COMPLETED_NORMALLY
import uk.gov.justice.digital.hmpps.hmppsmanageprisonvisitsorchestration.dto.visit.scheduler.enums.OutcomeStatus.VISITOR_DID_NOT_ARRIVE
import uk.gov.justice.digital.hmpps.hmppsmanageprisonvisitsorchestration.dto.visit.scheduler.enums.VisitStatus.COMPLETED
import uk.gov.justice.digital.hmpps.hmppsmanageprisonvisitsorchestration.integration.IntegrationTestBase
import uk.gov.justice.digital.hmpps.hmppsmanageprisonvisitsorchestration.integration.mock.MockUtils.Companion.getJsonString
import java.time.LocalTime

@DisplayName("PUT /visits/{reference}/complete")
class RecordVisitAttendanceTest : IntegrationTestBase() {
  private val reference = "aa-bb-cc-dd"
  private val endpoint = "/visits/$reference/complete"
  private val minimalRequest = """{"visitSubStatus":"CONDUCTED","outcomeStatus":"COMPLETED_NORMALLY","actionedBy":"STAFF_USER"}"""

  @BeforeEach
  fun resetSchedulerRequests() {
    visitSchedulerMockServer.resetRequests()
  }

  @Test
  fun `forwards conducted attendance with the staff username and returns the completed visit`() {
    val request = """
      {
        "visitSubStatus": "CONDUCTED",
        "outcomeStatus": "COMPLETED_NORMALLY",
        "visitors": [{"nomisPersonId": 123, "attended": false}],
        "search": {"subject": "PRISONER", "type": "RUBDOWN_LEVEL_A"},
        "actualStartTime": "13:05:01",
        "actualEndTime": "13:55:02",
        "actionedBy": "STAFF_USER"
      }
    """.trimIndent()
    val visit = createVisitDto(
      reference = reference,
      visitStatus = COMPLETED,
      visitSubStatus = CONDUCTED,
      outcomeStatus = COMPLETED_NORMALLY,
      visitors = listOf(VisitVisitorDto(123, false, false)),
      attendanceDetails = VisitAttendanceDetailsDto(
        search = VisitSearchDto(PRISONER, RUBDOWN_LEVEL_A),
        actualStartTime = LocalTime.of(13, 5, 1),
        actualEndTime = LocalTime.of(13, 55, 2),
      ),
    )
    visitSchedulerMockServer.stubFor(put(endpoint).withRequestBody(equalToJson(request)).willReturn(jsonResponse(getJsonString(visit), 200)))

    recordAttendance(request)
      .expectStatus().isOk
      .expectBody()
      .jsonPath("$.reference").isEqualTo(reference)
      .jsonPath("$.visitStatus").isEqualTo("COMPLETED")
      .jsonPath("$.visitSubStatus").isEqualTo("CONDUCTED")
      .jsonPath("$.outcomeStatus").isEqualTo("COMPLETED_NORMALLY")
      .jsonPath("$.visitors[0].attended").isEqualTo(false)
      .jsonPath("$.attendanceDetails.search.subject").isEqualTo("PRISONER")
      .jsonPath("$.attendanceDetails.search.type").isEqualTo("RUBDOWN_LEVEL_A")
      .jsonPath("$.attendanceDetails.actualStartTime").isEqualTo("13:05:01")
      .jsonPath("$.attendanceDetails.actualEndTime").isEqualTo("13:55:02")
  }

  @ParameterizedTest
  @ValueSource(booleans = [true, false])
  fun `forwards and returns an explicit refund decision for a not conducted visit`(voRefund: Boolean) {
    val request = """{"visitSubStatus":"NOT_CONDUCTED","outcomeStatus":"VISITOR_DID_NOT_ARRIVE","actionedBy":"STAFF_USER","voRefund":$voRefund}"""
    val visit = createVisitDto(
      reference = reference,
      visitStatus = COMPLETED,
      visitSubStatus = NOT_CONDUCTED,
      outcomeStatus = VISITOR_DID_NOT_ARRIVE,
      attendanceDetails = VisitAttendanceDetailsDto(voRefund = voRefund),
    )
    visitSchedulerMockServer.stubFor(put(endpoint).withRequestBody(equalToJson(request)).willReturn(jsonResponse(getJsonString(visit), 200)))

    recordAttendance(request)
      .expectStatus().isOk
      .expectBody()
      .jsonPath("$.visitSubStatus").isEqualTo("NOT_CONDUCTED")
      .jsonPath("$.attendanceDetails.voRefund").isEqualTo(voRefund)
  }

  @ParameterizedTest
  @ValueSource(ints = [400, 404])
  fun `returns the scheduler error status and body`(status: Int) {
    val error = """{"status":$status,"developerMessage":"Scheduler rejected attendance"}"""
    visitSchedulerMockServer.stubFor(
      put(endpoint).withRequestBody(equalToJson(minimalRequest))
        .willReturn(jsonResponse(error, status)),
    )

    recordAttendance(minimalRequest).expectStatus().isEqualTo(status)
      .expectBody().json(error)
  }

  @Test
  fun `rejects missing outcome without calling scheduler`() {
    recordAttendance("""{"visitSubStatus":"CONDUCTED","actionedBy":"STAFF_USER"}""").expectStatus().isBadRequest

    visitSchedulerMockServer.verify(0, putRequestedFor(urlEqualTo(endpoint)))
  }

  @ParameterizedTest
  @ValueSource(
    strings = [
      """{"visitSubStatus":"CONDUCTED","outcomeStatus":"COMPLETED_NORMALLY"}""",
      """{"visitSubStatus":"CONDUCTED","outcomeStatus":"COMPLETED_NORMALLY","actionedBy":null}""",
      """{"visitSubStatus":"CONDUCTED","outcomeStatus":"COMPLETED_NORMALLY","actionedBy":" "}""",
    ],
  )
  fun `rejects missing null or blank staff username without calling scheduler`(request: String) {
    recordAttendance(request).expectStatus().isBadRequest

    visitSchedulerMockServer.verify(0, putRequestedFor(urlEqualTo(endpoint)))
  }

  @Test
  fun `rejects a token without a visits role without calling scheduler`() {
    val headers = setAuthorisation(roles = listOf("ROLE_OTHER"))

    recordAttendance(minimalRequest, headers).expectStatus().isForbidden

    visitSchedulerMockServer.verify(0, putRequestedFor(urlEqualTo(endpoint)))
  }

  private fun recordAttendance(
    request: String,
    headers: (HttpHeaders) -> Unit = roleVSIPOrchestrationServiceHttpHeaders,
  ) = webTestClient.put().uri(endpoint)
    .headers(headers)
    .contentType(MediaType.APPLICATION_JSON)
    .bodyValue(request)
    .exchange()
}
