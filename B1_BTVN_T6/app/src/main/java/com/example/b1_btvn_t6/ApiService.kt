package com.example.b1_btvn_t6

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.*
import okhttp3.OkHttpClient

internal data class ApiSubtask(val title: String, val done: Boolean)
internal data class ApiTask(
    val id: Int? = null,
    val title: String,
    val note: String = "",
    val category: String,
    val date: String = "",
    val time: String = "",
    val priority: String = "medium",
    val remind: Boolean = true,
    val done: Boolean = false,
    val subtasks: List<ApiSubtask> = emptyList()
)

internal fun ApiTask.toUi() = UiTask(
    id = requireNotNull(id), title = title,
    category = if (category == "study") "Học tập" else "Cuộc sống",
    time = time, done = done, note = note,
    priority = if (priority == "high") "Gấp" else "Ưu tiên vừa",
    subtasks = subtasks.orEmpty().map { UiSubtask(it.title, it.done) },
    date = date, remind = remind
)

internal fun UiTask.toApi() = ApiTask(
    id = id.takeIf { it > 0 }, title = title, note = note,
    category = if (category == "Học tập") "study" else "life",
    date = date, time = time, priority = if (priority == "Gấp") "high" else "medium",
    remind = remind, done = done,
    subtasks = subtasks.map { ApiSubtask(it.title, it.done) }
)

internal interface ApiService {
    @GET("mock/teach/tasks")
    suspend fun getTasks(): List<ApiTask>
    @GET("mock/teach/tasks/{id}")
    suspend fun getTask(@Path("id") id: Int): ApiTask
    @POST("mock/teach/tasks")
    suspend fun createTask(@Body task: ApiTask): ApiTask
    @PATCH("mock/teach/tasks/{id}")
    suspend fun updateTask(@Path("id") id: Int, @Body task: ApiTask): retrofit2.Response<okhttp3.ResponseBody>
    @DELETE("mock/teach/tasks/{id}")
    suspend fun deleteTask(@Path("id") id: Int): retrofit2.Response<okhttp3.ResponseBody>
}

internal object TodoApi {
    val service: ApiService by lazy {
        val client = OkHttpClient.Builder().addInterceptor { chain ->
            chain.proceed(chain.request().newBuilder()
                .header("Authorization", "Bearer TuanTruong-uth-student")
                .build())
        }.build()
        Retrofit.Builder()
            .baseUrl("https://share.tryapps.store/")
            .client(client)
            .addConverterFactory(GsonConverterFactory.create())
            .build().create(ApiService::class.java)
    }
}

internal fun retrofit2.Response<okhttp3.ResponseBody>.requireSuccess() {
    body()?.close()
    errorBody()?.close()
    if (!isSuccessful) throw retrofit2.HttpException(this)
}
