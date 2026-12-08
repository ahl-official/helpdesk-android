package com.ahl.helpdesk.data.api

import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path

interface AhlApiService {

    @POST("/api/auth/login")
    suspend fun login(@Body request: LoginRequest): Response<LoginResponse>

    @POST("/api/auth/verify-otp")
    suspend fun verifyOtp(@Body request: VerifyOtpRequest): Response<VerifyOtpResponse>

    @GET("/api/auth/me")
    suspend fun getProfile(): Response<VerifyOtpResponse>

    @retrofit2.http.DELETE("/api/auth/session")
    suspend fun logout(): Response<Unit>

    @GET("/api/helpdesk/config")
    suspend fun getConfig(): Response<VoiceUpConfigResponse>

    @PUT("/api/helpdesk/config")
    suspend fun updateConfig(@Body config: VoiceUpConfigData): Response<VoiceUpConfigResponse>

    @POST("/api/helpdesk/issues")
    suspend fun createIssue(
        @Body request: CreateIssueRequest,
        @retrofit2.http.Header("x-idempotency-key") idempotencyKey: String? = null
    ): Response<AhlIssueWrapperResponse>

    @GET("/api/helpdesk/issues/my")
    suspend fun getMyIssues(): Response<AhlIssueListWrapperResponse>

    @GET("/api/helpdesk/issues/assigned")
    suspend fun getAssignedIssues(): Response<AhlIssueListWrapperResponse>

    @GET("/api/helpdesk/issues/{id}")
    suspend fun getIssueById(@Path("id") id: String): Response<AhlIssueWrapperResponse>

    @POST("/api/helpdesk/issues/{id}/assign")
    suspend fun assignIssue(@Path("id") id: String, @Body request: AssignRequest): Response<AhlIssueWrapperResponse>

    @POST("/api/helpdesk/issues/{id}/solution")
    suspend fun submitSolution(@Path("id") id: String, @Body request: SolutionRequest): Response<AhlIssueWrapperResponse>

    @POST("/api/helpdesk/issues/{id}/reject")
    suspend fun rejectSolution(@Path("id") id: String, @Body request: RejectRequest): Response<AhlIssueWrapperResponse>

    @POST("/api/helpdesk/issues/{id}/accept")
    suspend fun acceptSolution(@Path("id") id: String, @Body request: AcceptRequest): Response<AhlIssueWrapperResponse>

    @retrofit2.http.DELETE("/api/helpdesk/issues/{id}")
    suspend fun deleteIssue(@Path("id") id: String): Response<Unit>

    @POST("/api/helpdesk/device-tokens")
    suspend fun registerDeviceToken(@Body request: DeviceTokenRequest): Response<Unit>

    @retrofit2.http.HTTP(method = "DELETE", path = "/api/helpdesk/device-tokens", hasBody = true)
    suspend fun unregisterDeviceToken(@Body request: DeviceTokenRequest): Response<Unit>
}
