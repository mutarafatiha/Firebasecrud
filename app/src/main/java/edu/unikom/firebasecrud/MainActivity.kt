package edu.mutiarafatiha.firebasecrud

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.SearchView
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.floatingactionbutton.FloatingActionButton
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import android.widget.LinearLayout

class MainActivity : AppCompatActivity() {
    
    private lateinit var firestore: FirebaseFirestore
    private lateinit var bookAdapter: BookAdapter
    private var allBooks = mutableListOf<Book>()
    
    // Views
    private lateinit var searchView: SearchView
    private lateinit var recyclerView: RecyclerView
    private lateinit var emptyStateLayout: LinearLayout
    private lateinit var tvTotalBooks: TextView
    private lateinit var tvAvailableBooks: TextView
    private lateinit var fabAddBook: FloatingActionButton
    private lateinit var progressBar: ProgressBar
    
    companion object {
        private const val TAG = "MainActivity"
    }
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
        
        Log.d(TAG, "MainActivity started")
        
        firestore = FirebaseFirestore.getInstance()
        Log.d(TAG, "Firestore instance created")
        
        initViews()
        setupRecyclerView()
        setupSearchView()
        setupListeners()
        
        loadBooks()
    }
    
    private fun initViews() {
        searchView = findViewById(R.id.searchView)
        recyclerView = findViewById(R.id.recyclerView)
        emptyStateLayout = findViewById(R.id.emptyStateLayout)
        tvTotalBooks = findViewById(R.id.tvTotalBooks)
        tvAvailableBooks = findViewById(R.id.tvAvailableBooks)
        fabAddBook = findViewById(R.id.fabAddBook)
        progressBar = findViewById(R.id.progressBar)
    }
    
    private fun setupRecyclerView() {
        bookAdapter = BookAdapter(
            books = allBooks,
            onBookClick = { book ->
                // Bisa ditambahkan detail view nanti
                Toast.makeText(this, "Clicked: ${book.title}", Toast.LENGTH_SHORT).show()
            },
            onEditClick = { book ->
                val intent = Intent(this, AddEditBookActivity::class.java)
                intent.putExtra("book", book)
                startActivity(intent)
            },
            onDeleteClick = { book ->
                showDeleteConfirmation(book)
            }
        )
        
        recyclerView.apply {
            layoutManager = LinearLayoutManager(this@MainActivity)
            adapter = bookAdapter
        }
    }
    
    private fun setupSearchView() {
        searchView.setOnQueryTextListener(object : SearchView.OnQueryTextListener {
            override fun onQueryTextSubmit(query: String?): Boolean {
                return false
            }
            
            override fun onQueryTextChange(newText: String?): Boolean {
                filterBooks(newText ?: "")
                return true
            }
        })
    }
    
    private fun setupListeners() {
        fabAddBook.setOnClickListener {
            startActivity(Intent(this, AddEditBookActivity::class.java))
        }
    }
    
    private fun loadBooks() {
        Log.d("MainActivity", "🔄 Starting to load books...")
        showLoading(true)
        
        // Test manual connection first
        testFirebaseConnection()
        
        firestore.collection("books")
            // .orderBy("dateAdded", Query.Direction.DESCENDING) // Temporary comment out
            .addSnapshotListener { snapshots, e ->
                if (e != null) {
                    Log.e("MainActivity", "❌ Error listening for documents: ${e.message}", e)
                    showLoading(false)
                    return@addSnapshotListener
                }

                Log.d("MainActivity", "✅ Firebase connection successful!")
                
                if (snapshots != null) {
                    Log.d("MainActivity", "📊 Found ${snapshots.documents.size} documents")
                    
                    // Log setiap dokumen mentah
                    snapshots.documents.forEachIndexed { index, document ->
                        Log.d("MainActivity", "📄 Document ${index + 1} ID: ${document.id}")
                        Log.d("MainActivity", "📄 Document ${index + 1} data: ${document.data}")
                        
                        // Cek field-field spesifik
                        Log.d("MainActivity", "  - title: ${document.getString("title")}")
                        Log.d("MainActivity", "  - author: ${document.getString("author")}")
                        Log.d("MainActivity", "  - publishYear: ${document.getLong("publishYear")}")
                        Log.d("MainActivity", "  - available: ${document.getBoolean("available")}")
                        Log.d("MainActivity", "  - rating: ${document.getDouble("rating")}")
                    }
                    
                    Log.d("MainActivity", "🔄 Received snapshot with ${snapshots.documents.size} documents")
                    
                    val books = mutableListOf<Book>()
                    
                    for (document in snapshots.documents) {
                        try {
                            Log.d("MainActivity", "🔄 Parsing document: ${document.id}")
                            val book = document.toObject(Book::class.java)
                            if (book != null) {
                                Log.d("MainActivity", "✅ Successfully parsed book: ${book.title}")
                                Log.d("MainActivity", "   - ID: ${book.id}")
                                Log.d("MainActivity", "   - Title: ${book.title}")
                                Log.d("MainActivity", "   - Author: ${book.author}")
                                Log.d("MainActivity", "   - Year: ${book.publishYear}")
                                Log.d("MainActivity", "   - Available: ${book.available}")
                                Log.d("MainActivity", "   - Rating: ${book.rating}")
                                books.add(book)
                            } else {
                                Log.w("MainActivity", "⚠️ Failed to parse document ${document.id} - book is null")
                            }
                        } catch (e: Exception) {
                            Log.e("MainActivity", "❌ Error parsing document ${document.id}: ${e.message}", e)
                        }
                    }
                    
                    Log.d("MainActivity", "📚 Successfully loaded ${books.size} books")
                    allBooks = books
                    
                    Log.d("MainActivity", "🔄 Updating UI with ${books.size} books")
                    updateUI(books)
                } else {
                    Log.w("MainActivity", "⚠️ Snapshots is null")
                    showLoading(false)
                }
            }
    }
    
    private fun testFirebaseConnection() {
        Log.d(TAG, "Testing Firebase connection...")
        
        // Test simple document get
        firestore.collection("books")
            .get()
            .addOnSuccessListener { result ->
                Log.d(TAG, "✅ Firebase connection successful!")
                Log.d(TAG, "Found ${result.documents.size} documents")
                
                for (document in result.documents) {
                    Log.d(TAG, "Document ID: ${document.id}")
                    Log.d(TAG, "Document data: ${document.data}")
                }
            }
            .addOnFailureListener { exception ->
                Log.e(TAG, "❌ Firebase connection failed!", exception)
                Toast.makeText(this, "Firebase Error: ${exception.message}", Toast.LENGTH_LONG).show()
            }
    }
    
    private fun filterBooks(query: String) {
        val filteredBooks = if (query.isEmpty()) {
            allBooks
        } else {
            allBooks.filter { book ->
                book.title.contains(query, ignoreCase = true) ||
                book.author.contains(query, ignoreCase = true) ||
                book.genre.contains(query, ignoreCase = true)
            }
        }
        
        bookAdapter.updateBooks(filteredBooks)
        updateEmptyState(filteredBooks.isEmpty())
    }
    
    private fun updateUI(books: List<Book>) {
        Log.d("MainActivity", "🎨 Starting UI update with ${books.size} books")
        
        // Update adapter
        bookAdapter.updateBooks(books)
        Log.d("MainActivity", "📱 Adapter updated with ${books.size} books")
        
        // Update statistics
        updateStatistics()
        Log.d("MainActivity", "📊 Statistics updated")
        
        // Update empty state
        updateEmptyState(books.isEmpty())
        Log.d("MainActivity", "🔍 Empty state updated")
        
        // Hide loading
        showLoading(false)
        Log.d("MainActivity", "✅ UI update completed")
    }
    
    private fun updateStatistics() {
        Log.d("MainActivity", "📊 Calculating statistics for ${allBooks.size} books")
        
        val totalBooks = allBooks.size
        val availableBooks = allBooks.count { it.available }
        
        Log.d("MainActivity", "📈 Statistics calculated - Total: $totalBooks, Available: $availableBooks")
        
        tvTotalBooks.text = totalBooks.toString()
        tvAvailableBooks.text = availableBooks.toString()
        
        Log.d("MainActivity", "✅ Statistics UI updated")
    }
    
    private fun updateEmptyState(isEmpty: Boolean = allBooks.isEmpty()) {
        Log.d("MainActivity", "🔍 Updating empty state - isEmpty: $isEmpty")
        
        emptyStateLayout.visibility = if (isEmpty) View.VISIBLE else View.GONE
        recyclerView.visibility = if (isEmpty) View.GONE else View.VISIBLE
        
        Log.d("MainActivity", "👁️ Empty state visibility: $isEmpty")
    }
    
    private fun showDeleteConfirmation(book: Book) {
        AlertDialog.Builder(this)
            .setTitle("Hapus Buku")
            .setMessage("Apakah Anda yakin ingin menghapus \"${book.title}\"?")
            .setPositiveButton("Hapus") { _, _ ->
                deleteBook(book)
            }
            .setNegativeButton("Batal", null)
            .show()
    }
    
    private fun deleteBook(book: Book) {
        firestore.collection("books")
            .document(book.id)
            .delete()
            .addOnSuccessListener {
                Toast.makeText(this, "Buku berhasil dihapus", Toast.LENGTH_SHORT).show()
            }
            .addOnFailureListener { e ->
                Toast.makeText(this, "Error: ${e.message}", Toast.LENGTH_SHORT).show()
            }
    }
    
    private fun showLoading(show: Boolean) {
        progressBar.visibility = if (show) View.VISIBLE else View.GONE
    }
    
    override fun onResume() {
        super.onResume()
        // Refresh data when returning from Add/Edit activity
        // Data will be automatically updated via snapshot listener
    }
}