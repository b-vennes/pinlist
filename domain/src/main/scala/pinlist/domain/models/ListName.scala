package pinlist.domain.models

import cats.Show
import cats.implicits.*
import io.circe.*

opaque type ListName = String

object ListName:
  def apply(value: String): ListName = value

  def toID(name: ListName): String =
    name.toLowerCase().replaceAll("""\s+""", "-")

  given Show[ListName] = name => name

  given Codec[ListName] = Codec.from(
    Decoder.decodeString.map(ListName.apply),
    Encoder.encodeString.contramap(_.show)
  )
