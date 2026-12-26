import kotlin.system.exitProcess
import application.CheckAccessUseCase
import infrastructure.persistence.DemoDataSeeder
import infrastructure.persistence.InMemoryResourceRepository
import infrastructure.persistence.InMemoryUserRepository
import infrastructure.security.SecureRandomSaltGenerator
import infrastructure.security.Sha256PasswordHasher
import presentation.cli.CliApplication
import presentation.cli.CliArgumentsParser
import presentation.cli.HelpPrinter

fun main(args: Array<String>) {
    val passwords = Sha256PasswordHasher(SecureRandomSaltGenerator())
    val seed = DemoDataSeeder(passwords)
    val checkAccess = CheckAccessUseCase(
        InMemoryUserRepository(seed.users()),
        InMemoryResourceRepository(seed.resources()),
        passwords
    )
    val cli = CliApplication(CliArgumentsParser(), HelpPrinter(System.out), checkAccess)
    exitProcess(cli.execute(args))
}