package com.example.aesthete.ui.cart

import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.aesthete.R
import com.example.aesthete.databinding.FragmentCartBinding
import kotlin.math.max


class CartFragment : Fragment(R.layout.fragment_cart) {

    private var _binding: FragmentCartBinding? = null
    private val binding get() = _binding!!

    private val viewModel: CartViewModel by viewModels()
    private lateinit var adapter: CartAdapter

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        _binding = FragmentCartBinding.bind(view)

        adapter = CartAdapter(
            onPlus = { viewModel.plus(requireContext(), it.productId) },
            onMinus = { viewModel.minus(requireContext(), it.productId) },
            onRemove = { viewModel.remove(requireContext(), it.productId) }
        )

        binding.rvCart.layoutManager = LinearLayoutManager(requireContext())
        binding.rvCart.adapter = adapter
        binding.rvCart.setHasFixedSize(true)

        viewModel.cartItems(requireContext()).observe(viewLifecycleOwner) { list ->
            adapter.submitList(list)

            val subtotal = list.sumOf { it.price * it.quantity }
            val shipping = if (subtotal > 0.0) 15.0 else 0.0
            val total = max(0.0, subtotal + shipping)

            binding.txtSubtotal.text = "$" + String.format("%.2f", subtotal)
            binding.txtShipping.text = "$" + String.format("%.2f", shipping)
            binding.txtTotal.text = "$" + String.format("%.2f", total)
        }

        binding.txtPromo.setOnClickListener {
            Toast.makeText(requireContext(), "Promo code (optional)", Toast.LENGTH_SHORT).show()
        }

        binding.btnCheckout.setOnClickListener {
            findNavController().navigate(R.id.orderConfirmedFragment)
        }

    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
