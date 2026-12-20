package com.drdisagree.inventor.tech.cloud.drive.domain.model

data class CountryList(
    val countries: List<Country>,
    val detected: Country?
)
