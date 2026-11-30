# Entity-Relationship Diagram

```
users (id PK, email unique, passwordHash, passwordSalt, fullName, role, active, createdAt)
   │ 1..*
   ├──< requests (id PK, residentId FK→users, title, description, categoryId FK→categories,
   │       address, notes, preferredContact, status, priority, deadline, followUpOfId FK→requests,
   │       createdAt, submittedAt)
   │        │ 1..*
   │        ├──< status_history (id, requestId FK, fromStatus, toStatus, actingUserId FK→users, description, timestamp)
   │        ├──< assignments (id, requestId FK, workerId FK→users, assignedBy FK→users, deadline, checklistJson, assignedAt)
   │        ├──< visit_records (id, requestId FK, workerId FK→users, startedAt, completedAt, outcomeNotes)
   │        └──< reviewer_decisions (id, requestId FK, reviewerId FK→users, decision, escalationReason, notes, decidedAt)
   │
categories (id PK, name, defaultDeadlineHours, defaultPriority)
```

Indexes:
- `requests(status)`, `requests(residentId)`, `requests(deadline)`, `requests(categoryId)`
- `assignments(workerId, deadline)`
- `status_history(requestId)`, `status_history(timestamp)`

Lifecycle:
`DRAFT → SUBMITTED → UNDER_REVIEW → ASSIGNED → VISIT_COMPLETED → VERIFIED | ESCALATED`
