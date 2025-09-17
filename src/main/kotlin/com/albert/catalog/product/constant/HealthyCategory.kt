package com.albert.catalog.product.constant

enum class HealthyCategory(val csvValue: String) {
    BREAD("Bread"),
    FRUITS_AND_VEGETABLES("Fruits&Vegetables"),
    OTHER("Other"),
    POULTRY("Poultry"),
    PROCESSED_MEAT_AND_DAIRY("Processed Meat & Dairy"),
    RED_MEAT_AND_FISH("Red Meat & Fish"),
    WEIGHTED_DRY_AND_DROG("Weighted DRY & Drog"),
    ;
}


fun String.toHealthyCategory(): HealthyCategory =
    HealthyCategory.entries.first { it.csvValue == this }