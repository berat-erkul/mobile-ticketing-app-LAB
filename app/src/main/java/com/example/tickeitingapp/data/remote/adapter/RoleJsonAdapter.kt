package com.example.tickeitingapp.data.remote.adapter

import com.google.gson.*
import java.lang.reflect.Type

class RoleJsonAdapter : JsonDeserializer<String>, JsonSerializer<String> {
    override fun deserialize(
        json: JsonElement,
        typeOfT: Type,
        context: JsonDeserializationContext
    ): String {
        return when {
            json.isJsonPrimitive -> json.asString
            json.isJsonObject -> {
                val obj = json.asJsonObject
                obj.get("description")?.asString
                    ?: obj.get("role")?.asString
                    ?: obj.get("roleName")?.asString
                    ?: "EMPLOYEE"
            }
            else -> "EMPLOYEE"
        }
    }

    override fun serialize(
        src: String,
        typeOfSrc: Type,
        context: JsonSerializationContext
    ): JsonElement {
        // The backend RoleDTODeserializer uses node.asText()
        // which only works for primitives, not objects!
        // The database requires exact case match: "Admin", "Manager", "Employee"
        return JsonPrimitive(src)
    }
}
