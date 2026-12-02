package uk.gov.justice.digital.hmpps.hmppsmanageprisonvisitsorchestration.integration.visit

import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test
import org.mockito.kotlin.any
import org.mockito.kotlin.times
import org.mockito.kotlin.verify
import org.springframework.http.HttpHeaders
import org.springframework.http.HttpStatus
import org.springframework.test.web.reactive.server.WebTestClient
import uk.gov.justice.digital.hmpps.hmppsmanageprisonvisitsorchestration.controller.GET_VISIT_FULL_DETAILS_BY_VISIT_REFERENCE
import uk.gov.justice.digital.hmpps.hmppsmanageprisonvisitsorchestration.dto.alerts.api.AlertDto
import uk.gov.justice.digital.hmpps.hmppsmanageprisonvisitsorchestration.dto.alerts.api.AlertResponseDto
import uk.gov.justice.digital.hmpps.hmppsmanageprisonvisitsorchestration.dto.contact.registry.AddressDto
import uk.gov.justice.digital.hmpps.hmppsmanageprisonvisitsorchestration.dto.contact.registry.ContactWithOptionalPrisonerRelationshipDto
import uk.gov.justice.digital.hmpps.hmppsmanageprisonvisitsorchestration.dto.manage.users.UserExtendedDetailsDto
import uk.gov.justice.digital.hmpps.hmppsmanageprisonvisitsorchestration.dto.orchestration.EventAuditOrchestrationDto
import uk.gov.justice.digital.hmpps.hmppsmanageprisonvisitsorchestration.dto.orchestration.PrisonerDetailsDto
import uk.gov.justice.digital.hmpps.hmppsmanageprisonvisitsorchestration.dto.orchestration.VisitBookingDetailsDto
import uk.gov.justice.digital.hmpps.hmppsmanageprisonvisitsorchestration.dto.orchestration.VisitContactDto
import uk.gov.justice.digital.hmpps.hmppsmanageprisonvisitsorchestration.dto.orchestration.VisitNotificationDto
import uk.gov.justice.digital.hmpps.hmppsmanageprisonvisitsorchestration.dto.orchestration.VisitorDetailsDto
import uk.gov.justice.digital.hmpps.hmppsmanageprisonvisitsorchestration.dto.orchestration.enums.SkipAlertsAndRestrictionReason
import uk.gov.justice.digital.hmpps.hmppsmanageprisonvisitsorchestration.dto.prison.api.OffenderRestrictionDto
import uk.gov.justice.digital.hmpps.hmppsmanageprisonvisitsorchestration.dto.prison.api.OffenderRestrictionsDto
import uk.gov.justice.digital.hmpps.hmppsmanageprisonvisitsorchestration.dto.prison.register.PrisonRegisterPrisonDto
import uk.gov.justice.digital.hmpps.hmppsmanageprisonvisitsorchestration.dto.prisoner.search.PrisonerDto
import uk.gov.justice.digital.hmpps.hmppsmanageprisonvisitsorchestration.dto.visit.scheduler.ActionedByDto
import uk.gov.justice.digital.hmpps.hmppsmanageprisonvisitsorchestration.dto.visit.scheduler.ContactDto
import uk.gov.justice.digital.hmpps.hmppsmanageprisonvisitsorchestration.dto.visit.scheduler.EventAuditAttributeDto
import uk.gov.justice.digital.hmpps.hmppsmanageprisonvisitsorchestration.dto.visit.scheduler.EventAuditDto
import uk.gov.justice.digital.hmpps.hmppsmanageprisonvisitsorchestration.dto.visit.scheduler.VisitAttendanceDetailsDto
import uk.gov.justice.digital.hmpps.hmppsmanageprisonvisitsorchestration.dto.visit.scheduler.VisitDto
import uk.gov.justice.digital.hmpps.hmppsmanageprisonvisitsorchestration.dto.visit.scheduler.VisitSearchDto
import uk.gov.justice.digital.hmpps.hmppsmanageprisonvisitsorchestration.dto.visit.scheduler.VisitSearchSubject.VISITORS
import uk.gov.justice.digital.hmpps.hmppsmanageprisonvisitsorchestration.dto.visit.scheduler.VisitSubStatus.NOT_CONDUCTED
import uk.gov.justice.digital.hmpps.hmppsmanageprisonvisitsorchestration.dto.visit.scheduler.enums.ApplicationMethodType.EMAIL
import uk.gov.justice.digital.hmpps.hmppsmanageprisonvisitsorchestration.dto.visit.scheduler.enums.ApplicationMethodType.NOT_APPLICABLE
import uk.gov.justice.digital.hmpps.hmppsmanageprisonvisitsorchestration.dto.visit.scheduler.enums.EventAuditAttributeTypes
import uk.gov.justice.digital.hmpps.hmppsmanageprisonvisitsorchestration.dto.visit.scheduler.enums.EventAuditType.BOOKED_VISIT
import uk.gov.justice.digital.hmpps.hmppsmanageprisonvisitsorchestration.dto.visit.scheduler.enums.EventAuditType.CANCELLED_VISIT
import uk.gov.justice.digital.hmpps.hmppsmanageprisonvisitsorchestration.dto.visit.scheduler.enums.EventAuditType.COMPLETED_VISIT
import uk.gov.justice.digital.hmpps.hmppsmanageprisonvisitsorchestration.dto.visit.scheduler.enums.EventAuditType.PRISONER_RESTRICTION_CHANGE_EVENT
import uk.gov.justice.digital.hmpps.hmppsmanageprisonvisitsorchestration.dto.visit.scheduler.enums.EventAuditType.UPDATED_VISIT
import uk.gov.justice.digital.hmpps.hmppsmanageprisonvisitsorchestration.dto.visit.scheduler.enums.NotificationEventAttributeType
import uk.gov.justice.digital.hmpps.hmppsmanageprisonvisitsorchestration.dto.visit.scheduler.enums.OutcomeStatus.VISITOR_DECLINED_ENTRY
import uk.gov.justice.digital.hmpps.hmppsmanageprisonvisitsorchestration.dto.visit.scheduler.enums.UserType.PUBLIC
import uk.gov.justice.digital.hmpps.hmppsmanageprisonvisitsorchestration.dto.visit.scheduler.enums.UserType.STAFF
import uk.gov.justice.digital.hmpps.hmppsmanageprisonvisitsorchestration.dto.visit.scheduler.enums.UserType.SYSTEM
import uk.gov.justice.digital.hmpps.hmppsmanageprisonvisitsorchestration.dto.visit.scheduler.enums.VisitStatus.COMPLETED
import uk.gov.justice.digital.hmpps.hmppsmanageprisonvisitsorchestration.dto.visit.scheduler.visitnotification.NotificationEventType
import uk.gov.justice.digital.hmpps.hmppsmanageprisonvisitsorchestration.dto.visit.scheduler.visitnotification.VisitNotificationEventAttributeDto
import uk.gov.justice.digital.hmpps.hmppsmanageprisonvisitsorchestration.dto.visit.scheduler.visitnotification.VisitNotificationEventDto
import uk.gov.justice.digital.hmpps.hmppsmanageprisonvisitsorchestration.integration.IntegrationTestBase
import uk.gov.justice.digital.hmpps.hmppsmanageprisonvisitsorchestration.integration.TestObjectMapper
import java.time.LocalDate
import java.time.LocalDateTime

@DisplayName("Test for $GET_VISIT_FULL_DETAILS_BY_VISIT_REFERENCE")
class GetVisitBookingDetailsTest : IntegrationTestBase() {
  private val prisonCode = "MDI"
  private val prisonerId = "prisoner-id"

  private lateinit var prisonerDto: PrisonerDto

  private lateinit var offenderRestrictions: OffenderRestrictionsDto

  private lateinit var visitor1: ContactWithOptionalPrisonerRelationshipDto
  private lateinit var visitor2: ContactWithOptionalPrisonerRelationshipDto
  private lateinit var visitor3: ContactWithOptionalPrisonerRelationshipDto

  private lateinit var prison: PrisonRegisterPrisonDto
  private lateinit var alert1: AlertResponseDto
  private lateinit var alert2: AlertResponseDto
  private lateinit var alert3: AlertResponseDto
  private lateinit var restriction1: OffenderRestrictionDto

  private lateinit var actionedBy1: ActionedByDto
  private lateinit var actionedBy2: ActionedByDto
  private lateinit var actionedBy3: ActionedByDto
  private lateinit var actionedBy4: ActionedByDto
  private lateinit var actionedBy5: ActionedByDto

  private lateinit var eventAudit1: EventAuditDto
  private lateinit var eventAudit2: EventAuditDto
  private lateinit var eventAudit3: EventAuditDto
  private lateinit var eventAudit4: EventAuditDto
  private lateinit var eventAudit5: EventAuditDto

  private lateinit var notification1: VisitNotificationEventDto
  private lateinit var notification2: VisitNotificationEventDto

  private lateinit var eventAttribute1: VisitNotificationEventAttributeDto
  private lateinit var eventAttribute2: VisitNotificationEventAttributeDto
  private lateinit var eventAttribute3: VisitNotificationEventAttributeDto

  @BeforeEach
  internal fun setup() {
    prisonerDto = createPrisoner(
      prisonerId = prisonerId,
      firstName = "FirstName",
      lastName = "LastName",
      dateOfBirth = LocalDate.of(2000, 1, 31),
      prisonId = prisonCode,
      convictedStatus = "Convicted",
    )

    // visitor 1 has a primary address
    visitor1 = createContactWithOptionalPrisonerRelationshipDto(
      personId = 1,
      firstName = "First",
      lastName = "VisitorA",
      address = createAddressDto(street = "ABC Street", primary = true),
    )

    // visitor2 has only a secondary address
    visitor2 = createContactWithOptionalPrisonerRelationshipDto(
      personId = 2,
      firstName = "Second",
      lastName = "VisitorB",
      address = createAddressDto(street = "ABC Street", primary = false),
    )

    // visitor 3 has no address
    visitor3 = createContactWithOptionalPrisonerRelationshipDto(
      personId = 3,
      firstName = "Third",
      lastName = "VisitorC",
      address = null,
    )

    prison = PrisonRegisterPrisonDto(prisonCode, "Prison-MDI")

    alert1 = createAlertResponseDto(alertTypeCode = "T", code = "C1", createdAt = LocalDateTime.now(), lastModifiedAt = LocalDateTime.now())
    alert2 = createAlertResponseDto(alertTypeCode = "T1", code = "C2", createdAt = LocalDateTime.now().minusHours(1), lastModifiedAt = LocalDateTime.now().minusHours(1))
    // this alert code is not relevant for visits
    alert3 = createAlertResponseDto(alertTypeCode = "T1", code = "TEST")

    restriction1 = OffenderRestrictionDto(restrictionId = 1, restrictionType = "CLOSED", restrictionTypeDescription = "", startDate = LocalDate.now(), expiryDate = LocalDate.now(), active = true)
    offenderRestrictions = OffenderRestrictionsDto(bookingId = 1, listOf(restriction1))

    actionedBy1 = ActionedByDto(bookerReference = null, userName = "abcd", userType = PUBLIC)
    actionedBy2 = ActionedByDto(bookerReference = null, userName = null, userType = SYSTEM)
    actionedBy3 = ActionedByDto(bookerReference = null, userName = "test-user", userType = STAFF)
    actionedBy4 = ActionedByDto(bookerReference = null, userName = "test-user1", userType = STAFF)
    actionedBy5 = ActionedByDto(bookerReference = null, userName = "test-user2", userType = STAFF)
    val eventAuditAttribute1 = EventAuditAttributeDto(
      attributeName = EventAuditAttributeTypes.AUTO_REJECTION_REASON,
      attributeValue = "test",
    )

    val eventAuditAttribute2 = EventAuditAttributeDto(
      attributeName = EventAuditAttributeTypes.VISIT_UPDATE_SLOT_CHANGED_NEW_START_TIME,
      attributeValue = "test-2",
    )

    eventAudit1 = EventAuditDto(type = BOOKED_VISIT, actionedBy = actionedBy1, applicationMethodType = EMAIL, auditAttributes = listOf(eventAuditAttribute1))
    eventAudit2 = EventAuditDto(type = PRISONER_RESTRICTION_CHANGE_EVENT, actionedBy = actionedBy2, applicationMethodType = NOT_APPLICABLE, auditAttributes = emptyList())
    eventAudit3 = EventAuditDto(type = UPDATED_VISIT, actionedBy = actionedBy3, applicationMethodType = EMAIL, auditAttributes = emptyList())
    eventAudit4 = EventAuditDto(type = UPDATED_VISIT, actionedBy = actionedBy4, applicationMethodType = EMAIL, auditAttributes = emptyList())
    eventAudit5 = EventAuditDto(type = CANCELLED_VISIT, actionedBy = actionedBy5, applicationMethodType = EMAIL, auditAttributes = listOf(eventAuditAttribute1, eventAuditAttribute2))

    notification1 = createNotificationEvent(NotificationEventType.NON_ASSOCIATION_EVENT)

    eventAttribute1 = VisitNotificationEventAttributeDto(NotificationEventAttributeType.VISITOR_ID, "10001")
    eventAttribute2 = VisitNotificationEventAttributeDto(NotificationEventAttributeType.VISITOR_RESTRICTION, "BAN")
    eventAttribute3 = VisitNotificationEventAttributeDto(NotificationEventAttributeType.VISITOR_RESTRICTION_ID, "123")
    notification2 = createNotificationEvent(NotificationEventType.VISITOR_RESTRICTION_UPSERTED_EVENT, additionalData = listOf(eventAttribute1, eventAttribute2, eventAttribute3))
  }

  @Test
  fun `Completed visit passes scheduler attendance through to the booking details`() {
    val visit = createVisitDto(
      prisonCode = prisonCode,
      prisonerId = prisonerId,
      visitStatus = COMPLETED,
      visitSubStatus = NOT_CONDUCTED,
      startTimestamp = LocalDate.now().minusDays(1).atTime(13, 0),
      outcomeStatus = VISITOR_DECLINED_ENTRY,
      visitors = listOf(createVisitorDto(visitor1, true).copy(attended = false), createVisitorDto(visitor2, false)),
      attendanceDetails = VisitAttendanceDetailsDto(
        search = VisitSearchDto(VISITORS),
        voRefund = false,
      ),
    )
    visitSchedulerMockServer.stubGetVisit(visit.reference, visit)
    prisonOffenderSearchMockServer.stubGetPrisonerById(prisonerId, prisonerDto)
    prisonRegisterMockServer.stubGetPrison(prisonCode, prison)
    prisonerContactRegistryMockServer.stubSearchContacts(
      contactIds = listOf(visitor1.contactId, visitor2.contactId),
      prisonerId = prisonerId,
      contactsList = listOf(visitor2, visitor1),
      withRestrictions = false,
    )
    val completionAudit = eventAudit3.copy(type = COMPLETED_VISIT, applicationMethodType = NOT_APPLICABLE)
    visitSchedulerMockServer.stubGetVisitHistory(visit.reference, listOf(completionAudit))
    visitSchedulerMockServer.stubGetVisitNotificationEvents(visit.reference, emptyList())
    manageUsersApiMockServer.stubGetMultipleUserDetails(
      listOf("test-user"),
      userDetails = mapOf("test-user" to UserExtendedDetailsDto("test-user", "Test", "User")),
    )

    callGetVisitFullDetailsByReference(webTestClient, visit.reference, roleVSIPOrchestrationServiceHttpHeaders)
      .expectStatus().isOk
      .expectBody()
      .jsonPath("$.visitStatus").isEqualTo("COMPLETED")
      .jsonPath("$.visitSubStatus").isEqualTo("NOT_CONDUCTED")
      .jsonPath("$.outcomeStatus").isEqualTo("VISITOR_DECLINED_ENTRY")
      .jsonPath("$.attendanceDetails.search.subject").isEqualTo("VISITORS")
      .jsonPath("$.attendanceDetails.search.type").doesNotHaveJsonPath()
      .jsonPath("$.attendanceDetails.actualStartTime").doesNotHaveJsonPath()
      .jsonPath("$.attendanceDetails.actualEndTime").doesNotHaveJsonPath()
      .jsonPath("$.attendanceDetails.voRefund").isEqualTo(false)
      .jsonPath("$.visitors[0].personId").isEqualTo(visitor1.contactId)
      .jsonPath("$.visitors[0].attended").isEqualTo(false)
      .jsonPath("$.visitors[1].attended").doesNotHaveJsonPath()
      .jsonPath("$.events[0].type").isEqualTo("COMPLETED_VISIT")
      .jsonPath("$.events[0].userType").isEqualTo("STAFF")
      .jsonPath("$.events[0].actionedByFullName").isEqualTo("Test User")
  }

  @Test
  fun `when visit exists search by reference returns the full booking details for that visit`() {
    // Given
    val userIds = listOf("test-user", "test-user1", "test-user2")
    val userNamesMap = mapOf(
      "test-user" to UserExtendedDetailsDto("test-user", "Test", "User"),
    )

    val reference = "aa-bb-cc-dd"
    val visitors = listOf(createVisitorDto(visitor1, false), createVisitorDto(visitor2, false), createVisitorDto(visitor3, true))
    val visit = createVisitDto(reference = reference, prisonCode = prisonCode, prisonerId = prisonerId, visitors = visitors)
    val contactsList = listOf(visitor1, visitor2, visitor3)
    val eventList = listOf(eventAudit1, eventAudit2, eventAudit3, eventAudit4, eventAudit5)
    val expectedEventActionedByFullNames = listOf("abcd", null, "Test User", "test-user1", "test-user2")
    val notifications = listOf(notification1, notification2)

    visitSchedulerMockServer.stubGetVisit(reference, visit)
    prisonOffenderSearchMockServer.stubGetPrisonerById(prisonerId, prisonerDto)
    prisonRegisterMockServer.stubGetPrison(prisonCode, prison)
    // alert 3's alert code is not relevant for visits so should be ignored
    alertApiMockServer.stubGetPrisonerAlertsMono(prisonerId, listOf(alert1, alert2, alert3))
    prisonApiMockServer.stubGetPrisonerRestrictions(prisonerId, offenderRestrictions)
    prisonerContactRegistryMockServer.stubSearchContacts(
      contactIds = contactsList.map { it.contactId },
      prisonerId = prisonerId,
      contactsList = contactsList,
    )
    visitSchedulerMockServer.stubGetVisitHistory(visit.reference, eventList)
    visitSchedulerMockServer.stubGetVisitNotificationEvents(visit.reference, notifications)
    manageUsersApiMockServer.stubGetMultipleUserDetails(userIds, userDetails = userNamesMap)

    // When
    val responseSpec = callGetVisitFullDetailsByReference(webTestClient, reference, roleVSIPOrchestrationServiceHttpHeaders)

    // Then
    responseSpec.expectStatus().isOk
    val visitBookingResponse = getResult(responseSpec.expectBody())
    val expectedVisitContact = VisitContactDto(
      contactDto = visit.visitContact!!,
      visitContactId = visitor3.contactId,
    )
    assertVisitBookingDetails(
      visitBookingDetailsDto = visitBookingResponse,
      visitDto = visit,
      prisonDto = prison,
      prisonerDto = prisonerDto,
      relevantPrisonerAlerts = listOf(alert1, alert2),
      prisonerRestrictions = offenderRestrictions,
      visitors = contactsList,
      expectedVisitContact = expectedVisitContact,
      events = eventList,
      expectedEventActionedByFullNames = expectedEventActionedByFullNames,
      notifications = notifications,
      skipAlertsAndRestrictionReason = null,
    )
    verify(manageUsersApiClientSpy, times(1)).getUsersByUsernames(any())
    verify(manageUsersApiClientSpy, times(1)).getUsersByUsernames(userIds.toSet())
  }

  @Test
  fun `when a visit's contact details are null then visitContactDetails are also returned as null for that visit`() {
    // Given
    val userIds = listOf("test-user")
    val userNamesMap = mapOf(
      "test-user" to UserExtendedDetailsDto("test-user", "Test", "User A"),
    )

    val reference = "aa-bb-cc-dd"
    val prisonerId = "prisoner-id"
    val visitors = listOf(createVisitorDto(visitor1, false), createVisitorDto(visitor2, false), createVisitorDto(visitor3, true))

    // contact for the visit is null
    val visit = createVisitDto(reference = reference, prisonCode = prisonCode, prisonerId = prisonerId, visitors = visitors, contact = null)
    val contactsList = listOf(visitor1, visitor2, visitor3)
    val eventList = mutableListOf(eventAudit1, eventAudit2, eventAudit3)
    val expectedEventActionedByFullNames = listOf("abcd", null, "Test User A")

    val notifications = emptyList<VisitNotificationEventDto>()

    visitSchedulerMockServer.stubGetVisit(reference, visit)
    prisonOffenderSearchMockServer.stubGetPrisonerById(prisonerId, prisonerDto)
    prisonRegisterMockServer.stubGetPrison(prisonCode, prison)
    // alert 3's alert code is not relevant for visits so should be ignored
    alertApiMockServer.stubGetPrisonerAlertsMono(prisonerId, listOf(alert1, alert2, alert3))
    prisonApiMockServer.stubGetPrisonerRestrictions(prisonerId, offenderRestrictions)
    prisonerContactRegistryMockServer.stubSearchContacts(
      contactIds = contactsList.map { it.contactId },
      prisonerId = prisonerId,
      contactsList = contactsList,
    )
    visitSchedulerMockServer.stubGetVisitHistory(visit.reference, eventList)
    visitSchedulerMockServer.stubGetVisitNotificationEvents(visit.reference, notifications)
    manageUsersApiMockServer.stubGetMultipleUserDetails(userIds, userDetails = userNamesMap)

    // When
    val responseSpec = callGetVisitFullDetailsByReference(webTestClient, reference, roleVSIPOrchestrationServiceHttpHeaders)

    // Then
    responseSpec.expectStatus().isOk
    val visitBookingResponse = getResult(responseSpec.expectBody())
    assertVisitBookingDetails(
      visitBookingDetailsDto = visitBookingResponse,
      visitDto = visit,
      prisonDto = prison,
      prisonerDto = prisonerDto,
      relevantPrisonerAlerts = listOf(alert1, alert2),
      prisonerRestrictions = offenderRestrictions,
      visitors = contactsList,
      expectedVisitContact = null,
      events = eventList,
      expectedEventActionedByFullNames = expectedEventActionedByFullNames,
      notifications = notifications,
      skipAlertsAndRestrictionReason = null,
    )
    verify(manageUsersApiClientSpy, times(1)).getUsersByUsernames(any())
    verify(manageUsersApiClientSpy, times(1)).getUsersByUsernames(userIds.toSet())
  }

  @Test
  fun `when a visit's visitor has no primary address then the address is still populated on the visit booking details`() {
    // Given
    val userIds = listOf("test-user")
    val userNamesMap = mapOf(
      "test-user" to UserExtendedDetailsDto("test-user", "Test", "User A"),
    )

    val reference = "aa-bb-cc-dd"
    val prisonerId = "prisoner-id"

    // address3 is the first address on the list
    val visitorWithNoPrimaryAddress = createContactWithOptionalPrisonerRelationshipDto(
      personId = 21,
      firstName = "Visitor",
      lastName = "TwentyOne",
      address = createAddressDto(street = "ABC Street", primary = false),
    )

    val visitors = listOf(createVisitorDto(visitorWithNoPrimaryAddress, true))

    // main contact details
    val contact = ContactDto("Johnny Doe", "01234567890", "email@example.com")
    val visit = createVisitDto(reference = reference, prisonCode = prisonCode, prisonerId = prisonerId, visitors = visitors, contact = contact)
    val contactsList = listOf(visitorWithNoPrimaryAddress)
    val eventList = mutableListOf(eventAudit1, eventAudit2, eventAudit3)
    val expectedEventActionedByFullNames = listOf("abcd", null, "Test User A")

    val notifications = emptyList<VisitNotificationEventDto>()

    visitSchedulerMockServer.stubGetVisit(reference, visit)
    prisonOffenderSearchMockServer.stubGetPrisonerById(prisonerId, prisonerDto)
    prisonRegisterMockServer.stubGetPrison(prisonCode, prison)
    // alert 3's alert code is not relevant for visits so should be ignored
    alertApiMockServer.stubGetPrisonerAlertsMono(prisonerId, listOf(alert1, alert2, alert3))
    prisonApiMockServer.stubGetPrisonerRestrictions(prisonerId, offenderRestrictions)
    prisonerContactRegistryMockServer.stubSearchContacts(
      contactIds = contactsList.map { it.contactId },
      prisonerId = prisonerId,
      contactsList = contactsList,
    )
    visitSchedulerMockServer.stubGetVisitHistory(visit.reference, eventList)
    visitSchedulerMockServer.stubGetVisitNotificationEvents(visit.reference, notifications)
    manageUsersApiMockServer.stubGetMultipleUserDetails(userIds, userDetails = userNamesMap)

    // When
    val responseSpec = callGetVisitFullDetailsByReference(webTestClient, reference, roleVSIPOrchestrationServiceHttpHeaders)

    // Then
    responseSpec.expectStatus().isOk
    val visitBookingResponse = getResult(responseSpec.expectBody())
    val expectedVisitContact = VisitContactDto(
      contactDto = visit.visitContact!!,
      visitContactId = visitorWithNoPrimaryAddress.contactId,
    )
    assertVisitBookingDetails(
      visitBookingDetailsDto = visitBookingResponse,
      visitDto = visit,
      prisonDto = prison,
      prisonerDto = prisonerDto,
      relevantPrisonerAlerts = listOf(alert1, alert2),
      prisonerRestrictions = offenderRestrictions,
      visitors = contactsList,
      expectedVisitContact = expectedVisitContact,
      events = eventList,
      expectedEventActionedByFullNames = expectedEventActionedByFullNames,
      notifications = notifications,
      skipAlertsAndRestrictionReason = null,
    )
    assertThat(visitBookingResponse.visitors[0].primaryAddress).isEqualTo(createAddressDto(street = "ABC Street", primary = false))
    verify(manageUsersApiClientSpy, times(1)).getUsersByUsernames(any())
    verify(manageUsersApiClientSpy, times(1)).getUsersByUsernames(userIds.toSet())
  }

  @Test
  fun `when a visit's visitor has no address then address is populated as null on the visit booking details`() {
    // Given
    val userIds = listOf("test-user")
    val userNamesMap = mapOf(
      "test-user" to UserExtendedDetailsDto("test-user", "Test", "User A"),
    )

    val reference = "aa-bb-cc-dd"
    val prisonerId = "prisoner-id"

    // address3 is the first address on the list
    val visitorWithNoAddress = createContactWithOptionalPrisonerRelationshipDto(
      personId = 21,
      firstName = "Visitor",
      lastName = "TwentyOne",
      address = null,
    )
    val visitors = listOf(createVisitorDto(visitorWithNoAddress, true))

    // main contact details
    val contact = ContactDto("Johnny Doe", "01234567890", "email@example.com")
    val visit = createVisitDto(reference = reference, prisonCode = prisonCode, prisonerId = prisonerId, visitors = visitors, contact = contact)
    // contacts returned does not have visitor 3
    val contactsList = listOf(visitorWithNoAddress)
    val eventList = mutableListOf(eventAudit1, eventAudit2, eventAudit3)
    val expectedEventActionedByFullNames = listOf("abcd", null, "Test User A")

    val notifications = emptyList<VisitNotificationEventDto>()

    visitSchedulerMockServer.stubGetVisit(reference, visit)
    prisonOffenderSearchMockServer.stubGetPrisonerById(prisonerId, prisonerDto)
    prisonRegisterMockServer.stubGetPrison(prisonCode, prison)
    // alert 3's alert code is not relevant for visits so should be ignored
    alertApiMockServer.stubGetPrisonerAlertsMono(prisonerId, listOf(alert1, alert2, alert3))
    prisonApiMockServer.stubGetPrisonerRestrictions(prisonerId, offenderRestrictions)
    prisonerContactRegistryMockServer.stubSearchContacts(
      contactIds = contactsList.map { it.contactId },
      prisonerId = prisonerId,
      contactsList = contactsList,
    )
    visitSchedulerMockServer.stubGetVisitHistory(visit.reference, eventList)
    visitSchedulerMockServer.stubGetVisitNotificationEvents(visit.reference, notifications)
    manageUsersApiMockServer.stubGetMultipleUserDetails(userIds, userDetails = userNamesMap)

    // When
    val responseSpec = callGetVisitFullDetailsByReference(webTestClient, reference, roleVSIPOrchestrationServiceHttpHeaders)

    // Then
    responseSpec.expectStatus().isOk
    val visitBookingResponse = getResult(responseSpec.expectBody())
    val expectedVisitContact = VisitContactDto(
      contactDto = visit.visitContact!!,
      visitContactId = visitorWithNoAddress.contactId,
    )
    assertVisitBookingDetails(
      visitBookingDetailsDto = visitBookingResponse,
      visitDto = visit,
      prisonDto = prison,
      prisonerDto = prisonerDto,
      relevantPrisonerAlerts = listOf(alert1, alert2),
      prisonerRestrictions = offenderRestrictions,
      visitors = contactsList,
      expectedVisitContact = expectedVisitContact,
      events = eventList,
      expectedEventActionedByFullNames = expectedEventActionedByFullNames,
      notifications = notifications,
      skipAlertsAndRestrictionReason = null,
    )
    assertThat(visitBookingResponse.visitors[0].primaryAddress).isNull()
    verify(manageUsersApiClientSpy, times(1)).getUsersByUsernames(any())
    verify(manageUsersApiClientSpy, times(1)).getUsersByUsernames(userIds.toSet())
  }

  @Test
  fun `when prisoner search returns a 404 then an exception is thrown and a 404 is returned as response `() {
    // Given
    val reference = "aa-bb-cc-dd"
    val prisonerId = "prisoner-id"
    val visitors = listOf(createVisitorDto(visitor1, false), createVisitorDto(visitor2, false), createVisitorDto(visitor3, true))
    val visit = createVisitDto(reference = reference, prisonCode = prisonCode, prisonerId = prisonerId, visitors = visitors)
    val contactsList = listOf(visitor1, visitor2, visitor3)
    val eventList = mutableListOf(eventAudit3)

    val notifications = emptyList<VisitNotificationEventDto>()

    visitSchedulerMockServer.stubGetVisit(reference, visit)
    // prisoner search returns a 404
    prisonOffenderSearchMockServer.stubGetPrisonerById(prisonerId, null, HttpStatus.NOT_FOUND)
    prisonRegisterMockServer.stubGetPrison(prisonCode, prison)
    alertApiMockServer.stubGetPrisonerAlertsMono(prisonerId, listOf(alert1, alert2, alert3))
    prisonApiMockServer.stubGetPrisonerRestrictions(prisonerId, offenderRestrictions)
    prisonerContactRegistryMockServer.stubSearchContacts(
      contactIds = contactsList.map { it.contactId },
      prisonerId = prisonerId,
      contactsList = contactsList,
    )
    visitSchedulerMockServer.stubGetVisitHistory(visit.reference, eventList)
    visitSchedulerMockServer.stubGetVisitNotificationEvents(visit.reference, notifications)

    // When
    val responseSpec = callGetVisitFullDetailsByReference(webTestClient, reference, roleVSIPOrchestrationServiceHttpHeaders)

    // Then
    responseSpec.expectStatus().isNotFound
    verify(manageUsersApiClientSpy, times(0)).getUsersByUsernames(any())
  }

  @Test
  fun `when prisoner search returns a 500 then an exception is thrown and a 500 is returned as response`() {
    // Given
    val reference = "aa-bb-cc-dd"
    val prisonerId = "prisoner-id"
    val visitors = listOf(createVisitorDto(visitor1, false), createVisitorDto(visitor2, false), createVisitorDto(visitor3, true))
    val visit = createVisitDto(reference = reference, prisonCode = prisonCode, prisonerId = prisonerId, visitors = visitors)
    val contactsList = listOf(visitor1, visitor2, visitor3)
    val eventList = mutableListOf(eventAudit1)
    val notifications = emptyList<VisitNotificationEventDto>()

    visitSchedulerMockServer.stubGetVisit(reference, visit)
    // prisoner search returns a 500
    prisonOffenderSearchMockServer.stubGetPrisonerById(prisonerId, null, HttpStatus.INTERNAL_SERVER_ERROR)
    prisonRegisterMockServer.stubGetPrison(prisonCode, prison)
    alertApiMockServer.stubGetPrisonerAlertsMono(prisonerId, listOf(alert1, alert2, alert3))
    prisonApiMockServer.stubGetPrisonerRestrictions(prisonerId, offenderRestrictions)
    prisonerContactRegistryMockServer.stubSearchContacts(
      contactIds = contactsList.map { it.contactId },
      prisonerId = prisonerId,
      contactsList = contactsList,
    )
    visitSchedulerMockServer.stubGetVisitHistory(visit.reference, eventList)
    visitSchedulerMockServer.stubGetVisitNotificationEvents(visit.reference, notifications)

    // When
    val responseSpec = callGetVisitFullDetailsByReference(webTestClient, reference, roleVSIPOrchestrationServiceHttpHeaders)

    // Then
    responseSpec.expectStatus().is5xxServerError
    verify(manageUsersApiClientSpy, times(0)).getUsersByUsernames(any())
  }

  @Test
  fun `when prison register search returns a 404 then no exception is thrown and prison code and name both come back with prison code`() {
    // Given
    val reference = "aa-bb-cc-dd"
    val prisonerId = "prisoner-id"
    val visitors = listOf(createVisitorDto(visitor1, false), createVisitorDto(visitor2, false), createVisitorDto(visitor3, true))
    val visit = createVisitDto(reference = reference, prisonCode = prisonCode, prisonerId = prisonerId, visitors = visitors)
    val contactsList = listOf(visitor1, visitor2, visitor3)
    val eventList = mutableListOf(eventAudit1)
    val expectedEventActionedByFullNames = listOf("abcd")

    val notifications = listOf(notification1, notification2)

    visitSchedulerMockServer.stubGetVisit(reference, visit)
    prisonOffenderSearchMockServer.stubGetPrisonerById(prisonerId, prisonerDto)
    prisonRegisterMockServer.stubGetPrison(prisonCode, null, HttpStatus.NOT_FOUND)
    alertApiMockServer.stubGetPrisonerAlertsMono(prisonerId, listOf(alert1, alert2, alert3))
    prisonApiMockServer.stubGetPrisonerRestrictions(prisonerId, offenderRestrictions)
    prisonerContactRegistryMockServer.stubSearchContacts(
      contactIds = contactsList.map { it.contactId },
      prisonerId = prisonerId,
      contactsList = contactsList,
    )
    visitSchedulerMockServer.stubGetVisitHistory(visit.reference, eventList)
    visitSchedulerMockServer.stubGetVisitNotificationEvents(visit.reference, notifications)

    // When
    val responseSpec = callGetVisitFullDetailsByReference(webTestClient, reference, roleVSIPOrchestrationServiceHttpHeaders)

    // Then
    responseSpec.expectStatus().isOk
    val visitBookingResponse = getResult(responseSpec.expectBody())

    // as prison register search returned a 404 we expect both prison code and name to have the same value of prison code
    val expectedPrison = PrisonRegisterPrisonDto(prisonCode, prisonCode)
    val expectedVisitContact = VisitContactDto(
      contactDto = visit.visitContact!!,
      visitContactId = visitor3.contactId,
    )

    assertVisitBookingDetails(
      visitBookingDetailsDto = visitBookingResponse,
      visitDto = visit,
      prisonDto = expectedPrison,
      prisonerDto = prisonerDto,
      relevantPrisonerAlerts = listOf(alert1, alert2),
      prisonerRestrictions = offenderRestrictions,
      visitors = contactsList,
      expectedVisitContact = expectedVisitContact,
      events = eventList,
      expectedEventActionedByFullNames = expectedEventActionedByFullNames,
      notifications = notifications,
      skipAlertsAndRestrictionReason = null,
    )
    verify(manageUsersApiClientSpy, times(0)).getUsersByUsernames(any())
  }

  @Test
  fun `when prison register search returns a 500 an exception is thrown and a 500 is returned as response`() {
    // Given
    val reference = "aa-bb-cc-dd"
    val visitors = listOf(createVisitorDto(visitor1, false), createVisitorDto(visitor2, false), createVisitorDto(visitor3, true))
    val visit = createVisitDto(reference = reference, prisonCode = prisonCode, prisonerId = prisonerId, visitors = visitors)
    val contactsList = listOf(visitor1, visitor2, visitor3)
    val eventList = mutableListOf(eventAudit1)
    val notifications = listOf(notification1, notification2)
    visitSchedulerMockServer.stubGetVisitNotificationEvents(visit.reference, notifications)

    visitSchedulerMockServer.stubGetVisit(reference, visit)
    prisonOffenderSearchMockServer.stubGetPrisonerById(prisonerId, prisonerDto)
    prisonRegisterMockServer.stubGetPrison(prisonCode, null, HttpStatus.INTERNAL_SERVER_ERROR)
    alertApiMockServer.stubGetPrisonerAlertsMono(prisonerId, listOf(alert1, alert2, alert3))
    prisonApiMockServer.stubGetPrisonerRestrictions(prisonerId, offenderRestrictions)
    prisonerContactRegistryMockServer.stubSearchContacts(
      contactIds = contactsList.map { it.contactId },
      prisonerId = prisonerId,
      contactsList = contactsList,
    )
    visitSchedulerMockServer.stubGetVisitHistory(visit.reference, eventList)

    // When
    val responseSpec = callGetVisitFullDetailsByReference(webTestClient, reference, roleVSIPOrchestrationServiceHttpHeaders)

    // Then
    responseSpec.expectStatus().is5xxServerError
    verify(manageUsersApiClientSpy, times(0)).getUsersByUsernames(any())
  }

  @Test
  fun `when alert API returns returns a 500 an exception is thrown and a 500 is returned as response`() {
    // Given
    val reference = "aa-bb-cc-dd"
    val visitors = listOf(createVisitorDto(visitor1, false), createVisitorDto(visitor2, false), createVisitorDto(visitor3, true))
    val visit = createVisitDto(reference = reference, prisonCode = prisonCode, prisonerId = prisonerId, visitors = visitors)
    val contactsList = listOf(visitor1, visitor2, visitor3)
    val eventList = mutableListOf(eventAudit1)
    val notifications = listOf(notification1, notification2)

    visitSchedulerMockServer.stubGetVisit(reference, visit)
    prisonOffenderSearchMockServer.stubGetPrisonerById(prisonerId, prisonerDto)
    prisonRegisterMockServer.stubGetPrison(prisonCode, prison)
    // alert API returns a 500
    alertApiMockServer.stubGetPrisonerAlertsMono(prisonerId, null, HttpStatus.INTERNAL_SERVER_ERROR)
    prisonApiMockServer.stubGetPrisonerRestrictions(prisonerId, offenderRestrictions)
    prisonerContactRegistryMockServer.stubSearchContacts(
      contactIds = contactsList.map { it.contactId },
      prisonerId = prisonerId,
      contactsList = contactsList,
    )
    visitSchedulerMockServer.stubGetVisitHistory(visit.reference, eventList)
    visitSchedulerMockServer.stubGetVisitNotificationEvents(visit.reference, notifications)

    // When
    val responseSpec = callGetVisitFullDetailsByReference(webTestClient, reference, roleVSIPOrchestrationServiceHttpHeaders)

    // Then
    responseSpec.expectStatus().is5xxServerError
    verify(manageUsersApiClientSpy, times(0)).getUsersByUsernames(any())
  }

  @Test
  fun `when prison API get restrictions call returns returns a 404 an exception is thrown and a 404 is returned as response`() {
    // Given
    val reference = "aa-bb-cc-dd"
    val visitors = listOf(createVisitorDto(visitor1, false), createVisitorDto(visitor2, false), createVisitorDto(visitor3, true))
    val visit = createVisitDto(reference = reference, prisonCode = prisonCode, prisonerId = prisonerId, visitors = visitors)
    val contactsList = listOf(visitor1, visitor2, visitor3)
    val eventList = mutableListOf(eventAudit1)
    val notifications = listOf(notification1, notification2)

    visitSchedulerMockServer.stubGetVisit(reference, visit)
    prisonOffenderSearchMockServer.stubGetPrisonerById(prisonerId, prisonerDto)
    prisonRegisterMockServer.stubGetPrison(prisonCode, prison)
    alertApiMockServer.stubGetPrisonerAlertsMono(prisonerId, listOf(alert1, alert2, alert3))
    // prison API returns a 404
    prisonApiMockServer.stubGetPrisonerRestrictions(prisonerId, null, HttpStatus.NOT_FOUND)
    prisonerContactRegistryMockServer.stubSearchContacts(
      contactIds = contactsList.map { it.contactId },
      prisonerId = prisonerId,
      contactsList = contactsList,
    )
    visitSchedulerMockServer.stubGetVisitHistory(visit.reference, eventList)
    visitSchedulerMockServer.stubGetVisitNotificationEvents(visit.reference, notifications)

    // When
    val responseSpec = callGetVisitFullDetailsByReference(webTestClient, reference, roleVSIPOrchestrationServiceHttpHeaders)

    // Then
    responseSpec.expectStatus().isNotFound
    verify(manageUsersApiClientSpy, times(0)).getUsersByUsernames(any())
  }

  @Test
  fun `when prisoner is RELEASED then alerts and restrictions calls are skipped and empty lists are returned`() {
    // Given
    val userIds = listOf("test-user", "test-user1", "test-user2")
    val userNamesMap = mapOf(
      "test-user" to UserExtendedDetailsDto("test-user", "Test", "User"),
    )

    val releasedPrisoner = createPrisoner(
      prisonerId = prisonerId,
      firstName = "FirstName",
      lastName = "LastName",
      dateOfBirth = LocalDate.of(2000, 1, 31),
      prisonId = prisonCode,
      convictedStatus = "Convicted",
      inOutStatus = "OUT",
      status = "INACTIVE",
    )

    val reference = "aa-bb-cc-dd"
    val visitors = listOf(createVisitorDto(visitor1, false), createVisitorDto(visitor2, false), createVisitorDto(visitor3, true))
    val visit = createVisitDto(reference = reference, prisonCode = prisonCode, prisonerId = prisonerId, visitors = visitors)
    val contactsList = listOf(visitor1, visitor2, visitor3)
    val eventList = listOf(eventAudit1, eventAudit2, eventAudit3, eventAudit4, eventAudit5)
    val expectedEventActionedByFullNames = listOf("abcd", null, "Test User", "test-user1", "test-user2")
    val notifications = listOf(notification1, notification2)

    visitSchedulerMockServer.stubGetVisit(reference, visit)
    prisonOffenderSearchMockServer.stubGetPrisonerById(prisonerId, releasedPrisoner)
    prisonRegisterMockServer.stubGetPrison(prisonCode, prison)

    prisonerContactRegistryMockServer.stubSearchContacts(
      contactIds = contactsList.map { it.contactId },
      prisonerId = prisonerId,
      withRestrictions = false,
      contactsList = contactsList,
    )
    visitSchedulerMockServer.stubGetVisitHistory(visit.reference, eventList)
    visitSchedulerMockServer.stubGetVisitNotificationEvents(visit.reference, notifications)
    manageUsersApiMockServer.stubGetMultipleUserDetails(userIds, userDetails = userNamesMap)

    // When
    val responseSpec = callGetVisitFullDetailsByReference(webTestClient, reference, roleVSIPOrchestrationServiceHttpHeaders)

    // Then
    responseSpec.expectStatus().isOk
    val visitBookingResponse = getResult(responseSpec.expectBody())
    val expectedVisitContact = VisitContactDto(
      contactDto = visit.visitContact!!,
      visitContactId = visitor3.contactId,
    )
    assertVisitBookingDetails(
      visitBookingDetailsDto = visitBookingResponse,
      visitDto = visit,
      prisonDto = prison,
      prisonerDto = releasedPrisoner,
      relevantPrisonerAlerts = emptyList(),
      prisonerRestrictions = OffenderRestrictionsDto(null, emptyList()),
      visitors = contactsList,
      expectedVisitContact = expectedVisitContact,
      events = eventList,
      expectedEventActionedByFullNames = expectedEventActionedByFullNames,
      notifications = notifications,
      skipAlertsAndRestrictionReason = SkipAlertsAndRestrictionReason.PRISONER_RELEASED,
    )
    verify(manageUsersApiClientSpy, times(1)).getUsersByUsernames(any())
    verify(manageUsersApiClientSpy, times(1)).getUsersByUsernames(userIds.toSet())
    verify(alertsApiClientSpy, times(0)).getPrisonerAlertsAsMono(any())
    verify(prisonApiClientSpy, times(0)).getPrisonerRestrictionsAsMono(any())
    verify(prisonerContactRegistryClientSpy, times(1)).searchContactsAsMono(contactsList.map { it.contactId }, prisonerId, false)
  }

  @Test
  fun `when prisoner is TRANSFERRED to a different prison then alerts and restrictions calls are skipped and empty lists are returned`() {
    // Given
    val userIds = listOf("test-user", "test-user1", "test-user2")
    val userNamesMap = mapOf(
      "test-user" to UserExtendedDetailsDto("test-user", "Test", "User"),
    )

    // visit booked for MDI but the prisoner has been transferred to XYZ prison
    val transferredPrisoner = createPrisoner(
      prisonerId = prisonerId,
      firstName = "FirstName",
      lastName = "LastName",
      dateOfBirth = LocalDate.of(2000, 1, 31),
      prisonId = "XYZ",
      convictedStatus = "Convicted",
      inOutStatus = "IN",
      status = "ACTIVE",
    )

    val reference = "aa-bb-cc-dd"
    val visitors = listOf(createVisitorDto(visitor1, false), createVisitorDto(visitor2, false), createVisitorDto(visitor3, true))

    // visit booked at MDI
    val visit = createVisitDto(reference = reference, prisonCode = prisonCode, prisonerId = prisonerId, visitors = visitors)
    val contactsList = listOf(visitor1, visitor2, visitor3)
    val eventList = listOf(eventAudit1, eventAudit2, eventAudit3, eventAudit4, eventAudit5)
    val expectedEventActionedByFullNames = listOf("abcd", null, "Test User", "test-user1", "test-user2")
    val notifications = listOf(notification1, notification2)

    visitSchedulerMockServer.stubGetVisit(reference, visit)
    prisonOffenderSearchMockServer.stubGetPrisonerById(prisonerId, transferredPrisoner)
    prisonRegisterMockServer.stubGetPrison(prisonCode, prison)

    prisonerContactRegistryMockServer.stubSearchContacts(
      contactIds = contactsList.map { it.contactId },
      prisonerId = prisonerId,
      withRestrictions = false,
      contactsList = contactsList,
    )
    visitSchedulerMockServer.stubGetVisitHistory(visit.reference, eventList)
    visitSchedulerMockServer.stubGetVisitNotificationEvents(visit.reference, notifications)
    manageUsersApiMockServer.stubGetMultipleUserDetails(userIds, userDetails = userNamesMap)

    // When
    val responseSpec = callGetVisitFullDetailsByReference(webTestClient, reference, roleVSIPOrchestrationServiceHttpHeaders)

    // Then
    responseSpec.expectStatus().isOk
    val visitBookingResponse = getResult(responseSpec.expectBody())
    val expectedVisitContact = VisitContactDto(
      contactDto = visit.visitContact!!,
      visitContactId = visitor3.contactId,
    )
    assertVisitBookingDetails(
      visitBookingDetailsDto = visitBookingResponse,
      visitDto = visit,
      prisonDto = prison,
      prisonerDto = transferredPrisoner,
      relevantPrisonerAlerts = emptyList(),
      prisonerRestrictions = OffenderRestrictionsDto(null, emptyList()),
      visitors = contactsList,
      expectedVisitContact = expectedVisitContact,
      events = eventList,
      expectedEventActionedByFullNames = expectedEventActionedByFullNames,
      notifications = notifications,
      skipAlertsAndRestrictionReason = SkipAlertsAndRestrictionReason.PRISONER_TRANSFERRED,
    )
    verify(manageUsersApiClientSpy, times(1)).getUsersByUsernames(any())
    verify(manageUsersApiClientSpy, times(1)).getUsersByUsernames(userIds.toSet())
    verify(alertsApiClientSpy, times(0)).getPrisonerAlertsAsMono(any())
    verify(prisonApiClientSpy, times(0)).getPrisonerRestrictionsAsMono(any())
    verify(prisonerContactRegistryClientSpy, times(1)).searchContactsAsMono(contactsList.map { it.contactId }, prisonerId, false)
  }

  @Test
  fun `when prisoner is in COURT and inOutStatus is OUT but status is ACTIVE then alerts and restrictions calls are skipped and empty lists are returned`() {
    // Given
    val userIds = listOf("test-user", "test-user1", "test-user2")
    val userNamesMap = mapOf(
      "test-user" to UserExtendedDetailsDto("test-user", "Test", "User"),
    )

    val inCourtPrisoner = createPrisoner(
      prisonerId = prisonerId,
      firstName = "FirstName",
      lastName = "LastName",
      dateOfBirth = LocalDate.of(2000, 1, 31),
      prisonId = prisonCode,
      convictedStatus = "Convicted",
      inOutStatus = "OUT",
      status = "ACTIVE IN",
    )

    val reference = "aa-bb-cc-dd"
    val visitors = listOf(createVisitorDto(visitor1, false), createVisitorDto(visitor2, false), createVisitorDto(visitor3, true))
    val visit = createVisitDto(reference = reference, prisonCode = prisonCode, prisonerId = prisonerId, visitors = visitors)
    val contactsList = listOf(visitor1, visitor2, visitor3)
    val eventList = listOf(eventAudit1, eventAudit2, eventAudit3, eventAudit4, eventAudit5)
    val expectedEventActionedByFullNames = listOf("abcd", null, "Test User", "test-user1", "test-user2")
    val notifications = listOf(notification1, notification2)

    visitSchedulerMockServer.stubGetVisit(reference, visit)
    prisonOffenderSearchMockServer.stubGetPrisonerById(prisonerId, inCourtPrisoner)
    prisonRegisterMockServer.stubGetPrison(prisonCode, prison)

    prisonerContactRegistryMockServer.stubSearchContacts(
      contactIds = contactsList.map { it.contactId },
      prisonerId = prisonerId,
      withRestrictions = true,
      contactsList = contactsList,
    )
    visitSchedulerMockServer.stubGetVisitHistory(visit.reference, eventList)
    visitSchedulerMockServer.stubGetVisitNotificationEvents(visit.reference, notifications)
    manageUsersApiMockServer.stubGetMultipleUserDetails(userIds, userDetails = userNamesMap)
    alertApiMockServer.stubGetPrisonerAlertsMono(prisonerId, listOf(alert1, alert2))
    prisonApiMockServer.stubGetPrisonerRestrictions(prisonerId, offenderRestrictions)

    // When
    val responseSpec = callGetVisitFullDetailsByReference(webTestClient, reference, roleVSIPOrchestrationServiceHttpHeaders)

    // Then
    responseSpec.expectStatus().isOk
    val visitBookingResponse = getResult(responseSpec.expectBody())
    val expectedVisitContact = VisitContactDto(
      contactDto = visit.visitContact!!,
      visitContactId = visitor3.contactId,
    )
    assertVisitBookingDetails(
      visitBookingDetailsDto = visitBookingResponse,
      visitDto = visit,
      prisonDto = prison,
      prisonerDto = inCourtPrisoner,
      relevantPrisonerAlerts = listOf(alert1, alert2),
      prisonerRestrictions = offenderRestrictions,
      visitors = contactsList,
      expectedVisitContact = expectedVisitContact,
      events = eventList,
      expectedEventActionedByFullNames = expectedEventActionedByFullNames,
      notifications = notifications,
      skipAlertsAndRestrictionReason = null,
    )
    verify(manageUsersApiClientSpy, times(1)).getUsersByUsernames(any())
    verify(manageUsersApiClientSpy, times(1)).getUsersByUsernames(userIds.toSet())
    verify(alertsApiClientSpy, times(1)).getPrisonerAlertsAsMono(any())
    verify(prisonApiClientSpy, times(1)).getPrisonerRestrictionsAsMono(any())
    verify(prisonerContactRegistryClientSpy, times(1)).searchContactsAsMono(contactsList.map { it.contactId }, prisonerId, true)
  }

  @Test
  fun `when visit is in the past then alerts and restrictions calls are skipped and empty lists are returned`() {
    // Given
    val userIds = listOf("test-user", "test-user1", "test-user2")
    val userNamesMap = mapOf(
      "test-user" to UserExtendedDetailsDto("test-user", "Test", "User"),
    )

    val reference = "aa-bb-cc-dd"
    val visitors = listOf(createVisitorDto(visitor1, false), createVisitorDto(visitor2, false), createVisitorDto(visitor3, true))
    val visit = createVisitDto(reference = reference, prisonCode = prisonCode, prisonerId = prisonerId, visitors = visitors, startTimestamp = LocalDateTime.now().minusDays(1))
    val contactsList = listOf(visitor1, visitor2, visitor3)
    val eventList = listOf(eventAudit1, eventAudit2, eventAudit3, eventAudit4, eventAudit5)
    val expectedEventActionedByFullNames = listOf("abcd", null, "Test User", "test-user1", "test-user2")
    val notifications = listOf(notification1, notification2)

    visitSchedulerMockServer.stubGetVisit(reference, visit)
    prisonOffenderSearchMockServer.stubGetPrisonerById(prisonerId, prisonerDto)
    prisonRegisterMockServer.stubGetPrison(prisonCode, prison)

    prisonerContactRegistryMockServer.stubSearchContacts(
      contactIds = contactsList.map { it.contactId },
      prisonerId = prisonerId,
      withRestrictions = false,
      contactsList = contactsList,
    )
    visitSchedulerMockServer.stubGetVisitHistory(visit.reference, eventList)
    visitSchedulerMockServer.stubGetVisitNotificationEvents(visit.reference, notifications)
    manageUsersApiMockServer.stubGetMultipleUserDetails(userIds, userDetails = userNamesMap)

    // When
    val responseSpec = callGetVisitFullDetailsByReference(webTestClient, reference, roleVSIPOrchestrationServiceHttpHeaders)

    // Then
    responseSpec.expectStatus().isOk
    val visitBookingResponse = getResult(responseSpec.expectBody())
    val expectedVisitContact = VisitContactDto(
      contactDto = visit.visitContact!!,
      visitContactId = visitor3.contactId,
    )
    assertVisitBookingDetails(
      visitBookingDetailsDto = visitBookingResponse,
      visitDto = visit,
      prisonDto = prison,
      prisonerDto = prisonerDto,
      relevantPrisonerAlerts = emptyList(),
      prisonerRestrictions = OffenderRestrictionsDto(null, emptyList()),
      visitors = contactsList,
      expectedVisitContact = expectedVisitContact,
      events = eventList,
      expectedEventActionedByFullNames = expectedEventActionedByFullNames,
      notifications = notifications,
      skipAlertsAndRestrictionReason = SkipAlertsAndRestrictionReason.VISIT_IN_PAST,
    )
    verify(manageUsersApiClientSpy, times(1)).getUsersByUsernames(any())
    verify(manageUsersApiClientSpy, times(1)).getUsersByUsernames(userIds.toSet())
    verify(alertsApiClientSpy, times(0)).getPrisonerAlertsAsMono(any())
    verify(prisonApiClientSpy, times(0)).getPrisonerRestrictionsAsMono(any())
    verify(prisonerContactRegistryClientSpy, times(1)).searchContactsAsMono(contactsList.map { it.contactId }, prisonerId, false)
  }

  @Test
  fun `when prison API get restrictions call returns returns a 500 an exception is thrown and a 500 is returned as response`() {
    // Given
    val reference = "aa-bb-cc-dd"
    val visitors = listOf(createVisitorDto(visitor1, false), createVisitorDto(visitor2, false), createVisitorDto(visitor3, true))
    val visit = createVisitDto(reference = reference, prisonCode = prisonCode, prisonerId = prisonerId, visitors = visitors)
    val contactsList = listOf(visitor1, visitor2, visitor3)
    val eventList = mutableListOf(eventAudit1)
    val notifications = listOf(notification1, notification2)

    visitSchedulerMockServer.stubGetVisit(reference, visit)
    prisonOffenderSearchMockServer.stubGetPrisonerById(prisonerId, prisonerDto)
    prisonRegisterMockServer.stubGetPrison(prisonCode, prison)
    alertApiMockServer.stubGetPrisonerAlertsMono(prisonerId, listOf(alert1, alert2, alert3))
    // prison API returns a 404
    prisonApiMockServer.stubGetPrisonerRestrictions(prisonerId, null, HttpStatus.INTERNAL_SERVER_ERROR)
    prisonerContactRegistryMockServer.stubSearchContacts(
      contactIds = contactsList.map { it.contactId },
      prisonerId = prisonerId,
      contactsList = contactsList,
    )
    visitSchedulerMockServer.stubGetVisitHistory(visit.reference, eventList)
    visitSchedulerMockServer.stubGetVisitNotificationEvents(visit.reference, notifications)

    // When
    val responseSpec = callGetVisitFullDetailsByReference(webTestClient, reference, roleVSIPOrchestrationServiceHttpHeaders)

    // Then
    responseSpec.expectStatus().is5xxServerError
    verify(manageUsersApiClientSpy, times(0)).getUsersByUsernames(any())
  }

  @Test
  fun `when prisoner contact registry API call returns returns a 404 an exception is thrown and a 404 is returned as response`() {
    // Given
    val reference = "aa-bb-cc-dd"
    val visitors = listOf(createVisitorDto(visitor1, false), createVisitorDto(visitor2, false), createVisitorDto(visitor3, true))
    val visit = createVisitDto(reference = reference, prisonCode = prisonCode, prisonerId = prisonerId, visitors = visitors)
    val eventList = mutableListOf(eventAudit1)
    val notifications = listOf(notification1, notification2)

    visitSchedulerMockServer.stubGetVisit(reference, visit)
    prisonOffenderSearchMockServer.stubGetPrisonerById(prisonerId, prisonerDto)
    prisonRegisterMockServer.stubGetPrison(prisonCode, prison)
    alertApiMockServer.stubGetPrisonerAlertsMono(prisonerId, listOf(alert1, alert2, alert3))
    prisonApiMockServer.stubGetPrisonerRestrictions(prisonerId, offenderRestrictions)
    // prisoner contact registry API returns a 404
    prisonerContactRegistryMockServer.stubSearchContacts(
      contactIds = visitors.map { it.nomisPersonId },
      prisonerId = prisonerId,
      contactsList = null,
    )
    visitSchedulerMockServer.stubGetVisitHistory(visit.reference, eventList)
    visitSchedulerMockServer.stubGetVisitNotificationEvents(visit.reference, notifications)

    // When
    val responseSpec = callGetVisitFullDetailsByReference(webTestClient, reference, roleVSIPOrchestrationServiceHttpHeaders)

    // Then
    responseSpec.expectStatus().isNotFound
    verify(manageUsersApiClientSpy, times(0)).getUsersByUsernames(any())
  }

  @Test
  fun `when prisoner contact registry API call returns returns a 500 an exception is thrown and a 500 is returned as response`() {
    // Given
    val reference = "aa-bb-cc-dd"
    val visitors = listOf(createVisitorDto(visitor1, false), createVisitorDto(visitor2, false), createVisitorDto(visitor3, true))
    val visit = createVisitDto(reference = reference, prisonCode = prisonCode, prisonerId = prisonerId, visitors = visitors)
    val eventList = mutableListOf(eventAudit1)
    val notifications = listOf(notification1, notification2)
    visitSchedulerMockServer.stubGetVisitNotificationEvents(visit.reference, notifications)

    visitSchedulerMockServer.stubGetVisit(reference, visit)
    prisonOffenderSearchMockServer.stubGetPrisonerById(prisonerId, prisonerDto)
    prisonRegisterMockServer.stubGetPrison(prisonCode, prison)
    alertApiMockServer.stubGetPrisonerAlertsMono(prisonerId, listOf(alert1, alert2, alert3))
    prisonApiMockServer.stubGetPrisonerRestrictions(prisonerId, offenderRestrictions)
    // prisoner contact registry API returns a 500
    prisonerContactRegistryMockServer.stubSearchContacts(
      contactIds = visitors.map { it.nomisPersonId },
      prisonerId = prisonerId,
      contactsList = null,
      httpStatus = HttpStatus.INTERNAL_SERVER_ERROR,
    )
    visitSchedulerMockServer.stubGetVisitHistory(visit.reference, eventList)

    // When
    val responseSpec = callGetVisitFullDetailsByReference(webTestClient, reference, roleVSIPOrchestrationServiceHttpHeaders)

    // Then
    responseSpec.expectStatus().is5xxServerError
    verify(manageUsersApiClientSpy, times(0)).getUsersByUsernames(any())
  }

  @Test
  fun `when visit history API call returns returns a 404 an exception is thrown and a 404 is returned as response`() {
    // Given
    val reference = "aa-bb-cc-dd"
    val visitors = listOf(createVisitorDto(visitor1, false), createVisitorDto(visitor2, false), createVisitorDto(visitor3, true))
    val visit = createVisitDto(reference = reference, prisonCode = prisonCode, prisonerId = prisonerId, visitors = visitors)
    val contactsList = listOf(visitor1, visitor2, visitor3)
    val notifications = listOf(notification1, notification2)

    visitSchedulerMockServer.stubGetVisit(reference, visit)
    prisonOffenderSearchMockServer.stubGetPrisonerById(prisonerId, prisonerDto)
    prisonRegisterMockServer.stubGetPrison(prisonCode, prison)
    alertApiMockServer.stubGetPrisonerAlertsMono(prisonerId, listOf(alert1, alert2, alert3))
    prisonApiMockServer.stubGetPrisonerRestrictions(prisonerId, offenderRestrictions)
    prisonerContactRegistryMockServer.stubSearchContacts(
      contactIds = contactsList.map { it.contactId },
      prisonerId = prisonerId,
      contactsList = contactsList,
    )
    // visits get history - returns a 404
    visitSchedulerMockServer.stubGetVisitHistory(visit.reference, emptyList(), HttpStatus.NOT_FOUND)
    visitSchedulerMockServer.stubGetVisitNotificationEvents(visit.reference, notifications)

    // When
    val responseSpec = callGetVisitFullDetailsByReference(webTestClient, reference, roleVSIPOrchestrationServiceHttpHeaders)

    // Then
    responseSpec.expectStatus().isNotFound
    verify(manageUsersApiClientSpy, times(0)).getUsersByUsernames(any())
  }

  @Test
  fun `when visit history API call returns returns a 500 an exception is thrown and a 500 is returned as response`() {
    // Given
    val reference = "aa-bb-cc-dd"
    val visitors = listOf(createVisitorDto(visitor1, false), createVisitorDto(visitor2, false), createVisitorDto(visitor3, true))
    val visit = createVisitDto(reference = reference, prisonCode = prisonCode, prisonerId = prisonerId, visitors = visitors)
    val contactsList = listOf(visitor1, visitor2, visitor3)
    val notifications = listOf(notification1, notification2)

    visitSchedulerMockServer.stubGetVisit(reference, visit)
    prisonOffenderSearchMockServer.stubGetPrisonerById(prisonerId, prisonerDto)
    prisonRegisterMockServer.stubGetPrison(prisonCode, prison)
    alertApiMockServer.stubGetPrisonerAlertsMono(prisonerId, listOf(alert1, alert2, alert3))
    prisonApiMockServer.stubGetPrisonerRestrictions(prisonerId, offenderRestrictions)
    prisonerContactRegistryMockServer.stubSearchContacts(
      contactIds = contactsList.map { it.contactId },
      prisonerId = prisonerId,
      contactsList = contactsList,
    )
    // visits get history - returns a 500
    visitSchedulerMockServer.stubGetVisitHistory(visit.reference, emptyList(), HttpStatus.INTERNAL_SERVER_ERROR)
    visitSchedulerMockServer.stubGetVisitNotificationEvents(visit.reference, notifications)

    // When
    val responseSpec = callGetVisitFullDetailsByReference(webTestClient, reference, roleVSIPOrchestrationServiceHttpHeaders)

    // Then
    responseSpec.expectStatus().is5xxServerError
    verify(manageUsersApiClientSpy, times(0)).getUsersByUsernames(any())
  }

  @Test
  fun `when visit notifications API call returns returns a 404 an exception is thrown and a 404 is returned as response`() {
    // Given
    val reference = "aa-bb-cc-dd"
    val visitors = listOf(createVisitorDto(visitor1, false), createVisitorDto(visitor2, false), createVisitorDto(visitor3, true))
    val visit = createVisitDto(reference = reference, prisonCode = prisonCode, prisonerId = prisonerId, visitors = visitors)
    val contactsList = listOf(visitor1, visitor2, visitor3)
    val eventList = mutableListOf(eventAudit1)

    visitSchedulerMockServer.stubGetVisit(reference, visit)
    prisonOffenderSearchMockServer.stubGetPrisonerById(prisonerId, prisonerDto)
    prisonRegisterMockServer.stubGetPrison(prisonCode, prison)
    alertApiMockServer.stubGetPrisonerAlertsMono(prisonerId, listOf(alert1, alert2, alert3))
    prisonApiMockServer.stubGetPrisonerRestrictions(prisonerId, offenderRestrictions)
    prisonerContactRegistryMockServer.stubSearchContacts(
      contactIds = contactsList.map { it.contactId },
      prisonerId = prisonerId,
      contactsList = contactsList,
    )
    visitSchedulerMockServer.stubGetVisitHistory(visit.reference, eventList)
    // visits get notifications - returns a 404
    visitSchedulerMockServer.stubGetVisitNotificationEvents(visit.reference, null, HttpStatus.NOT_FOUND)

    // When
    val responseSpec = callGetVisitFullDetailsByReference(webTestClient, reference, roleVSIPOrchestrationServiceHttpHeaders)

    // Then
    responseSpec.expectStatus().isNotFound
    verify(manageUsersApiClientSpy, times(0)).getUsersByUsernames(any())
  }

  @Test
  fun `when visit notifications API call returns returns a 500 an exception is thrown and a 500 is returned as response`() {
    // Given
    val reference = "aa-bb-cc-dd"
    val visitors = listOf(createVisitorDto(visitor1, false), createVisitorDto(visitor2, false), createVisitorDto(visitor3, true))
    val visit = createVisitDto(reference = reference, prisonCode = prisonCode, prisonerId = prisonerId, visitors = visitors)
    val contactsList = listOf(visitor1, visitor2, visitor3)
    val eventList = mutableListOf(eventAudit1)

    visitSchedulerMockServer.stubGetVisit(reference, visit)
    prisonOffenderSearchMockServer.stubGetPrisonerById(prisonerId, prisonerDto)
    prisonRegisterMockServer.stubGetPrison(prisonCode, prison)
    alertApiMockServer.stubGetPrisonerAlertsMono(prisonerId, listOf(alert1, alert2, alert3))
    prisonApiMockServer.stubGetPrisonerRestrictions(prisonerId, offenderRestrictions)
    prisonerContactRegistryMockServer.stubSearchContacts(
      contactIds = contactsList.map { it.contactId },
      prisonerId = prisonerId,
      contactsList = contactsList,
    )
    visitSchedulerMockServer.stubGetVisitHistory(visit.reference, eventList)
    // visits get notifications - returns a 500
    visitSchedulerMockServer.stubGetVisitNotificationEvents(visit.reference, null, HttpStatus.INTERNAL_SERVER_ERROR)

    // When
    val responseSpec = callGetVisitFullDetailsByReference(webTestClient, reference, roleVSIPOrchestrationServiceHttpHeaders)

    // Then
    responseSpec.expectStatus().is5xxServerError
    verify(manageUsersApiClientSpy, times(0)).getUsersByUsernames(any())
  }

  @Test
  fun `when visit exists by reference but manage user search returns a 404 the full booking details for that visit is still returned`() {
    // Given
    val reference = "aa-bb-cc-dd"
    val visitors = listOf(createVisitorDto(visitor1, false), createVisitorDto(visitor2, false), createVisitorDto(visitor3, true))
    val visit = createVisitDto(reference = reference, prisonCode = prisonCode, prisonerId = prisonerId, visitors = visitors)
    val contactsList = listOf(visitor1, visitor2, visitor3)
    val eventList = listOf(eventAudit1, eventAudit2, eventAudit3, eventAudit4, eventAudit5)

    // test-user returns 404 so the userId is returned as name
    val expectedEventActionedByFullNames = listOf("abcd", null, "test-user", "test-user1", "test-user2")
    val notifications = listOf(notification1, notification2)

    visitSchedulerMockServer.stubGetVisit(reference, visit)
    prisonOffenderSearchMockServer.stubGetPrisonerById(prisonerId, prisonerDto)
    prisonRegisterMockServer.stubGetPrison(prisonCode, prison)
    // alert 3's alert code is not relevant for visits so should be ignored
    alertApiMockServer.stubGetPrisonerAlertsMono(prisonerId, listOf(alert1, alert2, alert3))
    prisonApiMockServer.stubGetPrisonerRestrictions(prisonerId, offenderRestrictions)
    prisonerContactRegistryMockServer.stubSearchContacts(
      contactIds = contactsList.map { it.contactId },
      prisonerId = prisonerId,
      contactsList = contactsList,
    )
    visitSchedulerMockServer.stubGetVisitHistory(visit.reference, eventList)
    visitSchedulerMockServer.stubGetVisitNotificationEvents(visit.reference, notifications)
    manageUsersApiMockServer.stubGetMultipleUserDetails(listOf("test-user"), null, HttpStatus.NOT_FOUND)

    // When
    val responseSpec = callGetVisitFullDetailsByReference(webTestClient, reference, roleVSIPOrchestrationServiceHttpHeaders)

    // Then
    responseSpec.expectStatus().isOk
    val visitBookingResponse = getResult(responseSpec.expectBody())
    val expectedVisitContact = VisitContactDto(
      contactDto = visit.visitContact!!,
      visitContactId = visitor3.contactId,
    )

    assertVisitBookingDetails(
      visitBookingDetailsDto = visitBookingResponse,
      visitDto = visit,
      prisonDto = prison,
      prisonerDto = prisonerDto,
      relevantPrisonerAlerts = listOf(alert1, alert2),
      prisonerRestrictions = offenderRestrictions,
      visitors = contactsList,
      expectedVisitContact = expectedVisitContact,
      events = eventList,
      expectedEventActionedByFullNames = expectedEventActionedByFullNames,
      notifications = notifications,
      skipAlertsAndRestrictionReason = null,
    )
  }

  @Test
  fun `when visit exists by reference but manage user search returns a 500 the full booking details for that visit is still returned`() {
    // Given
    val reference = "aa-bb-cc-dd"
    val visitors = listOf(createVisitorDto(visitor1, false), createVisitorDto(visitor2, false), createVisitorDto(visitor3, true))
    val visit = createVisitDto(reference = reference, prisonCode = prisonCode, prisonerId = prisonerId, visitors = visitors)
    val contactsList = listOf(visitor1, visitor2, visitor3)
    val eventList = listOf(eventAudit1, eventAudit2, eventAudit3, eventAudit4, eventAudit5)

    // test-user returns 500 so the userId is returned as name
    val expectedEventActionedByFullNames = listOf("abcd", null, "test-user", "test-user1", "test-user2")
    val notifications = listOf(notification1, notification2)

    visitSchedulerMockServer.stubGetVisit(reference, visit)
    prisonOffenderSearchMockServer.stubGetPrisonerById(prisonerId, prisonerDto)
    prisonRegisterMockServer.stubGetPrison(prisonCode, prison)
    // alert 3's alert code is not relevant for visits so should be ignored
    alertApiMockServer.stubGetPrisonerAlertsMono(prisonerId, listOf(alert1, alert2, alert3))
    prisonApiMockServer.stubGetPrisonerRestrictions(prisonerId, offenderRestrictions)
    prisonerContactRegistryMockServer.stubSearchContacts(
      contactIds = contactsList.map { it.contactId },
      prisonerId = prisonerId,
      contactsList = contactsList,
    )
    visitSchedulerMockServer.stubGetVisitHistory(visit.reference, eventList)
    visitSchedulerMockServer.stubGetVisitNotificationEvents(visit.reference, notifications)
    manageUsersApiMockServer.stubGetMultipleUserDetails(listOf("test-user"), null, HttpStatus.INTERNAL_SERVER_ERROR)
    // When
    val responseSpec = callGetVisitFullDetailsByReference(webTestClient, reference, roleVSIPOrchestrationServiceHttpHeaders)

    // Then
    responseSpec.expectStatus().isOk
    val visitBookingResponse = getResult(responseSpec.expectBody())
    val expectedVisitContact = VisitContactDto(
      contactDto = visit.visitContact!!,
      visitContactId = visitor3.contactId,
    )

    assertVisitBookingDetails(
      visitBookingDetailsDto = visitBookingResponse,
      visitDto = visit,
      prisonDto = prison,
      prisonerDto = prisonerDto,
      relevantPrisonerAlerts = listOf(alert1, alert2),
      prisonerRestrictions = offenderRestrictions,
      visitors = contactsList,
      expectedVisitContact = expectedVisitContact,
      events = eventList,
      expectedEventActionedByFullNames = expectedEventActionedByFullNames,
      notifications = notifications,
      skipAlertsAndRestrictionReason = null,
    )
  }

  @Test
  fun `when prisoner has alerts on call to get visit booking details these alerts are sorted by updatedDate and then by createdDate`() {
    // Given
    val userIds = listOf("test-user")
    val userNamesMap = mapOf(
      "test-user" to UserExtendedDetailsDto("test-user", "Test", "User"),
    )

    val reference = "aa-bb-cc-dd"
    val visitors = listOf(createVisitorDto(visitor1, false), createVisitorDto(visitor2, false), createVisitorDto(visitor3, true))
    val visit = createVisitDto(reference = reference, prisonCode = prisonCode, prisonerId = prisonerId, visitors = visitors)
    val contactsList = listOf(visitor1, visitor2, visitor3)
    val eventList = listOf(eventAudit1, eventAudit2, eventAudit3, eventAudit4, eventAudit5)
    val notifications = listOf(notification1, notification2)

    visitSchedulerMockServer.stubGetVisit(reference, visit)
    prisonOffenderSearchMockServer.stubGetPrisonerById(prisonerId, prisonerDto)
    prisonRegisterMockServer.stubGetPrison(prisonCode, prison)

    // alert 1 - created 11 years back, updated 21 days back
    val alert1 = createAlertResponseDto(alertTypeCode = "A", lastModifiedAt = LocalDateTime.now().minusDays(21), createdAt = LocalDateTime.now().minusYears(10))
    // alert 2 - created 1 year back, updated 1 days back
    val alert2 = createAlertResponseDto(alertTypeCode = "B", lastModifiedAt = LocalDateTime.now().minusDays(1), createdAt = LocalDateTime.now().minusYears(1))
    // alert 3 - created 1 year back, not updated
    val alert3 = createAlertResponseDto(alertTypeCode = "C", lastModifiedAt = null, createdAt = LocalDateTime.now().minusYears(1))
    // alert 4 - created 2 year back, not updated
    val alert4 = createAlertResponseDto(alertTypeCode = "D", lastModifiedAt = null, createdAt = LocalDateTime.now().minusYears(2))
    // alert 5 - created 1 day back
    val alert5 = createAlertResponseDto(alertTypeCode = "E", lastModifiedAt = null, createdAt = LocalDateTime.now().minusDays(1).minusMinutes(1))
    // alert 6 - created 1 year back
    val alert6 = createAlertResponseDto(alertTypeCode = "F", lastModifiedAt = null, createdAt = LocalDateTime.now().minusYears(1).minusMinutes(1))
    // alert 7 - updated today, created last month
    val alert7 = createAlertResponseDto(alertTypeCode = "G", lastModifiedAt = LocalDateTime.now(), createdAt = LocalDateTime.now().minusMonths(1))
    // alert 8 - updated today, created today
    val alert8 = createAlertResponseDto(alertTypeCode = "H", lastModifiedAt = LocalDateTime.now().minusMinutes(1), createdAt = LocalDateTime.now().minusMinutes(1))
    // alert 9 - created 3 years back, not updated, active to is 2 months from today
    val alert9 = createAlertResponseDto(alertTypeCode = "I", lastModifiedAt = null, createdAt = LocalDateTime.now().minusYears(3), activeFrom = LocalDate.now().minusYears(3), activeTo = LocalDate.now().plusMonths(2))
    // alert 10 - created 3 years back, not updated, active to is 3 months from today
    val alert10 = createAlertResponseDto(alertTypeCode = "J", lastModifiedAt = null, createdAt = LocalDateTime.now().minusYears(3), activeFrom = LocalDate.now().minusYears(3), activeTo = LocalDate.now().plusMonths(3))
    // alert 11 - created 3 years back, not updated, active from is 2 years back
    val alert11 = createAlertResponseDto(alertTypeCode = "K", lastModifiedAt = null, createdAt = LocalDateTime.now().minusYears(3), activeFrom = LocalDate.now().minusYears(2), activeTo = null)

    // expected sort order is alert7, alert8, alert2, alert5,  alert1, alert3, alert6, alert4, alert11, alert10, alert9 - G,H,B,E,A,C,F,D,K,J,I
    val expectedAlerts = listOf(AlertDto(alert7), AlertDto(alert8), AlertDto(alert2), AlertDto(alert5), AlertDto(alert1), AlertDto(alert3), AlertDto(alert6), AlertDto(alert4), AlertDto(alert11), AlertDto(alert10), AlertDto(alert9))

    alertApiMockServer.stubGetPrisonerAlertsMono(prisonerId, listOf(alert1, alert2, alert3, alert4, alert5, alert6, alert7, alert8, alert9, alert10, alert11))
    prisonApiMockServer.stubGetPrisonerRestrictions(prisonerId, offenderRestrictions)
    prisonerContactRegistryMockServer.stubSearchContacts(
      contactIds = contactsList.map { it.contactId },
      prisonerId = prisonerId,
      contactsList = contactsList,
    )
    visitSchedulerMockServer.stubGetVisitHistory(visit.reference, eventList)
    visitSchedulerMockServer.stubGetVisitNotificationEvents(visit.reference, notifications)
    manageUsersApiMockServer.stubGetMultipleUserDetails(userIds, userDetails = userNamesMap)

    // When
    val responseSpec = callGetVisitFullDetailsByReference(webTestClient, reference, roleVSIPOrchestrationServiceHttpHeaders)

    // Then
    responseSpec.expectStatus().isOk
    val visitBookingResponse = getResult(responseSpec.expectBody())
    assertThat(visitBookingResponse.prisoner.prisonerAlerts).isEqualTo(expectedAlerts)
    verify(manageUsersApiClientSpy, times(1)).getUsersByUsernames(any())
  }

  @Test
  fun `when prisoner has restrictions on call to get visit booking details these alerts are sorted by startDate descending`() {
    // Given
    val userIds = listOf("test-user")
    val userNamesMap = mapOf(
      "test-user" to UserExtendedDetailsDto("test-user", "Test", "User"),
    )

    val reference = "aa-bb-cc-dd"
    val visitors = listOf(createVisitorDto(visitor1, false), createVisitorDto(visitor2, false), createVisitorDto(visitor3, true))
    val visit = createVisitDto(reference = reference, prisonCode = prisonCode, prisonerId = prisonerId, visitors = visitors)
    val contactsList = listOf(visitor1, visitor2, visitor3)
    val eventList = listOf(eventAudit1, eventAudit2, eventAudit3, eventAudit4, eventAudit5)
    val notifications = listOf(notification1, notification2)

    visitSchedulerMockServer.stubGetVisit(reference, visit)
    prisonOffenderSearchMockServer.stubGetPrisonerById(prisonerId, prisonerDto)
    prisonRegisterMockServer.stubGetPrison(prisonCode, prison)
    manageUsersApiMockServer.stubGetMultipleUserDetails(userIds, userDetails = userNamesMap)

    // Given
    // restriction 1 - start date today
    val restriction1 = createOffenderRestrictionDto(restrictionId = 1, startDate = LocalDate.now(), expiryDate = null)
    // restriction 2 - start date tomorrow
    val restriction2 = createOffenderRestrictionDto(restrictionId = 2, startDate = LocalDate.now().plusDays(1), expiryDate = null)
    // restriction 3 - start date 1 month back, expiry date tomorrow
    val restriction3 = createOffenderRestrictionDto(restrictionId = 3, startDate = LocalDate.now().minusMonths(1), expiryDate = LocalDate.now().plusDays(1))
    // restriction 4 - start date 5 days back, expiry date 3 months ahead
    val restriction4 = createOffenderRestrictionDto(restrictionId = 4, startDate = LocalDate.now().minusDays(5), expiryDate = LocalDate.now().plusMonths(3))
    // restriction 5 - start date 5 days back, expiry date 2 days ahead
    val restriction5 = createOffenderRestrictionDto(restrictionId = 5, startDate = LocalDate.now().minusDays(5), expiryDate = LocalDate.now().plusDays(2))
    // restriction 6 - start date 5 days back, expiry date 3 days ahead
    val restriction6 = createOffenderRestrictionDto(restrictionId = 6, startDate = LocalDate.now().minusDays(5), expiryDate = LocalDate.now().plusDays(3))

    // expected sort order is restriction2, restriction1, restriction4, restriction6, restriction5, restriction3
    val expectedRestrictions = listOf(restriction2, restriction1, restriction4, restriction6, restriction5, restriction3)
    alertApiMockServer.stubGetPrisonerAlertsMono(prisonerId, listOf(alert1, alert2, alert3))
    prisonApiMockServer.stubGetPrisonerRestrictions(prisonerId, OffenderRestrictionsDto(1, listOf(restriction1, restriction2, restriction3, restriction4, restriction5, restriction6)))
    prisonerContactRegistryMockServer.stubSearchContacts(
      contactIds = contactsList.map { it.contactId },
      prisonerId = prisonerId,
      contactsList = contactsList,
    )
    visitSchedulerMockServer.stubGetVisitHistory(visit.reference, eventList)
    visitSchedulerMockServer.stubGetVisitNotificationEvents(visit.reference, notifications)
    manageUsersApiMockServer.stubGetMultipleUserDetails(userIds, userDetails = userNamesMap)

    // When
    val responseSpec = callGetVisitFullDetailsByReference(webTestClient, reference, roleVSIPOrchestrationServiceHttpHeaders)

    // Then
    responseSpec.expectStatus().isOk
    val visitBookingResponse = getResult(responseSpec.expectBody())
    assertThat(visitBookingResponse.prisoner.prisonerRestrictions).isEqualTo(expectedRestrictions)
    verify(manageUsersApiClientSpy, times(1)).getUsersByUsernames(any())
  }

  private fun getResult(bodyContentSpec: WebTestClient.BodyContentSpec): VisitBookingDetailsDto = TestObjectMapper.mapper.readValue(bodyContentSpec.returnResult().responseBody, VisitBookingDetailsDto::class.java)

  private fun assertVisitBookingDetails(
    visitBookingDetailsDto: VisitBookingDetailsDto,
    visitDto: VisitDto,
    prisonDto: PrisonRegisterPrisonDto,
    prisonerDto: PrisonerDto,
    relevantPrisonerAlerts: List<AlertResponseDto>,
    prisonerRestrictions: OffenderRestrictionsDto,
    visitors: List<ContactWithOptionalPrisonerRelationshipDto>,
    expectedVisitContact: VisitContactDto?,
    events: List<EventAuditDto>,
    expectedEventActionedByFullNames: List<String?>,
    notifications: List<VisitNotificationEventDto>,
    skipAlertsAndRestrictionReason: SkipAlertsAndRestrictionReason?,
  ) {
    assertVisitDetails(visitBookingDetailsDto, visitDto, expectedVisitContact, skipAlertsAndRestrictionReason)
    assertPrisonDetails(visitBookingDetailsDto, prisonDto)
    assertPrisonerDetails(visitBookingDetailsDto, prisonerDto, relevantPrisonerAlerts, prisonerRestrictions.offenderRestrictions)
    assertVisitors(visitBookingDetailsDto, visitors)
    assertEvents(visitBookingDetailsDto, events, expectedEventActionedByFullNames)
    assertVisitNotifications(visitBookingDetailsDto, notifications)
  }

  private fun assertVisitDetails(
    visitBookingDetailsDto: VisitBookingDetailsDto,
    visitDto: VisitDto,
    visitContact: VisitContactDto?,
    skipAlertsAndRestrictionReason: SkipAlertsAndRestrictionReason?,
  ) {
    assertThat(visitBookingDetailsDto.reference).isEqualTo(visitDto.reference)
    assertThat(visitBookingDetailsDto.visitRoom).isEqualTo(visitDto.visitRoom)
    assertThat(visitBookingDetailsDto.visitStatus).isEqualTo(visitDto.visitStatus)
    assertThat(visitBookingDetailsDto.visitSubStatus).isEqualTo(visitDto.visitSubStatus)
    assertThat(visitBookingDetailsDto.outcomeStatus).isEqualTo(visitDto.outcomeStatus)
    assertThat(visitBookingDetailsDto.visitRestriction).isEqualTo(visitDto.visitRestriction)
    assertThat(visitBookingDetailsDto.endTimestamp).isEqualTo(visitDto.endTimestamp)
    assertThat(visitBookingDetailsDto.startTimestamp).isEqualTo(visitDto.startTimestamp)
    assertThat(visitBookingDetailsDto.sessionTemplateReference).isEqualTo(visitDto.sessionTemplateReference)
    assertThat(visitBookingDetailsDto.visitorSupport).isEqualTo(visitDto.visitorSupport)
    assertThat(visitBookingDetailsDto.visitNotes).isEqualTo(visitDto.visitNotes)
    assertThat(visitBookingDetailsDto.visitContact).isEqualTo(visitContact)
    assertThat(visitBookingDetailsDto.skipAlertsAndRestrictionReason).isEqualTo(skipAlertsAndRestrictionReason)
  }

  private fun assertPrisonDetails(
    visitBookingDetailsDto: VisitBookingDetailsDto,
    prisonDto: PrisonRegisterPrisonDto,
  ) {
    assertThat(visitBookingDetailsDto.prison.prisonId).isEqualTo(prisonDto.prisonId)
    assertThat(visitBookingDetailsDto.prison.prisonName).isEqualTo(prisonDto.prisonName)
  }

  private fun assertPrisonerDetails(
    visitBookingDetailsDto: VisitBookingDetailsDto,
    prisonerDto: PrisonerDto,
    relevantPrisonerAlerts: List<AlertResponseDto>,
    prisonerRestrictions: List<OffenderRestrictionDto>?,
  ) {
    assertThat(visitBookingDetailsDto.prisoner.prisonId).isEqualTo(prisonerDto.prisonId)
    assertThat(visitBookingDetailsDto.prisoner.prisonerNumber).isEqualTo(prisonerDto.prisonerNumber)
    assertThat(visitBookingDetailsDto.prisoner.firstName).isEqualTo(prisonerDto.firstName)
    assertThat(visitBookingDetailsDto.prisoner.lastName).isEqualTo(prisonerDto.lastName)
    assertThat(visitBookingDetailsDto.prisoner.dateOfBirth).isEqualTo(prisonerDto.dateOfBirth)
    assertThat(visitBookingDetailsDto.prisoner.cellLocation).isEqualTo(prisonerDto.cellLocation)
    assertThat(visitBookingDetailsDto.prisoner.locationDescription).isEqualTo(prisonerDto.locationDescription)
    assertPrisonerAlerts(visitBookingDetailsDto.prisoner, relevantPrisonerAlerts)
    assertPrisonerRestrictions(visitBookingDetailsDto.prisoner, prisonerRestrictions)
  }

  private fun assertPrisonerAlerts(
    prisonerDetailsDto: PrisonerDetailsDto,
    relevantPrisonerAlerts: List<AlertResponseDto>,
  ) {
    assertThat(prisonerDetailsDto.prisonerAlerts.size).isEqualTo(relevantPrisonerAlerts.size)
    for (i in prisonerDetailsDto.prisonerAlerts.indices) {
      assertAlerts(prisonerDetailsDto.prisonerAlerts[i], relevantPrisonerAlerts[i])
    }
  }

  private fun assertPrisonerRestrictions(
    prisonerDetailsDto: PrisonerDetailsDto,
    prisonerRestrictions: List<OffenderRestrictionDto>?,
  ) {
    assertThat(prisonerDetailsDto.prisonerRestrictions).isEqualTo(prisonerRestrictions)
  }

  private fun assertAlerts(
    alertDto: AlertDto,
    alertResponseDto: AlertResponseDto,
  ) {
    assertThat(alertDto.alertCode).isEqualTo(alertResponseDto.alertCode.code)
    assertThat(alertDto.alertTypeDescription).isEqualTo(alertResponseDto.alertCode.alertTypeDescription)
    assertThat(alertDto.alertType).isEqualTo(alertResponseDto.alertCode.alertTypeCode)
    assertThat(alertDto.active).isEqualTo(alertResponseDto.active)
    assertThat(alertDto.alertCodeDescription).isEqualTo(alertResponseDto.alertCode.description)
    assertThat(alertDto.comment).isEqualTo(alertResponseDto.description)
    assertThat(alertDto.startDate).isEqualTo(alertResponseDto.activeFrom)
    assertThat(alertDto.expiryDate).isEqualTo(alertResponseDto.activeTo)
  }

  private fun assertVisitors(
    visitBookingDetailsDto: VisitBookingDetailsDto,
    contacts: List<ContactWithOptionalPrisonerRelationshipDto>,
  ) {
    for (i in visitBookingDetailsDto.visitors.indices) {
      val primaryAddress = contacts[i].address
      assertVisitor(visitBookingDetailsDto.visitors[i], contacts[i], primaryAddress)
    }
  }

  private fun assertVisitor(
    visitorDetailsDto: VisitorDetailsDto,
    contactDto: ContactWithOptionalPrisonerRelationshipDto,
    primaryAddressDto: AddressDto?,
  ) {
    assertThat(visitorDetailsDto.lastName).isEqualTo(contactDto.lastName)
    assertThat(visitorDetailsDto.dateOfBirth).isEqualTo(contactDto.dateOfBirth)
    assertThat(visitorDetailsDto.firstName).isEqualTo(contactDto.firstName)
    assertThat(visitorDetailsDto.personId).isEqualTo(contactDto.contactId)
    assertThat(visitorDetailsDto.primaryAddress).isEqualTo(primaryAddressDto)
    assertThat(visitorDetailsDto.relationshipDescription).isEqualTo(contactDto.relationshipDescription)
    assertThat(visitorDetailsDto.restrictions).isEqualTo(contactDto.restrictions)
  }

  private fun assertEvents(
    visitBookingDetailsDto: VisitBookingDetailsDto,
    events: List<EventAuditDto>,
    fullNames: List<String?>,
  ) {
    for (i in visitBookingDetailsDto.events.indices) {
      assertEvent(visitBookingDetailsDto.events[i], events[i], fullNames[i])
    }
  }

  private fun assertEvent(
    eventAuditOrchestrationDto: EventAuditOrchestrationDto,
    eventAuditDto: EventAuditDto,
    expectedActionedByFullName: String?,
  ) {
    assertThat(eventAuditOrchestrationDto.type).isEqualTo(eventAuditDto.type)
    assertThat(eventAuditOrchestrationDto.userType).isEqualTo(eventAuditDto.actionedBy.userType)
    assertThat(eventAuditOrchestrationDto.actionedByFullName).isEqualTo(expectedActionedByFullName)
    assertThat(eventAuditOrchestrationDto.text).isEqualTo(eventAuditDto.text)
    assertThat(eventAuditOrchestrationDto.applicationMethodType).isEqualTo(eventAuditDto.applicationMethodType)
    assertThat(eventAuditOrchestrationDto.createTimestamp).isEqualTo(eventAuditDto.createTimestamp)
    assertThat(eventAuditOrchestrationDto.auditAttributes.size).isEqualTo(eventAuditDto.auditAttributes.size)
    assertThat(eventAuditOrchestrationDto.auditAttributes).containsAll(eventAuditDto.auditAttributes)
  }

  private fun assertVisitNotifications(
    visitBookingDetailsDto: VisitBookingDetailsDto,
    visitNotificationEvents: List<VisitNotificationEventDto>,
  ) {
    assertThat(visitBookingDetailsDto.notifications.size).isEqualTo(visitNotificationEvents.size)
    for (i in visitBookingDetailsDto.notifications.indices) {
      assertVisitNotification(visitBookingDetailsDto.notifications[i], visitNotificationEvents[i])
    }
  }

  private fun assertVisitNotification(
    notification: VisitNotificationDto,
    visitNotificationEventDto: VisitNotificationEventDto,
  ) {
    assertThat(notification.type).isEqualTo(visitNotificationEventDto.type)
    assertThat(notification.createdDateTime).isEqualTo(visitNotificationEventDto.createdDateTime)
    assertThat(notification.additionalData).isEqualTo(visitNotificationEventDto.additionalData)
  }

  private fun callGetVisitFullDetailsByReference(
    webTestClient: WebTestClient,
    reference: String,
    authHttpHeaders: (HttpHeaders) -> Unit,
  ): WebTestClient.ResponseSpec = webTestClient.get().uri("/visits/$reference/detailed")
    .headers(authHttpHeaders)
    .exchange()
}
