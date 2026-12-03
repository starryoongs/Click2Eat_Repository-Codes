package com.example.click2eat.database

import android.content.Context
import android.database.Cursor
import com.example.click2eat.models.Category
import com.example.click2eat.models.MenuItem

class MenuRepository(context: Context) {

    private val helper =
        DatabaseHelper(context.applicationContext)

    // ==========================================
    // GET ALL MENU ITEMS FROM A RESTAURANT
    // ==========================================

    fun getMenuItemsForRestaurant(
        restaurantId: Long
    ): List<MenuItem> {

        return queryMenuItems(
            "restaurant_id = ?",
            arrayOf(restaurantId.toString())
        )
    }

    // ==========================================
    // GET MENU ITEMS BY CATEGORY
    // ==========================================

    fun getMenuItemsByCategory(
        restaurantId: Long,
        categoryId: Long
    ): List<MenuItem> {

        return queryMenuItems(
            "restaurant_id = ? AND category_id = ?",
            arrayOf(
                restaurantId.toString(),
                categoryId.toString()
            )
        )
    }

    // ==========================================
    // SEARCH MENU ITEMS
    // ==========================================

    fun searchMenuItems(
        keyword: String
    ): List<MenuItem> {

        val searchKeyword =
            "%${keyword.trim().lowercase()}%"

        return queryMenuItems(
            """
            LOWER(name) LIKE ?
            OR LOWER(COALESCE(description, '')) LIKE ?
            """.trimIndent(),

            arrayOf(
                searchKeyword,
                searchKeyword
            )
        )
    }

    // ==========================================
    // HOME SCREEN RESTAURANT CATEGORIES
    // ==========================================

    fun getCategories(): List<Category> {

        val categories = mutableListOf<Category>()

        helper.readableDatabase.rawQuery(
            """
            SELECT id, name
            FROM categories
            WHERE name IN (
                'Fastfood',
                'Burger',
                'Chicken',
                'Coffee',
                'Japanese',
                'Korean',
                'Pastry',
                'Beverage'
            )
            ORDER BY CASE name
                WHEN 'Fastfood' THEN 1
                WHEN 'Burger' THEN 2
                WHEN 'Chicken' THEN 3
                WHEN 'Coffee' THEN 4
                WHEN 'Japanese' THEN 5
                WHEN 'Korean' THEN 6
                WHEN 'Pastry' THEN 7
                WHEN 'Beverage' THEN 8
            END
            """.trimIndent(),
            null
        ).use { cursor ->

            while (cursor.moveToNext()) {

                categories.add(
                    Category(
                        id = cursor.getLong(0),
                        name = cursor.getString(1)
                    )
                )
            }
        }

        return categories
    }

    // ==========================================
    // GET CATEGORIES FOR SELECTED RESTAURANT
    // ==========================================

    fun getMenuCategoriesForRestaurant(
        restaurantId: Long
    ): List<Category> {

        val categories = mutableListOf<Category>()

        helper.readableDatabase.rawQuery(
            """
            SELECT DISTINCT c.id, c.name
            FROM categories c
            INNER JOIN menu_items m
                ON m.category_id = c.id
            WHERE m.restaurant_id = ?
            ORDER BY c.name ASC
            """.trimIndent(),

            arrayOf(restaurantId.toString())

        ).use { cursor ->

            while (cursor.moveToNext()) {

                categories.add(
                    Category(
                        id = cursor.getLong(0),
                        name = cursor.getString(1)
                    )
                )
            }
        }

        return categories
    }

    // ==========================================
    // REUSABLE MENU QUERY
    // ==========================================

    private fun queryMenuItems(
        selection: String?,
        selectionArgs: Array<String>?
    ): List<MenuItem> {

        val menuItems = mutableListOf<MenuItem>()

        helper.readableDatabase.query(
            "menu_items",
            null,
            selection,
            selectionArgs,
            null,
            null,
            "name ASC"

        ).use { cursor ->

            while (cursor.moveToNext()) {

                menuItems.add(
                    cursorToMenuItem(cursor)
                )
            }
        }

        return menuItems
    }

    // ==========================================
    // CONVERT CURSOR TO MENU ITEM
    // ==========================================

    private fun cursorToMenuItem(
        cursor: Cursor
    ): MenuItem {

        val categoryIndex =
            cursor.getColumnIndexOrThrow("category_id")

        return MenuItem(

            id = cursor.getLong(
                cursor.getColumnIndexOrThrow("id")
            ),

            restaurantId = cursor.getLong(
                cursor.getColumnIndexOrThrow("restaurant_id")
            ),

            categoryId =
                if (cursor.isNull(categoryIndex)) {
                    null
                } else {
                    cursor.getLong(categoryIndex)
                },

            name = cursor.getString(
                cursor.getColumnIndexOrThrow("name")
            ),

            description = cursor.getString(
                cursor.getColumnIndexOrThrow("description")
            ) ?: "",

            priceCentavos = cursor.getInt(
                cursor.getColumnIndexOrThrow("price")
            ),

            image = cursor.getString(
                cursor.getColumnIndexOrThrow("image")
            ) ?: "",

            available = cursor.getInt(
                cursor.getColumnIndexOrThrow("available")
            ) == 1
        )
    }
}
