package com.example.voiceup.data.repository

import com.example.voiceup.data.model.ResolverType
import com.example.voiceup.data.model.User
import com.example.voiceup.data.model.UserRole
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

object MockAuthRepository {
    val sampleUsers = listOf(
        User(
            id = "USR-101",
            employeeId = "EMP-9021",
            name = "Jane Doe",
            email = "jane.doe@company.com",
            role = UserRole.EMPLOYEE,
            designation = "Software Engineer",
            department = "Engineering"
        ),
        User(
            id = "USR-102",
            employeeId = "EMP-9022",
            name = "John Smith",
            email = "john.smith@company.com",
            role = UserRole.EMPLOYEE,
            designation = "Product Designer",
            department = "Design"
        ),
        User(
            id = "USR-201",
            employeeId = "EMP-8001",
            name = "Sarah Jenkins",
            email = "sarah.jenkins@company.com",
            role = UserRole.RESOLVER,
            designation = "Senior HR Lead",
            department = "Human Resources",
            resolverType = ResolverType.HR
        ),
        User(
            id = "USR-203",
            employeeId = "EMP-8003",
            name = "Alex Rivera",
            email = "alex.rivera@company.com",
            role = UserRole.RESOLVER,
            designation = "Project Lead",
            department = "Engineering",
            resolverType = ResolverType.TASK_COORDINATOR
        )
    )

    private val _currentUser = MutableStateFlow<User?>(sampleUsers[0]) // Default: Employee Jane Doe
    val currentUser: StateFlow<User?> = _currentUser.asStateFlow()

    fun switchUser(userId: String) {
        val found = sampleUsers.firstOrNull { it.id == userId }
        if (found != null) {
            _currentUser.value = found
        }
    }

    fun logout() {
        _currentUser.value = null
    }

    fun login(email: String): Boolean {
        val found = sampleUsers.firstOrNull { it.email.equals(email, ignoreCase = true) }
        return if (found != null) {
            _currentUser.value = found
            true
        } else {
            _currentUser.value = sampleUsers[0]
            true
        }
    }
}
