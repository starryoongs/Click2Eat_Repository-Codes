
package com.example.click2eat.database

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase

object DatabaseSeeder {

    // ==========================================
    // DATA CLASSES
    // ==========================================

    private data class RestaurantSeed(
        val name: String,
        val description: String,
        val image: String,
        val deliveryTime: String,
        val category: String
    )

    private data class MenuSeed(
        val name: String,
        val description: String,
        val priceCentavos: Int,
        val image: String
    )

    // ==========================================
    // MAIN SEED FUNCTION
    // ==========================================

    fun seed(context: Context) {

        val helper = DatabaseHelper(context.applicationContext)
        val database = helper.writableDatabase

        database.beginTransaction()

        try {
            val restaurantIds = seedRestaurants(database)

            seedBurgerKing(
                database,
                requireNotNull(restaurantIds["Burger King"])
            )

            seedJollibee(
                database,
                requireNotNull(restaurantIds["Jollibee"])
            )

            seedKFC(
                database,
                requireNotNull(restaurantIds["KFC"])
            )

            seedMcDo(
                database,
                requireNotNull(restaurantIds["McDo"])
            )

            seedRamenNagi(
                database,
                requireNotNull(restaurantIds["Ramen Nagi"])
            )

            seedStarbucks(
                database,
                requireNotNull(restaurantIds["Starbucks"])
            )

            seedTokyoTokyo(
                database,
                requireNotNull(restaurantIds["Tokyo Tokyo"])
            )

            database.setTransactionSuccessful()

        } finally {
            database.endTransaction()
        }
    }

    // ==========================================
    // RESTAURANT INITIALIZATION
    // ==========================================

    private fun seedRestaurants(
        database: SQLiteDatabase
    ): Map<String, Long> {

        val restaurants = listOf(

            RestaurantSeed(
                "Burger King",
                "Burgers, fries, and fastfood",
                "burgerking",
                "20-30 mins",
                "Fastfood, Burger, Beverage"
            ),

            RestaurantSeed(
                "Jollibee",
                "Fastfood favorites and chicken meals",
                "jollibee",
                "20-30 mins",
                "Fastfood, Burger, Beverage"
            ),

            RestaurantSeed(
                "KFC",
                "Chicken meals and sides",
                "kfc",
                "20-30 mins",
                "Fastfood, Burger, Beverage, Chicken"
            ),

            RestaurantSeed(
                "McDo",
                "Burgers, chicken, and fries",
                "mcdo",
                "20-30 mins",
                "Fastfood, Burger, Beverage, Chicken"
            ),

            RestaurantSeed(
                "Ramen Nagi",
                "Japanese and beverages",
                "ramen_nagi",
                "25-35 mins",
                "Japanese, Beverage"
            ),

            RestaurantSeed(
                "Starbucks",
                "Coffee, pastries, and beverages",
                "starbucks",
                "15-25 mins",
                "Coffee, Beverage, Pastry"
            ),

            RestaurantSeed(
                "Tokyo Tokyo",
                "Japanese and beverages",
                "tokyo_tokyo",
                "20-30 mins",
                "Japanese, Beverage"
            )
        )

        val restaurantIds = mutableMapOf<String, Long>()

        restaurants.forEach { restaurant ->

            val existingId = findRestaurantId(
                database,
                restaurant.name
            )

            val id = if (existingId != null) {
                existingId
            } else {
                val values = ContentValues().apply {
                    put("name", restaurant.name)
                    put("description", restaurant.description)
                    put("image", restaurant.image)
                    put("delivery_time", restaurant.deliveryTime)
                    put("category", restaurant.category)
                }

                database.insertOrThrow(
                    "restaurants",
                    null,
                    values
                )
            }

            restaurantIds[restaurant.name] = id
        }

        return restaurantIds
    }

    // ==========================================
    // BURGER KING MENU
    // ==========================================

    private fun seedBurgerKing(
        database: SQLiteDatabase,
        restaurantId: Long
    ) {

        val menuItems = listOf(

            MenuSeed(
                "Whopper",
                "Flame-grilled beef burger with classic fresh toppings.",
                25900,
                "whopper"
            ),

            MenuSeed(
                "4 Cheese Whopper",
                "Classic Burger King Whopper with four kinds of cheese.",
                22000,
                "cheese4"
            ),

            MenuSeed(
                "Bacon Burger",
                "Flame-grilled burger topped with crispy bacon.",
                17000,
                "baconburger"
            ),

            MenuSeed(
                "Iced Vanilla",
                "Cold vanilla flavored beverage.",
                8000,
                "icedvanilla"
            )
        )

        insertMenuItems(database, restaurantId, menuItems)
    }

    // ==========================================
    // JOLLIBEE MENU
    // ==========================================

    private fun seedJollibee(
        database: SQLiteDatabase,
        restaurantId: Long
    ) {

        val menuItems = listOf<MenuSeed>(
            MenuSeed(
                "Burger Steak",
                "Jollibee Burger Steak served with rice and savory mushroom gravy.",
                9900,
                "burgersteak"
            ),

            MenuSeed(
                "1pc Chickenjoy",
                "Jollibee crispy fried chicken served with rice.",
                9900,
                "chcken1"
            ),

            MenuSeed(
                "2pc Chickenjoy",
                "Two pieces of Jollibee crispy fried chicken served with rice.",
                18000,
                "baconburger"
            ),

            MenuSeed(
                "Jolly Float",
                "Refreshing soft drink topped with creamy vanilla ice cream.",
                5500,
                "float"
            )
        )

        insertMenuItems(database, restaurantId, menuItems)
    }

    // ==========================================
    // KFC MENU
    // ==========================================

    private fun seedKFC(
        database: SQLiteDatabase,
        restaurantId: Long
    ) {

        val menuItems = listOf(

            MenuSeed(
                "Zinger Burger",
                "KFC's famous Zinger Burger with a spicy, crispy chicken fillet, fresh lettuce, creamy mayo, and a soft sesame Kaiser bun.",
                17500,
                "KFC_ZNGR"
            ),

            MenuSeed(
                "Mini Brownie",
                "KFC's famous Zinger Burger with a spicy, crispy chicken fillet, fresh lettuce, creamy mayo, and a soft sesame Kaiser bun.",
                4500,
                "kfc_brownie"
            ),

            MenuSeed(
                    "Shots Fully Loaded Meal\n",
            "1pc Original/Hot & Crispy Chicken, Fun Shots, Rice, Jr. Mushroom Soup, Mashed Potato & Drink.",
            275000,
            "KFC_SHOTFLBOXCBO"
        ),
            MenuSeed(
                    "1-pc Chicken Ala Carte\n",
            "1 piece of your favorite Original Recipe or Hot and Crispy chicken paired with steamed rice.",
            115000,
            "KFC_1PCCHK"

        )

        insertMenuItems(database, restaurantId, menuItems)
    }

    // ==========================================
    // MCDO MENU
    // ==========================================

    private fun seedMcDo(
        database: SQLiteDatabase,
        restaurantId: Long
    ) {

        val menuItems = listOf(

            MenuSeed(
                "Big Mac",
                "Beef patties, lettuce, cheese, pickles, and sauce.",
                19900,
                "bigmac"
            ),

            MenuSeed(
                "Chicken Sandwich",
                "Juicy chicken patty with creamy mayonnaise.",
                7500,
                "chicken_sandwich"
            ),

            MenuSeed(
                "Chicken Nuggets",
                "Six crispy chicken pieces.",
                12000,
                "nuggets"
            ),

            MenuSeed(
                "Fries",
                "Hot and crunchy straight-cut fries.",
                7000,
                "mcdo_fries"
            )
        )

        insertMenuItems(database, restaurantId, menuItems)
    }

    // ==========================================
    // RAMEN NAGI MENU
    // ==========================================

    private fun seedRamenNagi(
        database: SQLiteDatabase,
        restaurantId: Long
    ) {

        val menuItems = listOf<MenuSeed>(
            // Add Ramen Nagi menu items here.
        )

        insertMenuItems(database, restaurantId, menuItems)
    }

    // ==========================================
    // STARBUCKS MENU
    // ==========================================

    private fun seedStarbucks(
        database: SQLiteDatabase,
        restaurantId: Long
    ) {

        val menuItems = listOf<MenuSeed>(
            // Add Starbucks menu items here.
        )

        insertMenuItems(database, restaurantId, menuItems)
    }

    // ==========================================
    // TOKYO TOKYO MENU
    // ==========================================

    private fun seedTokyoTokyo(
        database: SQLiteDatabase,
        restaurantId: Long
    ) {

        val menuItems = listOf<MenuSeed>(
            // Add Tokyo Tokyo menu items here.
        )

        insertMenuItems(database, restaurantId, menuItems)
    }

    // ==========================================
    // REUSABLE MENU INSERTION
    // ==========================================

    private fun insertMenuItems(
        database: SQLiteDatabase,
        restaurantId: Long,
        menuItems: List<MenuSeed>
    ) {

        menuItems.forEach { item ->

            val existingId = findMenuItemId(
                database,
                restaurantId,
                item.name
            )

            if (existingId == null) {

                val values = ContentValues().apply {
                    put("restaurant_id", restaurantId)
                    putNull("category_id")
                    put("name", item.name)
                    put("description", item.description)
                    put("price", item.priceCentavos)
                    put("image", item.image)
                    put("available", 1)
                }

                database.insertOrThrow(
                    "menu_items",
                    null,
                    values
                )
            }
        }
    }

    // ==========================================
    // FIND RESTAURANT ID
    // ==========================================

    private fun findRestaurantId(
        database: SQLiteDatabase,
        name: String
    ): Long? {

        database.query(
            "restaurants",
            arrayOf("id"),
            "name = ?",
            arrayOf(name),
            null,
            null,
            null
        ).use { cursor ->

            if (cursor.moveToFirst()) {
                return cursor.getLong(0)
            }
        }

        return null
    }

    // ==========================================
    // FIND MENU ITEM ID
    // ==========================================

    private fun findMenuItemId(
        database: SQLiteDatabase,
        restaurantId: Long,
        name: String
    ): Long? {

        database.query(
            "menu_items",
            arrayOf("id"),
            "restaurant_id = ? AND name = ?",
            arrayOf(
                restaurantId.toString(),
                name
            ),
            null,
            null,
            null
        ).use { cursor ->

            if (cursor.moveToFirst()) {
                return cursor.getLong(0)
            }
        }

        return null
    }
}
