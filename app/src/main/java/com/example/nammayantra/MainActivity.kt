package com.example.nammayantra

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.nammayantra.adapters.MachineAdapter
import com.example.nammayantra.models.Machine
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener
import java.util.UUID

class MainActivity : AppCompatActivity() {

    private lateinit var rvMachines: RecyclerView
    private lateinit var machineAdapter: MachineAdapter
    private val machineList = mutableListOf<Machine>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        val btnViewRequests: android.widget.Button = findViewById(R.id.btnViewRequests)
        btnViewRequests.setOnClickListener {
            startActivity(Intent(this, RequestsActivity::class.java))
        }

        rvMachines = findViewById(R.id.rvMachines)
        rvMachines.layoutManager = LinearLayoutManager(this)
        
        machineAdapter = MachineAdapter(machineList) { machine ->
            val intent = Intent(this, MachineDetailsActivity::class.java)
            intent.putExtra("MACHINE", machine)
            startActivity(intent)
        }
        rvMachines.adapter = machineAdapter

        fetchMachinesFromFirebase()
    }

    private fun fetchMachinesFromFirebase() {
        val database = FirebaseDatabase.getInstance("https://namma-yantra-ff503-default-rtdb.asia-southeast1.firebasedatabase.app")
        val machinesRef = database.getReference("machines")

        machinesRef.addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                machineList.clear()
                if (snapshot.exists()) {
                    for (machineSnapshot in snapshot.children) {
                        val machine = machineSnapshot.getValue(Machine::class.java)
                        if (machine != null) {
                            machine.id = machineSnapshot.key ?: ""
                            machineList.add(machine)
                        }
                    }
                    machineAdapter.notifyDataSetChanged()
                } else {
                    // Push mock data if database is empty
                    pushDefaultMachines(machinesRef)
                }
            }

            override fun onCancelled(error: DatabaseError) {
                Toast.makeText(this@MainActivity, "Failed to load machines: ${error.message}", Toast.LENGTH_SHORT).show()
            }
        })
    }

    private fun pushDefaultMachines(machinesRef: com.google.firebase.database.DatabaseReference) {
        val mockMachines = listOf(
            Machine("", "Mahindra 575 DI", "Tractor", 500.0, 3000.0, 1.2, 4.5, "2023-10-01", true),
            Machine("", "Swaraj 744 FE", "Tractor", 450.0, 2500.0, 3.5, 4.0, "2023-09-15", true),
            Machine("", "Class Dominator", "Harvester", 1500.0, 10000.0, 5.0, 4.8, "2023-11-20", true),
            Machine("", "ASPEE Knapsack", "Sprayer", 100.0, 600.0, 0.5, 3.5, "2023-08-10", true)
        )

        for (machine in mockMachines) {
            val key = machinesRef.push().key ?: UUID.randomUUID().toString()
            machine.id = key
            machinesRef.child(key).setValue(machine)
        }
    }
}