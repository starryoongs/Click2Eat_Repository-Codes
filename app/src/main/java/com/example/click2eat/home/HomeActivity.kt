package com.example.click2eat.home

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.View
import android.widget.EditText
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.click2eat.cart.CartActivity
import com.example.click2eat.R
import com.example.click2eat.auth.LoginActivity
import com.example.click2eat.auth.ProfileActivity
import com.example.click2eat.auth.SessionManager
import com.example.click2eat.database.DatabaseSeeder
import com.example.click2eat.database.MenuRepository
import com.example.click2eat.database.RestaurantRepository
import com.example.click2eat.database.UserRepository
import com.example.click2eat.models.Restaurant
import com.example.click2eat.orders.OrderHistoryActivity
import com.example.click2eat.orders.OrderRepository
import java.io.File
import java.util.concurrent.Executors
import android.Manifest
import android.os.Build
import android.content.pm.PackageManager
import androidx.core.content.ContextCompat
import androidx.activity.result.contract.ActivityResultContracts
import com.example.click2eat.utils.NotificationHelper
import android.widget.PopupMenu
import android.widget.Toast
import androidx.appcompat.app.AlertDialog

class HomeActivity : AppCompatActivity() {

    private val executor = Executors.newSingleThreadExecutor()

    private lateinit var session: SessionManager
    private lateinit var restaurantRepository: RestaurantRepository
    private lateinit var menuRepository: MenuRepository
    private lateinit var restaurantAdapter: RestaurantAdapter
    private lateinit var categoryAdapter: CategoryAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        session = SessionManager(this)

        if (!session.isLoggedIn()) {
            goToLogin()
            return
        }

        setContentView(R.layout.activity_home)

        findViewById<View>(R.id.btnMenu).setOnClickListener { view ->
            showNavigationMenu(view)
        }

        findViewById<View>(R.id.btnSeeRecentOrders).setOnClickListener {
            startActivity(
                Intent(this, OrderHistoryActivity::class.java)
            )
        }

        NotificationHelper.createNotificationChannel(this)

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {

            if (ContextCompat.checkSelfPermission(
                    this,
                    Manifest.permission.POST_NOTIFICATIONS
                ) != PackageManager.PERMISSION_GRANTED
            ) {

                notificationPermissionLauncher.launch(
                    Manifest.permission.POST_NOTIFICATIONS
                )
            }
        }

        restaurantRepository = RestaurantRepository(this)
        menuRepository = MenuRepository(this)

        restaurantAdapter = RestaurantAdapter(
            onRestaurantClick = ::openRestaurant
        )

        categoryAdapter = CategoryAdapter { category ->
            startActivity(
                Intent(this, RestaurantsActivity::class.java).apply {
                    putExtra(
                        RestaurantsActivity.EXTRA_CATEGORY,
                        category.name
                    )
                }
            )
        }

        findViewById<RecyclerView>(R.id.rvCategories).apply {
            layoutManager = GridLayoutManager(
                this@HomeActivity,
                4
            )
            adapter = categoryAdapter
        }

        findViewById<RecyclerView>(R.id.rvFeaturedRestaurants).apply {
            layoutManager = GridLayoutManager(
                this@HomeActivity,
                2
            )
            adapter = restaurantAdapter
        }

        findViewById<ImageView>(R.id.ivProfile).setOnClickListener {
            startActivity(
                Intent(this, ProfileActivity::class.java)
            )
        }

        findViewById<View>(R.id.btnCart).setOnClickListener {
            startActivity(
                Intent(this, CartActivity::class.java).apply {
                    flags =
                        Intent.FLAG_ACTIVITY_CLEAR_TOP or
                                Intent.FLAG_ACTIVITY_SINGLE_TOP
                }
            )
        }

        findViewById<View>(R.id.btnRestaurants).setOnClickListener {
            startActivity(
                Intent(this, RestaurantsActivity::class.java).apply {
                    flags =
                        Intent.FLAG_ACTIVITY_CLEAR_TOP or
                                Intent.FLAG_ACTIVITY_SINGLE_TOP
                }
            )
        }

        findViewById<View>(R.id.btnOrders).setOnClickListener {
            startActivity(
                Intent(this, OrderHistoryActivity::class.java).apply {
                    flags =
                        Intent.FLAG_ACTIVITY_CLEAR_TOP or
                                Intent.FLAG_ACTIVITY_SINGLE_TOP
                }
            )
        }

        findViewById<EditText>(R.id.etSearch)
            .setOnEditorActionListener { _, _, _ ->
                openSearch()
                true
            }

        findViewById<View>(R.id.btnSearch).setOnClickListener {
            openSearch()
        }

        findViewById<View>(R.id.tvSeeRestaurants).setOnClickListener {
            startActivity(
                Intent(this, RestaurantsActivity::class.java)
            )
        }
    }

    override fun onResume() {
        super.onResume()

        if (::session.isInitialized && session.isLoggedIn()) {
            loadHomeData()
        }
    }

    private fun loadHomeData() {
        executor.execute {
            DatabaseSeeder.seed(this)

            val restaurants = restaurantRepository
                .getAllRestaurants()
                .take(6)

            val categories = menuRepository.getCategories()

            val userId = session.getUserId()

            val user = if (userId > 0L) {
                UserRepository(this).getUserById(userId)
            } else {
                null
            }

            val recentOrder = if (userId > 0L) {
                OrderRepository(this)
                    .getMostRecentOrderForUser(userId)
            } else {
                null
            }

            val recentRestaurant = recentOrder?.let {
                restaurantRepository.getRestaurantById(
                    it.restaurantId.toLong()
                )
            }

            val profileFile = user?.profilePicture
                ?.takeIf { it.isNotBlank() }
                ?.let { File(filesDir, it) }

            runOnUiThread {
                val firstName = user?.firstName
                    ?.trim()
                    .orEmpty()

                findViewById<TextView>(R.id.tvUsername).text =
                    if (firstName.isEmpty()) {
                        "Hi,"
                    } else {
                        "Hi, $firstName"
                    }

                val profileImage =
                    findViewById<ImageView>(R.id.ivProfile)

                if (profileFile != null && profileFile.exists()) {
                    profileImage.setImageURI(
                        Uri.fromFile(profileFile)
                    )
                } else {
                    profileImage.setImageResource(
                        R.drawable.default_profile2
                    )
                }

                restaurantAdapter.submitList(restaurants)
                categoryAdapter.submitList(categories)

                val recentImage =
                    findViewById<ImageView>(
                        R.id.ivRecentOrderRestaurant
                    )

                val recentName =
                    findViewById<TextView>(
                        R.id.tvRecentOrderRestaurant
                    )

                val recentDeliveryTime =
                    findViewById<TextView>(
                        R.id.tvRecentOrderDeliveryTime
                    )

                val recentCategory =
                    findViewById<TextView>(
                        R.id.tvRecentOrderCategory
                    )

                val noRecentOrders =
                    findViewById<TextView>(
                        R.id.tvNoRecentOrders
                    )

                if (recentOrder != null && recentRestaurant != null) {
                    recentImage.visibility = View.VISIBLE
                    recentName.visibility = View.VISIBLE
                    recentDeliveryTime.visibility = View.VISIBLE
                    recentCategory.visibility = View.VISIBLE
                    noRecentOrders.visibility = View.GONE

                    val imageResource = resources.getIdentifier(
                        recentRestaurant.image,
                        "drawable",
                        packageName
                    )

                    if (imageResource != 0) {
                        recentImage.setImageResource(imageResource)
                    }

                    recentName.text = recentRestaurant.name
                    recentDeliveryTime.text =
                        recentRestaurant.deliveryTime
                    recentCategory.text =
                        recentRestaurant.category

                } else {
                    recentImage.visibility = View.GONE
                    recentName.visibility = View.GONE
                    recentDeliveryTime.visibility = View.GONE
                    recentCategory.visibility = View.GONE
                    noRecentOrders.visibility = View.VISIBLE
                }
            }
        }
    }

    private fun openSearch() {
        val query = findViewById<EditText>(R.id.etSearch)
            .text
            .toString()
            .trim()

        startActivity(
            Intent(
                this,
                SearchActivity::class.java
            ).putExtra(
                SearchActivity.EXTRA_QUERY,
                query
            )
        )
    }

    private fun openRestaurant(restaurant: Restaurant) {
        startActivity(
            Intent(
                this,
                RestaurantActivity::class.java
            ).putExtra(
                RestaurantActivity.EXTRA_RESTAURANT_ID,
                restaurant.id
            )
        )
    }

    private fun goToLogin() {
        val intent = Intent(
            this,
            LoginActivity::class.java
        ).apply {
            flags =
                Intent.FLAG_ACTIVITY_NEW_TASK or
                        Intent.FLAG_ACTIVITY_CLEAR_TASK
        }

        startActivity(intent)
        finish()
    }

    override fun onDestroy() {
        executor.shutdown()
        super.onDestroy()
    }

    private val notificationPermissionLauncher =
        registerForActivityResult(
            ActivityResultContracts.RequestPermission()
        ) { granted ->

            if (granted) {
                NotificationHelper.createNotificationChannel(this)
            }
        }


    private fun showNavigationMenu(anchor: View) {

        val popup = PopupMenu(this, anchor)

        popup.menuInflater.inflate(
            R.menu.main_menu,
            popup.menu
        )

        popup.setOnMenuItemClickListener { item ->

            when (item.itemId) {

                R.id.menuProfile -> {

                    startActivity(
                        Intent(this, ProfileActivity::class.java)
                    )

                    true
                }

                R.id.menuLogout -> {

                    confirmLogout()

                    true
                }

                else -> false
            }
        }

        popup.show()
    }


    private fun confirmLogout() {

        AlertDialog.Builder(this)

            .setTitle("Log out?")

            .setMessage(
                "Are you sure you want to log out of your account?"
            )

            .setNegativeButton("Cancel", null)

            .setPositiveButton("Logout") { _, _ ->

                // Clear the current login session
                SessionManager(this).logout()

                Toast.makeText(
                    this,
                    "Logged out successfully.",
                    Toast.LENGTH_SHORT
                ).show()

                // Redirect to Login screen
                val intent = Intent(
                    this,
                    LoginActivity::class.java
                ).apply {

                    flags = Intent.FLAG_ACTIVITY_NEW_TASK or
                            Intent.FLAG_ACTIVITY_CLEAR_TASK
                }

                startActivity(intent)

                finish()
            }

            .show()
    }


}