package com.taha.cinescout.data.remote

data class TmdbPeopleResponse(
    val results: List<RemotePerson>
)

data class RemotePerson(
    val id: Int,
    val name: String,
    val profile_path: String?,
    val known_for_department: String?
)
