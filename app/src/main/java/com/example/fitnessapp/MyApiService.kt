package com.example.fitnessapp
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.HTTP
import retrofit2.http.POST
import retrofit2.http.Query

interface MyApiService {
    @POST("login.php")
    suspend fun login(@Body request: LoginRequest): Response<LoginResponse>

    @POST("register.php")
    suspend fun register(@Body request: SignUpRequest): Response<SignUpResponse>

    @POST("logout.php")
    suspend fun logout(@Body request: LogoutRequest): Response<LogoutResponse>

    @POST("profile.php")
    suspend fun updateProfile(@Body request: UpdateProfileRequest): Response<UpdateProfileResponse>

    @GET("user_targets.php")
    suspend fun getCurrentTarget(
        @Query("user_id") userId: Int
    ): Response<TargetResponse>

    @GET("user_running.php")
    suspend fun getRunningByDateRange(
        @Query("user_id") userId: Int,
        @Query("start_date") startDate: String,
        @Query("end_date") endDate: String
    ): Response<RunningResponse>

    @GET("user_cycling.php")
    suspend fun getCyclingByDateRange(
        @Query("user_id") userId: Int,
        @Query("start_date") startDate: String,
        @Query("end_date") endDate: String
    ): Response<CyclingResponse>

    @GET("user_weightlifting.php")
    suspend fun getWeightliftingByDateRange(
        @Query("user_id") userId: Int,
        @Query("start_date") startDate: String,
        @Query("end_date") endDate: String
    ): Response<WeightliftingResponse>

    @POST("user_targets.php")
    suspend fun createTarget(
        @Body request: CreateTargetRequest
    ): Response<ApiResponse>

    @POST("user_running.php")
    suspend fun createRunningRecord(
        @Body record: RunningRecord
    ): Response<ApiResponse>

    @POST("user_cycling.php")
    suspend fun createCyclingRecord(
        @Body record: CyclingRecord
    ): Response<ApiResponse>

    @POST("user_weightlifting.php")
    suspend fun createWeightliftingRecord(
        @Body record: WeightliftingRecord
    ): Response<ApiResponse>

    @GET("user_running.php")
    suspend fun getRunningRecords(
        @Query("user_id") userId: Int
    ): Response<RunningResponse>

    @GET("user_cycling.php")
    suspend fun getCyclingRecords(
        @Query("user_id") userId: Int
    ): Response<CyclingResponse>

    @GET("user_weightlifting.php")
    suspend fun getWeightliftingRecords(
        @Query("user_id") userId: Int
    ): Response<WeightliftingResponse>

    @HTTP(method = "DELETE", path = "user_running.php", hasBody = true)
    suspend fun deleteRunningRecord(@Body request: DeleteRecordRequest): Response<ApiResponse>

    @HTTP(method = "DELETE", path = "user_cycling.php", hasBody = true)
    suspend fun deleteCyclingRecord(@Body request: DeleteRecordRequest): Response<ApiResponse>

    @HTTP(method = "DELETE", path = "user_weightlifting.php", hasBody = true)
    suspend fun deleteWeightliftingRecord(@Body request: DeleteRecordRequest): Response<ApiResponse>
}