package uk.gov.justice.digital.hmpps.hmppsmanageprisonvisitsorchestration.service

import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.Timeout
import org.junit.jupiter.api.assertDoesNotThrow
import org.junit.jupiter.api.assertThrows
import org.junit.jupiter.api.extension.ExtendWith
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.ValueSource
import org.mockito.Mockito
import org.mockito.exceptions.base.MockitoException
import org.mockito.kotlin.any
import org.mockito.kotlin.check
import org.mockito.kotlin.mock
import org.mockito.kotlin.times
import org.mockito.kotlin.verify
import org.mockito.kotlin.verifyNoInteractions
import org.mockito.kotlin.verifyNoMoreInteractions
import org.mockito.kotlin.whenever
import org.springframework.test.context.junit.jupiter.SpringExtension
import uk.gov.justice.digital.hmpps.hmppsmanageprisonvisitsorchestration.client.VisitSchedulerClient
import uk.gov.justice.digital.hmpps.hmppsmanageprisonvisitsorchestration.dto.orchestration.VisitContactDto
import uk.gov.justice.digital.hmpps.hmppsmanageprisonvisitsorchestration.dto.visit.scheduler.CancelVisitFromExternalSystemDto
import uk.gov.justice.digital.hmpps.hmppsmanageprisonvisitsorchestration.dto.visit.scheduler.CreateVisitFromExternalSystemDto
import uk.gov.justice.digital.hmpps.hmppsmanageprisonvisitsorchestration.dto.visit.scheduler.UpdateVisitFromExternalSystemDto
import uk.gov.justice.digital.hmpps.hmppsmanageprisonvisitsorchestration.dto.visit.scheduler.VisitDto
import uk.gov.justice.digital.hmpps.hmppsmanageprisonvisitsorchestration.dto.visit.scheduler.VisitExternalSystemDetails
import uk.gov.justice.digital.hmpps.hmppsmanageprisonvisitsorchestration.dto.visit.scheduler.VisitNoteDto
import uk.gov.justice.digital.hmpps.hmppsmanageprisonvisitsorchestration.dto.visit.scheduler.VisitSubStatus
import uk.gov.justice.digital.hmpps.hmppsmanageprisonvisitsorchestration.dto.visit.scheduler.VisitVisitorDto
import uk.gov.justice.digital.hmpps.hmppsmanageprisonvisitsorchestration.dto.visit.scheduler.VisitorSupportDto
import uk.gov.justice.digital.hmpps.hmppsmanageprisonvisitsorchestration.dto.visit.scheduler.enums.ApplicationMethodType
import uk.gov.justice.digital.hmpps.hmppsmanageprisonvisitsorchestration.dto.visit.scheduler.enums.UserType
import uk.gov.justice.digital.hmpps.hmppsmanageprisonvisitsorchestration.dto.visit.scheduler.enums.VisitNoteType
import uk.gov.justice.digital.hmpps.hmppsmanageprisonvisitsorchestration.dto.visit.scheduler.enums.VisitRestriction
import uk.gov.justice.digital.hmpps.hmppsmanageprisonvisitsorchestration.dto.visit.scheduler.enums.VisitStatus
import uk.gov.justice.digital.hmpps.hmppsmanageprisonvisitsorchestration.dto.visit.scheduler.enums.VisitType
import uk.gov.justice.digital.hmpps.hmppsmanageprisonvisitsorchestration.integration.TestObjectMapper
import uk.gov.justice.digital.hmpps.hmppsmanageprisonvisitsorchestration.service.listeners.events.VisitFromExternalSystemEvent
import java.time.LocalDateTime
import java.util.*
import java.util.concurrent.TimeUnit

@ExtendWith(SpringExtension::class)
@Timeout(value = 30, unit = TimeUnit.SECONDS)
internal class VisitFromExternalSystemEventListenerServiceTest {
  private val visitSchedulerClient = mock<VisitSchedulerClient>()
  private val visitFromExternalSystemEventListenerService = VisitFromExternalSystemEventListenerService(TestObjectMapper.mapper, visitSchedulerClient)
  private val visitDto = VisitDto(
    reference = "v9-d7-ed-7u",
    prisonerId = "A1243B",
    prisonCode = "MKI",
    prisonName = "Millsike",
    visitRoom = "A1",
    visitType = VisitType.SOCIAL,
    visitStatus = VisitStatus.BOOKED,
    visitSubStatus = VisitSubStatus.AUTO_APPROVED,
    outcomeStatus = null,
    visitRestriction = VisitRestriction.OPEN,
    startTimestamp = LocalDateTime.now(),
    endTimestamp = LocalDateTime.now().plusHours(1),
    visitNotes = listOf(VisitNoteDto(type = VisitNoteType.VISITOR_CONCERN, text = "Visitor concern")),
    visitContact = VisitContactDto(
      visitContactId = 1234L,
      name = "John Smith",
      telephone = "01234567890",
      email = "john.smith@example.com",
    ),
    createdTimestamp = LocalDateTime.now(),
    modifiedTimestamp = LocalDateTime.now(),
    visitors = listOf(VisitVisitorDto(nomisPersonId = 1234L, visitContact = true)),
    visitorSupport = VisitorSupportDto(description = "Visual impairement"),
    applicationReference = "abc-123-acd",
    sessionTemplateReference = "abc-123-acd",
    firstBookedDateTime = LocalDateTime.now(),
    visitExternalSystemDetails = VisitExternalSystemDetails(
      clientName = "MLK",
      clientVisitReference = "abc-123-ace",
    ),
  )

  @BeforeEach
  internal fun setUp() {
    Mockito.reset(visitSchedulerClient)
  }

  @Nested
  @DisplayName("Create visit from external system")
  inner class CreateVisit {
    private val messageId = UUID.randomUUID().toString()
    private val visitFromExternalSystemEvent = VisitFromExternalSystemEvent(
      messageId = messageId,
      eventType = "VisitCreated",
      messageAttributes = mapOf(
        "prisonerId" to "A1243B",
        "prisonId" to "MKI",
        "clientName" to "client-name",
        "clientVisitReference" to "client-visit-reference",
        "actionedBy" to "external-user",
        "applicationMethodType" to "PHONE",
        "userType" to "STAFF",
        "visitRoom" to "A1",
        "visitType" to VisitType.SOCIAL,
        "visitRestriction" to VisitRestriction.OPEN,
        "startTimestamp" to LocalDateTime.now().toString(),
        "endTimestamp" to LocalDateTime.now().plusHours(1).toString(),
        "visitNotes" to listOf(mapOf("type" to VisitNoteType.VISITOR_CONCERN, "text" to "Visitor concern")),
        "visitContact" to mapOf("name" to "John Smith", "telephone" to "01234567890", "email" to "john.smith@example.com"),
        "createDateTime" to LocalDateTime.now().toString(),
        "visitors" to listOf(mapOf("nomisPersonId" to 1234, "visitContact" to true)),
        "visitorSupport" to mapOf("description" to "Visual impairment"),
      ),
    )

    private val invalidVisitFromExternalSystemEvent = VisitFromExternalSystemEvent(
      messageId = UUID.randomUUID().toString(),
      eventType = "VisitCreated",
      messageAttributes = mapOf(
        "invalidField" to "OPEN",
      ),
    )

    @ParameterizedTest
    @ValueSource(strings = ["actionedBy", "username"])
    fun `will process a visit create event`(actorField: String) {
      whenever(visitSchedulerClient.createVisitFromExternalSystem(any<CreateVisitFromExternalSystemDto>())).thenReturn(visitDto)

      val event = visitFromExternalSystemEvent.copy(
        messageAttributes = (visitFromExternalSystemEvent.messageAttributes - "actionedBy") + (actorField to "external-user"),
      )
      val message = TestObjectMapper.mapper.writeValueAsString(event)

      assertDoesNotThrow {
        visitFromExternalSystemEventListenerService.onEventReceived(message).get()
      }
      verify(visitSchedulerClient, times(1)).createVisitFromExternalSystem(
        check {
          assertThat(it.actionedBy).isEqualTo("external-user")
          assertThat(it.applicationMethodType).isEqualTo(ApplicationMethodType.PHONE)
          assertThat(it.userType).isEqualTo(UserType.STAFF)
        },
      )
    }

    @Test
    fun `will throw an exception if visit scheduler client returns an error`() {
      val exceptionMessage = "Failed to create visit from external system"
      whenever(visitSchedulerClient.createVisitFromExternalSystem(any<CreateVisitFromExternalSystemDto>())).thenThrow(MockitoException(exceptionMessage))

      val message = TestObjectMapper.mapper.writeValueAsString(visitFromExternalSystemEvent)

      val exception = assertThrows<Exception> {
        visitFromExternalSystemEventListenerService.onEventReceived(message).get()
      }
      assertThat(exception.message).contains(exceptionMessage)
      verify(visitSchedulerClient, times(1)).createVisitFromExternalSystem(any<CreateVisitFromExternalSystemDto>())
    }

    @ParameterizedTest
    @ValueSource(strings = ["STAFF", "PUBLIC"])
    fun `will not forward create events without an identified staff or public actor`(userType: String) {
      val attributes = (visitFromExternalSystemEvent.messageAttributes + ("userType" to userType)) - "actionedBy"
      val actorAttributes = listOf(emptyMap<String, String?>()) + listOf("actionedBy", "username").flatMap { field ->
        listOf(null, "", " \t").map { value -> mapOf(field to value) }
      }

      actorAttributes.forEach { actor ->
        val event = visitFromExternalSystemEvent.copy(messageAttributes = attributes + actor)
        val exception = assertThrows<Exception> {
          visitFromExternalSystemEventListenerService.onEventReceived(TestObjectMapper.mapper.writeValueAsString(event)).get()
        }
        assertThat(exception).hasRootCauseInstanceOf(IllegalArgumentException::class.java)
          .hasRootCauseMessage("actionedBy must be provided for STAFF or PUBLIC users")
        verifyNoInteractions(visitSchedulerClient)
      }
    }

    @Test
    fun `will throw an exception if message attributes are invalid`() {
      val message = TestObjectMapper.mapper.writeValueAsString(invalidVisitFromExternalSystemEvent)

      assertThrows<Exception> {
        visitFromExternalSystemEventListenerService.onEventReceived(message).get()
      }
      verify(visitSchedulerClient, times(0)).createVisitFromExternalSystem(any<CreateVisitFromExternalSystemDto>())
    }
  }

  @Nested
  @DisplayName("Update visit from external system")
  inner class UpdateVisit {
    private val visitFromExternalSystemEvent = VisitFromExternalSystemEvent(
      messageId = UUID.randomUUID().toString(),
      eventType = "VisitUpdated",
      messageAttributes = mapOf(
        "visitReference" to "v9-d7-ed-7u",
        "clientName" to "client-name",
        "actionedBy" to "A1243B",
        "applicationMethodType" to "BY_PRISONER",
        "userType" to "PRISONER",
        "visitRoom" to "A1",
        "visitType" to "SOCIAL",
        "visitRestriction" to "OPEN",
        "startTimestamp" to LocalDateTime.now().toString(),
        "endTimestamp" to LocalDateTime.now().plusHours(1).toString(),
        "visitNotes" to listOf(mapOf("type" to VisitNoteType.VISITOR_CONCERN, "text" to "Visitor concern")),
        "visitContact" to mapOf("name" to "John Smith", "telephone" to "01234567890", "email" to "john.smith@example.com"),
        "visitors" to listOf(mapOf("nomisPersonId" to 1234, "visitContact" to true)),
        "visitorSupport" to mapOf("description" to "Visual impairment"),
      ),
    )

    private val invalidVisitFromExternalSystemEvent = VisitFromExternalSystemEvent(
      messageId = UUID.randomUUID().toString(),
      eventType = "VisitUpdated",
      messageAttributes = mapOf(
        "invalidField" to "OPEN",
      ),
    )

    @ParameterizedTest
    @ValueSource(strings = ["actionedBy", "username"])
    fun `will process a visit update event`(actorField: String) {
      whenever(visitSchedulerClient.updateVisitFromExternalSystem(any<UpdateVisitFromExternalSystemDto>())).thenReturn(visitDto)

      val event = visitFromExternalSystemEvent.copy(
        messageAttributes = (visitFromExternalSystemEvent.messageAttributes - "actionedBy") + (actorField to "A1243B"),
      )
      val message = TestObjectMapper.mapper.writeValueAsString(event)

      assertDoesNotThrow {
        visitFromExternalSystemEventListenerService.onEventReceived(message).get()
      }
      verify(visitSchedulerClient, times(1)).updateVisitFromExternalSystem(
        check {
          assertThat(it.clientName).isEqualTo("client-name")
          assertThat(it.actionedBy).isEqualTo("A1243B")
          assertThat(it.applicationMethodType).isEqualTo(ApplicationMethodType.BY_PRISONER)
          assertThat(it.userType).isEqualTo(UserType.PRISONER)
        },
      )
    }

    @Test
    fun `will not forward update events without a nonblank client name`() {
      val clientAttributes = listOf(emptyMap<String, String?>()) + listOf(null, "", " \t").map { mapOf("clientName" to it) }
      clientAttributes.forEach { client ->
        val event = visitFromExternalSystemEvent.copy(messageAttributes = (visitFromExternalSystemEvent.messageAttributes - "clientName") + client)
        assertThrows<Exception> {
          visitFromExternalSystemEventListenerService.onEventReceived(TestObjectMapper.mapper.writeValueAsString(event)).get()
        }
        verifyNoInteractions(visitSchedulerClient)
      }
    }

    @Test
    fun `will throw an exception if visit scheduler client returns an error on update event received`() {
      val exceptionMessage = "Could not update visit from external system"
      whenever(visitSchedulerClient.updateVisitFromExternalSystem(any<UpdateVisitFromExternalSystemDto>())).thenThrow(MockitoException(exceptionMessage))

      val message = TestObjectMapper.mapper.writeValueAsString(visitFromExternalSystemEvent)

      val exception = assertThrows<Exception> {
        visitFromExternalSystemEventListenerService.onEventReceived(message).get()
      }
      assertThat(exception.message).contains(exceptionMessage)
      verify(visitSchedulerClient, times(1)).updateVisitFromExternalSystem(any<UpdateVisitFromExternalSystemDto>())
    }

    @ParameterizedTest
    @ValueSource(strings = ["STAFF", "PUBLIC"])
    fun `will not forward update events without an identified staff or public actor`(userType: String) {
      val attributes = (visitFromExternalSystemEvent.messageAttributes + ("userType" to userType)) - "actionedBy"
      val actorAttributes = listOf(emptyMap<String, String?>()) + listOf("actionedBy", "username").flatMap { field ->
        listOf(null, "", " \t").map { value -> mapOf(field to value) }
      }

      actorAttributes.forEach { actor ->
        val event = visitFromExternalSystemEvent.copy(messageAttributes = attributes + actor)
        val exception = assertThrows<Exception> {
          visitFromExternalSystemEventListenerService.onEventReceived(TestObjectMapper.mapper.writeValueAsString(event)).get()
        }
        assertThat(exception).hasRootCauseInstanceOf(IllegalArgumentException::class.java)
          .hasRootCauseMessage("actionedBy must be provided for STAFF or PUBLIC users")
        verifyNoInteractions(visitSchedulerClient)
      }
    }

    @Test
    fun `will throw an exception if message attributes are invalid`() {
      val message = TestObjectMapper.mapper.writeValueAsString(invalidVisitFromExternalSystemEvent)

      assertThrows<Exception> {
        visitFromExternalSystemEventListenerService.onEventReceived(message).get()
      }
      verify(visitSchedulerClient, times(0)).updateVisitFromExternalSystem(any<UpdateVisitFromExternalSystemDto>())
    }
  }

  @Nested
  @DisplayName("Cancel visit from external system")
  inner class CancelVisit {
    private val visitFromExternalSystemEvent = VisitFromExternalSystemEvent(
      messageId = UUID.randomUUID().toString(),
      eventType = "VisitCancelled",
      messageAttributes = mapOf(
        "visitReference" to "v9-d7-ed-7u",
        "clientName" to "client-name",
        "cancelOutcome" to mapOf("outcomeStatus" to "CANCELLATION", "text" to "Whatever"),
        "userType" to "PRISONER",
        "actionedBy" to "AF34567G",
        "applicationMethodType" to "PHONE",
      ),
    )

    private val invalidVisitFromExternalSystemEvent = VisitFromExternalSystemEvent(
      messageId = UUID.randomUUID().toString(),
      eventType = "VisitCancelled",
      messageAttributes = mapOf(
        "invalidField" to "OPEN",
      ),
    )

    @ParameterizedTest
    @ValueSource(strings = ["PRISONER", "STAFF", "PUBLIC", "SYSTEM"])
    fun `will process a visit cancel event using only the external cancellation route`(userType: String) {
      whenever(visitSchedulerClient.cancelVisitFromExternalSystem(any<CancelVisitFromExternalSystemDto>())).thenReturn(visitDto)

      val event = visitFromExternalSystemEvent.copy(messageAttributes = visitFromExternalSystemEvent.messageAttributes + ("userType" to userType))
      val message = TestObjectMapper.mapper.writeValueAsString(event)

      assertDoesNotThrow {
        visitFromExternalSystemEventListenerService.onEventReceived(message).get()
      }
      verify(visitSchedulerClient, times(1)).cancelVisitFromExternalSystem(
        check {
          assertThat(it.visitReference).isEqualTo("v9-d7-ed-7u")
          assertThat(it.clientName).isEqualTo("client-name")
          assertThat(it.actionedBy).isEqualTo("AF34567G")
          assertThat(it.userType).isEqualTo(UserType.valueOf(userType))
          assertThat(it.cancelOutcome.text).isEqualTo("Whatever")
          assertThat(it.applicationMethodType).isEqualTo(ApplicationMethodType.PHONE)
        },
      )
      verifyNoMoreInteractions(visitSchedulerClient)
    }

    @ParameterizedTest
    @ValueSource(strings = ["STAFF", "PUBLIC"])
    fun `will not forward cancel events without an identified staff or public actor`(userType: String) {
      val attributes = (visitFromExternalSystemEvent.messageAttributes + ("userType" to userType)) - "actionedBy"
      val actorAttributes = listOf(emptyMap<String, String?>()) + listOf("actionedBy", "username").flatMap { field ->
        listOf(null, "", " \t").map { value -> mapOf(field to value) }
      }

      actorAttributes.forEach { actor ->
        val event = visitFromExternalSystemEvent.copy(messageAttributes = attributes + actor, who = "test-sender")
        val exception = assertThrows<Exception> {
          visitFromExternalSystemEventListenerService.onEventReceived(TestObjectMapper.mapper.writeValueAsString(event)).get()
        }
        assertThat(exception).hasRootCauseMessage("actionedBy must be provided for STAFF or PUBLIC users")
        verifyNoInteractions(visitSchedulerClient)
      }
    }

    @Test
    fun `will not forward cancel events with a missing null or invalid application method`() {
      val methodAttributes = listOf(emptyMap<String, String?>()) + listOf(null, "UNKNOWN").map { mapOf("applicationMethodType" to it) }
      methodAttributes.forEach { method ->
        val event = visitFromExternalSystemEvent.copy(messageAttributes = (visitFromExternalSystemEvent.messageAttributes - "applicationMethodType") + method)
        assertThrows<Exception> {
          visitFromExternalSystemEventListenerService.onEventReceived(TestObjectMapper.mapper.writeValueAsString(event)).get()
        }
        verifyNoInteractions(visitSchedulerClient)
      }
    }

    @Test
    fun `will not forward cancel events without a nonblank client name`() {
      val clientAttributes = listOf(emptyMap<String, String?>()) + listOf(null, "", " \t").map { mapOf("clientName" to it) }
      clientAttributes.forEach { client ->
        val event = visitFromExternalSystemEvent.copy(messageAttributes = (visitFromExternalSystemEvent.messageAttributes - "clientName") + client)
        assertThrows<Exception> {
          visitFromExternalSystemEventListenerService.onEventReceived(TestObjectMapper.mapper.writeValueAsString(event)).get()
        }
        verifyNoInteractions(visitSchedulerClient)
      }
    }

    @Test
    fun `will throw an exception if visit scheduler client returns an error on cancel event received`() {
      val exceptionMessage = "Failed to cancel visit from external system"
      whenever(visitSchedulerClient.cancelVisitFromExternalSystem(any<CancelVisitFromExternalSystemDto>())).thenThrow(MockitoException(exceptionMessage))

      val message = TestObjectMapper.mapper.writeValueAsString(visitFromExternalSystemEvent)

      val exception = assertThrows<Exception> {
        visitFromExternalSystemEventListenerService.onEventReceived(message).get()
      }
      assertThat(exception.message).contains(exceptionMessage)
      verify(visitSchedulerClient, times(1)).cancelVisitFromExternalSystem(any<CancelVisitFromExternalSystemDto>())
      verifyNoMoreInteractions(visitSchedulerClient)
    }

    @Test
    fun `will throw an exception if message attributes are invalid`() {
      val message = TestObjectMapper.mapper.writeValueAsString(invalidVisitFromExternalSystemEvent)

      assertThrows<Exception> {
        visitFromExternalSystemEventListenerService.onEventReceived(message).get()
      }
      verifyNoInteractions(visitSchedulerClient)
    }
  }

  @Test
  fun `will throw an an exception when invalid visit write event passed in`() {
    val messageId = UUID.randomUUID().toString()
    val message = """
    {
      "messageId" : "$messageId",
      "eventType" : "InvalidEventType",
      "description" : null,
      "messageAttributes" : {
        "prisonerId" : "A1234AB",
        "prisonId" : "MDI",
        "clientVisitReference" : "123456",
        "visitRoom" : "A1",
        "visitType" : "SOCIAL",
        "visitStatus" : "BOOKED",
        "visitRestriction" : "OPEN",
        "startTimestamp" : "2020-12-04T10:42:43",
        "endTimestamp" : "2020-12-04T10:42:43",
        "createDateTime" : "2020-12-04T10:42:43",
        "visitors" : [ {
          "nomisPersonId" : 3,
          "visitContact" : true
        } ],
        "actionedBy" : "automated-test-client"
      },
      "who" : "automated-test-client"
    }
    """

    val exception = assertThrows<Exception> {
      visitFromExternalSystemEventListenerService.onEventReceived(message).get()
    }
    assertThat(exception.message).contains("Cannot process event of type InvalidEventType")
  }
}
