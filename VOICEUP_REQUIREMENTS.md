# VoiceUp – Simplified Application Requirements

## 1. Overview
VoiceUp is a basic, highly accessible employee issue-reporting application designed for employees who may have limited smartphone experience.
- **Primary Objective:** Extremely simple issue reporting, high legibility, transparent conversation, and creator-controlled resolution closure.
- **Target Experience:** Zero training required, minimum text, large buttons (56–64dp), everyday English, 120 FPS fluid performance.

## 2. Roles & Access Control
There are exactly 2 user roles:
1. **Employee:** Can raise personal issues, view "My Issues" (Open/Closed), receive solutions, accept ("Yes, Solved") or reject ("Not Solved") solutions, and chat with resolvers.
2. **Resolver:** Combined role for HR and Task Coordinators. Resolvers receive assigned issues, chat, and submit solutions. Resolvers also have full access to "My Issues" to raise their own personal issues.

### Non-Negotiable Rules:
- **Creator-Only Closure:** ONLY the original issue creator can close their issue ("Yes, Solved"). No resolver or administrative override, no auto-closure.
- **Conflict-of-Interest Protection:** Nobody can resolve or be assigned to their own issue.
- **Role Isolation:** Employees see ONLY their own issues. Resolvers see assigned issues + their own personal issues.
- **Role Determination:** Backend-driven (no production role selection).

## 3. Core Workflow & Screens
The application is consolidated into 10 core screens:
1. **Login:** Simple email/password sign-in.
2. **Employee Home:** Greeting, Large "Raise Issue" button, Large "My Issues" button, Solution Review Card (if solution available), Notification Bell icon.
3. **Raise Issue:** Single-page screen. Issue type (`Work`, `HR`, `Other`), optional linked task (if `Work`), description text, optional photo attachment. Auto-generates short title from 1st line of description.
4. **Issue Submitted:** Animated checkmark, "Issue Submitted", reference ID, and "Done" button.
5. **My Issues:** 2 tabs (`Open`, `Closed`). Displays short title, current status chip, and date.
6. **Issue Details & Solution Review:** Conversation thread showing original issue, resolver replies, message field. When a solution is available, shows large `Yes, Solved` and `Not Solved` buttons.
7. **Resolver Home:** Greeting, Pending issue count, Closed issue count, Issues requiring attention list, "Raise My Issue" button.
8. **Assigned Issues:** Queue of assigned issues requiring resolver attention.
9. **Provide Solution:** Solution input field + optional photo attachment -> `Send Solution` button.
10. **Profile:** Name, Employee ID, Language option, Change Password, Help, Logout.

## 4. Status Lifecycle
- `New`: Newly submitted, pending resolver acknowledgment.
- `In progress`: Resolver is investigating/chatting.
- `Solution received`: Resolver submitted a proposed solution (awaiting employee review).
- `Not solved`: Employee rejected the solution with mandatory feedback.
- `Closed`: Employee confirmed resolution ("Yes, Solved").

## 5. Non-Negotiable Business Rules Summary
- No Superior role or escalation system.
- No confidential recipient selection or multi-step forms.
- Rejection requires mandatory feedback, keeps issue open, and requests a revised solution from resolver.
- Task completion does not auto-close issues; issue closure does not complete tasks.
