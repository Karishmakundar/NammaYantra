package com.example.nammayantra

import android.os.Bundle
import android.view.View
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.nammayantra.adapters.RequestAdapter
import com.example.nammayantra.models.Request
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener

class RequestsActivity : AppCompatActivity() {

    private lateinit var rvRequests: RecyclerView
    private lateinit var tvEmptyState: TextView
    private lateinit var requestAdapter: RequestAdapter
    private val requestList = mutableListOf<Request>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_requests)

        rvRequests = findViewById(R.id.rvRequests)
        tvEmptyState = findViewById(R.id.tvEmptyState)

        rvRequests.layoutManager = LinearLayoutManager(this)
        requestAdapter = RequestAdapter(requestList)
        rvRequests.adapter = requestAdapter

        fetchRequestsFromFirebase()
    }

    private fun fetchRequestsFromFirebase() {
        val database = FirebaseDatabase.getInstance("https://namma-yantra-ff503-default-rtdb.asia-southeast1.firebasedatabase.app")
        val requestsRef = database.getReference("requests")

        requestsRef.addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                requestList.clear()
                for (requestSnapshot in snapshot.children) {
                    val req = requestSnapshot.getValue(Request::class.java)
                    if (req != null) {
                        req.id = requestSnapshot.key ?: ""
                        requestList.add(req)
                    }
                }
                
                requestAdapter.updateData(requestList)
                
                if (requestList.isEmpty()) {
                    tvEmptyState.visibility = View.VISIBLE
                    rvRequests.visibility = View.GONE
                } else {
                    tvEmptyState.visibility = View.GONE
                    rvRequests.visibility = View.VISIBLE
                }
            }

            override fun onCancelled(error: DatabaseError) {
                // Handle error
                android.widget.Toast.makeText(this@RequestsActivity, "Firebase Error: ${error.message}", android.widget.Toast.LENGTH_LONG).show()
                if (requestList.isEmpty()) {
                    tvEmptyState.text = "Error loading requests.\n${error.message}"
                    tvEmptyState.visibility = View.VISIBLE
                    rvRequests.visibility = View.GONE
                }
            }
        })
    }
}
