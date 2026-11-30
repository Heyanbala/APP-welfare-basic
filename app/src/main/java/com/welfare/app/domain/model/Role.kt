package com.welfare.app.domain.model

/** Roles supported by the welfare request system. Stored as STRING in Room. */
enum class Role { RESIDENT, CARER, COORDINATOR, SUPPORT_WORKER, REVIEWER, ADMIN;

    /** Roles that count as "staff" — their session times out after inactivity. */
    fun isStaff(): Boolean = this != RESIDENT && this != CARER
}
