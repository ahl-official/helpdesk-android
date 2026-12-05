# VoiceUp – Persistent Development Instructions for Coding Agents

## Core Principles (Simplified Version)
1. **Never alter non-negotiable business rules:**
   - ONLY the original creator can accept/close their issue (`Yes, Solved`). No resolver, admin, or auto-closure.
   - ONLY 2 roles exist: `Employee` and `Resolver`. (Superior role and Escalation removed).
   - Everyone (`Employee` and `Resolver`) can raise personal issues in "My Issues".
   - Nobody can resolve their own issue (Conflict of Interest).
   - Task completion does NOT auto-close issues, and vice versa.

2. **UI & Usability Standards:**
   - Extremely simple, large buttons (56–64dp height), minimum text, clear everyday English.
   - Single-page Raise Issue form (`Work`, `HR`, `Other`).
   - 10 core screens max. Reusable bottom sheets for confirmation and rejection.
   - Architecture: MVVM + Unidirectional Data Flow (StateFlow + Compose).

3. **Required Reading on Context Reset:**
   - `VOICEUP_REQUIREMENTS.md`
   - `design.md`
   - `VOICEUP_PROGRESS.md`
   - `UI_SCREEN_MAP.md`
   - `API_CONTRACT.md`
   - `TEST_PLAN.md`

4. **Quality & Build Verification:**
   - Run `gradle_build("assembleDebug")` after significant changes to ensure zero compilation errors.
   - Touch targets must meet 48×48dp minimum size.
