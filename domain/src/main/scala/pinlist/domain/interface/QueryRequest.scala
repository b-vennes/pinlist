package pinlist.domain.interface

import io.circe.Codec
import io.circe.generic.semiauto.deriveCodec
import pinlist.domain.models.Query

final case class QueryRequest(query: Query, page: Int, pageSize: Int)

object QueryRequest:
  given Codec[QueryRequest] = deriveCodec
