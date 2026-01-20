package com.example.aesthete.ui.details

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.aesthete.databinding.ItemSizeBinding

class SizeAdapter(
    private val sizes: List<String>,
    private val onClick: (String) -> Unit
) : RecyclerView.Adapter<SizeAdapter.VH>() {

    private var selected: String? = null

    class VH(val binding: ItemSizeBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val binding = ItemSizeBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return VH(binding)
    }

    override fun onBindViewHolder(holder: VH, position: Int) {
        val size = sizes[position]
        holder.binding.txtSize.text = size

        // simple selection visual
        holder.binding.txtSize.alpha = if (size == selected) 1f else 0.6f

        holder.binding.root.setOnClickListener {
            selected = size
            notifyDataSetChanged()
            onClick(size)
        }
    }

    override fun getItemCount(): Int = sizes.size
}
