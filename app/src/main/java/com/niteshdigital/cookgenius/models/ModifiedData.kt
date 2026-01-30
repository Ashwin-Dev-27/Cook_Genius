package com.niteshdigital.cookgenius.models

data class ModifiedData(val promptIngredient :String,
    val previousServing:String,
    val previousTimeForCooking:String,
    val newTimeForCooking:String,
    val previousTimeForPreparation:String,
    val newTimeForPreparation:String,
    val previousSteps:String,
    val newSteps:String

    ) {
    constructor():this("","","","","","","","")
}