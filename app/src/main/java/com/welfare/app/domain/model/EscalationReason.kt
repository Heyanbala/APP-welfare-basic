package com.welfare.app.domain.model

/** Structured reasons a reviewer may escalate a case. Free-text notes also captured. */
enum class EscalationReason(val display: String) {
    SAFEGUARDING_RISK("Safeguarding risk identified"),
    INCOMPLETE_VISIT("Visit outcome incomplete"),
    REQUIRES_SPECIALIST("Requires specialist support"),
    ENVIRONMENTAL_HAZARD("Environmental hazard at address"),
    OTHER("Other (see notes)")
}
