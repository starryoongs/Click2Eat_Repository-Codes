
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
        val image: String,
        val category: String = "Other"
    )

    // ==========================================
    // MAIN SEED FUNCTION
    // ==========================================

    fun seed(context: Context) {

        val helper = DatabaseHelper(context.applicationContext)
        val database = helper.writableDatabase

        database.beginTransaction()

        try {
            seedCategories(database)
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



    private fun seedCategories(database: SQLiteDatabase) {

        val categories = listOf(
            // Restaurant categories
            "Fastfood",
            "Burger",
            "Chicken",
            "Coffee",
            "Japanese",
            "Korean",
            "Pastry",
            "Beverage",

            // Additional menu categories
            "Meals",
            "Drinks",
            "Sides",
            "Desserts",
            "Ramen",
            "Non-Coffee",
            "Other"
        )

        categories.forEach { category ->

            getOrCreateCategoryId(database, category)
        }

        // Remove old unused test category
        database.delete(
            "categories",
            """
        name = ? AND NOT EXISTS (
            SELECT 1 FROM menu_items
            WHERE menu_items.category_id = categories.id
        )
        """.trimIndent(),
            arrayOf("Burgers")
        )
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
                "Fastfood, Burger, Beverage, Chicken"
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

            val values = ContentValues().apply {
                put("name", restaurant.name)
                put("description", restaurant.description)
                put("image", restaurant.image)
                put("delivery_time", restaurant.deliveryTime)
                put("category", restaurant.category)
            }

            val id = if (existingId == null) {

                database.insertOrThrow(
                    "restaurants",
                    null,
                    values
                )

            } else {

                database.update(
                    "restaurants",
                    values,
                    "id = ?",
                    arrayOf(existingId.toString())
                )

                existingId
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
                "whopper",
                "Burger"
            ),

            MenuSeed(
                "4 Cheese Whopper",
                "Classic Burger King Whopper with four kinds of cheese.",
                22000,
                "cheese4",
                "Burger"
            ),

            MenuSeed(
                "Bacon Burger",
                "Flame-grilled burger topped with crispy bacon.",
                17000,
                "baconburger",
                "Burger"
            ),

            MenuSeed(
                "4-Cheese Whopper Meal",
                "Flame-grilled beef with American, Swiss, mozzarella, and cheese sauce on a glazed sesame bun. Includes your choice of side and drink.",
                24100,
                "brgrkng_4whoppermeal",
                "Meals"
            ),

            MenuSeed(
                "6-pc. Chicken Nuggets",
                "Tender, juicy white-meat chicken nuggets with crispy, homestyle seasoned breading—perfect for dipping in your favorite sauce.",
                16200,
                "brgrkng_6nuggets",
                "Sides"
            ),

            MenuSeed(
                "Iced Vanilla",
                "Cold vanilla flavored beverage.",
                8000,
                "icedvanilla",
                "Drinks"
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
                "Special Cheesy Yumburger Solo",
                "Juicy, langhap-sarap Yumburger patty with cheese, dill pickle, onions, and ketchup in soft buns.",
                10200,
                "jollibee_yumburger",
                "Burger"
            ),

            MenuSeed(
                "Double Special Cheesy Yumburger Solo",
                "Two juicy, langhap-sarap Yumburger patties with cheese, dill pickle, onions, and ketchup in soft buns.",
                20300,
                "jollibee_doublecheeseyumburger",
                "Burger"
            ),

            MenuSeed(
                "Burger Steak",
                "Jollibee Burger Steak served with rice and savory mushroom gravy.",
                9900,
                "jollibee_burgersteak",
                "Meals"
            ),

            MenuSeed(
                "1pc Chickenjoy",
                "Jollibee crispy fried chicken served with rice.",
                9900,
                "jollibee_chicken1",
                "Meals"
            ),

            MenuSeed(
                "2pc Chickenjoy",
                "Two pieces of Jollibee crispy fried chicken served with rice.",
                18000,
                "jollibee_chicken2",
                "Meals"
            ),

            MenuSeed(
                "Chicken Macaroni Soup",
                "Warm, creamy chicken soup with tender macaroni, chicken pieces, and vegetables in a savory broth.",
                9000,
                "jollibee_macaronisoup",
                "Sides"
            ),

            MenuSeed(
                "6-pc. Chicken Nuggets",
                "Six crispy, golden chicken nuggets with tender, juicy white meat—perfect with your favorite dipping sauce.",
                15600,
                "jollibee_6nuggets",
                "Sides"
            ),

            MenuSeed(
                "Jolly Float",
                "Refreshing soft drink topped with creamy vanilla ice cream.",
                5500,
                "cokefloat",
                "Drinks"
            ),

            MenuSeed(
                "Iced Vanilla Regular",
                "Vanilla-flavored Iced coffee, freshly brewed, made from 100% Arabica beans",
                10100,
                "jollibee_coffee",
                "Drinks"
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
                "kfc_zinger",
                "Burger"
            ),

            MenuSeed(
                "1-pc Chicken Ala Carte",
                "1 piece of your favorite Original Recipe or Hot and Crispy chicken paired with steamed rice.",
                11500,
                "kfc_1pc",
                "Meals"

            ),

            MenuSeed(
                "Shots Fully Loaded Meal",
                "1pc Original/Hot & Crispy Chicken, Fun Shots, Rice, Jr. Mushroom Soup, Mashed Potato & Drink.",
                27500,
                "kfc_shot",
                "Meals"
            ),

            MenuSeed(
                "Regular Shots",
                "Fun bite-sized pieces of boneless chicken you can pop.",
                8900,
                "kfc_shots",
                "Meals"
            ),

            MenuSeed(
                "Mashed Potato Regular",
                "Smooth, creamy mashed potatoes topped with KFC’s signature gravy—the perfect side for fried chicken.",
                6500,
                "kfc_mashedpotato",
                "Sides"
            ),

            MenuSeed(
                "Crispy Fries",
                "Golden, crispy French fries with a savory sprinkle of salt—perfect for snacking or pairing with your favorite meal.",
                8300,
                "kfc_fries",
                "Sides"
            ),

            MenuSeed(
                "Mini Brownie",
                "Small but mighty, KFC's Mini Brownie packs all the rich, fudgy chocolate goodness you crave in one perfectly sized bite.",
                4500,
                "kfc_brownie",
                "Desserts"
            ),

            MenuSeed(
                "Chocolate Sundae",
                "Creamy soft-serve drizzled with rich chocolate sauce for a classic, indulgent treat.",
                4800,
                "kfc_chocosundae",
                "Desserts"
            ),

            MenuSeed(
                "Coke Zero Float",
                "Refreshing Coke Zero topped with creamy soft-serve for a bold, bubbly treat.",
                8900,
                "kfc_cokezerofloat",
                "Drinks"
            ),

            MenuSeed(
                "Creamy Iced Coffee",
                "Rich espresso blended with velvety cream and ice for a smooth, refreshing coffee treat.",
                8300,
                "kfc_creamyicedcoffee",
                "Drinks"
            )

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
                "bigmac",
                "Burger",
            ),

            MenuSeed(
                "Chicken Sandwich",
                "Juicy chicken patty with creamy mayonnaise.",
                7500,
                "chicken_sandwich",
                "Burger"
            ),

            MenuSeed(
                "Chicken Nuggets",
                "Six crispy chicken pieces.",
                12000,
                "nuggets",
                "Sides"
            ),

            MenuSeed(
                "Fries",
                "Hot and crunchy straight-cut fries.",
                7000,
                "mcdo_fries",
                "Sides"
            ),

            MenuSeed(
                "McFlurry® with OREO®",
                "Creamy vanilla soft-serve blended with crunchy OREO® cookie pieces for a sweet, chocolatey treat.",
                7900,
                "mcdo_mcflurry",
                "Desserts"
            ),

            MenuSeed(
                "Hot Fudge Sundae",
                "Creamy soft-serve topped with rich, warm chocolate fudge for a sweet, indulgent treat.",
                6200,
                "mcdo_hotfudge",
                "Desserts"
            ),

            MenuSeed(
                "Coke Medium",
                "A medium serving of ice-cold Coca-Cola for a crisp, refreshing drink to complement your meal.",
                7700,
                "mcdo_coke",
                "Drinks"
            ),

            MenuSeed(
                "Sprite Medium",
                "A medium serving of ice-cold Sprite with a crisp, refreshing lemon-lime taste.",
                7700,
                "mcdo_sprite",
                "Drinks"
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
            MenuSeed(
                "Butao King",
                "Award-winning tonkotsu broth with handcrafted noodles and classic Nagi pork chashu.",
                54500,
                "rmng_btk",
                "Ramen"
            ),

            MenuSeed(
                "Red King",
                "Fiery tonkotsu with garlic, chili oil, miso pork, chashu, kikurage, and Nagi fire sauce.",
                70000,
                "rmng_redbutao",
                "Ramen"
            ),

            MenuSeed(
                "Pork Tonkatsu",
                "Deep-fried pork cutlet in panko, served with savory tonkotsu sauce and shredded cabbage.",
                35000,
                "rmng_tonkatsu",
                "Sides"
            ),

            MenuSeed(
                "Classic Gyoza 5 pcs",
                "Japanese pork and vegetable dumplings, served sizzling and crisp.",
                36500,
                "gyoza",
                "Sides"
            ),
            MenuSeed(
                "Coke Medium",
                "A medium serving of ice-cold Coca-Cola for a crisp, refreshing drink to complement your meal.",
                7700,
                "mcdo_coke",
                "Drinks"
            ),

            MenuSeed(
                "Sprite Medium",
                "A medium serving of ice-cold Sprite with a crisp, refreshing lemon-lime taste.",
                7700,
                "mcdo_sprite",
                "Drinks"
            )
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
            MenuSeed(
                "Cold Brew",
                "Small-batch cold brew, slow-steeped for 20 hours. Just 1 kcal per standard Tall serving.",
                19000,
                "sb_coldbrew",
                "Coffee"
            ),

            MenuSeed(
                "Caffe Latte",
                "Espresso with milk and a dollop of foam. Hot: 149 kcal; Iced: 134 kcal per standard Tall serving.",
                19000,
                "sb_caffelatte",
                "Coffee"
            ),

            MenuSeed(
                "Signature Chocolate",
                "Four cocoas and steamed milk dusted with chocolate powder.",
                18500,
                "sb_sigchoco",
                "Non-Coffee"
            ),

            MenuSeed(
                "Strawberries and Cream Frappuccino Blended Beverage",
                "Creamy strawberry drink blended with milk and ice.",
                20500,
                "sb_strawandcream",
                "Non-Coffee"
            ),

            MenuSeed(
                "Chocolate Dipped Doughnut",
                "Classic chocolate-coated doughnut. Contains milk, eggs, soy, wheat (gluten), and sulphites.",
                10500,
                "sb_chocodonut",
                "Pastry"
            ),

            MenuSeed(
                "Corned Beef Pandesal",
                "Classic Filipino bread filled with corned beef and potatoes. 367 kcal. Allergens: milk, poultry, and gluten.",
                13000,
                "sb_pandesal",
                "Pastry"
            ),

            MenuSeed(
                "Sausage Roll",
                "Flaky puff pastry filled with sausage and creamy sauce. 536 kcal. Allergens: milk, tree nuts, poultry, mustard, sulphite, soy, and gluten.",
                16500,
                "sb_sausageroll",
                "Pastry"
            )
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
            MenuSeed(
                "Beef Donburi",
                "Japanese-style beef rice bowl.",
                18000,
                "tokyo_beefdonburi",
                "Rice Meals"
            ),

            MenuSeed(
                "Cheesy Ramen",
                "Warm ramen topped with creamy cheese.",
                22000,
                "tokyo_cheesyramen",
                "Ramen"
            ),

            MenuSeed(
                "Seafood Ramen",
                "Ramen served with seafood toppings.",
                23000,
                "tokyo_seafoodramen",
                "Ramen"
            ),

            MenuSeed(
                "Mango Wasabi Prawn Tempura Nori Taco",
                "Crispy nori tempura taco with prawn tempura, cabbage, mango wasabi dressing, sweet peach cubes, leeks, and togarashi.",
                12000,
                "tokyo_mangotaco",
                "Sides"
            ),

            MenuSeed(
                "Yakisoba",
                "Thick Japanese noodles, meat, and vegetables stir-fired in our special sweet and savory sauce.",
                11500,
                "tokyo_yakisoba",
                "Sides"
            ),

            MenuSeed(
                "Onion Rings",
                "Golden, crispy onion rings with a sweet, savory crunch, served with Japanese mayo.",
                7500,
                "tokyo_onionrings",
                "Sides"
            ),

            MenuSeed(
                "Coke Medium",
                "A medium serving of ice-cold Coca-Cola for a crisp, refreshing drink to complement your meal.",
                7700,
                "mcdo_coke",
                "Drinks"
            ),

            MenuSeed(
                "Sprite Medium",
                "A medium serving of ice-cold Sprite with a crisp, refreshing lemon-lime taste.",
                7700,
                "mcdo_sprite",
                "Drinks"
            )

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

            val categoryId = getOrCreateCategoryId(
                database,
                item.category
            )

            val values = ContentValues().apply {

                put("restaurant_id", restaurantId)
                put("category_id", categoryId)
                put("name", item.name)
                put("description", item.description)
                put("price", item.priceCentavos)
                put("image", item.image)
            }

            if (existingId == null) {

                values.put("available", 1)

                database.insertOrThrow(
                    "menu_items",
                    null,
                    values
                )

            } else {

                database.update(
                    "menu_items",
                    values,
                    "id = ?",
                    arrayOf(existingId.toString())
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


    private fun getOrCreateCategoryId(
        database: SQLiteDatabase,
        categoryName: String
    ): Long {

        val name = categoryName.trim().ifEmpty { "Other" }

        database.query(
            "categories",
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

        val values = ContentValues().apply {
            put("name", name)
        }

        return database.insertOrThrow(
            "categories",
            null,
            values
        )
    }

}
