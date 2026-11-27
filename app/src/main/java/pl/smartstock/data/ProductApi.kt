package pl.smartstock.data

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.GET
import retrofit2.http.Headers
import retrofit2.http.Path

data class ApiProduct(val product_name: String?, val product_name_pl: String?)
data class ApiResponse(val status: Int, val product: ApiProduct?)

interface ProductApi {
    @Headers("User-Agent: SmartStock/1.0 (https://github.com/Ksyn777/SmartStock)")
    @GET("api/v2/product/{code}?fields=product_name,product_name_pl")
    suspend fun findProduct(@Path("code") code: String): ApiResponse
}

fun createProductApi(): ProductApi {
    return Retrofit.Builder()
        .baseUrl("https://world.openfoodfacts.org/")
        .addConverterFactory(GsonConverterFactory.create())
        .build()
        .create(ProductApi::class.java)
}
