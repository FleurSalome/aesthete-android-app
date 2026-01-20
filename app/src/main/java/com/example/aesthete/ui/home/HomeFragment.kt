package com.example.aesthete.ui.home

import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.aesthete.R
import com.example.aesthete.databinding.FragmentHomeBinding
import com.example.aesthete.ui.common.CategoryAdapter
import com.example.aesthete.ui.common.GridSpacingItemDecoration
import com.example.aesthete.ui.common.ProductGridAdapter
import com.example.aesthete.ui.common.applyStatusBarPadding
import com.example.aesthete.ui.shop.ShopViewModel

class HomeFragment : Fragment(R.layout.fragment_home) {

    private var _binding: FragmentHomeBinding? = null
    private val binding get() = _binding!!

    private val viewModel: ShopViewModel by viewModels()
    private lateinit var productAdapter: ProductGridAdapter

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        _binding = FragmentHomeBinding.bind(view)

        // ✅ push top bar below phone status icons
        binding.topBar.applyStatusBarPadding()

        binding.btnBag.setOnClickListener {
            findNavController().navigate(R.id.cartFragment)
        }

        binding.btnShopNow.setOnClickListener {
            findNavController().navigate(R.id.shopFragment)
        }

        val categories = listOf("All", "Clothing", "Shoes", "Accessories", "New")
        binding.rvCategories.layoutManager =
            LinearLayoutManager(requireContext(), LinearLayoutManager.HORIZONTAL, false)
        binding.rvCategories.adapter = CategoryAdapter(categories) {
            Toast.makeText(requireContext(), "Category: $it", Toast.LENGTH_SHORT).show()
        }

        productAdapter = ProductGridAdapter { product ->
            val bundle = Bundle().apply { putInt("productId", product.id) }
            findNavController().navigate(R.id.productDetailsFragment, bundle)
        }

        binding.rvNewArrivals.layoutManager = GridLayoutManager(requireContext(), 2)
        binding.rvNewArrivals.adapter = productAdapter
        binding.rvNewArrivals.setHasFixedSize(true)

        if (binding.rvNewArrivals.itemDecorationCount == 0) {
            binding.rvNewArrivals.addItemDecoration(GridSpacingItemDecoration(2, 24, true))
        }

        viewModel.products.observe(viewLifecycleOwner) { list ->
            productAdapter.submitList(list.take(6))
        }

        viewModel.loading.observe(viewLifecycleOwner) { isLoading ->
            binding.progress.visibility = if (isLoading) View.VISIBLE else View.GONE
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
