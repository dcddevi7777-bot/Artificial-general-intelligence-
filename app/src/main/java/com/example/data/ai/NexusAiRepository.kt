package com.example.data.ai

import android.graphics.Bitmap
import android.util.Log
import com.example.data.local.ChatMessageEntity
import com.google.firebase.Firebase
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.Content
import com.google.firebase.ai.type.content
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.withTimeout

private const val TAG = "NexusAiRepository"
private const val DEFAULT_MODEL = "gemini-3.8-flash"
private const val INFERENCE_TIMEOUT_MS = 60_000L

enum class NexusTool(
    val title: String,
    val description: String,
    val placeholder: String,
    val modes: List<String>
) {
    STUDY_HELPER(
        title = "Study Helper",
        description = "Explain concepts and practice with quizzes",
        placeholder = "Enter a topic, concept, or question (e.g., How does CRISPR work?)",
        modes = listOf("Explain Simply", "Deep Dive", "Quiz Me", "Flashcards")
    ),
    WRITING_ASSISTANT(
        title = "Writing Assistant",
        description = "Draft, rewrite, and polish your writing",
        placeholder = "Paste your draft or describe what you need to write…",
        modes = listOf("Polish & Fix", "Professional", "Concise", "Engaging")
    ),
    IDEA_GENERATOR(
        title = "Idea Generator",
        description = "Brainstorm fresh project and creative ideas",
        placeholder = "Share a domain, goal, or problem you want ideas for…",
        modes = listOf("Project Ideas", "Content Hooks", "Name Ideas", "Bold Twists")
    ),
    SUMMARIZER(
        title = "Summarizer",
        description = "Turn long notes or articles into crisp takeaways",
        placeholder = "Paste the article, transcript, or notes to summarize…",
        modes = listOf("Key Bullets", "One Paragraph", "Action Items", "Study Outline")
    ),
    CODE_HELPER(
        title = "Code Helper",
        description = "Explain code, spot bugs, and suggest fixes",
        placeholder = "Paste a code snippet or describe a bug/feature…",
        modes = listOf("Explain", "Find Bugs", "Refactor", "Write Snippet")
    ),
    TRANSLATOR(
        title = "Translator",
        description = "Natural, context-aware translations",
        placeholder = "Enter text to translate into your selected language…",
        modes = listOf("Spanish", "French", "Hindi", "Japanese")
    )
}

class NexusAiRepository {

    private val chatModel by lazy {
        Firebase.ai.generativeModel(
            modelName = DEFAULT_MODEL,
            systemInstruction = content {
                text(
                    "You are AI Nexus X, a helpful, concise, and intelligent AI companion. " +
                        "Format responses cleanly for mobile reading with clear structure."
                )
            }
        )
    }

    private val toolModel by lazy {
        Firebase.ai.generativeModel(
            modelName = DEFAULT_MODEL
        )
    }

    fun streamChatReply(
        history: List<ChatMessageEntity>,
        userPrompt: String,
        attachedBitmap: Bitmap?
    ): Flow<String> = flow {
        val chatHistoryContents: List<Content> = history
            .filter { it.text.isNotBlank() }
            .takeLast(20)
            .map { msg ->
                content(role = if (msg.isFromUser) "user" else "model") {
                    text(msg.text)
                }
            }

        val chat = chatModel.startChat(history = chatHistoryContents)
        val outgoing = content("user") {
            if (attachedBitmap != null) {
                image(attachedBitmap)
            }
            text(userPrompt.ifBlank { "Describe and analyze this image." })
        }

        val accumulated = StringBuilder()
        try {
            withTimeout(INFERENCE_TIMEOUT_MS) {
                chat.sendMessageStream(outgoing).collect { chunk ->
                    val piece = chunk.text.orEmpty()
                    if (piece.isNotEmpty()) {
                        accumulated.append(piece)
                        emit(accumulated.toString())
                    }
                }
            }
            if (accumulated.isBlank()) {
                throw IllegalStateException("Gemini returned an empty response.")
            }
        } catch (e: TimeoutCancellationException) {
            Log.e(TAG, "Chat generation timed out", e)
            throw IllegalStateException("Request timed out after 60 seconds. Please try again.", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "Chat generation failed", e)
            throw e
        }
    }

    fun streamToolResult(
        tool: NexusTool,
        mode: String,
        userInput: String
    ): Flow<String> = flow {
        val prompt = buildToolPrompt(tool, mode, userInput)
        val accumulated = StringBuilder()
        try {
            withTimeout(INFERENCE_TIMEOUT_MS) {
                toolModel.generateContentStream(prompt).collect { chunk ->
                    val piece = chunk.text.orEmpty()
                    if (piece.isNotEmpty()) {
                        accumulated.append(piece)
                        emit(accumulated.toString())
                    }
                }
            }
            if (accumulated.isBlank()) {
                throw IllegalStateException("Gemini returned an empty response.")
            }
        } catch (e: TimeoutCancellationException) {
            Log.e(TAG, "Tool generation timed out", e)
            throw IllegalStateException("Request timed out after 60 seconds. Please try again.", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "Tool generation failed", e)
            throw e
        }
    }

    private fun buildToolPrompt(tool: NexusTool, mode: String, userInput: String): String {
        val trimmed = userInput.trim()
        return when (tool) {
            NexusTool.STUDY_HELPER ->
                "You are an expert tutor. Mode: $mode. Help the user master the following topic or question. " +
                    "Use clear sections and examples.\n\nTopic:\n$trimmed"
            NexusTool.WRITING_ASSISTANT ->
                "You are a skilled editor and writer. Style requested: $mode. " +
                    "Improve or draft the text below while preserving the user's intent.\n\nInput:\n$trimmed"
            NexusTool.IDEA_GENERATOR ->
                "You are a creative strategist. Focus: $mode. Generate 5-7 distinct, actionable, " +
                    "high-impact ideas with a brief rationale for each.\n\nPrompt:\n$trimmed"
            NexusTool.SUMMARIZER ->
                "You are a concise analyst. Output format: $mode. Summarize the following content " +
                    "accurately without inventing facts.\n\nContent:\n$trimmed"
            NexusTool.CODE_HELPER ->
                "You are a senior software engineer. Task: $mode. Provide clear, accurate guidance " +
                    "and clean code.\n\nInput:\n$trimmed"
            NexusTool.TRANSLATOR ->
                "Translate the text below naturally and accurately into $mode. " +
                    "Provide the translation first, followed by brief pronunciation or tone notes if helpful.\n\nText:\n$trimmed"
        }
    }
}
