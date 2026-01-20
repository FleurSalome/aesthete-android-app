package com.example.aesthete.ui.cart

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import coil.load
import com.example.aesthete.data.local.CartItemEntity
import com.example.aesthete.databinding.ItemCartBinding

class CartAdapter(
    private val onPlus: (CartItemEntity) -> Unit,
    private val onMinus: (CartItemEntity) -> Unit,
    private val onRemove: (CartItemEntity) -> Unit
) : RecyclerView.Adapter<CartAdapter.VH>() {

    private val items = mutableListOf<CartItemEntity>()

    fun submitList(list: List<CartItemEntity>) {
        items.clear()
        items.addAll(list)
        notifyDataSetChanged()
    }

    class VH(val binding: ItemCartBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val binding = ItemCartBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return VH(binding)
    }

    override fun onBindViewHolder(holder: VH, position: Int) {
        val item = items[position]

        holder.binding.txtTitle.text = item.title
        holder.binding.txtPrice.text = "$" + String.format("%.2f", item.price)
        holder.binding.txtQty.text = item.quantity.toString()

        holder.binding.img.load(item.imageUrl) { crossfade(true) }

        holder.binding.btnPlus.setOnClickListener { onPlus(item) }
        holder.binding.btnMinus.setOnClickListener { onMinus(item) }
        holder.binding.btnRemove.setOnClickListener { onRemove(item) }
    }

    override fun getItemCount(): Int = items.size
}
