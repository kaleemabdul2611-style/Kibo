package com.example.data

data class ChatMessage(
    val id: Long = System.currentTimeMillis(),
    val role: String, // "user" or "assistant"
    val text: String
)

data class TaskItem(
    val id: Long = System.currentTimeMillis(),
    val title: String,
    val done: Boolean = false
)

data class NoteItem(
    val id: Long = System.currentTimeMillis(),
    val title: String,
    val content: String
)

data class MemoryItem(
    val id: Long = System.currentTimeMillis(),
    val key: String,
    val valText: String
)

data class AppMeta(
    val id: String,
    val name: String,
    val icon: String, // icon name or identifier
    val colorHex: String
)
