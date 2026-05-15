package com.example.nammayantra

import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.widget.Button
import android.widget.CalendarView
import android.widget.EditText
import android.widget.RadioGroup
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.nammayantra.models.Machine
import java.util.Calendar

class MachineDetailsActivity : AppCompatActivity() {

    private lateinit var tvDetailsName: TextView
    private lateinit var tvHealth: TextView
    private lateinit var calendarView: CalendarView
    private lateinit var rgRentalType: RadioGroup
    private lateinit var tvDurationLabel: TextView
    private lateinit var etDuration: EditText
    private lateinit var tvTotalCalc: TextView
    private lateinit var btnRequest: Button

    private var selectedDate: String = ""
    private var durationValue: Int = 4
    private var rentalType: String = "Hourly" // "Hourly" or "Daily"
    private lateinit var machine: Machine

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_machine_details)

        machine = intent.getSerializableExtra("MACHINE") as Machine

        tvDetailsName = findViewById(R.id.tvDetailsName)
        tvHealth = findViewById(R.id.tvHealth)
        calendarView = findViewById(R.id.calendarView)
        rgRentalType = findViewById(R.id.rgRentalType)
        tvDurationLabel = findViewById(R.id.tvDurationLabel)
        etDuration = findViewById(R.id.etDuration)
        tvTotalCalc = findViewById(R.id.tvTotalCalc)
        btnRequest = findViewById(R.id.btnRequest)

        tvDetailsName.text = machine.name
        tvHealth.text = "Condition: ${machine.conditionRating}/5.0 • Last Service: ${machine.lastServiceDate}"

        // Set default date to today
        val c = Calendar.getInstance()
        val year = c.get(Calendar.YEAR)
        val month = c.get(Calendar.MONTH)
        val day = c.get(Calendar.DAY_OF_MONTH)
        selectedDate = "$day/${month + 1}/$year"

        calendarView.setOnDateChangeListener { _, year, month, dayOfMonth ->
            selectedDate = "$dayOfMonth/${month + 1}/$year"
        }

        rgRentalType.setOnCheckedChangeListener { _, checkedId ->
            if (checkedId == R.id.rbHourly) {
                rentalType = "Hourly"
                tvDurationLabel.text = "Duration (Hours): "
            } else {
                rentalType = "Daily"
                tvDurationLabel.text = "Duration (Days): "
            }
            updatePrice()
        }

        etDuration.addTextChangedListener(object : TextWatcher {
            override fun afterTextChanged(s: Editable?) {
                val input = s.toString()
                if (input.isNotEmpty()) {
                    durationValue = input.toInt()
                    updatePrice()
                }
            }
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
        })

        updatePrice()

        btnRequest.setOnClickListener {
            if (selectedDate.isEmpty()) {
                Toast.makeText(this, "Please select a date", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val database = com.google.firebase.database.FirebaseDatabase.getInstance("https://namma-yantra-ff503-default-rtdb.asia-southeast1.firebasedatabase.app")
            val requestsRef = database.getReference("requests")
            val requestId = requestsRef.push().key ?: java.util.UUID.randomUUID().toString()

            val rate = if (rentalType == "Hourly") machine.hourlyRate else machine.dailyRate
            val totalPrice = durationValue * rate

            val requestData = mapOf(
                "machineId" to machine.id,
                "machineName" to machine.name,
                "durationValue" to durationValue,
                "rentalType" to rentalType,
                "totalPrice" to totalPrice,
                "selectedDate" to selectedDate,
                "status" to "Pending"
            )

            Toast.makeText(this, "Request Saved! Syncing to server...", Toast.LENGTH_SHORT).show()

            requestsRef.child(requestId).setValue(requestData)
            
            finish()
        }
    }

    private fun updatePrice() {
        val rate = if (rentalType == "Hourly") machine.hourlyRate else machine.dailyRate
        val total = durationValue * rate
        val unit = if (rentalType == "Hourly") "Hours" else "Days"
        tvTotalCalc.text = "$durationValue $unit x ₹${rate.toInt()} = Total ₹${total.toInt()}"
    }
}
