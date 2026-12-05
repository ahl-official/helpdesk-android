package com.example.voiceup.data.model

enum class UserRole {
    EMPLOYEE,
    RESOLVER
}

enum class ResolverType {
    HR,
    TASK_COORDINATOR
}

data class User(
    val id: String,
    val employeeId: String,
    val name: String,
    val email: String,
    val role: UserRole,
    val designation: String,
    val department: String,
    val resolverType: ResolverType? = null,
    val avatarUrl: String? = null
)
