package presentation.cli

import application.AccessResult
import application.CheckAccessUseCase
import application.DenyReason

class CliApplication(
    private val arguments: CliArgumentsParser,
    private val help: HelpPrinter,
    private val checkAccess: CheckAccessUseCase
) {
    fun execute(args: Array<String>): Int {
        if (args.any { it == "-h" || it == "--help" }) {
            help.print()
            return ExitCodeMapper.HELP
        }

        val request = arguments.parse(args)
        if (request == null) {
            help.print()
            return ExitCodeMapper.toCode(AccessResult.Denied(DenyReason.BAD_FORMAT))
        }
        return ExitCodeMapper.toCode(checkAccess.execute(request))
    }
}
