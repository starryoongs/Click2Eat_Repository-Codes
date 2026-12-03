
package com.example.click2eat.home

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.click2eat.R
import com.example.click2eat.models.MenuItem
import java.util.Locale

class MenuItemAdapter(

    private val onDecreaseQuantity: (MenuItem) -> Unit = {},

    private val onAddToCart: (MenuItem) -> Unit

) : RecyclerView.Adapter<MenuItemAdapter.MenuItemViewHolder>() {

    private var items: List<MenuItem> = emptyList()

    private var quantities: Map<Long, Int> = emptyMap()

    // ==========================================
    // UPDATE MENU ITEMS
    // ==========================================

    fun submitList(newItems: List<MenuItem>) {

        items = newItems

        notifyDataSetChanged()
    }

    // ==========================================
    // UPDATE CART QUANTITIES
    // ==========================================

    fun setQuantities(newQuantities: Map<Long, Int>) {

        quantities = newQuantities.toMap()

        notifyDataSetChanged()
    }

    // ==========================================
    // CREATE VIEW HOLDER
    // ==========================================

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): MenuItemViewHolder {

        val view = LayoutInflater.from(parent.context)
            .inflate(
                R.layout.item_menu,
                parent,
                false
            )

        return MenuItemViewHolder(view)
    }

    override fun onBindViewHolder(
        holder: MenuItemViewHolder,
        position: Int
    ) {

        holder.bind(items[position])
    }

    override fun getItemCount(): Int {
        return items.size
    }

    // ==========================================
    // MENU ITEM VIEW HOLDER
    // ==========================================

    inner class MenuItemViewHolder(
        itemView: View
    ) : RecyclerView.ViewHolder(itemView) {

        private val image =
            itemView.findViewById<ImageView>(
                R.id.ivMenuItem
            )

        private val name =
            itemView.findViewById<TextView>(
                R.id.tvMenuName
            )

        private val description =
            itemView.findViewById<TextView>(
                R.id.tvMenuDescription
            )

        private val availability =
            itemView.findViewById<TextView>(
                R.id.tvAvailability
            )

        private val price =
            itemView.findViewById<TextView>(
                R.id.tvMenuPrice
            )

        private val addButton =
            itemView.findViewById<ImageButton>(
                R.id.btnAddToCart
            )

        private val decreaseButton =
            itemView.findViewById<ImageButton>(
                R.id.btnDecrease
            )

        private val quantityText =
            itemView.findViewById<TextView>(
                R.id.tvQuantity
            )

        fun bind(menuItem: MenuItem) {

            // Food Name

            name.text = menuItem.name

            // Food Description

            description.text =
                menuItem.description.orEmpty()

            // Food Price

            price.text = String.format(
                Locale.US,
                "₱%,.2f",
                menuItem.priceCentavos / 100.0
            )

            // Food Availability

            availability.text =
                if (menuItem.available) {
                    "Available"
                } else {
                    "Unavailable"
                }

            // Food Image

            val imageResource =
                itemView.context.resources.getIdentifier(
                    menuItem.image.orEmpty(),
                    "drawable",
                    itemView.context.packageName
                )

            image.setImageResource(

                if (imageResource != 0) {
                    imageResource
                } else {
                    R.drawable.click2eat_logo_no_bg
                }
            )

            // Retrieve Current Quantity

            val currentQuantity =
                quantities[menuItem.id] ?: 0

            quantityText.text =
                currentQuantity.toString()

            // Show Counter Only When Quantity > 0

            quantityText.visibility =
                if (currentQuantity > 0) {
                    View.VISIBLE
                } else {
                    View.GONE
                }

            decreaseButton.visibility =
                if (currentQuantity > 0) {
                    View.VISIBLE
                } else {
                    View.GONE
                }

            // Enable or Disable Add Button

            addButton.isEnabled = menuItem.available

            addButton.alpha =
                if (menuItem.available) {
                    1.0f
                } else {
                    0.4f
                }

            // Plus Button

            addButton.setOnClickListener {

                if (menuItem.available) {
                    onAddToCart(menuItem)
                }
            }

            // Minus Button

            decreaseButton.setOnClickListener {

                if (currentQuantity > 0) {
                    onDecreaseQuantity(menuItem)
                }
            }
        }
    }
}
