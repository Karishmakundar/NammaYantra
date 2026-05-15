package com.example.nammayantra.adapters

import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.nammayantra.R
import com.example.nammayantra.models.Request

class RequestAdapter(
    private var requestList: List<Request>
) : RecyclerView.Adapter<RequestAdapter.RequestViewHolder>() {

    class RequestViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val tvReqMachineName: TextView = itemView.findViewById(R.id.tvReqMachineName)
        val tvReqDate: TextView = itemView.findViewById(R.id.tvReqDate)
        val tvReqDetails: TextView = itemView.findViewById(R.id.tvReqDetails)
        val tvReqStatus: TextView = itemView.findViewById(R.id.tvReqStatus)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RequestViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_request, parent, false)
        return RequestViewHolder(view)
    }

    override fun onBindViewHolder(holder: RequestViewHolder, position: Int) {
        val request = requestList[position]
        holder.tvReqMachineName.text = request.machineName
        holder.tvReqDate.text = "Date: ${request.selectedDate}"
        val unit = if (request.rentalType == "Hourly") "Hours" else "Days"
        holder.tvReqDetails.text = "${request.durationValue} $unit • ₹${request.totalPrice.toInt()}"
        holder.tvReqStatus.text = request.status

        // Change color based on status
        when (request.status) {
            "Pending" -> holder.tvReqStatus.setBackgroundColor(Color.parseColor("#FF8F00")) // Amber
            "Accepted" -> holder.tvReqStatus.setBackgroundColor(Color.parseColor("#2E7D32")) // Green
            "Declined" -> holder.tvReqStatus.setBackgroundColor(Color.parseColor("#D32F2F")) // Red
            else -> holder.tvReqStatus.setBackgroundColor(Color.parseColor("#757575")) // Grey
        }
    }

    override fun getItemCount(): Int {
        return requestList.size
    }

    fun updateData(newList: List<Request>) {
        requestList = newList
        notifyDataSetChanged()
    }
}
