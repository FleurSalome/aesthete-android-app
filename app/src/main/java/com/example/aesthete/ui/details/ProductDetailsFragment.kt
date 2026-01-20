package com.example.aesthete.ui.details

import android.graphics.Color
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.GridLayoutManager
import com.example.aesthete.R
import com.example.aesthete.databinding.FragmentProductDetailsBinding
import com.example.aesthete.ui.common.applyStatusBarPadding

class ProductDetailsFragment : Fragment(R.layout.fragment_product_details) {

    private var _binding: FragmentProductDetailsBinding? = null
    private val binding get() = _binding!!

    private val viewModel: ProductDetailsViewModel by viewModels()

    private fun buildDots(count: Int, selected: Int) {
        binding.dots.removeAllViews()
        repeat(count) { i ->
            val dot = View(requireContext()).apply {
                layoutParams = android.widget.LinearLayout.LayoutParams(10, 10).also { lp ->
                    lp.marginEnd = 10
                }
                setBackgroundColor(
                    if (i == selected) Color.WHITE else Color.parseColor("#88FFFFFF")
                )
            }
            binding.dots.addView(dot)
        }
    }

    private fun addColorDot(hex: String) {
        val v = View(requireContext()).apply {
            layoutParams = android.widget.LinearLayout.LayoutParams(34, 34).also { lp ->
                lp.marginEnd = 12
            }
            setBackgroundColor(Color.parseColor(hex))
        }
        binding.colorRow.addView(v)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        _binding = FragmentProductDetailsBinding.bind(view)

        // push top bar below status icons
        binding.topBar.applyStatusBarPadding()

        // back button always works
        binding.btnBack.setOnClickListener {
            val popped = findNavController().popBackStack()
            if (!popped) findNavController().navigate(R.id.homeFragment)
        }

        binding.btnShare.setOnClickListener {
            Toast.makeText(requireContext(), "Share clicked", Toast.LENGTH_SHORT).show()
        }
        binding.btnFav.setOnClickListener {
            Toast.makeText(requireContext(), "Favorite clicked", Toast.LENGTH_SHORT).show()
        }

        // sizes grid
        val sizeAdapter = SizeAdapter(listOf("S", "M", "L", "XL")) {
            Toast.makeText(requireContext(), "Size: $it", Toast.LENGTH_SHORT).show()
        }
        binding.rvSizes.layoutManager = GridLayoutManager(requireContext(), 4)
        binding.rvSizes.adapter = sizeAdapter

        // colors row
        binding.colorRow.removeAllViews()
        addColorDot("#111418")
        addColorDot("#C8C8C8")
        addColorDot("#FFFFFF")
        addColorDot("#137FEC")

        val productId = arguments?.getInt("productId", -1) ?: -1
        viewModel.loadProduct(productId)

        viewModel.loading.observe(viewLifecycleOwner) { isLoading ->
            binding.progress.visibility = if (isLoading) View.VISIBLE else View.GONE
        }

        viewModel.product.observe(viewLifecycleOwner) { product ->
            if (product == null) return@observe

            binding.txtTitle.text = product.title
            binding.txtPrice.text = "$" + String.format("%.2f", product.price)
            binding.txtDescription.text = product.description

            // ✅ safe: works even if your model has ONLY imageUrl
            val images = listOf(
                product.imageUrl,
                product.imageUrl,
                product.imageUrl
            )

            binding.pagerImages.adapter = ImagePagerAdapter(images)
            buildDots(images.size, 0)

            binding.pagerImages.registerOnPageChangeCallback(
                object : androidx.viewpager2.widget.ViewPager2.OnPageChangeCallback() {
                    override fun onPageSelected(position: Int) {
                        buildDots(images.size, position)
                    }
                }
            )
        }

        viewModel.error.observe(viewLifecycleOwner) { msg ->
            if (!msg.isNullOrBlank()) Toast.makeText(requireContext(), msg, Toast.LENGTH_SHORT).show()
        }

        // Add to bag -> Room -> Cart
        binding.btnAddToCart.setOnClickListener {
            viewModel.addCurrentProductToCart(requireContext())
            findNavController().navigate(R.id.cartFragment)
        }

        binding.rowMaterials.setOnClickListener {
            Toast.makeText(requireContext(), "Materials & Care", Toast.LENGTH_SHORT).show()
        }
        binding.rowShipping.setOnClickListener {
            Toast.makeText(requireContext(), "Shipping & Returns", Toast.LENGTH_SHORT).show()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
