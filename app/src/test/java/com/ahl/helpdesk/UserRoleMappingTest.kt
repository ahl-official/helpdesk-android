package com.ahl.helpdesk

import com.ahl.helpdesk.data.api.AhlUserProfile
import com.ahl.helpdesk.data.model.UserRole
import org.junit.Assert.assertEquals
import org.junit.Test

class UserRoleMappingTest {

    private fun mapProfileToUserRole(profile: AhlUserProfile): UserRole {
        val helpdeskAdminUids = setOf("user-vinitt", "user-tejal", "user-javed", "user-rishi-vartak")
        val isAdmin =
            profile.isHelpdeskAdmin == true ||
                    profile.uid.lowercase() in helpdeskAdminUids
        val isResolver =
            isAdmin || profile.uid == "user-amit"
        return if (isResolver) UserRole.RESOLVER else UserRole.EMPLOYEE
    }

    @Test
    fun allowlistedHelpdeskAdminsResolveToResolver() {
        for (uid in listOf("user-vinitt", "user-tejal", "user-javed", "user-rishi-vartak")) {
            val profile = AhlUserProfile(
                uid = uid,
                name = uid,
                role = if (uid == "user-javed") "member" else "admin"
            )
            assertEquals(UserRole.RESOLVER, mapProfileToUserRole(profile))
        }
    }

    @Test
    fun roshaniAndYusraResolveToEmployeeEvenIfAdmin() {
        for (uid in listOf("user-roshani", "user-yusra")) {
            val profile = AhlUserProfile(
                uid = uid,
                name = uid,
                role = "admin",
                isHelpdeskAdmin = false
            )
            assertEquals(UserRole.EMPLOYEE, mapProfileToUserRole(profile))
        }
    }

    @Test
    fun userAmitResolvesToResolver() {
        val amitProfile = AhlUserProfile(
            uid = "user-amit",
            name = "Amit Gade",
            role = "user"
        )
        assertEquals(UserRole.RESOLVER, mapProfileToUserRole(amitProfile))
    }

    @Test
    fun standardEmployeeResolvesToEmployee() {
        val empProfile = AhlUserProfile(
            uid = "user-emp-101",
            name = "Regular Employee",
            role = "employee"
        )
        assertEquals(UserRole.EMPLOYEE, mapProfileToUserRole(empProfile))
    }
}
