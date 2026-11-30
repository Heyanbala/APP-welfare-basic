package com.welfare.app.data.local

import androidx.room.TypeConverter
import com.welfare.app.data.local.entity.ReviewerDecisionEntity
import com.welfare.app.domain.model.EscalationReason
import com.welfare.app.domain.model.PreferredContact
import com.welfare.app.domain.model.Priority
import com.welfare.app.domain.model.RequestStatus
import com.welfare.app.domain.model.Role

/** Room TypeConverters for our enums. Storing names (not ordinals) so reorderings are safe. */
class Converters {
    @TypeConverter fun roleToString(r: Role): String = r.name
    @TypeConverter fun stringToRole(s: String): Role = Role.valueOf(s)

    @TypeConverter fun statusToString(s: RequestStatus): String = s.name
    @TypeConverter fun stringToStatus(s: String): RequestStatus = RequestStatus.valueOf(s)

    @TypeConverter fun priorityToString(p: Priority): String = p.name
    @TypeConverter fun stringToPriority(s: String): Priority = Priority.valueOf(s)

    @TypeConverter fun contactToString(c: PreferredContact): String = c.name
    @TypeConverter fun stringToContact(s: String): PreferredContact = PreferredContact.valueOf(s)

    @TypeConverter fun escalationToString(e: EscalationReason?): String? = e?.name
    @TypeConverter fun stringToEscalation(s: String?): EscalationReason? = s?.let(EscalationReason::valueOf)

    @TypeConverter fun decisionToString(d: ReviewerDecisionEntity.Decision): String = d.name
    @TypeConverter fun stringToDecision(s: String): ReviewerDecisionEntity.Decision = ReviewerDecisionEntity.Decision.valueOf(s)
}
