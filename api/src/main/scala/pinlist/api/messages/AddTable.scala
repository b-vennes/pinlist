package pinlist.api.messages

import io.circe.*
import io.circe.generic.semiauto.*
import pinlist.domain.models.*

final case class AddTable(
    user: String,
    list: String,
    table: Table
)

object AddTable:
  given Codec[AddTable] = deriveCodec
