
package com.example.click2eat.database

import android.content.Context
import android.database.Cursor
import com.example.click2eat.models.Restaurant

class RestaurantRepository(context: Context) {

    private val helper =
        DatabaseHelper(context.applicationContext)

    // GET ALL RESTAURANTS

    fun getAllRestaurants(): List<Restaurant> {
        return queryRestaurants(null, null)
    }

    // GET RESTAURANT BY ID

    fun getRestaurantById(id: Long): Restaurant? {
        return queryRestaurants(
            "id = ?",
            arrayOf(id.toString())
        ).firstOrNull()
    }

    // SEARCH RESTAURANTS

    fun searchRestaurants(keyword: String): List<Restaurant> {

        if (keyword.isBlank()) {
            return getAllRestaurants()
        }

        val searchKeyword =
            "%${keyword.trim().lowercase()}%"

        return queryRestaurants(
            """
            LOWER(name) LIKE ?
            OR LOWER(COALESCE(description, '')) LIKE ?
            OR LOWER(COALESCE(category, '')) LIKE ?
            """.trimIndent(),

            arrayOf(
                searchKeyword,
                searchKeyword,
                searchKeyword
            )
        )
    }

    // FILTER RESTAURANTS BY CATEGORY

    fun getRestaurantsByCategory(
        category: String
    ): List<Restaurant> {

        if (category.isBlank() ||
            category.equals("All", ignoreCase = true)
        ) {
            return getAllRestaurants()
        }

        val selectedCategory = category
            .trim()
            .lowercase()
            .replace(" ", "")

        return queryRestaurants(
            """
            (
                ',' ||
                REPLACE(LOWER(category), ' ', '') ||
                ','
            ) LIKE ?
            """.trimIndent(),

            arrayOf("%,$selectedCategory,%")
        )
    }

    // REUSABLE DATABASE QUERY

    private fun queryRestaurants(
        selection: String?,
        selectionArgs: Array<String>?
    ): List<Restaurant> {

        val restaurants = mutableListOf<Restaurant>()

        helper.readableDatabase.query(
            "restaurants",
            arrayOf(
                "id",
                "name",
                "description",
                "image",
                "delivery_time",
                "category"
            ),
            selection,
            selectionArgs,
            null,
            null,
            "name ASC"
        ).use { cursor ->

            while (cursor.moveToNext()) {
                restaurants.add(
                    cursorToRestaurant(cursor)
                )
            }
        }

        return restaurants
    }

    // CONVERT CURSOR TO RESTAURANT MODEL

    private fun cursorToRestaurant(
        cursor: Cursor
    ): Restaurant {

        return Restaurant(
            id = cursor.getLong(
                cursor.getColumnIndexOrThrow("id")
            ),

            name = cursor.getString(
                cursor.getColumnIndexOrThrow("name")
            ),

            description = cursor.getString(
                cursor.getColumnIndexOrThrow("description")
            ) ?: "",

            image = cursor.getString(
                cursor.getColumnIndexOrThrow("image")
            ) ?: "",

            deliveryTime = cursor.getString(
                cursor.getColumnIndexOrThrow("delivery_time")
            ) ?: "",

            category = cursor.getString(
                cursor.getColumnIndexOrThrow("category")
            ) ?: ""
        )
    }
}
