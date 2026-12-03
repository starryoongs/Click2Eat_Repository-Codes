
package com.example.click2eat.home

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.click2eat.R
import com.example.click2eat.auth.ProfileActivity
import com.example.click2eat.auth.SessionManager
import com.example.click2eat.cart.CartActivity
import com.example.click2eat.database.CartRepository
import com.example.click2eat.database.DatabaseSeeder
import com.example.click2eat.database.MenuRepository
import com.example.click2eat.database.RestaurantRepository
import com.example.click2eat.database.UserRepository
import com.example.click2eat.models.MenuItem
import com.example.click2eat.orders.OrderHistoryActivity
import java.io.File
import java.util.concurrent.Executors
import android.graphics.Color
import android.view.Gravity
import android.widget.LinearLayout
import com.example.click2eat.models.Category

class RestaurantActivity : AppCompatActivity() {

    companion object {
        const val EXTRA_RESTAURANT_ID = "restaurant_id"
    }

    private val executor =
        Executors.newSingleThreadExecutor()

    private lateinit var menuAdapter: MenuItemAdapter
    private lateinit var cartRepository: CartRepository
    private lateinit var sessionManager: SessionManager

    private var restaurantId = -1L

    private var allMenuItems: List<MenuItem> = emptyList()

    private var menuCategories: List<Category> = emptyList()

    private var selectedCategoryId: Long? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContentView(R.layout.activity_restaurant)

        restaurantId = intent.getLongExtra(
            EXTRA_RESTAURANT_ID,
            -1L
        )

        if (restaurantId <= 0L) {
            finish()
            return
        }

        cartRepository = CartRepository(this)
        sessionManager = SessionManager(this)

        setupNavigation()

        // ==========================================
        // MENU ADAPTER
        // ==========================================

        menuAdapter = MenuItemAdapter(

            onAddToCart = { menuItem ->
                changeQuantity(menuItem, true)
            },

            onDecreaseQuantity = { menuItem ->
                changeQuantity(menuItem, false)
            }
        )

        // ==========================================
        // MENU RECYCLERVIEW
        // ==========================================

        findViewById<RecyclerView>(
            R.id.rvMenuItems
        ).apply {

            layoutManager = LinearLayoutManager(
                this@RestaurantActivity
            )

            adapter = menuAdapter

            isNestedScrollingEnabled = false

            setHasFixedSize(false)
        }

        loadRestaurant()
    }

    // ==========================================
    // NAVIGATION BUTTONS
    // ==========================================

    private fun setupNavigation() {

        // Back Button

        findViewById<View>(R.id.btnBack)
            .setOnClickListener {
                finish()
            }

        // Profile

        findViewById<ImageView>(R.id.ivProfile)
            .setOnClickListener {

                startActivity(
                    Intent(this, ProfileActivity::class.java)
                )
            }

        // Cart

        findViewById<View>(R.id.btnCart)
            .setOnClickListener {

                startActivity(
                    Intent(this, CartActivity::class.java)
                )
            }

        // Restaurants

        findViewById<View>(R.id.btnRestaurants)
            .setOnClickListener {

                startActivity(
                    Intent(this, RestaurantsActivity::class.java)
                        .apply {
                            flags =
                                Intent.FLAG_ACTIVITY_CLEAR_TOP or
                                        Intent.FLAG_ACTIVITY_SINGLE_TOP
                        }
                )

                finish()
            }

        // Home

        findViewById<View>(R.id.btnHome)
            .setOnClickListener {

                startActivity(
                    Intent(this, HomeActivity::class.java)
                        .apply {
                            flags =
                                Intent.FLAG_ACTIVITY_CLEAR_TOP or
                                        Intent.FLAG_ACTIVITY_SINGLE_TOP
                        }
                )

                finish()
            }

        // Order History

        findViewById<View>(R.id.btnOrders)
            .setOnClickListener {

                startActivity(
                    Intent(this, OrderHistoryActivity::class.java)
                        .apply {
                            flags =
                                Intent.FLAG_ACTIVITY_CLEAR_TOP or
                                        Intent.FLAG_ACTIVITY_SINGLE_TOP
                        }
                )

                finish()
            }
    }

    // ==========================================
    // LOAD RESTAURANT AND MENU ITEMS
    // ==========================================

    private fun loadRestaurant() {

        executor.execute {

            try {

                DatabaseSeeder.seed(applicationContext)

                val restaurant =
                    RestaurantRepository(this)
                        .getRestaurantById(restaurantId)

                val menuRepository = MenuRepository(this)

                val menuItems =
                    menuRepository.getMenuItemsForRestaurant(
                        restaurantId
                    )

                val categories =
                    menuRepository.getMenuCategoriesForRestaurant(
                        restaurantId
                    )

                val userId =
                    sessionManager.getUserId().toInt()

                val quantities =
                    cartRepository.getCartQuantities(userId)

                runOnUiThread {

                    if (isFinishing || isDestroyed) {
                        return@runOnUiThread
                    }

                    if (restaurant == null) {
                        finish()
                        return@runOnUiThread
                    }

                    // Restaurant Name

                    findViewById<TextView>(
                        R.id.tvRestaurantName
                    ).text = restaurant.name

                    // Restaurant Description

                    findViewById<TextView>(
                        R.id.tvRestaurantDescription
                    ).text = restaurant.description.orEmpty()

                    // Delivery Time

                    findViewById<TextView>(
                        R.id.tvDeliveryTime
                    ).text = restaurant.deliveryTime.orEmpty()

                    // Restaurant Image

                    val imageResource = resources.getIdentifier(
                        restaurant.image.orEmpty(),
                        "drawable",
                        packageName
                    )

                    findViewById<ImageView>(
                        R.id.ivRestaurantImage
                    ).setImageResource(

                        if (imageResource != 0) {
                            imageResource
                        } else {
                            R.drawable.click2eat_logo_no_bg
                        }
                    )

                    allMenuItems = menuItems

                    menuCategories = categories

                    selectedCategoryId = null

                    setupMenuCategories()

                    filterMenuItems()

                    menuAdapter.setQuantities(quantities)
                }

            } catch (e: Exception) {

                Log.e(
                    "RestaurantActivity",
                    "Unable to load restaurant",
                    e
                )

                runOnUiThread {

                    if (!isFinishing && !isDestroyed) {

                        Toast.makeText(
                            this,
                            "Unable to load restaurant menu.",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                }
            }
        }
    }


    private fun setupMenuCategories() {

        val container = findViewById<LinearLayout>(
            R.id.llMenuCategories
        )

        container.removeAllViews()

        // All menu items
        addCategoryButton(
            container,
            "All",
            null
        )

        // Individual categories
        menuCategories.forEach { category ->

            addCategoryButton(
                container,
                category.name,
                category.id
            )
        }
    }


    private fun addCategoryButton(
        container: LinearLayout,
        categoryName: String,
        categoryId: Long?
    ) {

        val button = TextView(this).apply {

            text = categoryName

            textSize = 13f

            gravity = Gravity.CENTER

            setPadding(
                dpToPx(18),
                dpToPx(10),
                dpToPx(18),
                dpToPx(10)
            )

            isClickable = true
            isFocusable = true

            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply {

                marginEnd = dpToPx(8)
            }

            // Selected category appearance

            if (selectedCategoryId == categoryId) {

                setBackgroundResource(
                    R.drawable.bg_menu_category_selected
                )

                setTextColor(Color.WHITE)

            } else {

                setBackgroundResource(
                    R.drawable.bg_menu_category_unselected
                )

                setTextColor(
                    Color.parseColor("#EC6AA7")
                )
            }

            // Handle category selection

            setOnClickListener {

                selectedCategoryId = categoryId

                setupMenuCategories()

                filterMenuItems()
            }
        }

        container.addView(button)
    }

    private fun filterMenuItems() {

        val categoryId = selectedCategoryId

        executor.execute {

            val repository = MenuRepository(this)

            val filteredItems = if (categoryId == null) {

                // Retrieve ALL food items from the restaurant
                repository.getMenuItemsForRestaurant(restaurantId)

            } else {

                // Retrieve food items from selected category
                repository.getMenuItemsByCategory(
                    restaurantId,
                    categoryId
                )
            }

            runOnUiThread {

                if (!isFinishing && !isDestroyed &&
                    selectedCategoryId == categoryId
                ) {
                    menuAdapter.submitList(filteredItems)
                }
            }
        }
    }

    private fun dpToPx(dp: Int): Int {

        return (
                dp * resources.displayMetrics.density + 0.5f
                ).toInt()
    }

    // ==========================================
    // INCREASE OR DECREASE QUANTITY
    // ==========================================

    private fun changeQuantity(
        menuItem: MenuItem,
        increase: Boolean
    ) {

        val userId =
            sessionManager.getUserId().toInt()

        if (userId <= 0) {

            Toast.makeText(
                this,
                "Please log in first.",
                Toast.LENGTH_SHORT
            ).show()

            return
        }

        executor.execute {

            try {

                val success = if (increase) {

                    // Increase Quantity

                    cartRepository.addToCart(
                        userId = userId,
                        menuItemId = menuItem.id.toInt(),
                        quantity = 1
                    )

                } else {

                    // Decrease Quantity

                    cartRepository.decreaseQuantity(
                        userId = userId,
                        menuItemId = menuItem.id.toInt()
                    )
                }

                // Retrieve Updated Quantities

                val quantities =
                    cartRepository.getCartQuantities(userId)

                runOnUiThread {

                    if (isFinishing || isDestroyed) {
                        return@runOnUiThread
                    }

                    // Update Quantity Counter

                    menuAdapter.setQuantities(quantities)

                    // Only Show Toast if Operation Fails

                    if (!success) {

                        Toast.makeText(
                            this,
                            "Unable to update ${menuItem.name}.",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                }

            } catch (e: Exception) {

                Log.e(
                    "RestaurantActivity",
                    "Unable to update cart quantity",
                    e
                )

                runOnUiThread {

                    if (!isFinishing && !isDestroyed) {

                        Toast.makeText(
                            this,
                            "Unable to update cart.",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                }
            }
        }
    }

    // ==========================================
    // REFRESH CART QUANTITIES
    // ==========================================

    private fun loadCartQuantities() {

        if (!::menuAdapter.isInitialized ||
            !::cartRepository.isInitialized ||
            !::sessionManager.isInitialized
        ) {
            return
        }

        val userId =
            sessionManager.getUserId().toInt()

        if (userId <= 0) {
            menuAdapter.setQuantities(emptyMap())
            return
        }

        executor.execute {

            try {

                val quantities =
                    cartRepository.getCartQuantities(userId)

                runOnUiThread {

                    if (!isFinishing && !isDestroyed) {

                        menuAdapter.setQuantities(quantities)
                    }
                }

            } catch (e: Exception) {

                Log.e(
                    "RestaurantActivity",
                    "Unable to retrieve cart quantities",
                    e
                )
            }
        }
    }

    // ==========================================
    // REFRESH WHEN RETURNING TO SCREEN
    // ==========================================

    override fun onResume() {
        super.onResume()

        if (::sessionManager.isInitialized) {

            loadProfileImage()

            loadCartQuantities()
        }
    }

    // ==========================================
    // LOAD PROFILE IMAGE
    // ==========================================

    private fun loadProfileImage() {

        val userId = sessionManager.getUserId()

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
                    "RestaurantActivity",
                    "Unable to load profile image",
                    e
                )
            }
        }
    }

    override fun onDestroy() {

        executor.shutdown()

        super.onDestroy()
    }
}
