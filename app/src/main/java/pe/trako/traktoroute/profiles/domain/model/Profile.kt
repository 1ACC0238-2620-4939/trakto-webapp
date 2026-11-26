package pe.trako.traktoroute.profiles.domain.model

data class Profile(
    val profileId: String,
    val givenNames: String,
    val paternalSurname: String,
    val maternalSurname: String
) {
    val fullName: String
        get() = "$givenNames $paternalSurname $maternalSurname"
}