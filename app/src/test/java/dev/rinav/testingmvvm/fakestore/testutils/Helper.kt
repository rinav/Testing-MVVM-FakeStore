package dev.rinav.testingmvvm.fakestore.testutils

import java.io.InputStreamReader
import java.nio.charset.StandardCharsets

object Helper {
    fun readFileResource1(fileName: String): String {
        val inputStream = Helper::class.java.getResourceAsStream(fileName)
        val builder = StringBuilder()
        val reader = InputStreamReader(inputStream, "UTF-8")
        reader.readLines().forEach { builder.append(it) }
        return builder.toString()
    }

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

