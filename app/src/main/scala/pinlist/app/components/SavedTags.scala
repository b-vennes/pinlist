package pinlist.app.components

import cats.implicits.*
import pinlist.app.models.{IDFields, Msg}
import tyrian.Html
import tyrian.Html.*

object SavedTags:
  def apply(tags: Set[IDFields]): Html[Msg] =
    div(`class` := "flex flex-row flex-wrap gap-1")(
      tags.toList.sortBy(_.text).map(t => QueryTag(t))
    )
