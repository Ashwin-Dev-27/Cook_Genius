package com.niteshdigital.cookgenius.models

data class UserDetails(val name :String ="",
    val email :String="",
    val password :String="") {
    constructor():this("","","")
}