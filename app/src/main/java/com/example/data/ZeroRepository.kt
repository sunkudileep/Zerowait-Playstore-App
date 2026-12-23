package com.example.data

import kotlinx.coroutines.flow.Flow

// --- Business Models ---
data class Restaurant(
    val id: String,
    val name: String,
    val imageUrl: String,
    val logoUrl: String,
    val cuisine: String,
    val rating: Double,
    val reviewsCount: Int,
    val distance: Double, // km (updated dynamically in ViewModel)
    val eta: String, // e.g., "15-20 mins" (updated dynamically)
    val prepTime: String,
    val deliveryFee: Double, // updated dynamically
    val discountText: String,
    val isPremium: Boolean,
    val isFastDelivery: Boolean,
    val latitude: Double,
    val longitude: Double,
    val isOpen: Boolean = true,
    val isActive: Boolean = true,
    val isVerified: Boolean = true,
    val acceptingOrders: Boolean = true,
    val minOrderAmount: Double = 99.0,
    val isFeatured: Boolean = false,
    val restaurantType: String = "Both", // "Veg Only", "Non-Veg", "Both"
    val deliveryRadius: Double = 6.0,
    val menuItems: List<MenuItem> = emptyList()
)

data class MenuItem(
    val id: String,
    val restaurantId: String,
    val name: String,
    val description: String,
    val price: Double,
    val imageUrl: String,
    val isVeg: Boolean,
    val isBestSeller: Boolean = false,
    val prepTime: String = "15 mins",
    val calories: Int = 0,
    val variants: List<String> = emptyList(),
    val addOns: List<AddOn> = emptyList(),
    // Extended properties
    val discount: Double = 0.0, // in % or absolute ₹
    val category: String = "Main Course",
    val isAvailable: Boolean = true,
    val isRecommended: Boolean = false,
    val isPopular: Boolean = false
)

data class AddOn(
    val name: String,
    val price: Double
)

class ZeroRepository(private val zeroDao: ZeroDao) {

    // --- Room Database Accessors ---
    val cartItems: Flow<List<CartItemEntity>> = zeroDao.getCartItems()
    val favorites: Flow<List<FavoriteEntity>> = zeroDao.getFavorites()
    val addresses: Flow<List<AddressEntity>> = zeroDao.getAddresses()
    val orders: Flow<List<OrderEntity>> = zeroDao.getOrders()

    suspend fun addToCart(entity: CartItemEntity) = zeroDao.insertCartItem(entity)
    suspend fun updateCartQuantity(entity: CartItemEntity) = zeroDao.updateCartItem(entity)
    suspend fun removeFromCart(itemId: String) = zeroDao.deleteCartItem(itemId)
    suspend fun clearCart() = zeroDao.clearCart()

    suspend fun addFavorite(favorite: FavoriteEntity) = zeroDao.addFavorite(favorite)
    suspend fun removeFavorite(restaurantId: String) = zeroDao.removeFavorite(restaurantId)
    fun isFavorite(restaurantId: String): Flow<Boolean> = zeroDao.isFavorite(restaurantId)

    suspend fun saveAddress(address: AddressEntity) = zeroDao.insertAddress(address)
    suspend fun deleteAddress(id: Int) = zeroDao.deleteAddress(id)
    suspend fun setDefaultAddress(id: Int) = zeroDao.setDefaultAddress(id)

    suspend fun placeOrder(order: OrderEntity) = zeroDao.insertOrder(order)
    suspend fun updateOrderStatus(orderId: String, status: String) = zeroDao.updateOrderStatus(orderId, status)

    // --- Dynamic Location-Based Premium Food Catalog ---
    val restaurantsList: List<Restaurant> = listOf(
        // === BENGALURU KORAMANGALA AREA (Center: 12.9345, 77.6268) ===
        Restaurant(
            id = "rest_blr_1",
            name = "Burger Lab Gourmet",
            imageUrl = "https://images.unsplash.com/photo-1568901346375-23c9450c58cd?w=600&auto=format&fit=crop&q=80",
            logoUrl = "🍔",
            cuisine = "Burgers • American • Fast Food",
            rating = 4.9,
            reviewsCount = 1240,
            distance = 0.0,
            eta = "",
            prepTime = "10 mins",
            deliveryFee = 0.0,
            discountText = "50% OFF up to ₹100",
            isPremium = true,
            isFastDelivery = true,
            latitude = 12.9355,
            longitude = 77.6258,
            isOpen = true,
            isActive = true,
            isVerified = true,
            acceptingOrders = true,
            minOrderAmount = 100.0,
            isFeatured = true,
            restaurantType = "Both",
            menuItems = listOf(
                MenuItem(
                    id = "menu_blr_1_1",
                    restaurantId = "rest_blr_1",
                    name = "Truffle Butter Smash Burger",
                    description = "Double smashed beef, black truffle butter, caramelized onions, Swiss cheese, brioche bun.",
                    price = 349.00,
                    imageUrl = "https://images.unsplash.com/photo-1568901346375-23c9450c58cd?w=600&auto=format&fit=crop&q=80",
                    isVeg = false,
                    isBestSeller = true,
                    isRecommended = true,
                    category = "Burgers",
                    prepTime = "10 mins",
                    calories = 780,
                    variants = listOf("Single Patty", "Double Patty (+ ₹120)", "Triple Patty (+ ₹220)"),
                    addOns = listOf(AddOn("Extra Truffle Mayo", 40.0), AddOn("Crispy Bacon Strips", 80.0))
                ),
                MenuItem(
                    id = "menu_blr_1_2",
                    restaurantId = "rest_blr_1",
                    name = "Crispy Avocado Crunch Burger",
                    description = "Golden-fried panko avocado, spicy chipotle aioli, hand-cut slaw, heirloom tomatoes.",
                    price = 299.00,
                    imageUrl = "https://images.unsplash.com/photo-1550547660-d9450f859349?w=600&auto=format&fit=crop&q=80",
                    isVeg = true,
                    isBestSeller = false,
                    isPopular = true,
                    category = "Burgers",
                    prepTime = "12 mins",
                    calories = 620,
                    variants = listOf("Regular", "Gluten-Free Bun (+ ₹40)"),
                    addOns = listOf(AddOn("Cheddar Cheese Slice", 30.0), AddOn("Pickled Jalapeños", 20.0))
                ),
                MenuItem(
                    id = "menu_blr_1_3",
                    restaurantId = "rest_blr_1",
                    name = "Parmesan Truffle Fries",
                    description = "Thick-cut skin-on fries tossed in white truffle oil, grated parmesan cheese, fresh parsley.",
                    price = 149.00,
                    imageUrl = "https://images.unsplash.com/photo-1573080496219-bb080dd4f877?w=600&auto=format&fit=crop&q=80",
                    isVeg = true,
                    isBestSeller = true,
                    category = "Fast Food",
                    prepTime = "6 mins",
                    calories = 450
                )
            )
        ),
        Restaurant(
            id = "rest_blr_2",
            name = "La Piazza Woodfired",
            imageUrl = "https://images.unsplash.com/photo-1513104890138-7c749659a591?w=600&auto=format&fit=crop&q=80",
            logoUrl = "🍕",
            cuisine = "Pizza • Italian • Pasta",
            rating = 4.8,
            reviewsCount = 820,
            distance = 0.0,
            eta = "",
            prepTime = "15 mins",
            deliveryFee = 40.0,
            discountText = "Free Garlic Bread on orders > ₹500",
            isPremium = false,
            isFastDelivery = true,
            latitude = 12.9390,
            longitude = 77.6310,
            isOpen = true,
            isActive = true,
            isVerified = true,
            acceptingOrders = true,
            minOrderAmount = 150.0,
            isFeatured = false,
            restaurantType = "Both",
            menuItems = listOf(
                MenuItem(
                    id = "menu_blr_2_1",
                    restaurantId = "rest_blr_2",
                    name = "Neapolitan Margherita",
                    description = "San Marzano tomatoes, fresh buffalo mozzarella, fresh basil, extra virgin olive oil.",
                    price = 399.00,
                    imageUrl = "https://images.unsplash.com/photo-1513104890138-7c749659a591?w=600&auto=format&fit=crop&q=80",
                    isVeg = true,
                    isBestSeller = true,
                    isRecommended = true,
                    category = "Pizza",
                    prepTime = "12 mins",
                    calories = 890,
                    variants = listOf("Personal 8\"", "Regular 12\" (+ ₹150)"),
                    addOns = listOf(AddOn("Extra Buffalo Mozzarella", 80.0), AddOn("Burrata Topping", 120.0))
                ),
                MenuItem(
                    id = "menu_blr_2_2",
                    restaurantId = "rest_blr_2",
                    name = "Diavola Spicy Salami",
                    description = "Crushed tomatoes, spicy salami, mozzarella, hot honey drizzle, fresh basil.",
                    price = 499.00,
                    imageUrl = "https://images.unsplash.com/photo-1534308983496-4fabb1a015ee?w=600&auto=format&fit=crop&q=80",
                    isVeg = false,
                    isBestSeller = true,
                    isPopular = true,
                    category = "Pizza",
                    prepTime = "14 mins",
                    calories = 1050,
                    variants = listOf("Regular 12\""),
                    addOns = listOf(AddOn("Jalapeño Peppers", 40.0), AddOn("Hot Honey Dip", 50.0))
                )
            )
        ),
        Restaurant(
            id = "rest_blr_3",
            name = "Sushi Zen & Sake",
            imageUrl = "https://images.unsplash.com/photo-1579871494447-9811cf80d66c?w=600&auto=format&fit=crop&q=80",
            logoUrl = "🍣",
            cuisine = "Japanese • Sushi • Ramen",
            rating = 4.7,
            reviewsCount = 450,
            distance = 0.0,
            eta = "",
            prepTime = "20 mins",
            deliveryFee = 80.0,
            discountText = "10% OFF on Sushi",
            isPremium = true,
            isFastDelivery = false,
            latitude = 12.9250,
            longitude = 77.6210,
            isOpen = true,
            isActive = true,
            isVerified = true,
            acceptingOrders = true,
            minOrderAmount = 250.0,
            isFeatured = true,
            restaurantType = "Both",
            menuItems = listOf(
                MenuItem(
                    id = "menu_blr_3_1",
                    restaurantId = "rest_blr_3",
                    name = "Signature Dragon Roll",
                    description = "Eel and cucumber inside, wrapped with premium avocado, unagi sauce.",
                    price = 599.00,
                    imageUrl = "https://images.unsplash.com/photo-1579871494447-9811cf80d66c?w=600&auto=format&fit=crop&q=80",
                    isVeg = false,
                    isBestSeller = true,
                    isRecommended = true,
                    category = "Sushi",
                    prepTime = "18 mins",
                    calories = 490
                ),
                MenuItem(
                    id = "menu_blr_3_2",
                    restaurantId = "rest_blr_3",
                    name = "Premium Tonkotsu Ramen",
                    description = "Rich pork broth, fresh ramen noodles, chashu pork belly, soft-boiled egg.",
                    price = 449.00,
                    imageUrl = "https://images.unsplash.com/photo-1569718212165-3a8278d5f624?w=600&auto=format&fit=crop&q=80",
                    isVeg = false,
                    isBestSeller = true,
                    category = "Chinese", // ramen falls under Chinese for simple category search
                    prepTime = "20 mins",
                    calories = 820
                )
            )
        ),
        Restaurant(
            id = "rest_blr_4",
            name = "Green Leaf Nourish Bowls",
            imageUrl = "https://images.unsplash.com/photo-1512621776951-a57141f2eefd?w=600&auto=format&fit=crop&q=80",
            logoUrl = "🥗",
            cuisine = "Salads • Healthy • Organic",
            rating = 4.6,
            reviewsCount = 310,
            distance = 0.0,
            eta = "",
            prepTime = "12 mins",
            deliveryFee = 30.0,
            discountText = "Save ₹150 with code GREENLIFE",
            isPremium = false,
            isFastDelivery = true,
            latitude = 12.9300,
            longitude = 77.6350,
            isOpen = true,
            isActive = true,
            isVerified = true,
            acceptingOrders = true,
            minOrderAmount = 100.0,
            isFeatured = false,
            restaurantType = "Veg Only",
            menuItems = listOf(
                MenuItem(
                    id = "menu_blr_4_1",
                    restaurantId = "rest_blr_4",
                    name = "Avocado Quinoa Power Salad",
                    description = "Red quinoa, fresh avocado, crisp baby spinach, organic cucumbers, zesty lemon dressing.",
                    price = 299.00,
                    imageUrl = "https://images.unsplash.com/photo-1512621776951-a57141f2eefd?w=600&auto=format&fit=crop&q=80",
                    isVeg = true,
                    isBestSeller = true,
                    isRecommended = true,
                    category = "Healthy Choices",
                    prepTime = "10 mins",
                    calories = 380,
                    variants = listOf("Standard", "Add Grilled Tofu (+ ₹80)")
                )
            )
        ),
        Restaurant(
            id = "rest_blr_5",
            name = "The Sweet Retreat",
            imageUrl = "https://images.unsplash.com/photo-1587314168485-3236d6710814?w=600&auto=format&fit=crop&q=80",
            logoUrl = "🍰",
            cuisine = "Desserts • Bakery • Waffles",
            rating = 4.5,
            reviewsCount = 180,
            distance = 0.0,
            eta = "",
            prepTime = "10 mins",
            deliveryFee = 0.0,
            discountText = "Buy 1 Get 1 on Waffles",
            isPremium = false,
            isFastDelivery = true,
            latitude = 12.9420,
            longitude = 77.6200,
            isOpen = true,
            isActive = true,
            isVerified = true,
            acceptingOrders = true,
            minOrderAmount = 80.0,
            isFeatured = false,
            restaurantType = "Veg Only",
            menuItems = listOf(
                MenuItem(
                    id = "menu_blr_5_1",
                    restaurantId = "rest_blr_5",
                    name = "Triple Chocolate Belgian Waffle",
                    description = "Belgian waffle with white, milk, and dark Belgian chocolate swirls, vanilla gelato.",
                    price = 199.00,
                    imageUrl = "https://images.unsplash.com/photo-1587314168485-3236d6710814?w=600&auto=format&fit=crop&q=80",
                    isVeg = true,
                    isBestSeller = true,
                    category = "Desserts",
                    prepTime = "12 mins",
                    calories = 680
                )
            )
        ),
        Restaurant(
            id = "rest_blr_6",
            name = "Biryani Badshah",
            imageUrl = "https://images.unsplash.com/photo-1563379091339-03b21ab4a4f8?w=600&auto=format&fit=crop&q=80",
            logoUrl = "🍛",
            cuisine = "Biryani • Mughlai • Curries",
            rating = 4.8,
            reviewsCount = 1450,
            distance = 0.0,
            eta = "",
            prepTime = "25 mins",
            deliveryFee = 25.0,
            discountText = "Flat ₹125 OFF with code BADSHAH",
            isPremium = true,
            isFastDelivery = false,
            latitude = 12.9400,
            longitude = 77.6280,
            isOpen = true,
            isActive = true,
            isVerified = true,
            acceptingOrders = true,
            minOrderAmount = 150.0,
            isFeatured = true,
            restaurantType = "Both",
            menuItems = listOf(
                MenuItem(
                    id = "menu_blr_6_1",
                    restaurantId = "rest_blr_6",
                    name = "Royal Hyderabadi Chicken Biryani",
                    description = "Basmati rice cooked on dum with marinated chicken, saffron, rose water, fried onions.",
                    price = 329.00,
                    imageUrl = "https://images.unsplash.com/photo-1563379091339-03b21ab4a4f8?w=600&auto=format&fit=crop&q=80",
                    isVeg = false,
                    isBestSeller = true,
                    isRecommended = true,
                    category = "Biryani",
                    prepTime = "20 mins",
                    calories = 950,
                    variants = listOf("Single Serve", "Double Portion (+ ₹180)")
                ),
                MenuItem(
                    id = "menu_blr_6_2",
                    restaurantId = "rest_blr_6",
                    name = "Peshawari Paneer Tikka Biryani",
                    description = "Slow cooked saffron basmati rice loaded with charred Peshawari paneer cubes, mint masala.",
                    price = 299.00,
                    imageUrl = "https://images.unsplash.com/photo-1589301760014-d929f3979dbc?w=600&auto=format&fit=crop&q=80",
                    isVeg = true,
                    isBestSeller = true,
                    category = "Biryani",
                    prepTime = "18 mins",
                    calories = 820
                )
            )
        ),
        Restaurant(
            id = "rest_blr_7",
            name = "Chai Point Cafe",
            imageUrl = "https://images.unsplash.com/photo-1544787219-7f47ccb76574?w=600&auto=format&fit=crop&q=80",
            logoUrl = "☕",
            cuisine = "Cafes • Beverages • Fast Food",
            rating = 4.4,
            reviewsCount = 540,
            distance = 0.0,
            eta = "",
            prepTime = "8 mins",
            deliveryFee = 20.0,
            discountText = "Free Ginger Chai on order > ₹200",
            isPremium = false,
            isFastDelivery = true,
            latitude = 12.9350,
            longitude = 77.6320,
            isOpen = true,
            isActive = true,
            isVerified = true,
            acceptingOrders = true,
            minOrderAmount = 80.0,
            isFeatured = false,
            restaurantType = "Veg Only",
            menuItems = listOf(
                MenuItem(
                    id = "menu_blr_7_1",
                    restaurantId = "rest_blr_7",
                    name = "Ginger Cardamom Filter Tea",
                    description = "Freshly brewed hot milk tea with high-quality ginger roots and fresh green cardamom pods.",
                    price = 89.00,
                    imageUrl = "https://images.unsplash.com/photo-1544787219-7f47ccb76574?w=600&auto=format&fit=crop&q=80",
                    isVeg = true,
                    isBestSeller = true,
                    category = "Beverages",
                    prepTime = "5 mins",
                    calories = 120
                ),
                MenuItem(
                    id = "menu_blr_7_2",
                    restaurantId = "rest_blr_7",
                    name = "Spiced Paneer Bun Tikka",
                    description = "Warm butter-toasted bun filled with spicy cottage cheese crumbs, mint chutney, slaw.",
                    price = 129.00,
                    imageUrl = "https://images.unsplash.com/photo-1509722747041-616f39b57569?w=600&auto=format&fit=crop&q=80",
                    isVeg = true,
                    isBestSeller = false,
                    isPopular = true,
                    category = "Sandwiches",
                    prepTime = "8 mins",
                    calories = 390
                )
            )
        ),
        Restaurant(
            id = "rest_blr_8",
            name = "Mumbai Local Street Food",
            imageUrl = "https://images.unsplash.com/photo-1601050690597-df056fb4ce78?w=600&auto=format&fit=crop&q=80",
            logoUrl = "🌮",
            cuisine = "Street Food • Fast Food • Chaat",
            rating = 4.7,
            reviewsCount = 680,
            distance = 0.0,
            eta = "",
            prepTime = "10 mins",
            deliveryFee = 20.0,
            discountText = "Flat 20% OFF on Classic Combos",
            isPremium = false,
            isFastDelivery = true,
            latitude = 12.9360,
            longitude = 77.6180,
            isOpen = true,
            isActive = true,
            isVerified = true,
            acceptingOrders = true,
            minOrderAmount = 50.0,
            isFeatured = false,
            restaurantType = "Veg Only",
            menuItems = listOf(
                MenuItem(
                    id = "menu_blr_8_1",
                    restaurantId = "rest_blr_8",
                    name = "Aloo Tikki Butter Vada Pav",
                    description = "Golden potato fritter coated in spices, nestled inside sweet roll slathered with dry garlic chutney.",
                    price = 69.00,
                    imageUrl = "https://images.unsplash.com/photo-1601050690597-df056fb4ce78?w=600&auto=format&fit=crop&q=80",
                    isVeg = true,
                    isBestSeller = true,
                    isRecommended = true,
                    category = "Street Food",
                    prepTime = "5 mins",
                    calories = 290
                ),
                MenuItem(
                    id = "menu_blr_8_2",
                    restaurantId = "rest_blr_8",
                    name = "Tangy Pomegranate Sev Puri",
                    description = "Crisp flat puris topped with spicy potatoes, chopped onions, yogurt, sweet-sour chutneys, fresh sev.",
                    price = 99.00,
                    imageUrl = "https://images.unsplash.com/photo-1589301760014-d929f3979dbc?w=600&auto=format&fit=crop&q=80",
                    isVeg = true,
                    isBestSeller = false,
                    category = "Street Food",
                    prepTime = "8 mins",
                    calories = 320
                )
            )
        ),
        Restaurant(
            id = "rest_blr_9",
            name = "Ice Cream Creamery",
            imageUrl = "https://images.unsplash.com/photo-1501443762994-82bd5dace89a?w=600&auto=format&fit=crop&q=80",
            logoUrl = "🍦",
            cuisine = "Ice Cream • Desserts • Shakes",
            rating = 4.6,
            reviewsCount = 380,
            distance = 0.0,
            eta = "",
            prepTime = "5 mins",
            deliveryFee = 0.0,
            discountText = "Flat ₹50 cash discount above ₹300",
            isPremium = false,
            isFastDelivery = true,
            latitude = 12.9280,
            longitude = 77.6240,
            isOpen = true,
            isActive = true,
            isVerified = true,
            acceptingOrders = true,
            minOrderAmount = 100.0,
            isFeatured = false,
            restaurantType = "Veg Only",
            menuItems = listOf(
                MenuItem(
                    id = "menu_blr_9_1",
                    restaurantId = "rest_blr_9",
                    name = "Alphonso Mango Gelato Tub",
                    description = "Rich, churned frozen cream made of real pureed Alphonso mangoes, natural cane sugar.",
                    price = 249.00,
                    imageUrl = "https://images.unsplash.com/photo-1501443762994-82bd5dace89a?w=600&auto=format&fit=crop&q=80",
                    isVeg = true,
                    isBestSeller = true,
                    category = "Ice Cream",
                    prepTime = "4 mins",
                    calories = 240
                )
            )
        ),
        Restaurant(
            id = "rest_blr_10",
            name = "Baker's Basket",
            imageUrl = "https://images.unsplash.com/photo-1509440159596-0249088772ff?w=600&auto=format&fit=crop&q=80",
            logoUrl = "🍩",
            cuisine = "Bakery • Desserts • Fast Food",
            rating = 4.5,
            reviewsCount = 290,
            distance = 0.0,
            eta = "",
            prepTime = "10 mins",
            deliveryFee = 35.0,
            discountText = "Flat 15% OFF on Celebration Cakes",
            isPremium = false,
            isFastDelivery = true,
            latitude = 12.9450,
            longitude = 77.6350,
            isOpen = true,
            isActive = true,
            isVerified = true,
            acceptingOrders = true,
            minOrderAmount = 120.0,
            isFeatured = false,
            restaurantType = "Veg Only",
            menuItems = listOf(
                MenuItem(
                    id = "menu_blr_10_1",
                    restaurantId = "rest_blr_10",
                    name = "Signature Fudge Brownie",
                    description = "Warm, gooey chocolate fudge brownie baked to absolute dense perfection, studded with walnuts.",
                    price = 119.00,
                    imageUrl = "https://images.unsplash.com/photo-1509440159596-0249088772ff?w=600&auto=format&fit=crop&q=80",
                    isVeg = true,
                    isBestSeller = true,
                    category = "Bakery",
                    prepTime = "5 mins",
                    calories = 410
                )
            )
        ),

        // === HYDERABAD MADHAPUR AREA (Center: 17.4483, 78.3915) ===
        Restaurant(
            id = "rest_hyd_1",
            name = "Paradise Biryani Express",
            imageUrl = "https://images.unsplash.com/photo-1563379091339-03b21ab4a4f8?w=600&auto=format&fit=crop&q=80",
            logoUrl = "🍛",
            cuisine = "Biryani • Mughlai • Curries",
            rating = 4.9,
            reviewsCount = 2840,
            distance = 0.0,
            eta = "",
            prepTime = "15 mins",
            deliveryFee = 0.0,
            discountText = "30% OFF up to ₹150",
            isPremium = true,
            isFastDelivery = true,
            latitude = 17.4490,
            longitude = 78.3920,
            isOpen = true,
            isActive = true,
            isVerified = true,
            acceptingOrders = true,
            minOrderAmount = 150.0,
            isFeatured = true,
            restaurantType = "Both",
            menuItems = listOf(
                MenuItem(
                    id = "menu_hyd_1_1",
                    restaurantId = "rest_hyd_1",
                    name = "Imperial Mutton Dum Biryani",
                    description = "Saffron aromatic basmati rice stacked with tender baby goat meat, slow dum cooked.",
                    price = 429.00,
                    imageUrl = "https://images.unsplash.com/photo-1563379091339-03b21ab4a4f8?w=600&auto=format&fit=crop&q=80",
                    isVeg = false,
                    isBestSeller = true,
                    isRecommended = true,
                    category = "Biryani",
                    prepTime = "15 mins",
                    calories = 1100,
                    variants = listOf("Regular", "Jumbo Pack (+ ₹250)"),
                    addOns = listOf(AddOn("Extra Salan", 20.0), AddOn("Double Egg", 30.0))
                ),
                MenuItem(
                    id = "menu_hyd_1_2",
                    restaurantId = "rest_hyd_1",
                    name = "Nizami Paneer Dum Biryani",
                    description = "Layered basmati rice with heavily spiced grilled paneer blocks, cooked under traditional dough seal.",
                    price = 319.00,
                    imageUrl = "https://images.unsplash.com/photo-1589301760014-d929f3979dbc?w=600&auto=format&fit=crop&q=80",
                    isVeg = true,
                    isBestSeller = true,
                    category = "Biryani",
                    prepTime = "12 mins",
                    calories = 890
                )
            )
        ),
        Restaurant(
            id = "rest_hyd_2",
            name = "Hitech Pizza Crust",
            imageUrl = "https://images.unsplash.com/photo-1513104890138-7c749659a591?w=600&auto=format&fit=crop&q=80",
            logoUrl = "🍕",
            cuisine = "Pizza • Italian • Garlic Breads",
            rating = 4.6,
            reviewsCount = 920,
            distance = 0.0,
            eta = "",
            prepTime = "18 mins",
            deliveryFee = 40.0,
            discountText = "Flat ₹100 OFF with code HITECHPIZZA",
            isPremium = false,
            isFastDelivery = true,
            latitude = 17.4430,
            longitude = 78.3880,
            isOpen = true,
            isActive = true,
            isVerified = true,
            acceptingOrders = true,
            minOrderAmount = 200.0,
            isFeatured = false,
            restaurantType = "Both",
            menuItems = listOf(
                MenuItem(
                    id = "menu_hyd_2_1",
                    restaurantId = "rest_hyd_2",
                    name = "Double Cheese Loaded Margherita",
                    description = "Twice the mozzarella, seasoned herb tomato sauce, fresh basil sprinkle on thin crust.",
                    price = 349.00,
                    imageUrl = "https://images.unsplash.com/photo-1513104890138-7c749659a591?w=600&auto=format&fit=crop&q=80",
                    isVeg = true,
                    isBestSeller = true,
                    isRecommended = true,
                    category = "Pizza",
                    prepTime = "12 mins",
                    calories = 920
                )
            )
        ),
        Restaurant(
            id = "rest_hyd_3",
            name = "Hyderabad Cafe",
            imageUrl = "https://images.unsplash.com/photo-1544787219-7f47ccb76574?w=600&auto=format&fit=crop&q=80",
            logoUrl = "☕",
            cuisine = "Cafes • Irani Tea • Osmania Biscuits",
            rating = 4.7,
            reviewsCount = 1150,
            distance = 0.0,
            eta = "",
            prepTime = "5 mins",
            deliveryFee = 15.0,
            discountText = "Classic Bun Maska combo at just ₹99",
            isPremium = false,
            isFastDelivery = true,
            latitude = 17.4520,
            longitude = 78.3960,
            isOpen = true,
            isActive = true,
            isVerified = true,
            acceptingOrders = true,
            minOrderAmount = 50.0,
            isFeatured = true,
            restaurantType = "Both",
            menuItems = listOf(
                MenuItem(
                    id = "menu_hyd_3_1",
                    restaurantId = "rest_hyd_3",
                    name = "Special Hyderabadi Irani Chai",
                    description = "Reduced, thickened sweet creamy milk boiled alongside strong, dark black tea leaves decoction.",
                    price = 49.00,
                    imageUrl = "https://images.unsplash.com/photo-1544787219-7f47ccb76574?w=600&auto=format&fit=crop&q=80",
                    isVeg = true,
                    isBestSeller = true,
                    category = "Beverages",
                    prepTime = "3 mins",
                    calories = 140
                ),
                MenuItem(
                    id = "menu_hyd_3_2",
                    restaurantId = "rest_hyd_3",
                    name = "Maska Bun with Jam",
                    description = "Traditional sweet bun sliced and heavily loaded with fresh butter and mixed fruit jam layers.",
                    price = 79.00,
                    imageUrl = "https://images.unsplash.com/photo-1509722747041-616f39b57569?w=600&auto=format&fit=crop&q=80",
                    isVeg = true,
                    isBestSeller = true,
                    category = "Sandwiches",
                    prepTime = "5 mins",
                    calories = 360
                )
            )
        ),
        Restaurant(
            id = "rest_hyd_4",
            name = "Gourmet Burger Studio",
            imageUrl = "https://images.unsplash.com/photo-1568901346375-23c9450c58cd?w=600&auto=format&fit=crop&q=80",
            logoUrl = "🍔",
            cuisine = "Burgers • Sandwiches • Fries",
            rating = 4.5,
            reviewsCount = 420,
            distance = 0.0,
            eta = "",
            prepTime = "15 mins",
            deliveryFee = 30.0,
            discountText = "Flat 20% OFF above ₹350",
            isPremium = true,
            isFastDelivery = false,
            latitude = 17.4410,
            longitude = 78.3970,
            isOpen = true,
            isActive = true,
            isVerified = true,
            acceptingOrders = true,
            minOrderAmount = 100.0,
            isFeatured = false,
            restaurantType = "Both",
            menuItems = listOf(
                MenuItem(
                    id = "menu_hyd_4_1",
                    restaurantId = "rest_hyd_4",
                    name = "Crispy Fried Chicken Club Burger",
                    description = "Spicy buttermilk fried breast fillet, smoked cheddar cheese, crisp lettuce, spicy secret sauce.",
                    price = 289.00,
                    imageUrl = "https://images.unsplash.com/photo-1568901346375-23c9450c58cd?w=600&auto=format&fit=crop&q=80",
                    isVeg = false,
                    isBestSeller = true,
                    category = "Burgers",
                    prepTime = "12 mins",
                    calories = 740
                )
            )
        ),
        Restaurant(
            id = "rest_hyd_5",
            name = "Mainland China Bowls",
            imageUrl = "https://images.unsplash.com/photo-1569718212165-3a8278d5f624?w=600&auto=format&fit=crop&q=80",
            logoUrl = "🍜",
            cuisine = "Chinese • Noodles • Fried Rice",
            rating = 4.4,
            reviewsCount = 610,
            distance = 0.0,
            eta = "",
            prepTime = "12 mins",
            deliveryFee = 25.0,
            discountText = "Save ₹100 on Combo Wok Bowls",
            isPremium = false,
            isFastDelivery = true,
            latitude = 17.4460,
            longitude = 78.3850,
            isOpen = true,
            isActive = true,
            isVerified = true,
            acceptingOrders = true,
            minOrderAmount = 120.0,
            isFeatured = false,
            restaurantType = "Both",
            menuItems = listOf(
                MenuItem(
                    id = "menu_hyd_5_1",
                    restaurantId = "rest_hyd_5",
                    name = "Spicy Hakka Noodles Wok",
                    description = "Stir-fried wheat noodles tossed in extreme wok heat with fresh julienned vegetables, dark soy, schezwan spices.",
                    price = 219.00,
                    imageUrl = "https://images.unsplash.com/photo-1569718212165-3a8278d5f624?w=600&auto=format&fit=crop&q=80",
                    isVeg = true,
                    isBestSeller = true,
                    category = "Chinese",
                    prepTime = "10 mins",
                    calories = 520
                )
            )
        ),
        Restaurant(
            id = "rest_hyd_6",
            name = "Sweet Tooth Bakery",
            imageUrl = "https://images.unsplash.com/photo-1587314168485-3236d6710814?w=600&auto=format&fit=crop&q=80",
            logoUrl = "🍰",
            cuisine = "Bakery • Cakes • Shakes",
            rating = 4.6,
            reviewsCount = 210,
            distance = 0.0,
            eta = "",
            prepTime = "10 mins",
            deliveryFee = 0.0,
            discountText = "Free delivery on all cake orders",
            isPremium = false,
            isFastDelivery = true,
            latitude = 17.4550,
            longitude = 78.3890,
            isOpen = true,
            isActive = true,
            isVerified = true,
            acceptingOrders = true,
            minOrderAmount = 150.0,
            isFeatured = false,
            restaurantType = "Veg Only",
            menuItems = listOf(
                MenuItem(
                    id = "menu_hyd_6_1",
                    restaurantId = "rest_hyd_6",
                    name = "Red Velvet Cheesecake Slice",
                    description = "Decadent cream cheese frosting layered with moist red velvet crumbs, graham cracker crust base.",
                    price = 189.00,
                    imageUrl = "https://images.unsplash.com/photo-1587314168485-3236d6710814?w=600&auto=format&fit=crop&q=80",
                    isVeg = true,
                    isBestSeller = true,
                    category = "Bakery",
                    prepTime = "5 mins",
                    calories = 490
                )
            )
        ),
        Restaurant(
            id = "rest_hyd_7",
            name = "Healthy Greens Madhapur",
            imageUrl = "https://images.unsplash.com/photo-1512621776951-a57141f2eefd?w=600&auto=format&fit=crop&q=80",
            logoUrl = "🥗",
            cuisine = "Salads • Healthy • Vegan",
            rating = 4.5,
            reviewsCount = 140,
            distance = 0.0,
            eta = "",
            prepTime = "12 mins",
            deliveryFee = 35.0,
            discountText = "Flat 10% OFF with code HEALHYHYD",
            isPremium = false,
            isFastDelivery = true,
            latitude = 17.4390,
            longitude = 78.3950,
            isOpen = true,
            isActive = true,
            isVerified = true,
            acceptingOrders = true,
            minOrderAmount = 100.0,
            isFeatured = false,
            restaurantType = "Veg Only",
            menuItems = listOf(
                MenuItem(
                    id = "menu_hyd_7_1",
                    restaurantId = "rest_hyd_7",
                    name = "Superfood Broccoli Seed Bowl",
                    description = "Steam-blanched broccoli, roasted pumpkin seeds, sweet potato, kale, balsamic drizzle.",
                    price = 259.00,
                    imageUrl = "https://images.unsplash.com/photo-1512621776951-a57141f2eefd?w=600&auto=format&fit=crop&q=80",
                    isVeg = true,
                    isBestSeller = true,
                    category = "Healthy Choices",
                    prepTime = "8 mins",
                    calories = 310
                )
            )
        )
    )

    val healthyRestaurantsList = listOf(
        Restaurant(
            id = "h_rest_1",
            name = "Vitality Bowl Cafe",
            imageUrl = "https://images.unsplash.com/photo-1512621776951-a57141f2eefd?w=600&auto=format&fit=crop&q=80",
            logoUrl = "🥗",
            cuisine = "Salads • Healthy • Smoothies",
            rating = 4.8,
            reviewsCount = 420,
            distance = 1.2,
            eta = "15-20 mins",
            prepTime = "15 mins",
            deliveryFee = 20.0,
            discountText = "100% Organic",
            isPremium = true,
            isFastDelivery = true,
            latitude = 12.9345,
            longitude = 77.6268,
            menuItems = listOf(
                MenuItem(
                    id = "hm_1",
                    restaurantId = "h_rest_1",
                    name = "Avocado Quinoa Salad",
                    description = "Completely organic ingredients sourced from local Green Earth Farm. Excellent for fiber and healthy monounsaturated fats.",
                    price = 320.0,
                    imageUrl = "https://images.unsplash.com/photo-1512621776951-a57141f2eefd?w=600",
                    isVeg = true,
                    isBestSeller = true,
                    category = "Healthy Choices",
                    prepTime = "8 mins",
                    calories = 340
                )
            )
        ),
        Restaurant(
            id = "h_rest_2",
            name = "Protein Craft Kitchen",
            imageUrl = "https://images.unsplash.com/photo-1546069901-ba9599a7e63c?w=600&auto=format&fit=crop&q=80",
            logoUrl = "🥩",
            cuisine = "Keto • High-Protein • Meal Prep",
            rating = 4.7,
            reviewsCount = 890,
            distance = 2.4,
            eta = "20-25 mins",
            prepTime = "20 mins",
            deliveryFee = 30.0,
            discountText = "High Protein",
            isPremium = false,
            isFastDelivery = true,
            latitude = 12.9400,
            longitude = 77.6300,
            menuItems = listOf(
                MenuItem(
                    id = "hm_2",
                    restaurantId = "h_rest_2",
                    name = "Herb Baked Salmon Meal Prep",
                    description = "Slow baked at high humidity to lock in valuable Omega-3 fatty acids. Served with nutrient-dense asparagus.",
                    price = 450.0,
                    imageUrl = "https://images.unsplash.com/photo-1519708227418-c8fd9a32b7a2?w=600",
                    isVeg = false,
                    isBestSeller = true,
                    category = "Healthy Choices",
                    prepTime = "15 mins",
                    calories = 480
                ),
                MenuItem(
                    id = "hm_3",
                    restaurantId = "h_rest_2",
                    name = "High-Protein Chicken & Broccoli",
                    description = "An absolute fitness benchmark. High biological value protein with virtually zero processed sugars.",
                    price = 299.0,
                    imageUrl = "https://images.unsplash.com/photo-1532550907401-a500c9a57435?w=600",
                    isVeg = false,
                    isBestSeller = false,
                    category = "Healthy Choices",
                    prepTime = "12 mins",
                    calories = 380
                )
            )
        ),
        Restaurant(
            id = "h_rest_3",
            name = "The Organic Table",
            imageUrl = "https://images.unsplash.com/photo-1540420773420-3366772f4999?w=600&auto=format&fit=crop&q=80",
            logoUrl = "🌱",
            cuisine = "Organic • Vegan • Açai Bowls",
            rating = 4.9,
            reviewsCount = 310,
            distance = 3.1,
            eta = "25-30 mins",
            prepTime = "18 mins",
            deliveryFee = 40.0,
            discountText = "Trust: 100%",
            isPremium = true,
            isFastDelivery = false,
            latitude = 12.9450,
            longitude = 77.6350,
            menuItems = listOf(
                MenuItem(
                    id = "hm_4",
                    restaurantId = "h_rest_3",
                    name = "Açai Hemp Seed Berry Bowl",
                    description = "Loaded with powerful anthocyanin antioxidants. Raw hemp seeds provide a complete vegetarian protein profile.",
                    price = 350.0,
                    imageUrl = "https://images.unsplash.com/photo-1511690656952-34342bb7c2f2?w=600",
                    isVeg = true,
                    isBestSeller = true,
                    category = "Healthy Choices",
                    prepTime = "6 mins",
                    calories = 290
                )
            )
        ),
        Restaurant(
            id = "h_rest_4",
            name = "Lean Green Lab",
            imageUrl = "https://images.unsplash.com/photo-1543339308-43e59d6b73a6?w=600&auto=format&fit=crop&q=80",
            logoUrl = "🥦",
            cuisine = "Millet • Brown Rice • Grains",
            rating = 4.6,
            reviewsCount = 215,
            distance = 0.8,
            eta = "10-15 mins",
            prepTime = "10 mins",
            deliveryFee = 15.0,
            discountText = "Verified Local",
            isPremium = false,
            isFastDelivery = true,
            latitude = 12.9300,
            longitude = 77.6200,
            menuItems = listOf(
                MenuItem(
                    id = "hm_5",
                    restaurantId = "h_rest_4",
                    name = "Brown Rice & Millet Power Bowl",
                    description = "High complex carbohydrate layout designed for sustained glycogen release and insulin control.",
                    price = 260.0,
                    imageUrl = "https://images.unsplash.com/photo-1543339308-43e59d6b73a6?w=600",
                    isVeg = true,
                    isBestSeller = true,
                    category = "Healthy Choices",
                    prepTime = "10 mins",
                    calories = 360
                )
            )
        )
    )

    private var cachedRestaurantsList: List<Restaurant> = restaurantsList

    fun getRestaurants(): List<Restaurant> = (cachedRestaurantsList + healthyRestaurantsList).distinctBy { it.id }

    fun getRestaurantById(id: String): Restaurant? {
        return (cachedRestaurantsList + healthyRestaurantsList).find { it.id == id }
    }

    // --- Room Cache Operations ---
    suspend fun loadCachedRestaurants(): List<Restaurant> {
        val cachedRests = zeroDao.getCachedRestaurants()
        if (cachedRests.isEmpty()) {
            // Seed Cache if database is empty
            seedCacheWithLocalData()
            cachedRestaurantsList = restaurantsList
            return restaurantsList
        }
        
        val loaded = cachedRests.map { restEntity ->
            val menuEntities = zeroDao.getCachedMenuItemsForRestaurant(restEntity.id)
            restEntity.toDomain(menuEntities.map { it.toDomain() })
        }
        cachedRestaurantsList = loaded
        return loaded
    }

    suspend fun seedCacheWithLocalData() {
        val restEntities = restaurantsList.map { it.toEntity() }
        zeroDao.insertCachedRestaurants(restEntities)
        
        val menuEntities = restaurantsList.flatMap { rest ->
            rest.menuItems.map { it.toEntity() }
        }
        zeroDao.insertCachedMenuItems(menuEntities)
    }

    suspend fun updateRestaurantCache(restaurants: List<Restaurant>) {
        val restEntities = restaurants.map { it.toEntity() }
        zeroDao.clearCachedRestaurants()
        zeroDao.insertCachedRestaurants(restEntities)
        
        // Also update menu items
        val menuEntities = restaurants.flatMap { rest ->
            rest.menuItems.map { it.toEntity() }
        }
        zeroDao.clearAllCachedMenuItems()
        zeroDao.insertCachedMenuItems(menuEntities)
        
        cachedRestaurantsList = restaurants
    }

    suspend fun updateSingleRestaurantMenuCache(restaurantId: String, menuItems: List<MenuItem>) {
        // First find the restaurant in our list and update its menuItems
        val updatedList = cachedRestaurantsList.map { rest ->
            if (rest.id == restaurantId) {
                rest.copy(menuItems = menuItems)
            } else {
                rest
            }
        }
        cachedRestaurantsList = updatedList

        // Save to Database
        val menuEntities = menuItems.map { it.toEntity() }
        zeroDao.clearCachedMenuItemsForRestaurant(restaurantId)
        zeroDao.insertCachedMenuItems(menuEntities)
    }


    // --- Dining Room Database Accessors ---
    val diningReservations: Flow<List<DiningReservationEntity>> = zeroDao.getDiningReservations()
    val diningNotifications: Flow<List<DiningNotificationEntity>> = zeroDao.getDiningNotifications()

    fun getDiningTables(restaurantId: String): Flow<List<DiningTableEntity>> = zeroDao.getDiningTables(restaurantId)
    suspend fun insertDiningTable(table: DiningTableEntity) = zeroDao.insertDiningTable(table)
    suspend fun updateTableAvailability(tableId: String, isAvailable: Boolean) = zeroDao.updateTableAvailability(tableId, isAvailable)

    suspend fun insertDiningReservation(reservation: DiningReservationEntity) = zeroDao.insertDiningReservation(reservation)
    suspend fun getDiningReservationById(reservationId: String): DiningReservationEntity? = zeroDao.getDiningReservationById(reservationId)
    suspend fun updateDiningReservationStatus(reservationId: String, status: String) = zeroDao.updateDiningReservationStatus(reservationId, status)
    suspend fun updateDiningPreOrder(reservationId: String, summary: String, amount: Double) = zeroDao.updateDiningPreOrder(reservationId, summary, amount)
    suspend fun updateDiningPaymentStatus(reservationId: String, paymentStatus: String, paymentMethod: String) = zeroDao.updateDiningPaymentStatus(reservationId, paymentStatus, paymentMethod)

    // --- Dining Split Bills ---
    fun getSplitBillsForReservation(reservationId: String): Flow<List<DiningSplitBillEntity>> = zeroDao.getSplitBillsForReservation(reservationId)
    suspend fun insertSplitBill(splitBill: DiningSplitBillEntity) = zeroDao.insertSplitBill(splitBill)
    suspend fun updateSplitBillStatus(splitBillId: String, status: String) = zeroDao.updateSplitBillStatus(splitBillId, status)
    suspend fun deleteSplitBillsForReservation(reservationId: String) = zeroDao.deleteSplitBillsForReservation(reservationId)

    fun getWaitlistForRestaurant(restaurantId: String): Flow<List<WaitlistEntity>> = zeroDao.getWaitlistForRestaurant(restaurantId)
    suspend fun insertWaitlistEntry(entry: WaitlistEntity) = zeroDao.insertWaitlistEntry(entry)
    suspend fun deleteWaitlistEntry(id: Int) = zeroDao.deleteWaitlistEntry(id)

    suspend fun insertDiningPayment(payment: DiningPaymentEntity) = zeroDao.insertDiningPayment(payment)

    fun getDiningReviews(restaurantId: String): Flow<List<DiningReviewEntity>> = zeroDao.getDiningReviews(restaurantId)
    fun getAllDiningReviews(): Flow<List<DiningReviewEntity>> = zeroDao.getAllDiningReviews()
    suspend fun insertDiningReview(review: DiningReviewEntity) = zeroDao.insertDiningReview(review)

    fun getDiningOffers(restaurantId: String): Flow<List<DiningOfferEntity>> = zeroDao.getDiningOffers(restaurantId)
    suspend fun insertDiningOffer(offer: DiningOfferEntity) = zeroDao.insertDiningOffer(offer)

    suspend fun insertDiningNotification(notification: DiningNotificationEntity) = zeroDao.insertDiningNotification(notification)
}

// === Mapping Extension Functions ===

fun CachedRestaurantEntity.toDomain(menuItems: List<MenuItem>): Restaurant {
    return Restaurant(
        id = id,
        name = name,
        imageUrl = imageUrl,
        logoUrl = logoUrl,
        cuisine = cuisine,
        rating = rating,
        reviewsCount = reviewsCount,
        distance = distance,
        eta = eta,
        prepTime = prepTime,
        deliveryFee = deliveryFee,
        discountText = discountText,
        isPremium = isPremium,
        isFastDelivery = isFastDelivery,
        latitude = latitude,
        longitude = longitude,
        isOpen = isOpen,
        isActive = isActive,
        isVerified = isVerified,
        acceptingOrders = acceptingOrders,
        minOrderAmount = minOrderAmount,
        isFeatured = isFeatured,
        restaurantType = restaurantType,
        deliveryRadius = deliveryRadius,
        menuItems = menuItems
    )
}

fun Restaurant.toEntity(): CachedRestaurantEntity {
    return CachedRestaurantEntity(
        id = id,
        name = name,
        imageUrl = imageUrl,
        logoUrl = logoUrl,
        cuisine = cuisine,
        rating = rating,
        reviewsCount = reviewsCount,
        distance = distance,
        eta = eta,
        prepTime = prepTime,
        deliveryFee = deliveryFee,
        discountText = discountText,
        isPremium = isPremium,
        isFastDelivery = isFastDelivery,
        latitude = latitude,
        longitude = longitude,
        isOpen = isOpen,
        isActive = isActive,
        isVerified = isVerified,
        acceptingOrders = acceptingOrders,
        minOrderAmount = minOrderAmount,
        isFeatured = isFeatured,
        restaurantType = restaurantType,
        deliveryRadius = deliveryRadius
    )
}

fun CachedMenuItemEntity.toDomain(): MenuItem {
    val decodedVariants = if (variantsJson.isBlank()) emptyList() else variantsJson.split(",")
    val decodedAddOns = if (addOnsJson.isBlank()) emptyList() else addOnsJson.split(";").mapNotNull {
        val parts = it.split(":")
        if (parts.size == 2) {
            val name = parts[0]
            val price = parts[1].toDoubleOrNull() ?: 0.0
            AddOn(name, price)
        } else {
            null
        }
    }

    return MenuItem(
        id = id,
        restaurantId = restaurantId,
        name = name,
        description = description,
        price = price,
        imageUrl = imageUrl,
        isVeg = isVeg,
        isBestSeller = isBestSeller,
        prepTime = prepTime,
        calories = calories,
        variants = decodedVariants,
        addOns = decodedAddOns,
        discount = discount,
        category = category,
        isAvailable = isAvailable,
        isRecommended = isRecommended,
        isPopular = isPopular
    )
}

fun MenuItem.toEntity(): CachedMenuItemEntity {
    val encodedVariants = variants.joinToString(",")
    val encodedAddOns = addOns.joinToString(";") { "${it.name}:${it.price}" }
    
    return CachedMenuItemEntity(
        id = id,
        restaurantId = restaurantId,
        name = name,
        description = description,
        price = price,
        imageUrl = imageUrl,
        isVeg = isVeg,
        isBestSeller = isBestSeller,
        prepTime = prepTime,
        calories = calories,
        discount = discount,
        category = category,
        isAvailable = isAvailable,
        isRecommended = isRecommended,
        isPopular = isPopular,
        variantsJson = encodedVariants,
        addOnsJson = encodedAddOns
    )
}

