
package com.example.click2eat.home

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.text.Editable
import android.text.TextWatcher
import android.util.Log
import android.view.View
import android.widget.EditText
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.click2eat.R
import com.example.click2eat.auth.LoginActivity
import com.example.click2eat.auth.ProfileActivity
import com.example.click2eat.auth.SessionManager
import com.example.click2eat.cart.CartActivity
import com.example.click2eat.database.CartRepository
import com.example.click2eat.database.MenuRepository
import com.example.click2eat.database.RestaurantRepository
import com.example.click2eat.database.UserRepository
import com.example.click2eat.orders.OrderHistoryActivity
import java.io.File
import java.util.concurrent.Executors

class SearchActivity : AppCompatActivity() {

    companion object {
        const val EXTRA_QUERY = "query"
    }

    private val executor =
        Executors.newSingleThreadExecutor()

    private val searchHandler =
        Handler(Looper.getMainLooper())

    private var searchRunnable: Runnable? = null
    private var latestSearchId = 0

    private lateinit var restaurantAdapter: RestaurantAdapter
    private lateinit var menuAdapter: MenuItemAdapter

    private lateinit var restaurantRepository: RestaurantRepository
    private lateinit var menuRepository: MenuRepository
    private lateinit var cartRepository: CartRepository
    private lateinit var session: SessionManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        session = SessionManager(this)

        if (!session.isLoggedIn()) {
            startActivity(
                Intent(this, LoginActivity::class.java)
            )
            finish()
            return
        }

        setContentView(R.layout.activity_search)

        restaurantRepository = RestaurantRepository(this)
        menuRepository = MenuRepository(this)
        cartRepository = CartRepository(this)

        setupNavigation()

        val search = findViewById<EditText>(R.id.etSearch)

        // RESTAURANT ADAPTER

        restaurantAdapter = RestaurantAdapter { restaurant ->

            startActivity(
                Intent(this, RestaurantActivity::class.java)
                    .putExtra(
                        RestaurantActivity.EXTRA_RESTAURANT_ID,
                        restaurant.id
                    )
            )
        }

        // MENU ADAPTER AND ADD TO CART

        menuAdapter = MenuItemAdapter { menuItem ->

            val userId = session.getUserId().toInt()

            if (userId <= 0) {
                Toast.makeText(
                    this,
                    "Please log in first.",
                    Toast.LENGTH_SHORT
                ).show()

                return@MenuItemAdapter
            }

            executor.execute {

                try {

                    val added = cartRepository.addToCart(
                        userId = userId,
                        menuItemId = menuItem.id.toInt(),
                        quantity = 1
                    )

                    runOnUiThread {

                        if (isFinishing || isDestroyed) {
                            return@runOnUiThread
                        }

                        Toast.makeText(
                            this,
                            if (added) {
                                "Added ${menuItem.name} to cart!"
                            } else {
                                "Could not add ${menuItem.name} to cart."
                            },
                            Toast.LENGTH_SHORT
                        ).show()
                    }

                } catch (e: Exception) {

                    Log.e("Click2EatSearch", "Cart error", e)

                    runOnUiThread {
                        if (!isFinishing && !isDestroyed) {
                            Toast.makeText(
                                this,
                                "Unable to add item to cart.",
                                Toast.LENGTH_SHORT
                            ).show()
                        }
                    }
                }
            }
        }

        // RESTAURANT RECYCLERVIEW

        findViewById<RecyclerView>(
            R.id.rvRestaurantResults
        ).apply {
            layoutManager = LinearLayoutManager(
                this@SearchActivity
            )
            adapter = restaurantAdapter
        }

        // MENU RECYCLERVIEW

        findViewById<RecyclerView>(
            R.id.rvMenuResults
        ).apply {
            layoutManager = LinearLayoutManager(
                this@SearchActivity
            )
            adapter = menuAdapter
        }

        // RECEIVE SEARCH QUERY FROM HOME

        search.setText(
            intent.getStringExtra(EXTRA_QUERY).orEmpty()
        )

        // SEARCH BUTTON

        findViewById<View>(R.id.btnSearch)
            .setOnClickListener {

                searchHandler.removeCallbacksAndMessages(null)

                load(search.text.toString())
            }

        // KEYBOARD SEARCH

        search.setOnEditorActionListener { _, _, _ ->

            searchHandler.removeCallbacksAndMessages(null)

            load(search.text.toString())

            true
        }

        // AUTOMATIC SEARCH WHILE TYPING

        search.addTextChangedListener(object : TextWatcher {

            override fun beforeTextChanged(
                s: CharSequence?,
                start: Int,
                count: Int,
                after: Int
            ) {}

            override fun onTextChanged(
                s: CharSequence?,
                start: Int,
                before: Int,
                count: Int
            ) {

                searchRunnable?.let {
                    searchHandler.removeCallbacks(it)
                }

                // Invalidate older search results
                latestSearchId++

                val keyword = s?.toString().orEmpty()

                searchRunnable = Runnable {
                    load(keyword)
                }

                searchHandler.postDelayed(
                    searchRunnable!!,
                    300
                )
            }

            override fun afterTextChanged(s: Editable?) {}
        })

        // INITIAL SEARCH

        load(search.text.toString())
    }

    // ==========================================
    // LOAD SEARCH RESULTS
    // ==========================================

    private fun load(keyword: String) {

        val query = keyword.trim()
        val requestId = ++latestSearchId

        executor.execute {

            try {

                val restaurants =
                    restaurantRepository.searchRestaurants(query)

                val menuItems =
                    menuRepository.searchMenuItems(query)

                Log.d(
                    "Click2EatSearch",
                    "Query: $query"
                )

                Log.d(
                    "Click2EatSearch",
                    "Restaurants found: ${restaurants.size}"
                )

                Log.d(
                    "Click2EatSearch",
                    "Menu items found: ${menuItems.size}"
                )

                runOnUiThread {

                    if (isFinishing || isDestroyed) {
                        return@runOnUiThread
                    }

                    if (requestId != latestSearchId) {
                        return@runOnUiThread
                    }

                    restaurantAdapter.submitList(restaurants)
                    menuAdapter.submitList(menuItems)

                    val restaurantResults =
                        findViewById<RecyclerView>(
                            R.id.rvRestaurantResults
                        )

                    val menuResults =
                        findViewById<RecyclerView>(
                            R.id.rvMenuResults
                        )

                    restaurantResults.visibility =
                        if (restaurants.isEmpty()) {
                            View.GONE
                        } else {
                            View.VISIBLE
                        }

                    menuResults.visibility =
                        if (menuItems.isEmpty()) {
                            View.GONE
                        } else {
                            View.VISIBLE
                        }

                    val noResults =
                        findViewById<TextView>(R.id.tvNoResults)

                    if (restaurants.isEmpty() &&
                        menuItems.isEmpty()
                    ) {

                        noResults.text =
                            "No results found for \"$query\""

                        noResults.visibility = View.VISIBLE

                    } else {

                        noResults.visibility = View.GONE
                    }
                }

            } catch (e: Exception) {

                Log.e(
                    "Click2EatSearch",
                    "Search failed",
                    e
                )

                runOnUiThread {

                    if (isFinishing || isDestroyed ||
                        requestId != latestSearchId
                    ) {
                        return@runOnUiThread
                    }

                    Toast.makeText(
                        this,
                        "Unable to search. Please try again.",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
        }
    }

    // ==========================================
    // NAVIGATION
    // ==========================================

    private fun setupNavigation() {

        findViewById<View>(R.id.ivProfile)
            ?.setOnClickListener {

                startActivity(
                    Intent(this, ProfileActivity::class.java)
                )
            }

        findViewById<View>(R.id.btnHome)
            ?.setOnClickListener {

                navigateTo(HomeActivity::class.java)
            }

        findViewById<View>(R.id.btnRestaurants)
            ?.setOnClickListener {

                navigateTo(RestaurantsActivity::class.java)
            }

        findViewById<View>(R.id.btnCart)
            ?.setOnClickListener {

                navigateTo(CartActivity::class.java)
            }

        findViewById<View>(R.id.btnOrders)
            ?.setOnClickListener {

                navigateTo(OrderHistoryActivity::class.java)
            }
    }

    private fun navigateTo(activity: Class<*>) {

        startActivity(
            Intent(this, activity).apply {

                flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or
                        Intent.FLAG_ACTIVITY_SINGLE_TOP
            }
        )

        finish()
    }

    // ==========================================
    // PROFILE IMAGE
    // ==========================================

    override fun onResume() {
        super.onResume()

        if (::session.isInitialized && session.isLoggedIn()) {
            loadProfileImage()
        }
    }

    private fun loadProfileImage() {

        val userId = session.getUserId()

        if (userId <= 0L) return

        executor.execute {

            val user =
                UserRepository(this).getUserById(userId)

            val profileFile = user?.profilePicture
                ?.takeIf { it.isNotBlank() }
                ?.let { File(filesDir, it) }

            runOnUiThread {

                if (isFinishing || isDestroyed) {
                    return@runOnUiThread
                }

                val profileImage =
                    findViewById<ImageView>(R.id.ivProfile)

                if (profileFile != null &&
                    profileFile.exists()
                ) {

                    profileImage.setImageURI(
                        Uri.fromFile(profileFile)
                    )

                } else {

                    profileImage.setImageResource(
                        R.drawable.default_profile2
                    )
                }
            }
        }
    }

    override fun onDestroy() {

        searchHandler.removeCallbacksAndMessages(null)

        executor.shutdown()

        super.onDestroy()
    }
}
