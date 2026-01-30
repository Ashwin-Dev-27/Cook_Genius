package com.niteshdigital.cookgenius

import android.os.Bundle
import android.view.View
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.navigation.NavController
import androidx.navigation.fragment.NavHostFragment
import androidx.navigation.ui.AppBarConfiguration
import com.niteshdigital.cookgenius.databinding.ActivityMainBinding
import com.simform.custombottomnavigation.Model

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var navController: NavController


    companion object {
        private const val ID_HOME = 0
        private const val ID_EXPLORE = 1
        private const val ID_FOR_YOU = 2
        private const val ID_SCAN_INGREDIENT = 3
        private const val ID_FAVOURITE = 4
        private const val KEY_ACTIVE_INDEX = "activeIndex"
    }
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)
        //setContentView(R.layout.activity_main)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
        val navHostFragment = supportFragmentManager.findFragmentById(R.id.nav_host_fragment) as NavHostFragment
        navController =navHostFragment.navController
        setBottomNavigationWithNavController(savedInstanceState)
        // Hide bottom navigation on specific screens
        navController.addOnDestinationChangedListener { _, destination, _ ->
            when (destination.id) {
                R.id.homeFragment, R.id.exploreFragment, R.id.favouriteFragment -> {
                    binding.bottomNavigation.visible()
                }
                else -> {
                    binding.bottomNavigation.gone()
                }
            }
        }
    }

    private fun setBottomNavigationWithNavController(savedInstanceState: Bundle?) {

        // If you don't pass activeIndex then by default it will take 0 position
        val activeIndex = savedInstanceState?.getInt("activeIndex") ?: ID_FOR_YOU


        val menuItems = arrayOf(
            Model(
                icon = R.drawable.explore,
                destinationId = R.id.exploreFragment,
                id = ID_HOME,
                text = R.string.title_explore,
                count = R.string.empty_value
            ),
            Model(
                R.drawable.home,
                R.id.homeFragment,
                ID_FOR_YOU,
                R.string.title_home,
                R.string.empty_value
            ),
            Model(
                R.drawable.favourite,
                R.id.favouriteFragment,
                ID_FAVOURITE,
                R.string.title_favourite,
                R.string.empty_value
            )
        )

        binding.bottomNavigation.apply {
            // If you don't pass activeIndex then by default it will take 0 position
            setMenuItems(menuItems, activeIndex)
            setupWithNavController(navController = navController)

            // manually set the active item, so from which you can control which position item should be active when it is initialized.
            // onMenuItemClick(4)

        }

    }

    override fun onSaveInstanceState(outState: Bundle) {
        outState.putInt(KEY_ACTIVE_INDEX, binding.bottomNavigation.getSelectedIndex())
        super.onSaveInstanceState(outState)
    }

    private fun View.visible() {
        this.visibility = View.VISIBLE
    }

   private fun View.gone() {
        this.visibility = View.GONE
    }
}