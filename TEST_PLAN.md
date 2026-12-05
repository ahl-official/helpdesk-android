# VoiceUp – Simplified Test Plan & Mandatory Scenarios

## 1. Security & Authorization Scenarios
1. **Employee Isolation:** Employee 1 cannot view Employee 2's issues.
2. **Resolver Scope:** Resolvers can view only assigned issues or issues they personally raised.
3. **Conflict of Interest:** Resolvers cannot resolve their own personal issues.
4. **Creator-Only Closure:** Resolvers calling close APIs are rejected. ONLY the creator can close an issue (`Yes, Solved`).
5. **No Auto-Closure:** Task completion or resolution submission does not auto-close an issue.

## 2. Simplified Workflow Scenarios
1. **Single-Page Raise Issue:** Select issue type (`Work`, `HR`, `Other`), select optional task for Work, enter description -> `Submit Issue` -> navigate to Submission Success.
2. **Title Generation:** Verify short title is auto-generated from 1st line of description.
3. **Solution Review & Acceptance:** Creator opens issue with solution -> taps `Yes, Solved` -> confirms -> issue closes.
4. **Solution Rejection:** Creator opens issue with solution -> taps `Not Solved` -> enters mandatory reason -> issue status changes to `Not solved` -> resolver receives update to submit revised solution.
5. **My Issues Tabs:** Verify switching between `Open` and `Closed` tabs displays accurate issues and status chips.
