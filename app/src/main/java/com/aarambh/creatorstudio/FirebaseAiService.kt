package com.aarambh.creatorstudio

import android.net.Uri

import com.google.firebase.Firebase
import com.google.firebase.ai.type.GenerativeBackend
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.content
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

object FirebaseAiService {

    suspend fun generateConnectionTest(): String =
        withContext(Dispatchers.IO) {
            val model = Firebase.ai(
                backend = GenerativeBackend.googleAI()
            ).generativeModel("gemini-4-hydrogen")

            val response = model.generateContent(
                "नमस्ते! KHUSHAL BLOG ऐप के AI कनेक्शन की जाँच करो। केवल लिखो: AI CONNECTION SUCCESSFUL"
            )

            response.text?.takeIf { it.isNotBlank() }
                ?: "AI से खाली जवाब मिला।"
        }


    suspend fun generateVideoSeo(videoUrl: String): String =
        withContext(Dispatchers.IO) {
            val videoUri = Uri.parse(videoUrl.trim())
            val allowedHosts = setOf(
                "youtube.com",
                "www.youtube.com",
                "m.youtube.com",
                "youtu.be",
                "www.youtu.be"
            )
            require(
                videoUri.scheme in setOf("https", "http") &&
                    videoUri.host?.lowercase() in allowedHosts
            ) {
                "सही YouTube वीडियो लिंक दें।"
            }

            val model = Firebase.ai(
                backend = GenerativeBackend.googleAI()
            ).generativeModel("gemini-4-hydrogen")

            val prompt = content {
                fileData(mimeType = "video/mp4", uri = videoUrl)
                text("""
                    Analyze the actual video, including its visuals and audio.
                    Generate YouTube SEO metadata based only on the video content.
                    Do not invent events, products, people, or claims.

                    Return exactly this format:
                    TITLE: (one compelling, accurate title)
                    DESCRIPTION: (engaging YouTube description with relevant keywords)
                    TAGS: (comma-separated relevant tags)

                    Keep the title concise and suitable for YouTube.
                """.trimIndent())
            }

            val response = model.generateContent(prompt)
            response.text?.takeIf { it.isNotBlank() }
                ?: throw IllegalStateException("AI ने खाली SEO जवाब दिया।")
        }

}
