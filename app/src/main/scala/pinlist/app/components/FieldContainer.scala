package pinlist.app.components

import pinlist.app.models.Msg
import tyrian.Html
import tyrian.Html.*

object FieldContainer:
  def apply(children: Html[Msg]*): Html[Msg] =
    div(
      `class` := "border border-l-3 border-b-3 border-indigo-900 flex p-2 flex-col gap-1 rounded-md"
    )(
      children.toList
    )
