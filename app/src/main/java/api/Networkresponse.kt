package api
// T refers to the wheather model

sealed class Networkresponse<out T> {
    data class Success<out T>(val data :T) : Networkresponse<T>()
    data class Error(val message : String) : Networkresponse<Nothing>()
    object Loading : Networkresponse<Nothing>()
}