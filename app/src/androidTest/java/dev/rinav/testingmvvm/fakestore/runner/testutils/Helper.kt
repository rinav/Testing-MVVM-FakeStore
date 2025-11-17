package dev.rinav.testingmvvm.fakestore.runner.testutils

import java.io.InputStreamReader
import java.nio.charset.StandardCharsets

object Helper {
    // Helper function to read JSON from resources
    fun readFileResource(fileName: String): String {
        val stream = Helper::class.java.getResourceAsStream(fileName)
            ?: throw IllegalArgumentException("Resource not found: $fileName")

        return stream.use { input ->
            InputStreamReader(input, StandardCharsets.UTF_8).use { reader ->
                reader.readText()
            }
        }
    }
}

