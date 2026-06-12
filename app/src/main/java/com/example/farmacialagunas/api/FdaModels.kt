package com.example.farmacialagunas.api

import com.google.gson.annotations.SerializedName

data class FdaResponse(
    @SerializedName("results") val results: List<DrugResult>?
)

data class DrugResult(
    @SerializedName("id") val id: String?,
    @SerializedName("openfda") val openfda: OpenFdaInfo?
)

data class OpenFdaInfo(
    @SerializedName("brand_name") val brandName: List<String>?,
    @SerializedName("generic_name") val genericName: List<String>?
)