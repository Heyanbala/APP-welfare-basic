package com.welfare.app.domain.model

/**
 * Lifecycle of a welfare request. Order matters — UI uses ordinal for the timeline.
 */
enum class RequestStatus(val display: String) {
    DRAFT("Draft"),
    SUBMITTED("Submitted"),
    UNDER_REVIEW("Under Review"),
    ASSIGNED("Assigned"),
    VISIT_COMPLETED("Visit Completed"),
    VERIFIED("Verified"),
    ESCALATED("Escalated");
}
