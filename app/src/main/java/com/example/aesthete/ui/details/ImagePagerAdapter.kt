package com.example.aesthete.ui.details

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import coil.load
import com.example.aesthete.databinding.ItemPagerImageBinding

class ImagePagerAdapter(
    private val urls: List<String>
) : RecyclerView.Adapter<ImagePagerAdapter.VH>() {

    class VH(val binding: ItemPagerImageBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val binding = ItemPagerImageBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return VH(binding)
    }

    override fun onBindViewHolder(holder: VH, position: Int) {
        holder.binding.img.load(urls[position]) {
            crossfade(true)
        }
    }

    override fun getItemCount(): Int = urls.size
}
