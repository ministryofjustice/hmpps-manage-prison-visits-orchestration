package uk.gov.justice.digital.hmpps.hmppsmanageprisonvisitsorchestration.dto.visit.scheduler

import com.fasterxml.jackson.annotation.JsonInclude
import io.swagger.v3.oas.annotations.media.Schema
import jakarta.validation.constraints.NotNull

@Schema(description = "Full Visitor details")
@JsonInclude(JsonInclude.Include.NON_NULL)
data class VisitorSummaryDto(
  @param:Schema(description = "Person ID (nomis) of the visitor", example = "1234", required = true)
  @field:NotNull
  val nomisPersonId: Long,

  @param:Schema(description = "Visitor's first name", example = "John", required = false)
  var firstName: String? = null,

  @param:Schema(description = "Visitor's last name", example = "Smith", required = false)
  var lastName: String? = null,

  @param:Schema(description = "Whether the visitor attended; null if not recorded", example = "false")
  val attended: Boolean? = null,
) {
  constructor(
    visitorDto: VisitVisitorDto,
  ) :
    this(
      nomisPersonId = visitorDto.nomisPersonId,
      attended = visitorDto.attended,
    )
}
