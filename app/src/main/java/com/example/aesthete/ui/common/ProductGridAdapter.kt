package com.example.aesthete.ui.common

import android.view.LayoutInflater
import android.view.ViewGroup
import android.widget.Toast
import androidx.recyclerview.widget.RecyclerView
import coil.load
import com.example.aesthete.data.remote.ProductDto
import com.example.aesthete.databinding.ItemProductGridBinding

class ProductGridAdapter(
    private val onClick: (ProductDto) -> Unit
) : RecyclerView.Adapter<ProductGridAdapter.VH>() {

    private val items = mutableListOf<ProductDto>()

    fun submitList(list: List<ProductDto>) {
        items.clear()
        items.addAll(list)
        notifyDataSetChanged()
    }

    class VH(val binding: ItemProductGridBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val binding = ItemProductGridBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return VH(binding)
    }

    override fun onBindViewHolder(holder: VH, position: Int) {
        val item = items[position]

        holder.binding.txtTitle.text = item.title
        // using API category as subtitle (fits “collection” line style)
        holder.binding.txtSubtitle.text = item.category.replaceFirstChar { it.uppercase() }

        holder.binding.txtPrice.text = "$" + String.format("%.2f", item.price)

        holder.binding.imgProduct.load(item.imageUrl) {
            crossfade(true)
        }

        holder.binding.root.setOnClickListener { onClick(item) }

        holder.binding.btnFav.setOnClickListener {
            Toast.makeText(
                holder.itemView.context,
                "Saved to wishlist (UI only)",
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    override fun getItemCount(): Int = items.size
}
