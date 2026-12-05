# VoiceUp – Simplified API Specification

## 1. Authentication API (`/api/v1/auth`)

### POST `/api/v1/auth/login`
**Request:**
```json
{
  "email": "employee@company.com",
  "password": "password"
}
```
**Response (200 OK):**
```json
{
  "token": "jwt_token_string",
  "user": {
    "id": "USR-101",
    "name": "Jane Doe",
    "email": "jane.doe@company.com",
    "role": "EMPLOYEE",
    "employeeId": "EMP-9021"
  }
}
```

---

## 2. Issues API (`/api/v1/issues`)

### GET `/api/v1/issues/my-issues`
Returns open and closed issues raised by the authenticated user.

### GET `/api/v1/issues/assigned`
Returns issues assigned to the authenticated Resolver.

### POST `/api/v1/issues`
**Request:**
```json
{
  "type": "WORK",
  "linkedTaskId": "TSK-8821",
  "description": "Sprint deadline for auth module is unrealistic due to third party API delays.",
  "photoUrl": null
}
```

### POST `/api/v1/issues/{id}/messages`
Send chat message in issue thread.

### POST `/api/v1/issues/{id}/solution`
Submit or revise a proposed solution (Resolver only).

### POST `/api/v1/issues/{id}/reject-solution`
Reject proposed solution (Creator only). Mandatory payload: `rejectionReason`.

### POST `/api/v1/issues/{id}/close`
Confirm solution and close issue (Creator only).

---

## 3. External Task Manager API (`/api/v1/tasks`)

### GET `/api/v1/tasks/assigned`
Returns list of assigned work tasks for selection in "Raise Issue".
