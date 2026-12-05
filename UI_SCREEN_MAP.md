# VoiceUp – Simplified UI Screen Mapping

This document maps the 10 consolidated core screens to their native Jetpack Compose targets.

| Core Screen # | Screen Name | Compose Target File / Composable | Primary User Role |
|---|---|---|---|
| 1 | Login Screen | `ui/auth/SignInScreen.kt` | All Users |
| 2 | Employee Home | `ui/employee/EmployeeHomeScreen.kt` | Employee |
| 3 | Raise Issue (Single-page) | `ui/grievance/RaiseIssueScreen.kt` | All Users |
| 4 | Issue Submitted | `ui/grievance/SubmissionSuccessScreen.kt` | All Users |
| 5 | My Issues (Open / Closed) | `ui/employee/MyIssuesScreen.kt` | All Users (Personal Issues) |
| 6 | Issue Details & Solution Review | `ui/grievance/IssueDetailScreen.kt` | Creator / Resolver |
| 7 | Resolver Home | `ui/resolver/ResolverHomeScreen.kt` | Resolver |
| 8 | Assigned Issues | `ui/resolver/AssignedQueueScreen.kt` | Resolver |
| 9 | Provide Solution | `ui/resolver/ProvideSolutionScreen.kt` | Resolver |
| 10 | Profile | `ui/profile/ProfileScreen.kt` | All Users |

### Reusable Bottom Sheets & Dialogs:
- `ClosureConfirmationSheet.kt` – Triggered when creator taps `Yes, Solved`.
- `RejectionSheet.kt` – Triggered when creator taps `Not Solved` (asks "What is still wrong?").
