package infrastructure.security

fun interface SaltGenerator {
    fun generate(): ByteArray
}
