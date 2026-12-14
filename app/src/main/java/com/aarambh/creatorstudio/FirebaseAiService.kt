package com.aarambh.creatorstudio

import com.google.firebase.Firebase
import com.google.firebase.ai.type.GenerativeBackend
import com.google.firebase.ai.ai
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
}
