package com.ahl.helpdesk

import com.ahl.helpdesk.data.api.AhlUserProfile
import com.ahl.helpdesk.data.model.UserRole
import org.junit.Assert.assertEquals
import org.junit.Test

class UserRoleMappingTest {

    private fun mapProfileToUserRole(profile: AhlUserProfile): UserRole {
        val isAdmin =
            !profile.uid.equals("user-vinitt", ignoreCase = true) &&
                    (profile.isHelpdeskAdmin == true ||
                            profile.isVoiceupAdmin == true ||
                            profile.role.equals("admin", ignoreCase = true))
        val isResolver =
            isAdmin || profile.uid == "user-amit"
        return if (isResolver) UserRole.RESOLVER else UserRole.EMPLOYEE
    }

    @Test
    fun nonVinittAdminResolvesToResolver() {
        val adminProfile = AhlUserProfile(
            uid = "user-admin-1",
            name = "Test Admin",
            role = "admin",
            isHelpdeskAdmin = true
        )
        assertEquals(UserRole.RESOLVER, mapProfileToUserRole(adminProfile))
    }

    @Test
    fun userVinittAlwaysResolvesToEmployeeEvenIfAdmin() {
        val vinittProfile = AhlUserProfile(
            uid = "user-vinitt",
            name = "Vinitt",
            role = "admin",
            isHelpdeskAdmin = true,
            isVoiceupAdmin = true
        )
        assertEquals(UserRole.EMPLOYEE, mapProfileToUserRole(vinittProfile))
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
