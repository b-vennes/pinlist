package pinlist.domain.models

import cats.Show
import cats.implicits.*
import io.circe.*

opaque type User = String

object User:
  def apply(value: String): User = value

  def toID(name: User): String =
    name.toLowerCase().replaceAll("""\s+""", "")

  given Show[User] = name => name

  given Codec[User] = Codec.from(
    Decoder.decodeString.map(User.apply),
    Encoder.encodeString.contramap(_.show)
  )
