package cr.ac.utn.examenI

import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import org.json.JSONException
import org.json.JSONObject
import retrofit2.HttpException
import java.io.IOException

suspend fun AppCompatActivity.appRequest(error: Int, action: suspend () -> Unit) {
    try {
        action()
    } catch (e: HttpException) {
        val body = e.response()?.errorBody()?.string().orEmpty()
        val message = try {
            JSONObject(body).optString("message", getString(error))
        } catch (e: JSONException) {
            getString(error)
        }
        Toast.makeText(this, message, Toast.LENGTH_LONG).show()
    } catch (e: IOException) {
        Toast.makeText(this, error, Toast.LENGTH_LONG).show()
    }
}
