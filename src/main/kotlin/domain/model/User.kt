package domain.model

class User(val login: String, val saltHex: String, val passwordHashHex: String)
