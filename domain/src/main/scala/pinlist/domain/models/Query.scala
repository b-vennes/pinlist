package pinlist.domain.models

import io.circe.*
import io.circe.generic.semiauto.*

final case class Query(
    user: User,
    list: ListName,
    names: Set[String],
    versions: Set[String],
    manufacturers: Set[String],
    years: Set[Short],
    notesFuzzy: Set[String]
)

object Query:
  given Codec[Query] = deriveCodec
