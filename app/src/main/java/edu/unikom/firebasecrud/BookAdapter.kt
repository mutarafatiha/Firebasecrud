package edu.mutiarafatiha.firebasecrud

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.PopupMenu
import android.widget.RatingBar
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.bumptech.glide.load.resource.bitmap.RoundedCorners
import com.bumptech.glide.request.RequestOptions

class BookAdapter(
    private var books: MutableList<Book>,
    private val onBookClick: (Book) -> Unit,
    private val onEditClick: (Book) -> Unit,
    private val onDeleteClick: (Book) -> Unit
) : RecyclerView.Adapter<BookAdapter.BookViewHolder>() {

    inner class BookViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val ivBookCover: ImageView = itemView.findViewById(R.id.ivBookCover)
        private val tvBookTitle: TextView = itemView.findViewById(R.id.tvBookTitle)
        private val tvBookAuthor: TextView = itemView.findViewById(R.id.tvBookAuthor)
        private val tvBookGenre: TextView = itemView.findViewById(R.id.tvBookGenre)
        private val ratingBar: RatingBar = itemView.findViewById(R.id.ratingBar)
        private val tvRating: TextView = itemView.findViewById(R.id.tvRating)
        private val tvYear: TextView = itemView.findViewById(R.id.tvYear)
        private val availabilityDot: View = itemView.findViewById(R.id.availabilityDot)
        private val tvAvailability: TextView = itemView.findViewById(R.id.tvAvailability)
        private val btnMenu: ImageButton = itemView.findViewById(R.id.btnMenu)

        fun bind(book: Book) {
            tvBookTitle.text = book.title
            tvBookAuthor.text = book.author
            tvBookGenre.text = book.genre
            tvYear.text = book.getYearString()
            
            // Set rating
            ratingBar.rating = book.rating
            tvRating.text = book.rating.toString()
            
            // Set availability
            tvAvailability.text = book.getAvailabilityText()
            if (book.available) {
                availabilityDot.backgroundTintList = itemView.context.getColorStateList(R.color.success_color)
                tvAvailability.setTextColor(itemView.context.getColor(R.color.success_color))
            } else {
                availabilityDot.backgroundTintList = itemView.context.getColorStateList(R.color.warning_color)
                tvAvailability.setTextColor(itemView.context.getColor(R.color.warning_color))
            }
            
            // Load book cover image
            if (book.imageUrl.isNotEmpty()) {
                Glide.with(itemView.context)
                    .load(book.imageUrl)
                    .apply(RequestOptions().transform(RoundedCorners(16)))
                    .placeholder(R.drawable.ic_book_placeholder)
                    .error(R.drawable.ic_book_placeholder)
                    .into(ivBookCover)
            } else {
                ivBookCover.setImageResource(R.drawable.ic_book_placeholder)
            }
            
            // Set click listeners
            itemView.setOnClickListener { onBookClick(book) }
            
            btnMenu.setOnClickListener { view ->
                showPopupMenu(view, book)
            }
        }
        
        private fun showPopupMenu(view: View, book: Book) {
            val popup = PopupMenu(view.context, view)
            popup.menuInflater.inflate(R.menu.book_item_menu, popup.menu)
            
            popup.setOnMenuItemClickListener { menuItem ->
                when (menuItem.itemId) {
                    R.id.action_edit -> {
                        onEditClick(book)
                        true
                    }
                    R.id.action_delete -> {
                        onDeleteClick(book)
                        true
                    }
                    else -> false
                }
            }
            popup.show()
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): BookViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_book, parent, false)
        return BookViewHolder(view)
    }

    override fun onBindViewHolder(holder: BookViewHolder, position: Int) {
        holder.bind(books[position])
    }

    override fun getItemCount(): Int = books.size

    fun updateBooks(newBooks: List<Book>) {
        books.clear()
        books.addAll(newBooks)
        notifyDataSetChanged()
    }
    
    fun addBook(book: Book) {
        books.add(0, book) // Add to beginning
        notifyItemInserted(0)
    }
    
    fun updateBook(updatedBook: Book) {
        val index = books.indexOfFirst { it.id == updatedBook.id }
        if (index != -1) {
            books[index] = updatedBook
            notifyItemChanged(index)
        }
    }
    
    fun removeBook(bookId: String) {
        val index = books.indexOfFirst { it.id == bookId }
        if (index != -1) {
            books.removeAt(index)
            notifyItemRemoved(index)
        }
    }
    
    fun getBooks(): List<Book> = books.toList()
} 