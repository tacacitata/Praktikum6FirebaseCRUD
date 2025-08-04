package project.android.firebasecrud

import android.os.Bundle
import android.util.Log
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import project.android.firebasecrud.R

class MainActivity : AppCompatActivity() {

    private lateinit var auth: FirebaseAuth
    private lateinit var db: FirebaseFirestore
    private var firestoreListener: ListenerRegistration? = null

    private lateinit var editTextItemName: EditText
    private lateinit var editTextItemId: EditText
    private lateinit var buttonAdd: Button
    private lateinit var buttonUpdate: Button
    private lateinit var buttonDelete: Button
    private lateinit var textViewData: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        auth = FirebaseAuth.getInstance()
        db = FirebaseFirestore.getInstance()

        editTextItemName = findViewById(R.id.editTextItemName)
        editTextItemId = findViewById(R.id.editTextItemId)
        buttonAdd = findViewById(R.id.buttonAdd)
        buttonUpdate = findViewById(R.id.buttonUpdate)
        buttonDelete = findViewById(R.id.buttonDelete)
        textViewData = findViewById(R.id.textViewData)

        auth.signInAnonymously()
            .addOnCompleteListener(this) { task ->
                if (task.isSuccessful) {
                    Log.d("Firebase", "signInAnonymously:success")
                    Toast.makeText(baseContext, "Authentication successful.",
                        Toast.LENGTH_SHORT).show()
                    setupFirestoreListener()
                } else {
                    Log.w("Firebase", "signInAnonymously:failure", task.exception)
                    Toast.makeText(baseContext, "Authentication failed.",
                        Toast.LENGTH_SHORT).show()
                }
            }

        buttonAdd.setOnClickListener { addItem() }
        buttonUpdate.setOnClickListener { updateItem() }
        buttonDelete.setOnClickListener { deleteItem() }
    }

    private fun setupFirestoreListener() {
        firestoreListener = db.collection("items")
            .addSnapshotListener { snapshots, e ->
                if (e != null) {
                    Log.w("Firebase", "Listen failed.", e)
                    Toast.makeText(this, "Gagal membaca data real-time: ${e.message}", Toast.LENGTH_SHORT).show()
                    return@addSnapshotListener
                }

                if (snapshots != null) {
                    val stringBuilder = StringBuilder()
                    for (document in snapshots.documents) {
                        stringBuilder.append("${document.id}: ${document.data?.get("name")}\n")
                    }
                    textViewData.text = stringBuilder.toString()
                    Toast.makeText(this, "Data diperbarui secara real-time", Toast.LENGTH_SHORT).show()
                }
            }
    }

    override fun onDestroy() {
        super.onDestroy()
        firestoreListener?.remove()
    }

    private fun addItem() {
        val itemName = editTextItemName.text.toString().trim()
        if (itemName.isEmpty()) {
            Toast.makeText(this, "Nama item tidak boleh kosong", Toast.LENGTH_SHORT).show()
            return
        }

        val item = hashMapOf(
            "name" to itemName,
            "timestamp" to System.currentTimeMillis()
        )

        db.collection("items")
            .add(item)
            .addOnSuccessListener { documentReference ->
                Toast.makeText(this, "Item ditambahkan dengan ID: ${documentReference.id}", Toast.LENGTH_SHORT).show()
                editTextItemName.text.clear()
            }
            .addOnFailureListener { e ->
                Toast.makeText(this, "Gagal menambahkan item: ${e.message}", Toast.LENGTH_SHORT).show()
                Log.w("Firebase", "Error adding document", e)
            }
    }

    private fun updateItem() {
        val itemId = editTextItemId.text.toString().trim()
        val newItemName = editTextItemName.text.toString().trim()

        if (itemId.isEmpty() || newItemName.isEmpty()) {
            Toast.makeText(this, "ID item dan nama item tidak boleh kosong", Toast.LENGTH_SHORT).show()
            return
        }

        val itemRef = db.collection("items").document(itemId)

        itemRef.update("name", newItemName)
            .addOnSuccessListener { 
                Toast.makeText(this, "Item berhasil diperbarui", Toast.LENGTH_SHORT).show()
                editTextItemId.text.clear()
                editTextItemName.text.clear()
            }
            .addOnFailureListener { e ->
                Toast.makeText(this, "Gagal memperbarui item: ${e.message}", Toast.LENGTH_SHORT).show()
                Log.w("Firebase", "Error updating document", e)
            }
    }

    private fun deleteItem() {
        val itemId = editTextItemId.text.toString().trim()

        if (itemId.isEmpty()) {
            Toast.makeText(this, "ID item tidak boleh kosong", Toast.LENGTH_SHORT).show()
            return
        }

        db.collection("items").document(itemId)
            .delete()
            .addOnSuccessListener { 
                Toast.makeText(this, "Item berhasil dihapus", Toast.LENGTH_SHORT).show()
                editTextItemId.text.clear()
            }
            .addOnFailureListener { e ->
                Toast.makeText(this, "Gagal menghapus item: ${e.message}", Toast.LENGTH_SHORT).show()
                Log.w("Firebase", "Error deleting document", e)
            }
    }
}

//NIM: 10122199
//NAMA: Rucita
//KELAS: PA3