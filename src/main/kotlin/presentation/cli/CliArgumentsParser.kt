package presentation.cli

import kotlinx.cli.ArgParser
import kotlinx.cli.ArgType
import application.AccessRequest

class CliArgumentsParser {
    fun parse(args: Array<String>): AccessRequest? {
        val parser = ArgParser("lab1")
        val login by parser.option(ArgType.String, "login", "l", "Логин пользователя")
        val password by parser.option(ArgType.String, "password", "p", "Пароль")
        val action by parser.option(ArgType.String, "action", "a", "Действие: read | write | execute")
        val resource by parser.option(ArgType.String, "resource", "r", "Путь до ресурса (A.B.C)")
        val volume by parser.option(ArgType.Int, "volume", "v", "Запрашиваемый объём (целое число)")

        parser.parse(args)
        return AccessRequest(
            login ?: return null,
            password ?: return null,
            action ?: return null,
            resource ?: return null,
            volume ?: return null
        )
    }
}
