package presentation.cli

import application.AccessResult
import application.DenyReason

object ExitCodeMapper {
    const val HELP = 1

    fun toCode(result: AccessResult): Int = when (result) {
        AccessResult.Granted -> 0
        is AccessResult.Denied -> when (result.reason) {
            DenyReason.BAD_PASSWORD -> 2
            DenyReason.BAD_LOGIN -> 3
            DenyReason.UNKNOWN_ACTION -> 4
            DenyReason.NO_ACCESS -> 5
            DenyReason.NO_RESOURCE -> 6
            DenyReason.BAD_FORMAT -> 7
            DenyReason.VOLUME_EXCEEDED -> 8
        }
    }
}
