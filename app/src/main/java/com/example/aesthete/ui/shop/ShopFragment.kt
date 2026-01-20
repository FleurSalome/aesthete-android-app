package com.example.aesthete.ui.shop

import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.GridLayoutManager
import com.example.aesthete.R
import com.example.aesthete.databinding.FragmentShopBinding
import com.example.aesthete.ui.common.GridSpacingItemDecoration
import com.example.aesthete.ui.common.ProductGridAdapter

class ShopFragment : Fragment(R.layout.fragment_shop) {

    private var _binding: FragmentShopBinding? = null
    private val binding get() = _binding!!

    private val viewModel: ShopViewModel by viewModels()
    private lateinit var adapter: ProductGridAdapter

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        _binding = FragmentShopBinding.bind(view)

        // Filter / Sort (UI only)
        binding.btnFilter.setOnClickListener {
            Toast.makeText(requireContext(), "Filter clicked", Toast.LENGTH_SHORT).show()
        }
        binding.btnSort.setOnClickListener {
            Toast.makeText(requireContext(), "Sort clicked", Toast.LENGTH_SHORT).show()
        }

        adapter = ProductGridAdapter { product ->
            val bundle = Bundle().apply { putInt("productId", product.id) }
            findNavController().navigate(R.id.productDetailsFragment, bundle)
        }

        binding.rvProducts.layoutManager = GridLayoutManager(requireContext(), 2)
        binding.rvProducts.adapter = adapter
        binding.rvProducts.setHasFixedSize(true)

        if (binding.rvProducts.itemDecorationCount == 0) {
            binding.rvProducts.addItemDecoration(GridSpacingItemDecoration(2, 24, true))
        }

        viewModel.products.observe(viewLifecycleOwner) { list ->
            adapter.submitList(list)
        }

        viewModel.loading.observe(viewLifecycleOwner) { isLoading ->
            binding.progress.visibility = if (isLoading) View.VISIBLE else View.GONE
            binding.progressBottom.visibility = if (isLoading) View.VISIBLE else View.GONE
        }

        viewModel.error.observe(viewLifecycleOwner) { msg ->
            if (!msg.isNullOrBlank()) Toast.makeText(requireContext(), msg, Toast.LENGTH_SHORT).show()
        }

        viewModel.loadProducts()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
