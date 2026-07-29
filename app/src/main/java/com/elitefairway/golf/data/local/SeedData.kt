package com.elitefairway.golf.data.local

import com.elitefairway.golf.data.local.entity.GolfCourse
import com.elitefairway.golf.data.model.CourseFacility

internal object SeedData {

    fun courses(): List<GolfCourse> = listOf(
        GolfCourse(
            name = "Emerald Green Range",
            location = "Senayan, Jakarta Selatan",
            rating = 4.8,
            reviewCount = 214,
            pricePerHour = 150_000,
            description = "Experience world-class facilities with our newly renovated driving range. " +
                "Featuring state-of-the-art turf, automated ball dispensing, and stunning panoramic " +
                "views of the valley. Perfect for both beginners and seasoned pros looking to perfect " +
                "their swing in a premium environment.",
            imageUrl = "driving_range",
            isAvailable = true,
            distanceKm = 2.4,
            facilities = listOf(
                CourseFacility.WIFI.name,
                CourseFacility.CAFE.name,
                CourseFacility.PRO_SHOP.name,
                CourseFacility.VALET.name
            )
        ),
        GolfCourse(
            name = "Sunset Valley Golf",
            location = "Pondok Indah, Jakarta Selatan",
            rating = 4.9,
            reviewCount = 320,
            pricePerHour = 200_000,
            description = "An exclusive twilight driving range overlooking the manicured fairways of " +
                "Pondok Indah. Premium TrackMan bays, a members' lounge and a full pro shop make this " +
                "the destination of choice for discerning golfers.",
            imageUrl = "golf1",
            isAvailable = true,
            distanceKm = 5.1,
            facilities = listOf(
                CourseFacility.WIFI.name,
                CourseFacility.CAFE.name,
                CourseFacility.PRO_SHOP.name
            )
        ),
        GolfCourse(
            name = "Pine Hill Indoor",
            location = "Kelapa Gading, Jakarta Utara",
            rating = 4.6,
            reviewCount = 188,
            pricePerHour = 175_000,
            description = "A fully climate-controlled indoor simulator range with high-speed launch " +
                "monitors. Practice rain or shine across 12 premium bays with instant swing analytics " +
                "and a barista-grade cafe on site.",
            imageUrl = "indor",
            isAvailable = true,
            distanceKm = 8.7,
            facilities = listOf(
                CourseFacility.WIFI.name,
                CourseFacility.CAFE.name,
                CourseFacility.VALET.name
            )
        ),
        GolfCourse(
            name = "Pine Valley Course",
            location = "BSD City, Tangerang Selatan",
            rating = 4.7,
            reviewCount = 401,
            pricePerHour = 180_000,
            description = "Signature outdoor range with floodlit evening sessions, premium covered bays " +
                "and a dedicated short-game practice area. Home of the Weekend VIP Experience.",
            imageUrl = "driving",
            isAvailable = true,
            distanceKm = 14.2,
            facilities = listOf(
                CourseFacility.WIFI.name,
                CourseFacility.CAFE.name,
                CourseFacility.PRO_SHOP.name,
                CourseFacility.VALET.name
            )
        )
    )
}
