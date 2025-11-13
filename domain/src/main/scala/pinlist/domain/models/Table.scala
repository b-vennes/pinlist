package pinlist.domain.models

import io.circe.Codec
import io.circe.generic.semiauto.deriveCodec

final case class Table(
    name: String,
    version: Option[String],
    manufacturer: String,
    year: Option[Short],
    notes: String
)

object Table:
  given Codec[Table] = deriveCodec
