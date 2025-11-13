package pinlist.app.components

import tyrian.Attribute
import tyrian.Html.*

object Classes:
  def apply(values: String*): Attribute =
    `class` := values.mkString(" ")
