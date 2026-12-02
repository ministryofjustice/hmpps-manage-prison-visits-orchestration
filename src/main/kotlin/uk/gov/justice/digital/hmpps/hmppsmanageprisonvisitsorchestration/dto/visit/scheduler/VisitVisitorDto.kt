package uk.gov.justice.digital.hmpps.hmppsmanageprisonvisitsorchestration.dto.visit.scheduler

import com.fasterxml.jackson.annotation.JsonInclude
import io.swagger.v3.oas.annotations.media.Schema

@JsonInclude(JsonInclude.Include.NON_NULL)
@Schema(description = "Visitor on a visit")
data class VisitVisitorDto(
  @param:Schema(description = "Person ID (NOMIS) of the visitor", example = "1234", required = true)
  val nomisPersonId: Long,
  @param:Schema(description = "Whether the visitor is the contact for the visit", example = "true")
  val visitContact: Boolean?,
  @param:Schema(description = "Whether the visitor attended, if recorded", example = "false")
  val attended: Boolean? = null,
)
