package com.example.miniproject


data class User (
    var id:Int = -1,
    var fname: String = "",
    var dob: String = "",
    var email: String = "",
    var password: String = ""
)

data class AccountRecovery(
    var userId: Int = -1,
    var mothersMaidenName: String = "",
    var childhoodBestFriend: String = "",
    var childhoodPet: String = "",
    var customQuestion: String = ""
)

data class PersonalData(
    var userId: Int = -1,
    var birthTime: String = "",
    var birthLocation: String = "",
    var bloodGroup: String = "",
    var sex: String = "",
    var height: String = "",
    var ethnicity: String = "",
    var eyeColor: String = ""
)

data class UserDetails(
    var userId: Int = -1,
    var email: String = "",
    var name: String = "",
    var dob: String = "",
    var birthTime: String = "",
    var birthLocation: String = "",
    var bloodGroup: String = "",
    var sex: String = "",
    var height: String = "",
    var ethnicity: String = "",
    var eyeColor: String = ""
)
