package com.example.nammayantra.adapters

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.nammayantra.R
import com.example.nammayantra.models.Machine

class MachineAdapter(
    private val machineList: List<Machine>,
    private val onMachineClick: (Machine) -> Unit
) : RecyclerView.Adapter<MachineAdapter.MachineViewHolder>() {

    class MachineViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val tvMachineName: TextView = itemView.findViewById(R.id.tvMachineName)
        val tvMachineType: TextView = itemView.findViewById(R.id.tvMachineType)
        val tvRate: TextView = itemView.findViewById(R.id.tvRate)
        val tvDistance: TextView = itemView.findViewById(R.id.tvDistance)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MachineViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_machine, parent, false)
        return MachineViewHolder(view)
    }

    override fun onBindViewHolder(holder: MachineViewHolder, position: Int) {
        val machine = machineList[position]
        holder.tvMachineName.text = machine.name
        holder.tvMachineType.text = machine.type
        holder.tvRate.text = "₹${machine.hourlyRate.toInt()}/hr • ₹${machine.dailyRate.toInt()}/day"
        holder.tvDistance.text = "${machine.distanceKm} km away"
        
        when (machine.type.lowercase()) {
            "tractor" -> holder.itemView.findViewById<android.widget.ImageView>(R.id.ivMachineIcon).setImageResource(R.drawable.ic_tractor)
            "harvester" -> holder.itemView.findViewById<android.widget.ImageView>(R.id.ivMachineIcon).setImageResource(R.drawable.ic_harvester)
            "sprayer" -> holder.itemView.findViewById<android.widget.ImageView>(R.id.ivMachineIcon).setImageResource(R.drawable.ic_sprayer)
            else -> holder.itemView.findViewById<android.widget.ImageView>(R.id.ivMachineIcon).setImageResource(android.R.drawable.ic_menu_crop)
        }

        holder.itemView.setOnClickListener {
            onMachineClick(machine)
        }
    }

    override fun getItemCount(): Int {
        return machineList.size
    }
}
