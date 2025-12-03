package com.example.retrofitcrud

import android.app.AlertDialog
import android.os.Bundle
import android.view.LayoutInflater
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.retrofitcrud.databinding.ActivityMainBinding
import com.example.retrofitcrud.databinding.DialogAddEditBinding
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
class MainActivity : AppCompatActivity() {
    private lateinit var binding: ActivityMainBinding
    override fun onCreate(savedInstanceState: Bundle?){
        super.onCreate(savedInstanceState)
        // Setup view binding
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)
        // Add Note button
        binding.btnAddNote.setOnClickListener { showAddDialog() }
        // Load notes
        loadNotes()
    }
    private fun loadNotes() {
        lifecycleScope.launch {
            try {
                val response = withContext(Dispatchers.IO) {
                    RetrofitInstance.api.getPosts()
                }
                if (response.isSuccessful) {
                    val notes = response.body() ?: emptyList()
                    showNotes(notes)
                } else {
                    toast("Failed to load: ${response.code()}")
                }
            } catch (e: Exception) {
                toast("Error: ${e.message}")
                e.printStackTrace()
            }
        }
    }
    private fun showNotes(notes: List<Post>){
        binding.noteContainer.removeAllViews()
        val inflater = LayoutInflater.from(this)
        for (note in notes) {
            val itemView = inflater.inflate(R.layout.item_note, binding.noteContainer, false)

            val txtTitle = itemView.findViewById<android.widget.TextView>(R.id.txtTitle)
            val txtBody = itemView.findViewById<android.widget.TextView>(R.id.txtBody)
            val btnEdit = itemView.findViewById<android.widget.Button>(R.id.btnEdit)
            val btnDelete = itemView.findViewById<android.widget.Button>(R.id.btnDelete)

            txtTitle.text = note.title
            txtBody.text = note.body

            btnEdit.setOnClickListener { showEditDialog(note) }
            btnDelete.setOnClickListener { deleteNote(note.id) }

            binding.noteContainer.addView(itemView)
        }
    }
    private fun showAddDialog(){
        val dialogBinding = DialogAddEditBinding.inflate(LayoutInflater.from(this))
        AlertDialog.Builder(this)
            .setTitle(R.string.add_note)
            .setView(dialogBinding.root)
            .setPositiveButton(R.string.save) { _, _ ->
                val title = dialogBinding.edtTitle.text.toString()
                val body = dialogBinding.edtBody.text.toString()
                createNote(title, body)
            }
            .setNegativeButton(R.string.cancel, null)
            .show()
    }
    private fun showEditDialog(post: Post) {
        val dialogBinding = DialogAddEditBinding.inflate(LayoutInflater.from(this))
        dialogBinding.edtTitle.setText(post.title)
        dialogBinding.edtBody.setText(post.body)
        AlertDialog.Builder(this)
            .setTitle(R.string.edit_note)
            .setView(dialogBinding.root)
            .setPositiveButton(R.string.update) { _, _ ->
                val title = dialogBinding.edtTitle.text.toString()
                val body = dialogBinding.edtBody.text.toString()
                updateNote(post.id, title, body)
            }
            .setNegativeButton(R.string.cancel, null)
            .show()
    }
    private fun createNote(title: String, body: String) {
        lifecycleScope.launch {
            try {
                val response = withContext(Dispatchers.IO) {
                    RetrofitInstance.api.createPost(CreatePostRequest(title, body))
                }
                if (response.isSuccessful) {
                    toast(getString(R.string.created))
                    loadNotes()
                } else {
                    toast(getString(R.string.create_failed))
                }
            } catch (e: Exception) {
                toast("Error: ${e.message}")
                e.printStackTrace()
            }
        }
    }
    private fun updateNote(id: Long?, title: String, body: String) {
        if (id == null) return
        lifecycleScope.launch {
            try {
                val response = withContext(Dispatchers.IO) {
                    RetrofitInstance.api.updatePost("eq.$id", UpdatePostRequest(title, body))
                }
                if (response.isSuccessful) {
                    toast(getString(R.string.updated))
                    loadNotes()
                } else {
                    toast(getString(R.string.update_failed))
                }
            } catch (e: Exception) {
                toast("Error: ${e.message}")
                e.printStackTrace()
            }
        }
    }
    private fun deleteNote(id: Long?) {
        if (id == null) return
        // Show confirmation dialog
        AlertDialog.Builder(this)
            .setTitle("Confirm Delete")
            .setMessage("Do you want to delete this note?")
            .setPositiveButton("Yes") { _, _ ->
                // User confirmed, proceed with delete
                lifecycleScope.launch {
                    try {
                        val response = withContext(Dispatchers.IO) {
                            RetrofitInstance.api.deletePost("eq.$id")
                        }
                        if (response.isSuccessful) {
                            toast(getString(R.string.deleted))
                            loadNotes()
                        } else {
                            toast(getString(R.string.delete_failed))
                        }
                    }catch (e: Exception) {
                        toast("Error: ${e.message}")
                        e.printStackTrace()
                    }
                }
            }
            .setNegativeButton("No", null)
            .show()
    }
    private fun toast(message: String) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
    }
}
