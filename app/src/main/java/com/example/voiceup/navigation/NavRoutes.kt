package com.example.voiceup.navigation

object NavRoutes {
    const val SIGN_IN = "sign_in"

    const val EMPLOYEE_HOME = "employee_home"
    const val RESOLVER_HOME = "resolver_home"

    const val RAISE_ISSUE = "raise_issue"
    const val SUBMISSION_SUCCESS = "submission_success/{issueId}"

    const val MY_ISSUES = "my_issues"
    const val ASSIGNED_ISSUES = "assigned_issues"

    const val ISSUE_DETAIL = "issue_detail/{issueId}"
    const val PROVIDE_SOLUTION = "provide_solution/{issueId}"

    const val PROFILE = "profile"
    const val NOTIFICATIONS = "notifications"

    fun createSubmissionSuccessRoute(issueId: String): String = "submission_success/$issueId"
    fun createIssueDetailRoute(issueId: String): String = "issue_detail/$issueId"
    fun createProvideSolutionRoute(issueId: String): String = "provide_solution/$issueId"
}
