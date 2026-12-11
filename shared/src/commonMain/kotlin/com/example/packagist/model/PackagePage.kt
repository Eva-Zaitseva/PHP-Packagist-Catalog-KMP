package com.example.packagist.model

data class PackagePage(
    val items: List<PhpPackage>,
    val total: Int
)
