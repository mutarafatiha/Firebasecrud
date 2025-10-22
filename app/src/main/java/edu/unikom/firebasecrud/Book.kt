package edu.mutiarafatiha.firebasecrud

import com.google.firebase.firestore.PropertyName
import java.io.Serializable

data class Book(
    val id: String = "",
    val title: String = "",
    val author: String = "",
    val description: String = "",
    val genre: String = "",
    val publishYear: Int = 0,
    val imageUrl: String = "",
    val rating: Float = 0.0f,
    val available: Boolean = true,
    val dateAdded: Long = System.currentTimeMillis()
) : Serializable {
    
    // Constructor tanpa parameter untuk Firebase
    constructor() : this("", "", "", "", "", 0, "", 0.0f, true, System.currentTimeMillis())
    
    // Method untuk mendapatkan tahun dalam format string
    fun getYearString(): String {
        return if (publishYear > 0) publishYear.toString() else "Unknown"
    }
    
    // Method untuk mendapatkan status ketersediaan  
    fun getAvailabilityText(): String {
        return if (available) "Available" else "Borrowed"
    }
} 