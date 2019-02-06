package com.mnasat.nashmi.courier.data

class Place {
    val name: String
    private val imgUrl: String
    val distance: String
    val offer: String

    constructor() {
        name = "StarBucks"
        imgUrl = ""
        distance = "0.26"
        offer = "Free Delivery"

    }

    constructor(name: String, imgUrl: String, distance: String, offer: String) {
        this.name = name
        this.imgUrl = imgUrl
        this.distance = distance
        this.offer = offer
    }

    companion object {
        fun getPlaces(): List<Place> {
            val places: MutableList<Place> = ArrayList()
            places.add(Place())
            places.add(Place())
            places.add(Place())
            places.add(Place())
            return places
        }

    }

}