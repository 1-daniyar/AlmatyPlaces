package com.example.almatyplaces.presentation.navigation

/** All navigation routes in one place, so no screen builds a route string by hand. */
object Routes {
    const val ARG_PLACE_ID = "placeId"

    /** Value of [ARG_PLACE_ID] meaning "no place yet": the edit screen creates a new one. */
    const val NEW_PLACE_ID = -1

    const val LOGIN = "login"
    const val LIST = "list"
    const val FAVORITES = "favorites"
    const val SETTINGS = "settings"
    const val DETAIL = "detail/{$ARG_PLACE_ID}"
    const val EDIT = "edit?$ARG_PLACE_ID={$ARG_PLACE_ID}"

    fun detail(placeId: Int) = "detail/$placeId"

    fun edit(placeId: Int = NEW_PLACE_ID) = "edit?$ARG_PLACE_ID=$placeId"
}
