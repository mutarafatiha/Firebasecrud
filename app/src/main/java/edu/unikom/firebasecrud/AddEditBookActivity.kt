package edu.mutiarafatiha.firebasecrud

import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.AutoCompleteTextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.bumptech.glide.Glide
import com.google.android.material.button.MaterialButton
import com.google.android.material.switchmaterial.SwitchMaterial
import com.google.android.material.textfield.TextInputEditText
import com.google.android.material.textfield.TextInputLayout
import com.google.firebase.firestore.FirebaseFirestore
import android.widget.ImageView
import android.widget.RatingBar
import android.widget.TextView
import android.widget.ProgressBar
import androidx.core.widget.addTextChangedListener
import com.google.android.material.appbar.MaterialToolbar

class AddEditBookActivity : AppCompatActivity() {
    
    private lateinit var firestore: FirebaseFirestore
    private var editingBook: Book? = null
    
    // Views
    private lateinit var toolbar: MaterialToolbar
    private lateinit var ivBookCoverPreview: ImageView
    private lateinit var tilTitle: TextInputLayout
    private lateinit var etTitle: TextInputEditText
    private lateinit var tilAuthor: TextInputLayout
    private lateinit var etAuthor: TextInputEditText
    private lateinit var tilDescription: TextInputLayout
    private lateinit var etDescription: TextInputEditText
    private lateinit var tilGenre: TextInputLayout
    private lateinit var actvGenre: AutoCompleteTextView
    private lateinit var tilYear: TextInputLayout
    private lateinit var etYear: TextInputEditText
    private lateinit var tilImageUrl: TextInputLayout
    private lateinit var etImageUrl: TextInputEditText
    private lateinit var ratingBar: RatingBar
    private lateinit var tvRatingValue: TextView
    private lateinit var switchAvailability: SwitchMaterial
    private lateinit var btnCancel: MaterialButton
    private lateinit var btnSave: MaterialButton
    private lateinit var progressBar: ProgressBar
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_add_edit_book)
        
        firestore = FirebaseFirestore.getInstance()
        
        initViews()
        setupToolbar()
        setupGenreDropdown()
        setupListeners()
        
        // Check if editing existing book
        intent.getSerializableExtra("book")?.let { book ->
            editingBook = book as Book
            populateFields(book)
            toolbar.title = "Edit Buku"
        }
    }
    
    private fun initViews() {
        toolbar = findViewById(R.id.toolbar)
        ivBookCoverPreview = findViewById(R.id.ivBookCoverPreview)
        tilTitle = findViewById(R.id.tilTitle)
        etTitle = findViewById(R.id.etTitle)
        tilAuthor = findViewById(R.id.tilAuthor)
        etAuthor = findViewById(R.id.etAuthor)
        tilDescription = findViewById(R.id.tilDescription)
        etDescription = findViewById(R.id.etDescription)
        tilGenre = findViewById(R.id.tilGenre)
        actvGenre = findViewById(R.id.actvGenre)
        tilYear = findViewById(R.id.tilYear)
        etYear = findViewById(R.id.etYear)
        tilImageUrl = findViewById(R.id.tilImageUrl)
        etImageUrl = findViewById(R.id.etImageUrl)
        ratingBar = findViewById(R.id.ratingBar)
        tvRatingValue = findViewById(R.id.tvRatingValue)
        switchAvailability = findViewById(R.id.switchAvailability)
        btnCancel = findViewById(R.id.btnCancel)
        btnSave = findViewById(R.id.btnSave)
        progressBar = findViewById(R.id.progressBar)
    }
    
    private fun setupToolbar() {
        setSupportActionBar(toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        toolbar.setNavigationOnClickListener { finish() }
    }
    
    private fun setupGenreDropdown() {
        val genres = arrayOf(
            "Fiksi", "Non-Fiksi", "Misteri", "Romance", 
            "Sci-Fi", "Fantasy", "Biografi", "Sejarah", "Lainnya"
        )
        val adapter = ArrayAdapter(this, android.R.layout.simple_dropdown_item_1line, genres)
        actvGenre.setAdapter(adapter)
    }
    
    private fun setupListeners() {
        // Rating bar listener
        ratingBar.setOnRatingBarChangeListener { _, rating, _ ->
            tvRatingValue.text = rating.toString()
        }
        
        // Image URL listener untuk preview
        etImageUrl.addTextChangedListener {
            val url = it.toString().trim()
            if (url.isNotEmpty()) {
                loadImagePreview(url)
            }
        }
        
        // Button listeners
        btnCancel.setOnClickListener { finish() }
        btnSave.setOnClickListener { saveBook() }
    }
    
    private fun loadImagePreview(url: String) {
        Glide.with(this)
            .load(url)
            .placeholder(R.drawable.ic_book_placeholder)
            .error(R.drawable.ic_book_placeholder)
            .into(ivBookCoverPreview)
    }
    
    private fun populateFields(book: Book) {
        etTitle.setText(book.title)
        etAuthor.setText(book.author)
        etDescription.setText(book.description)
        actvGenre.setText(book.genre, false)
        etYear.setText(if (book.publishYear > 0) book.publishYear.toString() else "")
        etImageUrl.setText(book.imageUrl)
        ratingBar.rating = book.rating
        tvRatingValue.text = book.rating.toString()
        switchAvailability.isChecked = book.available
        
        if (book.imageUrl.isNotEmpty()) {
            loadImagePreview(book.imageUrl)
        }
    }
    
    private fun validateFields(): Boolean {
        var isValid = true
        
        // Reset errors
        tilTitle.error = null
        tilAuthor.error = null
        tilGenre.error = null
        
        // Validate title
        if (etTitle.text.toString().trim().isEmpty()) {
            tilTitle.error = "Judul buku harus diisi"
            isValid = false
        }
        
        // Validate author
        if (etAuthor.text.toString().trim().isEmpty()) {
            tilAuthor.error = "Penulis harus diisi"
            isValid = false
        }
        
        // Validate genre
        if (actvGenre.text.toString().trim().isEmpty()) {
            tilGenre.error = "Genre harus dipilih"
            isValid = false
        }
        
        return isValid
    }
    
    private fun saveBook() {
        if (!validateFields()) return
        
        showLoading(true)
        
        val bookId = editingBook?.id ?: firestore.collection("books").document().id
        val currentTime = System.currentTimeMillis()
        
        val book = Book(
            id = bookId,
            title = etTitle.text.toString().trim(),
            author = etAuthor.text.toString().trim(),
            description = etDescription.text.toString().trim(),
            genre = actvGenre.text.toString().trim(),
            publishYear = etYear.text.toString().trim().toIntOrNull() ?: 0,
            imageUrl = etImageUrl.text.toString().trim(),
            rating = ratingBar.rating,
            available = switchAvailability.isChecked,
            dateAdded = editingBook?.dateAdded ?: currentTime
        )
        
        firestore.collection("books")
            .document(bookId)
            .set(book)
            .addOnSuccessListener {
                showLoading(false)
                val message = if (editingBook != null) "Buku berhasil diperbarui" else "Buku berhasil ditambahkan"
                Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
                finish()
            }
            .addOnFailureListener { e ->
                showLoading(false)
                Toast.makeText(this, "Error: ${e.message}", Toast.LENGTH_SHORT).show()
            }
    }
    
    private fun showLoading(show: Boolean) {
        progressBar.visibility = if (show) android.view.View.VISIBLE else android.view.View.GONE
        btnSave.isEnabled = !show
        btnCancel.isEnabled = !show
    }
} 