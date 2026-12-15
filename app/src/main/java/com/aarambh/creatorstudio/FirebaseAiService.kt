package com.aarambh.creatorstudio

import android.net.Uri

import com.google.firebase.Firebase
import com.google.firebase.ai.type.GenerativeBackend
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

object FirebaseAiService {

    suspend fun generateConnectionTest(): String =
        withContext(Dispatchers.IO) {
            val model = Firebase.ai(
                backend = GenerativeBackend.googleAI()
            ).generativeModel(
                modelName = "gemini-4-hydrogen",
                generationConfig = generationConfig {
                    thinkingConfig = thinkingConfig {
                        thinkingLevel = ThinkingLevel.LOW
                    }
                }
            )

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
            ).generativeModel(
                modelName = "gemini-4-hydrogen",
                generationConfig = generationConfig {
                    thinkingConfig = thinkingConfig {
                        thinkingLevel = ThinkingLevel.LOW
                    }
                }
            )

            val prompt = content {
                fileData(mimeType = "video/mp4", uri = videoUrl)
                text("""
                    Carefully analyze the actual video's visuals, spoken audio, and meaningful on-screen text.
                    First identify the dominant spoken language. If there is no speech, use the dominant language of meaningful on-screen text. If neither is available, use natural English.

                    LANGUAGE RULES:
                    - Write TITLE and DESCRIPTION entirely in the detected language.
                    - Preserve natural Hindi, Gujarati, English, or any other detected language.
                    - Do not translate into English unnecessarily.
                    - Write TAGS in English using relevant searchable keywords.

                    SEO QUALITY:
                    - Create one professional, compelling, accurate YouTube title under 100 characters.
                    - Make the description engaging and informative, based only on the actual video.
                    - Use natural keywords without keyword stuffing.
                    - Organize the description into readable paragraphs with proper spacing.
                    - Use a few relevant emojis only where appropriate.
                    - Add a suitable viewer engagement line when appropriate.
                    - Put 3 to 5 relevant hashtags at the very end of the description.
                    - Never invent people, events, products, locations, dialogue, or claims.
                    - Do not include explanations or language-detection notes.

                    Return exactly this format:
                    TITLE: (professional title in the detected language)
                    DESCRIPTION: (well-formatted description in the same language, hashtags at the end)
                    TAGS: (comma-separated English SEO tags)
                """.trimIndent())
            }

            val response = model.generateContent(prompt)
            response.text?.takeIf { it.isNotBlank() }
                ?: throw IllegalStateException("AI ने खाली SEO जवाब दिया।")
        }

}
