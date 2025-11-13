package pinlist.domain.interface

import io.circe.Codec
import io.circe.generic.semiauto.*
import pinlist.domain.models.Table

final case class QueryResponse(tables: List[Table])

object QueryResponse:
  given Codec[QueryResponse] = deriveCodec
