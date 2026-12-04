
package com.example.click2eat.home

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.EditText
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import android.widget.PopupMenu
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.click2eat.R
import com.example.click2eat.auth.LoginActivity
import com.example.click2eat.auth.ProfileActivity
import com.example.click2eat.auth.SessionManager
import com.example.click2eat.cart.CartActivity
import com.example.click2eat.database.DatabaseSeeder
import com.example.click2eat.database.MenuRepository
import com.example.click2eat.database.RestaurantRepository
import com.example.click2eat.database.UserRepository
import com.example.click2eat.orders.OrderHistoryActivity
import java.io.File
import java.util.concurrent.Executors
import androidx.recyclerview.widget.LinearLayoutManager

class RestaurantsActivity : AppCompatActivity() {

    companion object {
        const val EXTRA_CATEGORY = "category"
    }

    private val executor =
        Executors.newSingleThreadExecutor()

    private lateinit var repository: RestaurantRepository
    private lateinit var adapter: RestaurantAdapter
    private lateinit var categoryAdapter: CategoryAdapter
    private lateinit var session: SessionManager
    private lateinit var search: EditText

    private var selectedCategory = ""
    private var latestRequestId = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        session = SessionManager(this)

        if (!session.isLoggedIn()) {
            goToLogin()
            return
        }

        setContentView(R.layout.activity_restaurants)

        findViewById<View>(R.id.btnMenu).setOnClickListener { view ->

            PopupMenu(this, view).apply {
                menu.add("My Profile")
                menu.add("Logout")

                setOnMenuItemClickListener { item ->

                    when (item.title.toString()) {
                        "My Profile" -> {
                            startActivity(
                                Intent(
                                    this@RestaurantsActivity,
                                    ProfileActivity::class.java
                                )
                            )
                        }

                        "Logout" -> {
                            SessionManager(this@RestaurantsActivity).logout()
                            finishAffinity()
                        }
                    }

                    true
                }
            }.show()
        }

        repository = RestaurantRepository(this)

        search = findViewById(R.id.etSearch)

        selectedCategory = intent
            .getStringExtra(EXTRA_CATEGORY)
            .orEmpty()
            .trim()

        // ==========================================
        // PROFILE
        // ==========================================

        findViewById<ImageView>(R.id.ivProfile)
            .setOnClickListener {

                startActivity(
                    Intent(this, ProfileActivity::class.java)
                )
            }

        // ==========================================
        // HOME
        // ==========================================

        findViewById<View>(R.id.btnHome)
            .setOnClickListener {

                startActivity(
                    Intent(this, HomeActivity::class.java).apply {
                        flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or
                                Intent.FLAG_ACTIVITY_SINGLE_TOP
                    }
                )

                finish()
            }

        // ==========================================
        // CART
        // ==========================================

        findViewById<View>(R.id.btnCart)
            .setOnClickListener {

                startActivity(
                    Intent(this, CartActivity::class.java)
                )
            }

        // ==========================================
        // RESTAURANTS - RESET FILTER
        // ==========================================

        findViewById<View>(R.id.btnRestaurants)
            .setOnClickListener {

                selectedCategory = ""

                intent.removeExtra(EXTRA_CATEGORY)

                search.text.clear()

                loadRestaurants()
            }

        // ==========================================
        // ORDER HISTORY
        // ==========================================

        findViewById<View>(R.id.btnOrders)
            .setOnClickListener {

                startActivity(
                    Intent(this, OrderHistoryActivity::class.java)
                )
            }

        // ==========================================
        // RESTAURANT ADAPTER
        // ==========================================

        adapter = RestaurantAdapter { restaurant ->

            startActivity(
                Intent(this, RestaurantActivity::class.java)
                    .putExtra(
                        RestaurantActivity.EXTRA_RESTAURANT_ID,
                        restaurant.id
                    )
            )
        }

        // ==========================================
        // CATEGORY ADAPTER
        // ==========================================

        categoryAdapter = CategoryAdapter { category ->

            selectedCategory = category.name.trim()

            // Clear previous search
            search.text.clear()

            // Filter by selected category
            loadRestaurants(
                category = selectedCategory
            )
        }

        // ==========================================
        // CATEGORY RECYCLERVIEW
        // ==========================================

        findViewById<RecyclerView>(
            R.id.rvCategories
        ).apply {

            layoutManager = GridLayoutManager(
                this@RestaurantsActivity,
                4
            )

            adapter = categoryAdapter
        }

        // ==========================================
        // RESTAURANT RECYCLERVIEW
        // ==========================================

        findViewById<RecyclerView>(R.id.rvRestaurants).apply {

            layoutManager = LinearLayoutManager(
                this@RestaurantsActivity
            )

            adapter = this@RestaurantsActivity.adapter

            isNestedScrollingEnabled = false

            setHasFixedSize(false)
        }

        // ==========================================
        // SEARCH BUTTON
        // ==========================================

        findViewById<View>(R.id.btnSearch)
            .setOnClickListener {
                performSearch()
            }

        // ==========================================
        // KEYBOARD SEARCH
        // ==========================================

        search.setOnEditorActionListener { _, _, _ ->

            performSearch()

            true
        }

        // ==========================================
        // INITIALIZE DATA
        // ==========================================

        initializeData()
    }

    // ==========================================
    // INITIALIZE DATABASE AND CATEGORIES
    // ==========================================

    private fun initializeData() {

        executor.execute {

            try {

                DatabaseSeeder.seed(applicationContext)

                val categories =
                    MenuRepository(this).getCategories()

                runOnUiThread {

                    if (isFinishing || isDestroyed) {
                        return@runOnUiThread
                    }

                    categoryAdapter.submitList(categories)
                }

            } catch (e: Exception) {

                Log.e(
                    "Click2EatRestaurants",
                    "Database initialization failed",
                    e
                )

                runOnUiThread {

                    if (!isFinishing && !isDestroyed) {
                        Toast.makeText(
                            this,
                            "Unable to initialize restaurant data.",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                }
            }
        }

        // Load restaurants after database initialization
        loadRestaurants(
            category = selectedCategory
        )
    }

    // ==========================================
    // PERFORM KEYWORD SEARCH
    // ==========================================

    private fun performSearch() {

        val keyword = search.text
            .toString()
            .trim()

        // Reset category when performing a search
        selectedCategory = ""

        intent.removeExtra(EXTRA_CATEGORY)

        loadRestaurants(
            keyword = keyword
        )
    }

    // ==========================================
    // LOAD AND FILTER RESTAURANTS
    // ==========================================

    private fun loadRestaurants(
        category: String = "",
        keyword: String = ""
    ) {

        val selected = category.trim()
        val query = keyword.trim()

        val requestId = ++latestRequestId

        executor.execute {

            try {

                val restaurants = when {

                    // FILTER BY CATEGORY
                    selected.isNotEmpty() -> {

                        repository.getRestaurantsByCategory(
                            selected
                        )
                    }

                    // SEARCH BY KEYWORD
                    query.isNotEmpty() -> {

                        repository.searchRestaurants(
                            query
                        )
                    }

                    // DISPLAY ALL RESTAURANTS
                    else -> {

                        repository.getAllRestaurants()
                    }
                }

                Log.d(
                    "Click2EatRestaurants",
                    "Category: $selected"
                )

                Log.d(
                    "Click2EatRestaurants",
                    "Keyword: $query"
                )

                Log.d(
                    "Click2EatRestaurants",
                    "Restaurants found: ${restaurants.size}"
                )

                runOnUiThread {

                    if (isFinishing || isDestroyed) {
                        return@runOnUiThread
                    }

                    if (requestId != latestRequestId) {
                        return@runOnUiThread
                    }

                    adapter.submitList(restaurants)
                    Log.d(
                        "Click2EatRestaurants",
                        "Adapter item count: ${adapter.itemCount}"
                    )

                    val noRestaurants =
                        findViewById<TextView>(
                            R.id.tvNoRestaurants
                        )

                    noRestaurants.text = when {

                        selected.isNotEmpty() ->
                            "No restaurants found in $selected."

                        query.isNotEmpty() ->
                            "No restaurants found for \"$query\"."

                        else ->
                            "No restaurants found."
                    }

                    noRestaurants.visibility =
                        if (restaurants.isEmpty()) {
                            View.VISIBLE
                        } else {
                            View.GONE
                        }
                }

            } catch (e: Exception) {

                Log.e(
                    "Click2EatRestaurants",
                    "Unable to load restaurants",
                    e
                )

                runOnUiThread {

                    if (isFinishing || isDestroyed ||
                        requestId != latestRequestId
                    ) {
                        return@runOnUiThread
                    }

                    Toast.makeText(
                        this,
                        "Unable to load restaurants.",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
        }
    }

    // ==========================================
    // HANDLE NEW CATEGORY FROM HOME
    // ==========================================

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)

        setIntent(intent)

        selectedCategory = intent
            .getStringExtra(EXTRA_CATEGORY)
            .orEmpty()
            .trim()

        if (::adapter.isInitialized) {

            search.text.clear()

            loadRestaurants(
                category = selectedCategory
            )
        }
    }

    // ==========================================
    // REFRESH PROFILE IMAGE
    // ==========================================

    override fun onResume() {
        super.onResume()

        if (::session.isInitialized) {

            if (!session.isLoggedIn()) {
                goToLogin()
                return
            }

            loadProfileImage()
        }
    }

    private fun loadProfileImage() {

        val userId = session.getUserId()

        if (userId <= 0L) return

        executor.execute {

            try {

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
                        findViewById<ImageView>(
                            R.id.ivProfile
                        )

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

            } catch (e: Exception) {

                Log.e(
                    "Click2EatRestaurants",
                    "Unable to load profile image",
                    e
                )
            }
        }
    }

    // ==========================================
    // REDIRECT TO LOGIN
    // ==========================================

    private fun goToLogin() {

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

    override fun onDestroy() {

        executor.shutdown()

        super.onDestroy()
    }
}
