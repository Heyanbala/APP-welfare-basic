# Architecture

- **Language**: Kotlin 1.9
- **UI**: Jetpack Compose + Material 3
- **Architecture**: MVVM (Composable → ViewModel → Repository → Room DAO)
- **Persistence**: Room (SQLite) — single source of truth, fully offline
- **Session**: DataStore Preferences with idle-timeout for staff
- **Navigation**: Compose Navigation with a sealed `Screen` route catalog
- **State**: `StateFlow` in ViewModels + `collectAsStateWithLifecycle` in Composables
- **DI**: Manual `ServiceLocator` (no Hilt — easier for a student project to read)

## Layers

```
ui/            ← Composables + ViewModels (per role package)
   navigation/ ← Screen.kt, AppNavHost.kt (RoleGuard)
   components/ ← StatusBadge, PriorityPill, DeadlineChip
   theme/      ← Material 3 light/dark
domain/        ← Pure-Kotlin enums (Role, RequestStatus, Priority, EscalationReason)
data/
   local/      ← Room AppDatabase, entities, Converters, DatabaseSeeder
   dao/        ← Room DAOs (one per aggregate)
   repository/ ← Auth, User, Category, Request, Assignment, Audit
   session/    ← SessionManager (DataStore)
util/          ← PasswordHasher (PBKDF2), CsvExporter, DeadlineFormatter, ServiceLocator
```

## Key invariants
- Every status transition is written through `RequestRepository` in a single Room transaction
  with the corresponding `status_history` row — the audit trail can never drift from state.
- Resident edits are gated by `status == DRAFT` both in the UI (read-only banner) and the DAO
  (`deleteDraft` filters by status).
- Visit completion **requires non-blank notes** (enforced in `RequestRepository.completeVisit`).
- Escalation **requires a structured reason** (`EscalationReason` enum, "Other" requires notes).
- `RoleGuard` Composables redirect on missing/wrong role rather than crashing.
