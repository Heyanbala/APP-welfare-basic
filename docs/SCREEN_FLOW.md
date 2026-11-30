# Screen flow

```
Splash ─┬─ no session ─► Onboarding ─► Login ─► Register
        └─ session ──── Role router
                           ├─ RESIDENT/CARER  → ResidentHome → RequestEditor / RequestDetail
                           ├─ COORDINATOR     → CoordinatorInbox ─► BulkAssign / OverdueQueue / RequestDetail
                           ├─ SUPPORT_WORKER  → WorkerVisits  ─► RequestDetail / WorkerComplete
                           ├─ REVIEWER        → ReviewerQueue ─► ReviewerDecide
                           └─ ADMIN           → AdminHome ─► Users / Categories / Audit (CSV export)
```

Settings (sign out) is reachable from every role's home screen.
