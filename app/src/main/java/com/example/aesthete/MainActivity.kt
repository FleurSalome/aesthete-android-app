package com.example.aesthete

import android.os.Bundle
import android.view.View
import android.widget.PopupMenu
import androidx.appcompat.app.AppCompatActivity
import androidx.navigation.NavController
import androidx.navigation.fragment.NavHostFragment
import androidx.navigation.ui.setupWithNavController
import com.example.aesthete.databinding.ActivityMainBinding

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var navController: NavController

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val navHost = supportFragmentManager.findFragmentById(R.id.navHost) as NavHostFragment
        navController = navHost.navController

        binding.bottomNav.setupWithNavController(navController)
        binding.bottomNav.setOnItemReselectedListener { }

        // Back always visible + always works
        binding.includeTopBar.btnTopBack.setOnClickListener {
            val popped = navController.popBackStack()
            if (!popped) navController.navigate(R.id.homeFragment)
        }

        binding.includeTopBar.btnTopBag.setOnClickListener {
            navController.navigate(R.id.cartFragment)
        }

        binding.includeTopBar.btnTopMenu.setOnClickListener { anchor ->
            val menu = PopupMenu(this, anchor)
            menu.menu.add(0, R.id.homeFragment, 0, "Home")
            menu.menu.add(0, R.id.shopFragment, 1, "Shop")
            menu.menu.add(0, R.id.wishlistFragment, 2, "Wishlist")
            menu.setOnMenuItemClickListener {
                navController.navigate(it.itemId)
                true
            }
            menu.show()
        }

        navController.addOnDestinationChangedListener { _, destination, _ ->
            // keep title
            binding.includeTopBar.txtTopTitle.text = "AESTHETE"

            // hide bottom nav on deeper screens
            val hideBottom =
                destination.id == R.id.productDetailsFragment ||
                        destination.id == R.id.cartFragment ||
                        destination.id == R.id.orderConfirmedFragment

            binding.bottomNav.visibility = if (hideBottom) View.GONE else View.VISIBLE
        }
    }
}
