import api.WheatherModel
import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Query

interface wheatherapi {
    @GET("/v1/current.json")
    suspend fun getwheather(
        @Query("key") apikey: String,
        @Query("q") city: String
    ): Response<WheatherModel>
}
