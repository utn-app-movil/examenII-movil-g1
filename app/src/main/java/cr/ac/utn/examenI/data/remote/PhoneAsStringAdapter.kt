package cr.ac.utn.examenI.data.remote

import com.google.gson.TypeAdapter
import com.google.gson.stream.JsonReader
import com.google.gson.stream.JsonToken
import com.google.gson.stream.JsonWriter

class PhoneAsStringAdapter : TypeAdapter<Int>() {

    override fun write(out: JsonWriter, value: Int?) {
        if (value == null || value <= 0) {
            out.nullValue()
        } else {
            out.value(value.toString())
        }
    }

    override fun read(reader: JsonReader): Int? {
        if (reader.peek() == JsonToken.NULL) {
            reader.nextNull()
            return 0
        }
        return reader.nextString().filter { it.isDigit() }.toIntOrNull() ?: 0
    }
}